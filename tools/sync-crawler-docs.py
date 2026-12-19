#!/usr/bin/env python3
"""Refresh committed, offline-buildable documentation from the DevSuite reactor.

Run from any directory. --check detects source/snapshot drift without writing.
Only Maven release profiles are enumerated; tests, examples and private build
outputs are never copied. Java APIs are parsed by the JDK compiler, not regex.
"""
import argparse
import base64
import hashlib
import json
import re
import subprocess
import tempfile
import xml.etree.ElementTree as ET
from pathlib import Path
from urllib.parse import urlsplit, urlunsplit

SITE = Path(__file__).resolve().parents[1]
ROOT = SITE.parents[1]
PUBLIC = SITE / 'src/main/resources/src/assets'
BASE = 'https://guicedee.com'
DEV_SUITE = 'https://github.com/GuicedEE/DevelopmentSuite'
PROFILES = ('guicedee-boms', 'services', 'guicedee', 'guicedee-native')
COMPONENT_DESCRIPTIONS = {
    'com.guicedee:jwt': 'Connects MicroProfile JWT claims and JsonWebToken to Vert.x JWT Auth.',
    'com.guicedee:cdi': 'Optional Jakarta CDI bridge for migration and code portability on Guice.',
    'com.guicedee:runtime-autoconfigure': 'Detects the deployment platform and supplies runtime defaults.',
    'com.guicedee:service-registry': 'Registers and resolves named services with health-aware selection.',
    'com.guicedee.services:apache-poi': 'Modular Apache POI APIs for Microsoft Office documents.',
    'com.guicedee.services:cloudevents': 'JPMS wrapper for the CloudEvents Java SDK.',
    'com.guicedee.services:ehcache': 'Modular Ehcache provider for JCache.',
    'com.guicedee.services:guice': 'Guiced fork of Google Guice with JPMS support and extension SPIs.',
    'com.guicedee.services:hazelcast-hibernate': 'Hazelcast integration for Hibernate caching.',
    'com.guicedee.services:hibernate-core': 'Modular Hibernate ORM with native-image metadata.',
    'com.guicedee.services:hibernate-jcache': 'Modular Hibernate integration for JCache.',
    'com.guicedee.services:hibernate-validator': 'Modular Hibernate Validator for Jakarta Bean Validation.',
}


def pom(path):
    root = ET.parse(path).getroot()
    for node in root.iter():
        node.tag = node.tag.split('}')[-1]
    return root


def modules():
    profiles = {p.findtext('id'): p for p in pom(ROOT / 'pom.xml').findall('profiles/profile')}
    paths = []
    def add(path):
        path = path.resolve()
        if 'examples' in path.parts or path in paths:
            return
        paths.append(path)
        for query in ('modules/module', 'subprojects/subproject'):
            for child in pom(path / 'pom.xml').findall(query):
                add(path / child.text)
    for name in PROFILES:
        for query in ('modules/module', 'subprojects/subproject'):
            for child in profiles[name].findall(query):
                add(ROOT / child.text)
    return paths


def tracked_files(path):
    result = subprocess.check_output(
        ['git', 'ls-files', '-z', '--', 'README.md', 'README.MD', 'src/main/java', 'src/main/kotlin', 'src/moditect'],
        cwd=path, text=True, encoding='utf-8')
    return {path / name for name in result.split('\0') if name and (path / name).is_file()}


def source_order(path):
    # Path comparison is case-insensitive on Windows and case-sensitive on Linux.
    name = path.relative_to(ROOT).as_posix()
    return name.casefold(), name


def source_repositories(directory, paths, read):
    config = directory / '.gitmodules'
    if not config.is_file():
        return []
    read(config)
    result = subprocess.check_output(
        ['git', 'config', '--file', str(config), '--null', '--list'], text=True, encoding='utf-8')
    modules = {}
    for record in result.split('\0'):
        key, _, value = record.partition('\n')
        if not key.startswith('submodule.'):
            continue
        name, field = key.rsplit('.', 1)
        modules.setdefault(name, {})[field] = value
    repos = []
    for entry in modules.values():
        module_dir = directory / entry['path']
        repos.append((module_dir, entry['url'].removesuffix('.git'), entry.get('branch', 'master')))
        if any(path.is_relative_to(module_dir) for path in paths):
            repos.extend(source_repositories(module_dir, paths, read))
    return repos


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--check', action='store_true')
    args = parser.parse_args()
    def source_url(file):
        kind = 'tree' if file.is_dir() else 'blob'
        for directory, url, branch in repos:
            if file.is_relative_to(directory):
                return url if file == directory else f'{url}/{kind}/{branch}/{file.relative_to(directory).as_posix()}'
        return f'{DEV_SUITE}/{kind}/master/{file.relative_to(ROOT).as_posix()}'

    inputs = {}
    def read(path):
        data = path.read_bytes()
        text = data.decode('utf-16' if data.startswith((b'\xff\xfe', b'\xfe\xff')) else 'utf-8-sig')
        text = text.replace('\r\n', '\n').replace('\r', '\n')
        inputs[path.relative_to(ROOT).as_posix()] = hashlib.sha256(text.encode('utf-8')).hexdigest()
        return text

    read(ROOT / 'pom.xml')
    source_line = pom(ROOT / 'GuicedEE/bom/pom.xml').findtext('version')
    if not source_line:
        raise SystemExit('The Guiced BOM must declare its source version')
    versioner = ROOT / 'GuicedEE/bom/Versioner/pom.xml'
    read(versioner)
    versions = pom(versioner).find('properties')
    stack = [
        ('Hibernate Reactive', 'maven.hibernate.reactive.version'),
        ('Hibernate ORM', 'maven.hibernate.version'),
        ('Jakarta Persistence', 'jakarta.persistence.api.version'),
        ('Vert.x', 'vertx.version'),
        ('Mutiny', 'smallrye.mutiny.version'),
        ('SmallRye Mutiny Vert.x bindings', 'smallrye.reactive.version'),
    ]
    managed = ', '.join(f'{name} `{versions.find(key).text}`' for name, key in stack)
    paths = modules()
    repos = sorted(source_repositories(ROOT, paths, read), key=lambda repo: -len(repo[0].parts))
    tracked = {path: tracked_files(path) for path in paths}
    java_sources = {
        path: sorted((f for f in files if f.is_relative_to(path / 'src/main/java') and f.suffix == '.java'), key=source_order)
        for path, files in tracked.items()
    }
    java_files = [f for files in java_sources.values() for f in files if f.name not in ('module-info.java', 'package-info.java')]
    apis = {}
    if java_files:
        with tempfile.TemporaryDirectory(prefix='guicedee-docs-') as tmp:
            manifest = Path(tmp) / 'sources.txt'
            manifest.write_text('\n'.join(str(f) for f in java_files), encoding='utf-8')
            result = subprocess.run(['java', str(SITE / 'tools/ExtractApi.java'), str(manifest)], text=True, encoding='utf-8', capture_output=True, check=True)
            for line in result.stdout.splitlines():
                filename, body = (base64.b64decode(part).decode('utf-8') for part in line.split('\t'))
                apis[Path(filename)] = body
    output = {}
    inventory = []
    sections = {'Application modules and Kotlin': [], 'Modular library services': [], 'BOMs and build parents': []}
    all_docs = []
    overview = read(SITE / 'docs/ai-overview.md')
    output['reference/overview.md'] = overview
    for path in paths:
        read(path / 'pom.xml')
        model = pom(path / 'pom.xml')
        group = model.findtext('groupId') or model.findtext('parent/groupId')
        artifact = model.findtext('artifactId')
        version = model.findtext('version') or model.findtext('parent/version')
        packaging = model.findtext('packaging') or 'jar'
        section = 'Modular library services' if 'services' in path.relative_to(ROOT).parts else 'BOMs and build parents' if packaging == 'pom' else 'Application modules and Kotlin'
        slug = f'{group}.{artifact}'
        doc_path = f'reference/components/{slug}.md'
        description = COMPONENT_DESCRIPTIONS.get(f'{group}:{artifact}')
        if description is None:
            description = ' '.join((model.findtext('description') or model.findtext('name') or artifact).split())
        descriptor = path / 'src/main/java/module-info.java'
        if descriptor not in tracked[path]:
            descriptor = path / 'src/moditect/module-info.java'
        descriptor_text = read(descriptor) if descriptor in tracked[path] else ''
        if not descriptor_text:
            descriptor_text = model.findtext('.//moduleInfo') or ''
        match = re.search(r'\b(?:open\s+)?module\s+([\w.]+)\s*\{', descriptor_text)
        module_name = match[1] if match else None
        row = {'groupId': group, 'artifactId': artifact, 'version': version, 'packaging': packaging, 'jpmsModule': module_name, 'source': source_url(path / 'pom.xml'), 'document': BASE + '/' + doc_path}
        inventory.append(row)
        sections[section].append(f'- [{group}:{artifact}]({row["document"]}): {description}')
        doc = f'# {group}:{artifact}\n\n{description}\n\n- Version line: `{version}`.\n- Packaging: `{packaging}`.\n- JPMS module: ' + (f'`{module_name}`.' if module_name else 'not declared in this source POM/directory; inspect the build configuration.') + f'\n- [Source POM]({row["source"]}).\n- [Reference guide]({BASE}/reference/overview.md).\n\n'
        deps = model.findall('dependencies/dependency')
        if deps:
            doc += '## Direct dependency declarations\n\nVersions may be supplied by the BOM or properties in the linked POM; this is not a flattened dependency lock.\n\n'
            for dep in deps:
                doc += f'- `{dep.findtext("groupId")}:{dep.findtext("artifactId")}`; scope `{dep.findtext("scope") or "compile"}`'
                if dep.findtext('optional') == 'true': doc += '; optional'
                doc += '.\n'
            doc += '\n'
        if descriptor_text:
            doc += '## JPMS descriptor\n\n```java\n' + descriptor_text.strip() + '\n```\n\n'
        readme = next((directory / name for directory in (path, path.parent) for name in ('README.md', 'README.MD')
                       if directory / name in tracked.get(directory, ())), None)
        if readme is not None:
            contents = read(readme)
            # Keep JCache's upstream-only JBoss setup out of the website examples.
            contents = re.sub(
                r'Please add the following to your settings\.xml to enable the CDI RI.*?</profiles>',
                'For the JCache CDI reference implementation, see the original README linked above for JBoss setup.',
                contents, flags=re.DOTALL)
            # These SDK guides still describe 2.6.0 as forthcoming.
            contents = re.sub(
                r'^Prepared for the upcoming \*\*2\.6\.0\*\* release\..*$',
                f'Available on Maven Central with [Guiced 2.7.0]({BASE}/releases#v2-7-0).',
                contents, flags=re.MULTILINE)
            # Resolve repository-relative documentation links; retain absolute URLs/fragments.
            def resolve_link(m):
                label, target = m.groups()
                if not re.match(r'^(?:[a-z][a-z0-9+.-]*:|#|/)', target, re.I):
                    relative = urlsplit(target)
                    destination = (readme.parent / relative.path).resolve()
                    if destination.is_relative_to(ROOT):
                        absolute = urlsplit(source_url(destination))
                        target = urlunsplit(absolute._replace(query=relative.query, fragment=relative.fragment))
                return f'[{label}]({target})'
            contents = re.sub(r'\[([^\]\n]*)\]\(([^\s)]+)\)', resolve_link, contents)
            doc += f'## Module guide\n\nSource: [{readme.name}]({source_url(readme)}). Historical version examples retain their original context.\n\n' + contents.strip() + '\n\n'
        else:
            doc += '## Usage\n\n' + ('Import this POM in dependency management, or use it as a parent only when its documentation specifies that role. It provides build/version alignment rather than runtime functions.' if packaging == 'pom' else 'This artifact integrates the dependencies listed above. Use their upstream public APIs and the JPMS descriptor; it does not imply a new Guiced facade. Consult the source POM for shading, relocations, service merging and native resources.') + '\n\n'
        module_apis = []
        for file in java_sources[path]:
            read(file)
            body = apis.get(file, '')
            if body.strip():
                module_apis.append(f'## {file.stem}\n\n[Java source]({source_url(file)})\n' + body)
        for file in sorted((f for f in tracked[path] if f.is_relative_to(path / 'src/main/kotlin') and f.suffix == '.kt'), key=source_order):
            contents = read(file)
            # Small handwritten adapters: keep full source so receivers, defaults,
            # suspend boundaries and extension-function implementations stay intact.
            module_apis.append(f'## Kotlin source: {file.name}\n\n[Source]({source_url(file)})\n\n```kotlin\n{contents.strip()}\n```\n')
        if module_apis:
            doc += '## Declared API reference\n\nJava public/protected declarations and public interface methods are parsed with the JDK compiler. This includes implementation types; package exports determine JPMS accessibility. Inherited and generated members are not expanded. Kotlin adapters retain their source and comments.\n\n' + '\n'.join(module_apis)
        output[doc_path] = doc
        all_docs.append(doc)
    index = (
        '# Guiced\n\n'
        '> Guiced runs modular Java 25 and Kotlin applications on Google Guice and Vert.x, with reactive persistence, '
        'HTTP APIs, messaging, cloud SDKs, MicroProfile integrations, jlink and GraalVM Native Image support.\n\n'
        f'The {source_line} source reference covers all {len(inventory)} components in the Guiced release reactor. '
        'Component documents include Maven coordinates, JPMS names, direct dependency declarations, usage guides where available, '
        'and declared APIs. Check the release notes for package availability. Library wrappers expose upstream APIs.\n\n'
        f'The [Guiced Versioner]({source_url(versioner)}) manages {managed}.\n\n'
        '## Maven and Gradle repositories\n\n'
        f'Import `com.guicedee:bom:{source_line}` in Maven dependency management or as a Gradle platform. '
        'Use current module names such as `com.guicedee:inject`, `com.guicedee:telemetry`, `com.guicedee:mail-client`, and `com.guicedee:web-services`.\n\n'
        '- [Guiced releases](https://repo.maven.apache.org/maven2/com/guicedee/): Guiced releases on Maven Central.\n'
        '- [Guiced snapshots](https://maven.guiced.net/snapshots/): Public Maven repository for versions ending in `-SNAPSHOT`.\n'
        f'- [Maven and Gradle setup]({BASE}/reference/overview.md#artifact-repositories): Public repository filters and BOM import.\n\n'
        '## Start here\n\n'
        f'- [WebAssembly support]({BASE}/reference/overview.md#webassembly-in-270): Core GuicedEE support for browser Wasm GC and standalone WASI.\n'
        f'- [Developer reference]({BASE}/reference/overview.md): Architecture, bootstrap, integration choices, Kotlin and packaging.\n'
        f'- [Getting started]({BASE}/getting-started.md): Build and run a modular application with Maven or Gradle.\n'
        f'- [End-to-end guide]({BASE}/guides/end-to-end.md): Walk through a complete application.\n'
        f'- [Release notes]({BASE}/releases.md): Versions, package availability and migration details.\n'
        f'- [Machine-readable inventory]({BASE}/reference/inventory.json): Coordinates, JPMS names and source provenance for every release component.\n'
    )
    index += '\n## Website documentation\n\n'
    for route, title, description in [
        ('guides/health-checks', 'Health checks', 'Register a Vert.x check and decide when the orders API can accept traffic.'),
        ('guides/configuration', 'Configuration', 'Read an order limit once and inject the same validated value into every handler.'),
        ('guides/persistence', 'Persistence', 'Connect PostgreSQL, save an order and page through the results.'),
        ('guides/event-bus', 'Event bus', 'Ask a consumer to look up an order and handle a missing reply.'),
        ('guides/service-discovery', 'Service discovery', 'Resolve the payments API by name and check its availability before checkout.'),
        ('home', 'Overview and benchmarks', 'Platform overview and performance context.'),
        ('platform/ai-skills', 'AI skills', 'Guiced platform guide.'),
        ('platform/for-developers', 'For developers', 'Guiced platform guide.'),
        ('platform/foundations', 'Foundations', 'Guiced platform guide.'),
        ('platform/modular-design', 'Modular design', 'Guiced platform guide.'),
        ('platform/module-categories', 'Module categories', 'Guiced platform guide.'),
        ('platform/full-module-catalog', 'Full module catalog', 'Guiced platform guide.'),
        ('platform/full-services-catalog', 'Full services catalog', 'Guiced platform guide.'),
        ('platform/configuration', 'Configuration', 'Guiced platform guide.'),
        ('platform/code-examples', 'Code examples', 'Guiced platform guide.'),
        ('platform/rest-services', 'REST services', 'Guiced platform guide.'),
        ('platform/rest-orders', 'Orders API', 'Bind incoming requests to a service, restrict writes and validate list queries before they reach storage.'),
        ('platform/rest-retries', 'Order retries', 'Extend the orders API so a checkout client can safely repeat a write after losing the first response.'),
        ('platform/rest-extensions', 'REST extensions', 'Open a card to compare Java and Kotlin implementations and see how to test each one.'),
        ('platform/rest-client', 'REST client', 'Call another service from the orders API and keep the request ID visible across both calls.'),
        ('platform/rest-cors', 'Browser access (CORS)', 'Allow browser clients to send checkout requests and check the preflight response for each origin.'),
        ('platform/security', 'Security', 'Guiced platform guide.'),
        ('platform/vertx-deployment', 'Vert.x deployment', 'Guiced platform guide.'),
        ('platform/micro-profile', 'MicroProfile', 'Guiced platform guide.'),
        ('platform/telemetry', 'Telemetry', 'Guiced platform guide.'),
        ('platform/jlink-deployment', 'JLink deployment', 'Guiced platform guide.'),
        ('platform/native-image-deployment', 'Native Image deployment', 'Guiced platform guide.'),
        ('platform/webassembly-deployment', 'WebAssembly deployment', 'Build, verify and deploy a browser application or a standalone command.'),
        ('platform/cloud-logging', 'Cloud-aware logging', 'Guiced platform guide.'),
        ('capabilities', 'Capabilities and annotations', 'Integration behavior and annotation examples.'),
        ('modules', 'Module catalog', 'Guiced runtime modules and integrations.'),
        ('services', 'Library services', 'JPMS wrappers and upstream library integrations.'),
        ('environment-variables', 'Environment variables', 'Runtime configuration keys and defaults.'),
        ('cloud', 'Cloud deployment', 'Container and platform deployment guidance.'),
        ('builder', 'Application builder', 'Project templates, build options and module selection.'),
    ]:
        index += f'- [{title}]({BASE}/{route}.md): {description}\n'
    for title, links in sections.items():
        index += '\n## ' + title + '\n\n' + '\n'.join(sorted(links)) + '\n'
    index += (
        '\n## Examples and project tooling\n\n'
        '- [Guiced skills](https://github.com/GuicedEE/ai-rules/blob/main/skills.md): Task guides for discovery, persistence, EntityAssist queries and ActivityMaster.\n'
        '- [Examples](https://github.com/GuicedEE/Examples): Runnable integration examples and native workload verification.\n'
        f'- [Native provider evidence]({DEV_SUITE}/blob/master/docs/native-image/metadata-ownership.md): Tested runtime paths, metadata owners and limits.\n'
        '- [IntelliJ plugin](https://github.com/GuicedEE/GuicedEEIntelliJPlugin): Project generation, Java and Kotlin templates, and build configuration.\n'
        '- [MCP server](https://github.com/GuicedEE/mcp): Model Context Protocol tooling with its own setup and version requirements.\n'
        '- [Benchmarks](https://github.com/GuicedEE/benchmarks): Runtime, build and persistence measurements plus optional CDI bridge checks.\n'
        '- [Shared workflows](https://github.com/GuicedEE/Workflows): Build and release automation.\n'
        '- [Website frontend](https://github.com/GuicedEE/Website): Source for the public site, guides and application builder UI.\n'
        '- [Website backend](https://github.com/GuicedEE/WebsiteBackend): Backend supporting the website and its build services.\n'
        f'- [DevelopmentSuite]({DEV_SUITE}): Source checkout and coordinated Maven reactor.\n'
        '\n## Optional\n\n'
        f'- [Complete reference]({BASE}/llms-full.txt): All release component documents and website guides in one Markdown file.\n'
        '- [Guiced organization](https://github.com/GuicedEE): Source repositories and issue trackers.\n'
        '- [JWebMP](https://jwebmp.com): Java-authored web interfaces and Angular generation.\n'
        '- [EntityAssist](https://github.com/Entity-Assist/EntityAssistReactive): Reactive persistence entities and query utilities.\n'
    )
    output['llms.txt'] = index
    output['llms-full.txt'] = (
        '# Guiced complete reference\n\n'
        f'This source reference uses `com.guicedee:bom:{source_line}`. Managed versions are {managed}.\n\n'
        + overview + '\n\n' + '\n\n---\n\n'.join(all_docs)
    )
    for file in (SITE / 'tools/sync-crawler-docs.py', SITE / 'tools/ExtractApi.java'):
        read(file)
    output['reference/inventory.json'] = json.dumps({'schemaVersion': 2, 'sourceLine': source_line, 'components': inventory, 'inputs': dict(sorted(inputs.items()))}, indent=2, ensure_ascii=False) + '\n'
    changed = []
    for name, contents in output.items():
        file = PUBLIC / name
        contents = contents.replace('\r\n', '\n').replace('\r', '\n')
        contents = '\n'.join(line.expandtabs(4).rstrip() for line in contents.splitlines()).rstrip() + '\n'
        if not file.exists() or file.read_bytes() != contents.encode('utf-8'):
            changed.append(name)
            if not args.check:
                file.parent.mkdir(parents=True, exist_ok=True)
                file.write_text(contents, encoding='utf-8', newline='\n')
    # Delete only stale component documents previously owned by this generator.
    stale = [p for p in (PUBLIC / 'reference/components').glob('*.md') if p.relative_to(PUBLIC).as_posix() not in output]
    changed += [p.relative_to(PUBLIC).as_posix() for p in stale]
    if not args.check:
        for file in stale: file.unlink()
    print(f'{len(inventory)} components; {len(java_files)} Java sources; {len(output)} documents; {len(changed)} changes')
    if args.check and changed:
        raise SystemExit('Documentation drift: ' + ', '.join(changed[:12]))


if __name__ == '__main__':
    main()
