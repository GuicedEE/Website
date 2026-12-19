"""Generate only the example catalogue from a pinned GitHub REST archive."""
from io import BytesIO
import json
from pathlib import Path
import re
import sys
from urllib.request import urlopen
from zipfile import ZipFile
import xml.etree.ElementTree as ET

index = Path(__file__).resolve().parents[1] / 'src/main/resources/example-index.json'
revision = sys.argv[1] if len(sys.argv) > 1 else json.loads(index.read_text(encoding='utf-8'))['revision']
if not re.fullmatch('[0-9a-f]{40}', revision):
    sys.exit('Provide the full published Examples commit SHA')
with urlopen(f'https://api.github.com/repos/GuicedEE/Examples/zipball/{revision}', timeout=60) as response:
    archive = ZipFile(BytesIO(response.read()))
prefix = archive.namelist()[0]
paths = {f[len(prefix):] for f in archive.namelist() if not f.endswith('/')}


def read(path):
    return archive.read(prefix + path)


groups = {
    'Web & APIs': 'Rest RestClient OpenAPI GraphQL WebSockets Web WebServices MCP',
    'Data & caching': 'Persistence Hazelcast Representations',
    'Messaging & devices': 'Kafka RabbitMQ IBMMQ MailClient Cerial',
    'Runtime & discovery': 'Inject Config Vertx FaultTolerance ServiceDiscovery Kotlin CDI',
    'Observability': 'Health Metrics Telemetry',
    'Security': 'Auth JWT',
}
labels = dict(Rest='REST', RestClient='REST client', WebServices='SOAP', Vertx='Vert.x',
              ServiceDiscovery='Service discovery', MailClient='Mail', FaultTolerance='Fault tolerance',
              IBMMQ='IBM MQ', Auth='Auth', Representations='Data formats', Cerial='Serial ports')
variants = dict(Grpc='gRPC', HttpProxy='HTTP proxy', NativeImage='Native image', DocumentMerge='Document merge',
                SwaggerUI='Swagger UI', JWTWithPropertyFile='JWT with property roles', PropertyFile='Property file',
                ReusableUrls='Reusable URLs', MSSQL='SQL Server', Htdigest='HTTP digest', Htpasswd='htpasswd')
descriptions = {
    'Kotlin/Support': 'Share Kotlin operations and verification helpers across example projects',
    'Kotlin/Coroutines': 'Call suspending services from REST endpoints and Vert.x event bus consumers',
    'MCP/HTTP': 'Expose an MCP server over HTTP',
}
primary = dict(Rest='HelloWorld', Health='AppLivenessCheck', Telemetry='TracedService',
               Metrics='OrderService', Kafka='OrderConsumer', RabbitMQ='OrderConsumer', IBMMQ='OrderConsumer',
               WebSockets='ChatReceiver', Vertx='OrderConsumers', FaultTolerance='ResilientService',
               Auth='SecuredResource', GraphQL='BookSchemaProvider', Web='CustomRouteConfigurator',
               Inject='AppModule', JWT='SecuredService', Persistence='ExampleDatabaseModule')
projects = []
for group, areas in groups.items():
    for area in areas.split():
        readme = area + '/README.md'
        if readme in paths:
            for line in read(readme).decode().splitlines():
                match = re.match(r'^\| \[.*?\]\(([^/)]+).*?\| (.+?)\s*\|', line)
                if match:
                    descriptions.setdefault(area + '/' + match[1], match[2].replace(chr(96), ''))
        for pom in sorted(f for f in paths if re.fullmatch(area + '/[^/]+/pom.xml', f)):
            path = pom[:-8]
            variant = path.split('/')[1]
            title = labels.get(area, area)
            if variant not in ('Basic', 'Kotlin', 'Formats'):
                title += ' · ' + variants.get(variant, variant)
            files = [f for f in paths if f.startswith(path + '/src/') and f.endswith(('.java', '.kt'))]
            lang = 'Kotlin' if any(f.endswith('.kt') for f in files) else 'Java'
            def order(f):
                stem = Path(f).stem
                return ('/test/' in f, stem in ('module-info','package-info'), lang == 'Kotlin' and not f.endswith('.kt'),
                        stem != primary.get(area), 'Smoke' in stem or 'Verification' in stem, f)
            files = sorted(files, key=order) + [pom]
            if path not in descriptions:
                print('Missing:', path)
            projects.append(dict(path=path, primary=files[0][len(path)+1:], group=group, title=title, lang=lang, description=descriptions.get(path, title)))
assert {item['path'] + '/pom.xml' for item in projects} == {f for f in paths if re.fullmatch('[^/]+/[^/]+/pom.xml', f)}
# Keep the repository layout so relative parent paths and resources work unchanged.

poms = {p['path']: ET.fromstring(read(p['path'] + '/pom.xml')) for p in projects}
artifacts = {pom.findtext('{*}artifactId'): path for path, pom in poms.items()}


def dependencies(path):
    yield path
    for dep in poms[path].findall('{*}dependencies/{*}dependency'):
        if dep.findtext('{*}groupId') == 'com.guicedee.examples':
            yield from dependencies(artifacts[dep.findtext('{*}artifactId')])


shared = sorted(f for f in paths if f in ('LICENSE', 'mvnw', 'mvnw.cmd', '.mvn/maven.config', 'pom.xml')
                or f.startswith('.mvn/wrapper/'))
parents = {ET.fromstring(read(f)).findtext('{*}artifactId'): f.split('/')[0]
           for f in paths if re.fullmatch('[^/]+/pom.xml', f)}
for project in projects:
    path = project['path']
    project['files'] = sorted(f[len(path)+1:] for f in paths
                              if f.startswith(path + '/') and not f.startswith(path + '/JLink/'))
    modules = sorted(set(dependencies(path)))
    parent_ids = {poms[m].findtext('{*}parent/{*}artifactId') for m in modules}
    project['modules'] = sorted(parents[key] for key in parent_ids if key != 'examples-parent') + modules

index.write_text(json.dumps(dict(revision=revision, shared=shared, projects=projects),
                            ensure_ascii=False, indent=2) + '\n', encoding='utf-8', newline='\n')
print(len(projects), 'projects at', revision)
