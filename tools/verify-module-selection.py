"""Exercise manual selection changes against the rendered preview and both ZIP formats."""
import argparse
import re
from pathlib import Path
from zipfile import ZipFile

from playwright.sync_api import sync_playwright

CLIENTS = {
    'HTTP Proxy': ['vertx-http-proxy'],
    'gRPC': ['vertx-grpc-server', 'vertx-grpc-client', 'vertx-codegen-api'],
    'OpenAPI': ['openapi'],
    'Swagger UI': ['swagger-ui'],
    'JDBC (generic)': ['vertx-jdbc-client'],
    'MongoDB': ['vertx-mongo-client'],
    'Cassandra': ['vertx-cassandra'],
    'Redis': ['vertx-redis-client'],
}


def verify(page, base):
    page.goto(base + '/builder')
    page.wait_for_function("!!customElements.get('wa-checkbox')")
    groups = page.locator('.builder-module-groups')
    tags = page.locator('.builder-selected-tags wa-tag')
    dialog = page.locator('#builder-files-dialog')
    selected = []

    def toggle(name):
        box = groups.locator(f'wa-checkbox[data-module="{name}"]')
        box.evaluate("e => e.closest('wa-details').open = true")
        box.click()
        if name in selected:
            selected.remove(name)
        else:
            selected.append(name)
        page.wait_for_function("n => document.querySelectorAll('.builder-selected-tags wa-tag').length===n", arg=len(selected))
        assert tags.all_text_contents() == selected, name

    def check(gradle):
        filename = 'build.gradle.kts' if gradle else 'pom.xml'
        with page.expect_download() as download:
            page.locator('.builder-preview').get_by_text('Download ZIP', exact=True).click()
        with ZipFile(download.value.path()) as archive:
            build = archive.read('my-service/' + filename).decode()
            descriptor = archive.read('my-service/src/main/java/module-info.java').decode()
            guide = archive.read('my-service/MODULES.md').decode()
        assert re.findall(r'^## (.+)$', guide, re.M) == selected
        for name, artifacts in CLIENTS.items():
            for artifact in artifacts:
                needle = ':' + artifact + '"' if gradle else '<artifactId>' + artifact + '</artifactId>'
                assert build.count(needle) == int(name in selected), (filename, name, artifact)
        for group, artifact, module in re.findall(r'^- ([^:]+):([^ ]+) \(JPMS: ([^)]+)\)', guide, re.M):
            needle = group + ':' + artifact if gradle else '<artifactId>' + artifact + '</artifactId>'
            assert needle in build, artifact
            assert descriptor.count('requires transitive ' + module + ';') == 1, module
        if not gradle:
            out = Path('target/module-selection')
            out.mkdir(parents=True, exist_ok=True)
            (out / filename).write_text(build)
        page.get_by_text('Browse project files', exact=True).first.click()
        for name, source in [(filename, build), ('MODULES.md', guide), ('module-info.java', descriptor)]:
            dialog.locator('.builder-file-row').filter(has_text=name).first.click()
            if name.endswith(('.kts', '.java')):
                dialog.get_by_text('Original', exact=True).click()
            page.wait_for_function("s => document.querySelector('#builder-files-dialog wa-code-highlighter').code===s", arg=source)
        page.keyboard.press('Escape')
        dialog.locator('.builder-file-browser').wait_for(state='hidden')

    for name in CLIENTS:
        toggle(name)
    check(True)
    for name in ['Redis', 'MongoDB', 'gRPC', 'Swagger UI']:
        toggle(name)
    check(True)
    page.locator('wa-switch[name=useGradle]').click()
    check(False)
    toggle('Swagger UI')
    toggle('OpenAPI')
    check(False)
    names = groups.locator('wa-checkbox[data-module]').evaluate_all('es=>es.map(e=>e.dataset.module)')
    for name in names:
        if name not in selected:
            toggle(name)
    check(False)
    print(f'PASS: {len(names)} module checkboxes, additions, removals, preview and downloads')


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--url', default='http://localhost:4200')
    with sync_playwright() as pw, pw.chromium.launch() as browser:
        verify(browser.new_page(reduced_motion='reduce'), parser.parse_args().url.rstrip('/'))
