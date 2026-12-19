"""Check each App Builder module against downloaded jlink projects and their file browser."""
import argparse
import os
import tempfile
import time
import shutil
import subprocess
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path
import re
from threading import Thread
from xml.etree import ElementTree
from zipfile import ZipFile

from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parents[1] / 'target'
SITE = ROOT / 'webroot/guicedee-website/dist/jwebmp/browser'


class Site(SimpleHTTPRequestHandler):
    def do_GET(self):
        if self.path == '/builder':
            self.path = '/index.html'
        super().do_GET()

    def log_message(self, *args):
        pass


def verify(page, url):
    page.goto(url + '/builder')
    page.wait_for_function("!!customElements.get('wa-checkbox') && !!customElements.get('wa-select')")
    runtime = page.locator('wa-select[label="Runtime target"]')
    preview = page.locator('.builder-preview')
    boxes = page.locator('.builder-module-groups wa-checkbox[data-module]')
    names = boxes.evaluate_all('es=>es.map(e=>e.dataset.module)')
    assert names
    gradle = page.locator('wa-switch[name=useGradle]')
    dialog = page.locator('#builder-files-dialog')

    def choose(select, value):
        select.evaluate("e=>e.open=true")
        select.locator(f'wa-option[value="{value}"]').click()

    def toggle(index):
        boxes.nth(index).evaluate('e=>e.click()')

    def download():
        with page.expect_download() as event:
            preview.get_by_text('Download ZIP', exact=True).evaluate('e=>e.click()')
        return ZipFile(event.value.path())

    def check(key, selected, kotlin=False, docker=False):
        use_gradle = gradle.evaluate('e=>e.checked')
        app = '' if use_gradle else 'app/'
        filename = 'build.gradle.kts' if use_gradle else 'app/pom.xml'
        image = 'build/jlink-image' if use_gradle else 'JLink/target/maven-jlink/default'
        bridges = ['protobuf-bridge', 'protobuf-util-bridge'] if {'Firebase Admin', 'gRPC'} <= set(selected) else []
        with download() as archive:
            def read(name):
                return archive.read('my-service/' + name).decode()
            build = read(filename)
            descriptor = read(app + 'src/main/java/module-info.java')
            guide = read('JLINK.md')
            files = {'JLINK.md': guide, filename: build}
            if use_gradle:
                assert 'bin/jlink' in build and 'configurations.runtimeClasspath' in build
                assert 'stageRuntime' not in build and 'Sync::class' not in build
                link = build
            else:
                files['pom.xml'] = read('pom.xml')
                link = files['JLink/pom.xml'] = read('JLink/pom.xml')
                root = ElementTree.fromstring(files['pom.xml'])
                assert [m.text for m in root.findall('.//{*}module')] == bridges + ['app', 'JLink']
                ElementTree.fromstring(build)
                bundle = ElementTree.fromstring(link)
                assert bundle.findtext('{*}packaging') == 'jlink'
                assert bundle.findtext('{*}dependencies/{*}dependency/{*}artifactId') == 'my-service'
                assert bundle.findtext('.//{*}plugin/{*}artifactId') == 'maven-jlink-plugin'
                assert bundle.findtext('.//{*}plugin/{*}extensions') == 'true'
                versions = dict(line.split('=', 1) for line in
                                (ROOT / 'classes/deployment/versions.properties').read_text().splitlines())
                assert bundle.findtext('.//{*}plugin/{*}version') == versions['maven.jlink.version']
                asm = bundle.find(".//{*}plugin/{*}dependencies/{*}dependency[{*}artifactId='asm']")
                assert asm.findtext('{*}version') == versions['maven.asm.version']
                assert 'maven-dependency-plugin' not in build + link
                if kotlin:
                    assert read('app/src/test/java/module-info.java') and read('mvnw')
            assert 'launch=my.service/com.example.myservice.Boot' in link
            assert image + '/bin/launch' in guide
            for text in files.values():
                assert not re.search(r'JlinkBuild|jlink-libs|copy-dependencies|@[A-Z_]+@', text)
            assert not any(name.endswith(('NativeBuild.java', 'JlinkBuild.java')) for name in archive.namelist())
            assert read(app + 'src/main/' + ('kotlin/com/example/myservice/Boot.kt' if kotlin else 'java/com/example/myservice/Boot.java'))
            for choice, extra in [('MongoDB', 'mongodb-driver-reactivestreams'), ('TestContainers', 'junit-jupiter-api'),
                                  ('Apache POI (XLS)', 'commons-io'), ('Azure Identity', 'com.azure')]:
                if choice in selected:
                    assert extra in build, choice
            if selected:
                modules = read('MODULES.md')
                assert re.findall(r'^## (.+)$', modules, re.M) == selected, key
                deps = re.findall(r'^- ([^:]+):([^ ]+) \(JPMS: ([^)]+)\)', modules, re.M)
                assert len(deps) >= len(selected)
                for group, artifact, module in deps:
                    dep = group + ':' + artifact if use_gradle else '<artifactId>' + artifact + '</artifactId>'
                    assert dep in build and descriptor.count('requires transitive ' + module + ';') == 1, module
            if docker:
                dockerfile = read('Dockerfile')
                assert image + '/' in dockerfile and '/app/bin/java' in dockerfile
                assert '--module-path' not in dockerfile and 'copy-dependencies' not in dockerfile
                assert 'JLINK.md' in read('DEPLOYMENT.md')
                if not use_gradle:
                    assert '!JLink/pom.xml' in read('.dockerignore') and '!app/src/**' in read('.dockerignore')
            if not use_gradle:
                assert ('<artifactId>ojdbc11</artifactId>' in link) == ('JDBC (generic)' in selected and 'Oracle' not in selected)
            if 'GraphQL' in selected:
                schema = app + 'src/main/java/com/example/myservice/StarterSchema.java'
                files[schema] = read(schema)
                assert 'type Query' in files[schema] and 'with com.example.myservice.StarterSchema;' in descriptor
            if 'Firebase Admin' in selected and 'Web Services (SOAP)' in selected:
                assert 'woodstox-core' in build and 'stax2-api' in build
            if 'htpasswd' in selected:
                assert 'commons-codec' in build and '1.23.0' in build
            adapted = bool(set(selected) & {'gRPC', 'Oracle', 'IBM MQ', 'Azure Identity', 'Cassandra', 'TestContainers'})
            signed = bool(set(selected) & {'IBM MQ', 'Azure Identity', 'OpenPDF', 'Commercetools SDK'})
            adapter = 'ModuleAdapters.java' if use_gradle else 'JLink/ModuleAdapters.java'
            assert ('my-service/' + adapter in archive.namelist()) == adapted
            flag = '--ignore-signing-information' if use_gradle else '<ignoreSigningInformation>true</ignoreSigningInformation>'
            assert (flag in link) == signed
            if adapted:
                assert 'ModuleAdapters.java' in link and 'named-modules' in link
                assert 'ModuleAdapters.java' in guide
                files[adapter] = read(adapter)
            if signed:
                assert 'signed dependencies' in guide
            for choice, replacements in [('Cassandra', ['metrics-core', 'reactive-streams']),
                                          ('Azure Identity', ['jna-platform-bridge', 'reactor-core', 'reactive-streams'])]:
                if choice in selected:
                    for artifact in replacements:
                        expected = 'com.guicedee.services:' + artifact if use_gradle else '<groupId>com.guicedee.services</groupId><artifactId>' + artifact + '</artifactId>'
                        assert expected in build, artifact
                    assert ('exclude(group' if use_gradle else '<exclusions>') in build
            if len(selected) == 1:
                assert 'cannot embed' not in guide and 'rejects signed' not in guide
            assert ('protobuf-bridge' in build) == bool(bridges)
            if bridges:
                assert 'without duplicating packages' in guide
                assert not preview.get_by_role('alert').filter(has_text='Protobuf').is_visible()
                for folder, module in zip(bridges, ['com.google.protobuf', 'com.google.protobuf.util']):
                    if use_gradle:
                        assert folder in read('settings.gradle.kts')
                    for path in ['src/main/java/module-info.java', 'build.gradle.kts' if use_gradle else 'pom.xml']:
                        file = folder + '/' + path
                        files[file] = read(file)
                    assert 'module ' + module + ' {' in files[folder + '/src/main/java/module-info.java']
                    assert 'requires transitive firebase.admin;' in files[folder + '/src/main/java/module-info.java']
                assert build.count('protobuf-java-util') == 2
            if use_gradle and 'Azure Identity' in selected:
                assert 'com.azure.http.netty,' in build
            if use_gradle and 'Cassandra' in selected:
                assert '--module-path' in build
            archive.extractall(ROOT / 'bundle-check' / ('gradle' if use_gradle else 'maven') / key)
        if key == 'all':
            preview.get_by_text('Browse project files', exact=True).evaluate('e=>e.click()')
            dialog.locator('.builder-file-browser').wait_for(state='visible')
            for name, content in files.items():
                print("Checking preview", name, flush=True)
                row = dialog.locator(f'.builder-file-row[title="my-service/{name}"]')
                row.evaluate('e=>e.click()')
                page.wait_for_function("name=>document.querySelector('#builder-files-dialog [aria-current=true]')?.title==='my-service/'+name", arg=name)
                if name.endswith(('.kts', '.java')):
                    dialog.get_by_text('Original', exact=True).click()
                if name.endswith('.md'):
                    dialog.get_by_text('Source', exact=True).click()
                page.wait_for_function('''source => {
                    const view = document.querySelector('#builder-files-dialog wa-code-highlighter');
                    return view?.code === source || view?.shadowRoot?.querySelector('wa-copy-button')?.value === source;
                }''', arg=content)


    choose(runtime, 'jlink')
    for use_gradle in (False, True):
        if gradle.evaluate('e=>e.checked') != use_gradle:
            gradle.click()
        check('empty', [])
        for i, name in enumerate(names):
            toggle(i)
            check(str(i), [name])
            toggle(i)
        pair = [name for name in names if name in ('gRPC', 'Firebase Admin')]
        for name in pair:
            toggle(names.index(name))
        check('firebase-grpc', pair)
        for name in pair:
            toggle(names.index(name))
        boxes.evaluate_all('es => es.forEach(e => e.click())')
        check('all', names)
        page.reload()
        page.wait_for_function("!!customElements.get('wa-checkbox') && !!customElements.get('wa-select')")
        choose(runtime, 'jlink')
        print('PASS', 'Gradle' if use_gradle else 'Maven', len(names), 'module ZIPs and combined preview', flush=True)
    if not gradle.evaluate('e=>e.checked'):
        gradle.click()
    page.locator('wa-switch[name=useKotlin]').click()
    choose(preview.locator('wa-select'), 'azure')
    check('kotlin', [], True, True)
    gradle.click()
    check('kotlin', [], True, True)
    for value in ('native', 'jvm'):
        choose(runtime, value)
        with download() as archive:
            assert not any('jlink' in name.lower() for name in archive.namelist())
            assert ('my-service/NativeBuild.java' in archive.namelist()) == (value == 'native')
            for name in ['pom.xml', 'Dockerfile', 'DEPLOYMENT.md']:
                assert b'jlink' not in archive.read('my-service/' + name).lower()
    print('PASS Kotlin, deployment and runtime switching')
    return len(names)


def verify_combined(java, probes, tool):
    subprocess.run([java, '--add-modules', 'my.service', '-cp', str(probes), 'JlinkSmoke', 'all'],
                   check=True, timeout=60)
    # Boot the real application outside the project without a classpath or an external module path.
    log = ROOT / f'jlink-{tool}-combined.log'
    with tempfile.TemporaryDirectory() as directory, log.open('w') as output:
        app = subprocess.Popen([java, '-m', 'my.service/com.example.myservice.Boot'], cwd=directory,
                               stdout=output, stderr=subprocess.STDOUT, env=dict(os.environ, HTTP_ENABLED='false'))
        try:
            deadline = time.monotonic() + 90
            while time.monotonic() < deadline and app.poll() is None:
                if 'All services loaded and ready' in log.read_text(errors='replace'):
                    print('PASS', tool, 'combined image ready', flush=True)
                    return
                time.sleep(0.5)
            raise AssertionError(f'Combined application did not reach readiness, see {log}')
        finally:
            if app.poll() is None:
                app.terminate()
            app.wait(timeout=15)


def build_projects(module_count):
    # Run after the browser closes. No service connections or credentials are needed for --dry-run.
    failures = []
    probes = ROOT / 'jlink-probes'
    probes.mkdir(exist_ok=True)
    subprocess.run(['javac', '-d', str(probes), str(Path(__file__).with_name('JlinkSmoke.java'))], check=True)
    for tool, out, command in [('maven', 'JLink/target/maven-jlink/default', ['mvn', '-B', '-ntp', 'clean', 'package']),
                               ('gradle', 'build/jlink-image', ['gradle', 'clean', 'jlink'])]:
        executable = shutil.which(command[0])
        if not executable:
            raise RuntimeError('Missing build tool ' + command[0])
        for key in ('all', 'firebase-grpc', 'empty', 'kotlin', *range(module_count)):
            project = ROOT / 'bundle-check' / tool / str(key) / 'my-service'
            try:
                subprocess.run([executable, *command[1:]], cwd=project, check=True)
                image = project / out
                assert (image / 'bin/launch').exists() and not (image / 'app').exists()
                java = str(image / 'bin/java')
                subprocess.run([java, '--validate-modules'], check=True)
                subprocess.run([java, '--dry-run', '-m', 'my.service/com.example.myservice.Boot'], check=True)
                if key == 'all':
                    guide = (project / 'MODULES.md').read_text(encoding='utf-8')
                    expected = set(re.findall(r'\(JPMS: ([^)]+)\)', guide))
                    listed = subprocess.check_output([java, '--list-modules'], text=True)
                    actual = {line.split('@')[0] for line in listed.splitlines()}
                    assert expected and expected <= actual, expected - actual
                    verify_combined(java, probes, tool)
                if key == 'firebase-grpc':
                    subprocess.run([java, '--add-modules', 'my.service', '-cp', str(probes),
                                    'JlinkSmoke', key], check=True, timeout=60)
                if isinstance(key, int):
                    guide = (project / 'MODULES.md').read_text(encoding='utf-8')
                    name = re.search(r'^## (.+)$', guide, re.M).group(1)
                    subprocess.run([java, '--add-modules', 'my.service', '-cp', str(probes),
                                    'JlinkSmoke', name], check=True, timeout=60)
            except (AssertionError, OSError, subprocess.SubprocessError) as error:
                failures.append(f'{tool}/{key} {error}')
    if failures:
        raise SystemExit('Failed builds or launch checks\n' + '\n'.join(failures))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--build', action='store_true', help='Build all starters and launch the combined application with JDK 25')
    args = parser.parse_args()
    with ThreadingHTTPServer(('127.0.0.1', 0), lambda *a: Site(*a, directory=SITE)) as server:
        Thread(target=server.serve_forever, daemon=True).start()
        with sync_playwright() as pw, pw.chromium.launch() as browser:
            try:
                module_count = verify(browser.new_page(reduced_motion='reduce'), f'http://127.0.0.1:{server.server_port}')
            finally:
                server.shutdown()
    if args.build:
        build_projects(module_count)
