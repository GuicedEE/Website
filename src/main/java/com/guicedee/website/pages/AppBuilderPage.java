package com.guicedee.website.pages;

import com.guicedee.website.builder.ProjectRepositories;
import com.guicedee.website.App;
import com.guicedee.website.builder.NativeBuilderSupport;
import com.guicedee.website.builder.KotlinBuilderSupport;
import com.guicedee.website.builder.BuilderTemplates;
import com.guicedee.website.builder.DeploymentBuilder;
import com.jwebmp.webawesome.components.divider.WaDivider;
import com.jwebmp.webawesome.components.select.WaSelect;
import com.jwebmp.webawesome.components.select.WaSelectOption;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.components.NgIf;
import com.jwebmp.core.base.angular.components.NgFor;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.markdown.Markdown;
import com.jwebmp.webawesome.components.codehighlighter.WaCodeHighlighter;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.checkbox.WaCheckbox;
import com.jwebmp.webawesome.components.details.WaDetails;
import com.jwebmp.webawesome.components.dialog.WaDialog;
import com.jwebmp.webawesome.components.input.WaInput;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.tooltip.WaTooltip;
import com.jwebmp.webawesome.components.tag.WaTag;

import java.util.ArrayList;
import java.util.List;

@NgComponent("guicedee-app-builder")
@NgRoutable(path = "builder")
@NgComponentReference(App.class)
@TsDependency(value = "jszip", version = "^3.10.1")
@NgImportReference(value = "JSZip", reference = "jszip", wrapValueInBraces = false)
public class AppBuilderPage extends WebsitePage<AppBuilderPage> implements INgComponent<AppBuilderPage> {
    public AppBuilderPage() {
        renderBuilder();
    }

    @Override
    public List<String> fields() {
        var f = new ArrayList<>(super.fields());
        f.add("groupId = 'com.example';");
        f.add("artifactId = 'my-service';");
        f.add("version = '1.0.0-SNAPSHOT';");
        f.add("packageName = 'com.example.myservice';");
        f.add("""
                selectedModules: string[] = [];
                includeApmSkills = false;
                includeWebAssemblySkill = false;
                deploymentTarget = 'none';
                readonly deploymentTargets = [
                    {id: 'azure', name: 'Azure Container Apps',
                     docs: 'https://learn.microsoft.com/en-us/azure/container-apps/quickstart-portal'},
                    {id: 'gcp', name: 'GCP Cloud Run',
                     docs: 'https://cloud.google.com/run/docs/deploying'},
                    {id: 'aws', name: 'AWS ECS on Fargate',
                     docs: 'https://docs.aws.amazon.com/AmazonECS/latest/developerguide/GettingStarted.html'},
                    {id: 'firebase', name: 'Firebase Hosting',
                     docs: 'https://firebase.google.com/docs/hosting/cloud-run'},
                    {id: 'kubernetes', name: 'Kubernetes',
                     docs: 'https://kubernetes.io/docs/concepts/workloads/controllers/deployment/'}
                ];
                // Artifact IDs map to published GuicedEE/ai-rules packages, not arbitrary SDK names.
                private readonly apmSkillsByArtifact: Record<string, string[]> = {
                    rest: ['rest'], 'rest-client': ['rest-client'], websockets: ['websockets'],
                    openapi: ['openapi'], 'swagger-ui': ['swagger-ui'], 'web-services': ['webservices'],
                    vertx: ['vertx'], persistence: ['persistence'], hazelcast: ['hazelcast'],
                    rabbitmq: ['rabbitmq'], kafka: ['kafka'], ibmmq: ['ibmmq'],
                    jwt: ['jwt'], health: ['health'], config: ['config'], metrics: ['metrics'],
                    telemetry: ['telemetry'], 'mail-client': ['mail-client'],
                    cerial: ['cerial'], jSerialComm: ['cerial'],
                    'service-registry': ['service-registry'], 'service-discovery': ['service-registry'],
                    'runtime-autoconfigure': ['cloud-app']
                };
                readonly stacks = [
                    {name: 'Cloud Microservices', icon: 'cloud', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'REST Client', 'Service Registry', 'Runtime Autoconfigure',
                        'Health', 'Telemetry', 'Fault Tolerance'
                    ]},
                    {name: 'Modulith', icon: 'cubes', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'Persistence (Hibernate Reactive)',
                        'PostgreSQL', 'Health'
                    ]},
                    {name: 'Enterprise Service Bus (ESB)', icon: 'diagram-project', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'REST Client', 'Web Services (SOAP)', 'IBM MQ',
                        'Fault Tolerance', 'Telemetry'
                    ]},
                    {name: 'Event-Driven Worker', icon: 'bolt', modules: [
                        'Kafka', 'CloudEvents', 'Health', 'Metrics', 'Telemetry'
                    ]},
                    {name: 'JWT REST API', icon: 'shield-halved', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'JWT', 'Health', 'Metrics'
                    ]},
                    {name: 'Live Dashboard', icon: 'chart-line', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'WebSockets', 'Hazelcast', 'Health', 'Metrics'
                    ]},
                    {name: 'Serial Device Gateway', icon: 'microchip', modules: [
                        'Cerial', 'jSerialComm', 'WebSockets', 'RabbitMQ', 'Health'
                    ]},
                    {name: 'Reporting Service', icon: 'file-export', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'Apache Commons CSV', 'Apache POI OOXML (XLSX, DOCX, PPTX)',
                        'OpenPDF', 'Mail Client'
                    ]},
                    {name: 'API Gateway', icon: 'route', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'REST Client', 'JWT', 'Fault Tolerance', 'Telemetry'
                    ]},
                    {name: 'Commerce API', icon: 'cart-shopping', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'Commercetools SDK', 'OAuth2 / OIDC', 'Health', 'Telemetry'
                    ]},
                    {name: 'Notification Worker', icon: 'bell', modules: [
                        'RabbitMQ', 'Mail Client', 'Fault Tolerance', 'Health', 'Metrics'
                    ]},
                    {name: 'Clustered Messaging', icon: 'network-wired', modules: [
                        'Vert.x clustering (Hazelcast)', 'WebSockets', 'Kafka', 'Health', 'Telemetry'
                    ]},
                    {name: 'gRPC Service', icon: 'server', modules: [
                        'gRPC', 'Service Discovery', 'Health', 'Telemetry'
                    ]},
                    {name: 'Audit Trail', icon: 'clipboard-list', modules: [
                        'Kafka', 'CloudEvents', 'Cassandra', 'Metrics'
                    ]},
                    {name: 'Mobile Backend', icon: 'mobile-screen', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'Firebase Admin', 'MongoDB', 'JWT', 'Health'
                    ]},
                    {name: 'Inventory Sync', icon: 'boxes-stacked', modules: [
                        'REST Client', 'RabbitMQ', 'Persistence (Hibernate Reactive)', 'MySQL', 'Fault Tolerance'
                    ]},
                    {name: 'Access Control API', icon: 'key', modules: [
                        'REST Services', 'OpenAPI', 'Swagger UI', 'OAuth2 / OIDC', 'ABAC', 'LDAP'
                    ]},
                    {name: 'Live Chat', icon: 'comments', modules: [
                        'WebSockets', 'JWT', 'Redis', 'MongoDB', 'Metrics'
                    ]}
                ];
                readonly featuredStacks = this.stacks.slice(0, 6);
                showAllStacks = false;
                stacksExpanded = false;
                readonly activeStacks = new Set<{name: string, modules: string[]}>();
                private stackAdditions: string[] = [];
                """);
        f.add("nativeInfoOpen = false;");
        f.add(ProjectFilesDialog.previewFields());
        f.add("private previewAsideCleanup?: () => void;");
        f.add("""
                private readonly additionalDeps: Record<string, {groupId: string, artifactId: string, moduleName: string}[]> = {
                    'HTTP Proxy': [
                        {groupId: 'io.vertx', artifactId: 'vertx-http-proxy', moduleName: 'io.vertx.httpproxy'}
                    ],
                    'gRPC': [
                        {groupId: 'io.vertx', artifactId: 'vertx-grpc-server', moduleName: 'io.vertx.grpc.server'},
                        {groupId: 'io.vertx', artifactId: 'vertx-grpc-client', moduleName: 'io.vertx.grpc.client'},
                        {groupId: 'io.vertx', artifactId: 'vertx-codegen-api', moduleName: 'io.vertx.codegen.api'}
                    ],
                    'JDBC (generic)': [
                        {groupId: 'io.vertx', artifactId: 'vertx-jdbc-client', moduleName: 'io.vertx.sql.client.jdbc'}
                    ],
                    'MongoDB': [
                        {groupId: 'io.vertx', artifactId: 'vertx-mongo-client', moduleName: 'io.vertx.mongo.client'}
                    ],
                    'Cassandra': [
                        {groupId: 'com.guicedee.services', artifactId: 'vertx-cassandra', moduleName: 'io.vertx.cassandra.client'}
                    ],
                    'Redis': [
                        {groupId: 'io.vertx', artifactId: 'vertx-redis-client', moduleName: 'io.vertx.redis.client'}
                    ]
                };
                moduleMap: Record<string, {groupId: string, artifactId: string, moduleName: string, version?: string}> = {
                    'Firebase Admin': {groupId: 'com.guicedee.services', artifactId: 'firebase-admin', moduleName: 'firebase.admin'},
                    'Commercetools SDK': {groupId: 'com.guicedee.services', artifactId: 'commercetools', moduleName: 'commercetools.sdk.java.api'},
                    'REST Services': {groupId: 'com.guicedee', artifactId: 'rest', moduleName: 'com.guicedee.rest'},
                    'REST Client': {groupId: 'com.guicedee', artifactId: 'rest-client', moduleName: 'com.guicedee.rest.client'},
                    'WebSockets': {groupId: 'com.guicedee', artifactId: 'websockets', moduleName: 'com.guicedee.vertx.sockets'},
                    'OpenAPI': {groupId: 'com.guicedee', artifactId: 'openapi', moduleName: 'com.guicedee.openapi'},
                    'Swagger UI': {groupId: 'com.guicedee', artifactId: 'swagger-ui', moduleName: 'com.guicedee.swaggerui'},
                    'Web Services (SOAP)': {groupId: 'com.guicedee', artifactId: 'web-services', moduleName: 'com.guicedee.webservices'},
                    'HTTP Proxy': {groupId: 'com.guicedee', artifactId: 'vertx', moduleName: 'com.guicedee.vertx'},
                    'gRPC': {groupId: 'com.guicedee', artifactId: 'vertx', moduleName: 'com.guicedee.vertx'},
                    'Persistence (Hibernate Reactive)': {groupId: 'com.guicedee', artifactId: 'persistence', moduleName: 'com.guicedee.persistence'},
                    'PostgreSQL': {groupId: 'com.guicedee.services', artifactId: 'postgresql', moduleName: 'org.postgresql.jdbc'},
                    'MySQL': {groupId: 'io.vertx', artifactId: 'vertx-mysql-client', moduleName: 'io.vertx.sql.client.mysql'},
                    'Oracle': {groupId: 'io.vertx', artifactId: 'vertx-oracle-client', moduleName: 'io.vertx.sql.client.oracle'},
                    'DB2': {groupId: 'io.vertx', artifactId: 'vertx-db2-client', moduleName: 'io.vertx.sql.client.db2'},
                    'SQL Server': {groupId: 'com.guicedee.services', artifactId: 'mssql-jdbc', moduleName: 'com.microsoft.sqlserver.jdbc'},
                    'JDBC (generic)': {groupId: 'com.guicedee', artifactId: 'persistence', moduleName: 'com.guicedee.persistence'},
                    'MongoDB': {groupId: 'com.guicedee', artifactId: 'persistence', moduleName: 'com.guicedee.persistence'},
                    'Cassandra': {groupId: 'com.guicedee', artifactId: 'persistence', moduleName: 'com.guicedee.persistence'},
                    'Redis': {groupId: 'com.guicedee', artifactId: 'vertx', moduleName: 'com.guicedee.vertx'},
                    'RabbitMQ': {groupId: 'com.guicedee', artifactId: 'rabbitmq', moduleName: 'com.guicedee.rabbit'},
                    'Kafka': {groupId: 'com.guicedee', artifactId: 'kafka', moduleName: 'com.guicedee.kafka', version: '2.7.0'},
                    'IBM MQ': {groupId: 'com.guicedee', artifactId: 'ibmmq', moduleName: 'com.guicedee.ibmmq'},
                    'GraphQL': {groupId: 'com.guicedee', artifactId: 'graphql', moduleName: 'com.guicedee.vertx.graphql'},
                    'Hazelcast': {groupId: 'com.guicedee', artifactId: 'hazelcast', moduleName: 'com.guicedee.guicedhazelcast'},
                    'Vert.x clustering (Hazelcast)': {groupId: 'com.guicedee', artifactId: 'hazelcast', moduleName: 'com.guicedee.guicedhazelcast'},
                    'EhCache': {groupId: 'com.guicedee.services', artifactId: 'ehcache', moduleName: 'com.ehcache'},
                    'OAuth2 / OIDC': {groupId: 'io.vertx', artifactId: 'vertx-auth-oauth2', moduleName: 'io.vertx.auth.oauth2'},
                    'JWT': {groupId: 'com.guicedee', artifactId: 'jwt', moduleName: 'com.guicedee.microprofile.jwt'},
                    'ABAC': {groupId: 'io.vertx', artifactId: 'vertx-auth-abac', moduleName: 'io.vertx.auth.abac'},
                    'OTP / TOTP / HOTP': {groupId: 'io.vertx', artifactId: 'vertx-auth-otp', moduleName: 'io.vertx.auth.otp'},
                    'Property File': {groupId: 'io.vertx', artifactId: 'vertx-auth-properties', moduleName: 'io.vertx.auth.properties'},
                    'LDAP': {groupId: 'io.vertx', artifactId: 'vertx-auth-ldap', moduleName: 'io.vertx.auth.ldap'},
                    'htpasswd': {groupId: 'io.vertx', artifactId: 'vertx-auth-htpasswd', moduleName: 'io.vertx.auth.htpasswd'},
                    'htdigest': {groupId: 'io.vertx', artifactId: 'vertx-auth-htdigest', moduleName: 'io.vertx.auth.htdigest'},
                    'Health': {groupId: 'com.guicedee', artifactId: 'health', moduleName: 'com.guicedee.health'},
                    'Config': {groupId: 'com.guicedee', artifactId: 'config', moduleName: 'com.guicedee.microprofile.config'},
                    'Metrics': {groupId: 'com.guicedee', artifactId: 'metrics', moduleName: 'com.guicedee.metrics'},
                    'Telemetry': {groupId: 'com.guicedee', artifactId: 'telemetry', moduleName: 'com.guicedee.telemetry'},
                    'Fault Tolerance': {groupId: 'com.guicedee', artifactId: 'fault-tolerance', moduleName: 'com.guicedee.faulttolerance'},
                    'Mail Client': {groupId: 'com.guicedee', artifactId: 'mail-client', moduleName: 'com.guicedee.mailclient'},
                    'Apache POI (XLS)': {groupId: 'com.guicedee.services', artifactId: 'apache-poi', moduleName: 'org.apache.poi.poi'},
                    'Apache POI OOXML (XLSX, DOCX, PPTX)': {groupId: 'com.guicedee.services', artifactId: 'apache-poi-ooxml', moduleName: 'org.apache.poi.ooxml'},
                    'OpenPDF': {groupId: 'com.guicedee.services', artifactId: 'openpdf', moduleName: 'com.github.librepdf.openpdf'},
                    'Apache Commons CSV': {groupId: 'com.guicedee.services', artifactId: 'commons-csv', moduleName: 'org.apache.commons.csv'},
                    'JSON (org.json)': {groupId: 'com.guicedee.services', artifactId: 'json', moduleName: 'org.json'},
                    'Okio': {groupId: 'com.guicedee.services', artifactId: 'okio', moduleName: 'okio'},
                    'Zstandard compression': {groupId: 'com.guicedee.services', artifactId: 'zstd-jni', moduleName: 'com.github.luben.zstd_jni'},
                    'Apache Commons Collections': {groupId: 'com.guicedee.services', artifactId: 'commons-collections4', moduleName: 'org.apache.commons.collections4'},
                    'Apache Commons Math': {groupId: 'com.guicedee.services', artifactId: 'commons-math3', moduleName: 'org.apache.commons.math3'},
                    'jSerialComm': {groupId: 'com.fazecast', artifactId: 'jSerialComm', moduleName: 'com.fazecast.jSerialComm', version: '2.11.4'},
                    'nrjavaserial': {groupId: 'com.guicedee.services', artifactId: 'nrjavaserial', moduleName: 'com.neuronrobotics.nrjavaserial'},
                    'Azure Identity': {groupId: 'com.guicedee.services', artifactId: 'azure-identity', moduleName: 'com.azure.identity'},
                    'CloudEvents': {groupId: 'com.guicedee.services', artifactId: 'cloudevents', moduleName: 'io.cloudevents'},
                    'Cerial': {groupId: 'com.guicedee', artifactId: 'cerial', moduleName: 'com.guicedee.cerial'},
                    'Service Registry': {groupId: 'com.guicedee', artifactId: 'service-registry', moduleName: 'com.guicedee.service.registry'},
                    'Service Discovery': {groupId: 'com.guicedee', artifactId: 'service-discovery', moduleName: 'com.guicedee.vertx.servicediscovery'},
                    'Consul': {groupId: 'com.guicedee', artifactId: 'consul', moduleName: 'com.guicedee.consul', version: '2.7.0'},
                    'Consul Service Resolver': {groupId: 'com.guicedee', artifactId: 'consul-service-resolver', moduleName: 'com.guicedee.consul.resolver', version: '2.7.0'},
                    'Runtime Autoconfigure': {groupId: 'com.guicedee', artifactId: 'runtime-autoconfigure', moduleName: 'com.guicedee.runtime.autoconfigure'},
                    'TestContainers': {groupId: 'com.guicedee.services', artifactId: 'testcontainers', moduleName: 'org.testcontainers'}
                };

                """);
        f.addAll(NativeBuilderSupport.fields());
        f.addAll(KotlinBuilderSupport.fields());
        f.add(BuilderTemplates.fields());
        return f;
    }

    @Override
    public List<String> methods() {
        var m = new ArrayList<>(super.methods());
        m.add(NativeBuilderSupport.methods());
        m.add(KotlinBuilderSupport.methods());
        m.add(BuilderTemplates.methods());
        m.add(DeploymentBuilder.methods());
        m.add(ProjectFilesDialog.previewMethods());
        m.add("""
                get stackSummary(): string {
                    return Array.from(this.activeStacks, stack => stack.name).join(' + ');
                }

                toggleStack(stack: {name: string, modules: string[]}, event: MouseEvent) {
                    const multiple = event.ctrlKey || event.metaKey;
                    const remove = this.activeStacks.has(stack) && (multiple || this.activeStacks.size === 1);
                    if (!multiple) this.activeStacks.clear();
                    if (remove) this.activeStacks.delete(stack);
                    else this.activeStacks.add(stack);

                    const manual = this.selectedModules.filter(name => !this.stackAdditions.includes(name));
                    // Keep manual exclusions on retained stacks and count shared modules once.
                    const additions = new Set<string>();
                    for (const preset of this.activeStacks) {
                        for (const name of preset.modules) {
                            if (preset === stack || this.stackAdditions.includes(name)) additions.add(name);
                        }
                    }
                    this.stackAdditions = [...additions].filter(name => !manual.includes(name));
                    this.selectedModules = [...manual, ...this.stackAdditions];

                    // Sync only on preset changes so groups can still be opened and closed manually.
                    const selected = new Set(this.selectedModules);
                    const groups = document.querySelectorAll<HTMLElement & {open: boolean}>(
                        '.builder-module-groups > wa-details');
                    groups.forEach(group => {
                        const options = group.querySelectorAll<HTMLElement>('[data-module]');
                        group.open = Array.from(options).some(option => selected.has(option.dataset['module'] || ''));
                    });
                }

                setModuleSelected(module: string, checked: boolean) {
                    // Web Awesome also emits checkedChange when a preset updates the binding.
                    if (checked === this.selectedModules.includes(module)) return;
                    this.stackAdditions = this.stackAdditions.filter(name => name !== module);
                    if (checked) {
                        this.selectedModules = [...this.selectedModules, module];
                    } else {
                        this.selectedModules = this.selectedModules.filter(selected => selected !== module);
                    }
                }
                """);
        m.add("""
                getApmSkills(): string[] {
                    const skills = new Set(['inject']);
                    if (this.runtimeTarget === 'native') skills.add('native-image');
                    if (this.runtimeTarget === 'jlink') skills.add('jlink');
                    if (this.includeWebAssemblySkill) skills.add('webassembly');
                    for (const name of this.selectedModules) {
                        const artifact = this.moduleMap[name]?.artifactId;
                        if (!artifact) continue;
                        if (artifact.startsWith('vertx-auth-')) skills.add('auth');
                        for (const skill of this.apmSkillsByArtifact[artifact] ?? []) skills.add(skill);
                    }
                    return [...skills].map(skill => 'guicedee-' + skill);
                }

                getApmManifest(): string {
                    const name = this.artifactId.toLowerCase().replace(/[^a-z0-9-]+/g, '-').replace(/^-+|-+$/g, '');
                    return [
                        '# Run apm install from the project root to install these skills.',
                        "name: '" + (name || 'my-service') + "'",
                        'version: 0.1.0',
                        'marketplaces:',
                        '  - name: guicedee-ai-rules',
                        '    source: https://github.com/GuicedEE/ai-rules',
                        '    ref: d517664995db18a507f5b90afd85723be4c2ad00',
                        'dependencies:',
                        '  apm:',
                        ...this.getApmSkills().map(skill => '    - {name: ' + skill + ', marketplace: guicedee-ai-rules}'),
                        ''
                    ].join('\\n');
                }

                private moduleDependencies(name: string) {
                    const deps: (typeof this.moduleMap)[string][] = [this.moduleMap[name], ...(this.additionalDeps[name] ?? [])];
                    if (this.runtimeTarget !== 'jlink') return deps;
                    // Supply required runtime modules omitted or test-scoped by the BOM.
                    switch (name) {
                        case 'htpasswd':
                            // Vert.x defaults to Commons Codec 1.15, which has no module descriptor.
                            deps.push({groupId: 'commons-codec', artifactId: 'commons-codec', moduleName: 'org.apache.commons.codec', version: '1.23.0'});
                            break;
                        case 'MongoDB':
                            deps.push({groupId: 'com.guicedee.services', artifactId: 'mongodb-driver-reactivestreams', moduleName: 'org.mongodb.driver.reactivestreams'});
                            break;
                        case 'TestContainers':
                            deps.push({groupId: 'org.junit.jupiter', artifactId: 'junit-jupiter-api', moduleName: 'org.junit.jupiter.api', version: '6.1.3'});
                            break;
                        case 'Apache POI (XLS)':
                            deps.push({groupId: 'commons-io', artifactId: 'commons-io', moduleName: 'org.apache.commons.io', version: '2.20.0'});
                            break;
                        case 'Azure Identity':
                            // The shaded service embeds Netty packages already provided by Vert.x.
                            deps[0] = {...deps[0], groupId: 'com.azure', version: '1.19.1'};
                            break;
                    }
                    return deps;
                }

                private selectedModuleGuide(): string {
                    const lines = ['# Selected modules', '',
                        'The build file and module-info.java include shared dependencies once.', ''];
                    for (const name of this.selectedModules) {
                        lines.push('## ' + name, '');
                        for (const dep of this.moduleDependencies(name)) {
                            lines.push('- ' + dep.groupId + ':' + dep.artifactId + ' (JPMS: ' + dep.moduleName + ')');
                        }
                        for (const key of this.starters.groups[name] ?? []) {
                            const file = this.templateFor(key).file;
                            lines.push('- [IntelliJ template: ' + file + '](' + this.templateLink(file) + ')');
                        }
                        lines.push('');
                    }
                    return lines.join('\\n');
                }

                getSelectedDeps(): {groupId: string, artifactId: string, moduleName: string, version?: string}[] {
                    const deps: {groupId: string, artifactId: string, moduleName: string, version?: string}[] = [
                        {groupId: 'com.guicedee', artifactId: 'inject', moduleName: 'com.guicedee.guicedinjection'}
                    ];
                    const seen = new Set(['com.guicedee:inject']);
                    for (const name of this.selectedModules) {
                        for (const dep of this.moduleDependencies(name)) {
                            const key = dep.groupId + ':' + dep.artifactId;
                            if (seen.has(key)) continue;
                            seen.add(key);
                            deps.push(dep.groupId === 'com.guicedee' && dep.version === '2.7.0'
                                ? {...dep, version: this.app.guicedVersion()} : dep);
                        }
                    }
                    return deps;
                }
                """);
        m.add("""
                getPomPreview(): string {
                    return '```xml\\n' + this.getRawPom() + '\\n```';
                }
                """);
        m.add("""
                getGradlePreview(): string {
                    return '```kotlin\\n' + this.getRawGradle() + '\\n```';
                }
                """);
        m.add("""
                getModuleInfoPreview(): string {
                    return '```java\\n' + this.getRawModuleInfo() + '\\n```';
                }
                """);
        m.add("""
                getBootPreview(): string {
                    return '```' + this.language + '\\n' + this.getRawBoot() + '\\n```';
                }
                """);
        m.add("""
                getRawPom(): string {
                    const deps = this.getSelectedDeps();
                    const depXml = deps.length === 0
                        ? '        <!-- Select modules from the tree -->'
                        : deps.map(d => `        <dependency>\\n            <groupId>${d.groupId}</groupId>\\n            <artifactId>${d.artifactId}</artifactId>${d.version ? '\\n            <version>' + d.version + '</version>' : ''}${d.artifactId === 'junit-jupiter-api' ? '\\n            <scope>compile</scope>' : ''}${this.jlinkExclusions(d.artifactId, false)}\\n        </dependency>`).join('\\n');
                    return `<?xml version="1.0" encoding="UTF-8"?>
                <project xmlns="http://maven.apache.org/POM/4.0.0"
                         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
                    <modelVersion>4.0.0</modelVersion>

                    ${this.runtimeTarget === 'jlink' ? `<parent>
                        <groupId>${this.groupId}</groupId>
                        <artifactId>${this.artifactId}-parent</artifactId>
                        <version>${this.version}</version>
                    </parent>
                    <artifactId>${this.artifactId}</artifactId>` : `<groupId>${this.groupId}</groupId>
                    <artifactId>${this.artifactId}</artifactId>
                    <version>${this.version}</version>`}

                    <properties>
                        <maven.compiler.release>25</maven.compiler.release>
                        <guiced.version>${this.app.guicedVersion()}</guiced.version>
                    </properties>

                ${this.app.snapshot() ? this.app.mavenSnapshots.replace(/^/gm, '    ') + '\\n' : ''}    <dependencyManagement>
                        <dependencies>
                            <dependency>
                                <groupId>com.guicedee</groupId>
                                <artifactId>bom</artifactId>
                                <version>\\${guiced.version}</version>
                                <type>pom</type>
                                <scope>import</scope>
                            </dependency>
                        </dependencies>
                    </dependencyManagement>

                    <dependencies>
                ${depXml}${this.jlinkServices(deps, false)}${this.getNativePomDeps()}${this.getKotlinPomDeps()}
                    </dependencies>
                    <build>
                        <plugins>
                            ${this.isKotlin() ? this.kotlinMavenPlugins : ''}
                            <plugin>
                                <groupId>org.apache.maven.plugins</groupId>
                                <artifactId>maven-compiler-plugin</artifactId>
                                <version>3.15.0</version>
                            </plugin>
                        </plugins>
                    </build>
                </project>`;
                }
                """);
        m.add("""
                private gradleRepositories(): string {
                    return this.app.versioned(`@GRADLE_REPOSITORIES@`);
                }

                getRawGradle(): string {
                    const deps = this.getSelectedDeps();
                    const depLines = deps.length === 0
                        ? '    // Select modules from the tree'
                        : deps.map(d => `    implementation("${d.groupId}:${d.artifactId}${d.version ? ':' + d.version : ''}")${this.jlinkExclusions(d.artifactId, true)}`).join('\\n');
                    return `plugins {
                    java
                    ${this.isKotlin() ? 'kotlin("jvm") version "2.4.21"' : ''}
                }

                group = "${this.groupId}"
                version = "${this.version}"

                ${this.gradleRepositories()}

                java {
                    toolchain {
                        languageVersion.set(JavaLanguageVersion.of(25))
                    }
                }

                dependencies {
                    implementation(platform("com.guicedee:bom:${this.app.guicedVersion()}"))
                ${depLines}${this.jlinkServices(deps, true)}${this.getNativeGradleDeps()}${this.getKotlinGradleDeps()}
                }${this.getNativeGradleTask()}${this.jlinkGradleTasks()}
                ${this.isKotlin() ? this.kotlinGradleTasks.replaceAll('@MODULE@', this.artifactId.replace(/-/g, '.')) : ''}`;
                }
                """.replace("@GRADLE_REPOSITORIES@", ProjectRepositories.GRADLE.stripTrailing()));
        m.add("""
                getRawModuleInfo(): string {
                    const deps = this.getSelectedDeps();
                    const modName = this.artifactId.replace(/-/g, '.');
                    const requires = deps.length === 0
                        ? '    // requires for each selected module'
                        : deps.map(d => `    requires transitive ${d.moduleName};`).join('\\n');
                    return `module ${modName} {
                ${requires}${this.getNativeModuleInfo()}
                ${this.isKotlin() ? '    requires com.guicedee.kotlin;\\n    exports ' + this.packageName + ';' : ''}

                    opens ${this.packageName} to com.google.guice;
                ${this.starterGraphQL() ? `    provides com.guicedee.vertx.graphql.services.IGraphQLSchemaProvider with ${this.packageName}.StarterSchema;` : ''}
                ${this.includeModuleTemplates ? this.templateModuleInfo() : ''}

                }`;
                }
                """);
        m.add("""
                getRawBoot(): string {
                    if (this.isKotlin()) return this.getKotlinBoot();
                    return `package ${this.packageName};

                import com.guicedee.client.IGuiceContext;
                import com.guicedee.guicedinjection.GuiceApplication;

                public class Boot {
                    public static void main(String[] args) {
                        ${this.isNative() ? 'System.setProperty("GUICEDEE_DISCOVERY_MODE", "spi");' : ''}
                        GuiceApplication.run(() -> {
                            IGuiceContext.registerModule("${this.artifactId.replace(/-/g, '.')}");
                            ${this.isNative() ? 'IGuiceContext.getContext().getConfig().setServiceLoadWithClassPath(false);' : ''}
                        });
                    }
                }`;
                }
                """);
        m.add("""
                hasHazelcast(): boolean {
                    return this.selectedModules.includes('Hazelcast') || this.isClustered();
                }

                isClustered(): boolean {
                    return this.selectedModules.includes('Vert.x clustering (Hazelcast)');
                }

                getRawClusterOptions(): string {
                    if (!this.hasHazelcast()) return '';
                    const options = this.isClustered() ? `@com.guicedee.vertx.spi.EventBusOptions(
                    host = "127.0.0.1", port = 7801,
                    clusterPublicHost = "127.0.0.1", clusterPublicPort = 7801)
                @com.guicedee.guicedhazelcast.HazelcastServerOptions(
                    clusterName = "${this.artifactId}-cluster", clustered = true, startLocal = false,
                    port = 5701, portAutoIncrement = false,
                    interfaces = "127.0.0.1", interfacesEnabled = true,
                    joinType = com.guicedee.guicedhazelcast.HazelcastServerOptions.JoinType.TCP,
                    tcpMembers = "127.0.0.1:5701,127.0.0.1:5702")` : `@com.guicedee.guicedhazelcast.HazelcastServerOptions(
                    clusterName = "${this.artifactId}-cache", clustered = false, startLocal = true,
                    joinType = com.guicedee.guicedhazelcast.HazelcastServerOptions.JoinType.NONE)`;
                    return options + `\\npackage ${this.packageName}.cluster;\\n`;
                }

                getClusterOptionsPreview(): string {
                    return '```java\\n' + this.getRawClusterOptions() + '```';
                }

                getNodeEnvironment(node: number): string {
                    return `VERTX_CLUSTER_ENABLED=true
                HAZELCAST_CLIENT_ENABLED=false
                HAZELCAST_START_LOCAL=false
                HAZELCAST_PORT=${5700 + node}
                HAZELCAST_PUBLIC_ADDRESS=127.0.0.1:${5700 + node}
                VERTX_EVENTBUS_HOST=127.0.0.1
                VERTX_EVENTBUS_PORT=${7800 + node}
                VERTX_EVENTBUS_CLUSTER_PUBLIC_HOST=127.0.0.1
                VERTX_EVENTBUS_CLUSTER_PUBLIC_PORT=${7800 + node}
                HTTP_PORT=${8080 + node}
                `.split('\\n').map(line => line.trim()).join('\\n').trim() + '\\n';
                }

                getSingleInstanceEnvironment(): string {
                    return `VERTX_CLUSTER_ENABLED=false
                HAZELCAST_CLIENT_ENABLED=false
                HAZELCAST_START_LOCAL=false
                HTTP_PORT=8080
                `.split('\\n').map(line => line.trim()).join('\\n').trim() + '\\n';
                }

                getClusterEnvironmentPreview(): string {
                    return '### cluster-a.env.example\\n```properties\\n' + this.getNodeEnvironment(1) +
                        '```\\n### cluster-b.env.example\\n```properties\\n' + this.getNodeEnvironment(2) +
                        '```\\n### single-instance.env.example\\n```properties\\n' + this.getSingleInstanceEnvironment() + '```';
                }

                getClusteringGuide(): string {
                    return `# Clustering

                Load cluster-a.env.example and cluster-b.env.example into separate processes running this application.
                These files are not loaded automatically. Export their values or copy the appropriate file to
                .env.local in each process's working directory. The default annotation configuration matches node A.
                They bind only to loopback; choose reachable membership and event-bus bind/advertised addresses
                for another host or deployment. Membership and event-bus ports are separate endpoints.
                single-instance.env.example disables the event-bus cluster, local member and client.

                The built-in Guiced configurator owns the cluster manager; do not create another one.
                Configure only one HazelcastServerOptions annotation per assembled application.
                Selecting Hazelcast alone generates an owned cache member with clustered=false;
                selecting Vert.x clustering intentionally enables TCP membership and the event-bus cluster.

                Public broadcasts can fan out across nodes. Socket commands and private replies/storage remain
                with the owning connection. Reconnect with fresh session-bound capabilities, restore subscriptions
                and refresh authoritative state. Delivery is best effort without durable replay.

                See https://guicedee.com/capabilities#clustering-websocket-continuity
                and https://guicedee.com/environment-variables#hazelcast-clustering.
                `.split('\\n').map(line => line.trim()).join('\\n').trim() + '\\n';
                }
                """);
        m.add("""
                createProjectZip(): JSZip {
                    const zip = new JSZip();
                    const base = this.artifactId;
                    const pkgPath = this.packageName.replace(/\\./g, '/');

                    const useGradle = this.app.useGradle();
                    const appBase = !useGradle && this.runtimeTarget === 'jlink' ? base + '/app' : base;

                    if (useGradle) {
                        zip.file(base + '/build.gradle.kts', this.getRawGradle());
                        zip.file(base + '/settings.gradle.kts', `rootProject.name = "${this.artifactId}"\\n${this.protobufBridges().map(b => `include(":${b.dir}")\\n`).join('')}`);
                    } else {
                        zip.file(appBase + '/pom.xml', this.getRawPom());
                    }

                    zip.file(appBase + '/src/main/java/module-info.java', this.getRawModuleInfo());
                    const sourceRoot = this.isKotlin() ? '/src/main/kotlin/' : '/src/main/java/';
                    const extension = this.isKotlin() ? '.kt' : '.java';
                    zip.file(appBase + sourceRoot + pkgPath + '/Boot' + extension, this.getRawBoot());
                    if (this.starterGraphQL()) zip.file(appBase + '/src/main/java/' + pkgPath + '/StarterSchema.java', this.starterGraphQL());
                    if (this.selectedModules.length) zip.file(base + '/MODULES.md', this.selectedModuleGuide());
                    this.addJlinkFiles(zip, base, useGradle);
                    this.addDeployment(zip, base, useGradle);
                    this.addKotlinFiles(zip, base, pkgPath, appBase);
                    if (this.hasHazelcast()) {
                        zip.file(appBase + '/src/main/java/' + pkgPath + '/cluster/package-info.java', this.getRawClusterOptions());
                    }
                    if (this.isClustered()) {
                        zip.file(base + '/cluster-a.env.example', this.getNodeEnvironment(1));
                        zip.file(base + '/cluster-b.env.example', this.getNodeEnvironment(2));
                        zip.file(base + '/single-instance.env.example', this.getSingleInstanceEnvironment());
                        zip.file(base + '/CLUSTERING.md', this.getClusteringGuide());
                    }

                    if (this.includeApmSkills) zip.file(base + '/apm.yml', this.getApmManifest());
                    if (this.includeModuleTemplates || this.includeAiTemplates) this.addTemplates(zip, appBase, pkgPath);
                    this.addNativeFiles(zip, base, pkgPath);
                    return zip;
                }
                openProjectPreview() {
                    return this.openProjectFiles(this.createProjectZip(), this.artifactId);
                }
                downloadZip() {
                    return this.saveProjectZip(this.createProjectZip(), this.artifactId);
                }
                """);
        return m;
    }

    private void renderBuilder() {
        var layout = new WaGrid<>();
        layout.addClass("builder-page-layout");
        layout.setGap(PageSize.Large);
        getMain().add(layout);

        var configuration = new WaStack<>();
        configuration.addClass("builder-configuration");
        configuration.setGap(PageSize.ExtraLarge);
        configuration.add(buildMetadataSection());
        configuration.add(buildStackSection());
        configuration.add(buildModuleSelectionSection());
        layout.add(configuration);
        var previewHome = new WaStack<>();
        previewHome.addClass("builder-preview-home");
        previewHome.add(buildPreview());
        layout.add(previewHome);
    }

    @Override
    public List<String> afterViewInit() {
        var lifecycle = new ArrayList<>(super.afterViewInit());
        lifecycle.add("""
                (() => {
                this.previewAsideCleanup?.();
                const shell = document.querySelector('wa-page');
                const home = document.querySelector('.builder-preview-home');
                const preview = home?.querySelector('.builder-preview');
                const aside = shell?.querySelector(':scope > [slot="aside"]');
                if (shell && home && preview && aside) {
                    const placePreview = () => {
                        const useAside = window.innerWidth >= 1100;
                        (useAside ? aside : home).appendChild(preview);
                    };
                    window.addEventListener('resize', placePreview);
                    placePreview();
                    this.previewAsideCleanup = () => {
                        window.removeEventListener('resize', placePreview);
                        home.appendChild(preview);
                    };
                }
                })();
                """);
        return lifecycle;
    }

    @Override
    public List<String> onDestroy() {
        var lifecycle = new ArrayList<>(super.onDestroy());
        lifecycle.add("this.previewAsideCleanup?.();");
        lifecycle.add(ProjectFilesDialog.CLEANUP);
        return lifecycle;
    }

    // ── Metadata ─────────────────────────────────────

    private WaStack<?> buildMetadataSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var metadataGrid = new WaGrid<>();
        metadataGrid.setMinColumnSize("14rem");
        metadataGrid.setGap(PageSize.Medium);

        var groupIdInput = new WaInput<>();
        groupIdInput.setLabel("Group ID");
        groupIdInput.setPlaceholder("com.example");
        groupIdInput.bind("groupId");
        metadataGrid.add(groupIdInput);

        var artifactIdInput = new WaInput<>();
        artifactIdInput.setLabel("Artifact ID");
        artifactIdInput.setPlaceholder("my-service");
        artifactIdInput.bind("artifactId");
        metadataGrid.add(artifactIdInput);

        var versionInput = new WaInput<>();
        versionInput.setLabel("Version");
        versionInput.setPlaceholder("1.0.0-SNAPSHOT");
        versionInput.bind("version");
        metadataGrid.add(versionInput);

        var packageInput = new WaInput<>();
        packageInput.setLabel("Package");
        packageInput.setPlaceholder("com.example.myservice");
        packageInput.bind("packageName");
        metadataGrid.add(packageInput);

        var language = new WaSelect<>();
        language.setLabel("Language");
        language.bind("language");
        language.addAttribute("name", "language");
        language.add(new WaSelectOption<>().setValue("java").setText("Java"));
        language.add(new WaSelectOption<>().setValue("kotlin").setText("Kotlin"));
        metadataGrid.add(language);
        var runtime = new WaSelect<>();
        runtime.setLabel("Runtime target");
        runtime.bind("runtimeTarget");
        runtime.addAttribute("name", "runtimeTarget");
        runtime.add(new WaSelectOption<>().setValue("jvm").setText("JVM JAR"));
        runtime.add(new WaSelectOption<>().setValue("jlink").setText("JLink Runtime"));
        runtime.add(new WaSelectOption<>().setValue("native").setText("Native Image"));
        metadataGrid.add(runtime);
        content.add(metadataGrid);
       /* content.add(bodyText(
                "Native image adds SPI discovery, reflection registration and a GraalVM build guide. "
                        + "JVM builds remain available; selected integrations may need additional native metadata.",
                "s"));*/

        return buildSection(
                "Configure",
                null,
                null,
                true,
                content);
    }

    // ── Module selection + Preview ────────────────────

    private WaStack<?> buildStackSection() {
        var choices = new DivSimple<>();
        choices.addClass("builder-stacks");
        choices.setID("builder-stacks");
        var presets = new NgFor<>("stack", "showAllStacks ? stacks : featuredStacks", "stack.name");
        var tile = new DivSimple<>();
        tile.addClass("builder-stack-tile");
        var button = new DivSimple<>();
        button.setTag("button");
        button.addClass("builder-stack");
        button.addAttribute("[attr.id]", "'stack-' + stack.icon");
        button.addAttribute("type", "button");
        button.addAttribute("[attr.aria-pressed]", "activeStacks.has(stack)");
        button.addAttribute("(click)", "toggleStack(stack, $event)");
        var icon = new WaIcon<>();
        icon.addAttribute("[name]", "stack.icon");
        icon.addAttribute("aria-hidden", "true");
        button.add(icon);
        var name = new DivSimple<>();
        name.setTag("strong");
        name.setText("{{ stack.name }}");
        button.add(name);
        var check = new WaIcon<>("circle-check");
        check.addAttribute("aria-hidden", "true");
        check.addClass("builder-stack-check");
        button.add(check);
        var modules = new DivSimple<>();
        modules.setTag("span");
        modules.setText("{{ stack.modules.join(' · ') }}");
        button.add(modules);
        tile.add(button);
        var tooltip = new WaTooltip<>();
        tooltip.addAttribute("trigger", "hover focus");
        tooltip.addAttribute("[for]", "'stack-' + stack.icon");
        tooltip.setText("{{ stack.modules.join(' · ') }}. Ctrl+click or Cmd+click to combine stacks.");
        tile.add(tooltip);
        presets.add(tile);
        choices.add(presets);

        var more = new WaButton<>("{{ showAllStacks ? 'Show fewer' : 'More stacks' }}", Variant.Brand);
        more.setAppearance(Appearance.Plain);
        more.addClass("builder-stack-more");
        more.addAttribute("aria-controls", "builder-stacks");
        more.addAttribute("[attr.aria-expanded]", "showAllStacks");
        more.addAttribute("(click)", "showAllStacks = !showAllStacks");
        for (var slot : List.of("start", "end")) {
            var arrow = new WaIcon<>();
            arrow.addAttribute("slot", slot);
            arrow.addAttribute("[name]", "showAllStacks ? 'arrow-up' : 'arrow-" + (slot.equals("start") ? "left" : "right") + "'");
            arrow.addAttribute("aria-hidden", "true");
            more.add(arrow);
        }
        var content = new WaStack<>();
        content.setGap(PageSize.Small);
        content.add(choices);
        content.add(more);
        content.setID("builder-stack-options");
        content.addAttribute("[hidden]", "!stacksExpanded");

        var toggle = new WaButton<>();
        toggle.setAppearance(Appearance.Plain);
        toggle.setVariant(Variant.Brand);
        toggle.addClass("builder-stack-toggle");
        toggle.addAttribute("aria-controls", "builder-stack-options");
        toggle.addAttribute("[attr.aria-expanded]", "stacksExpanded");
        toggle.addAttribute("[attr.aria-label]", "stacksExpanded ? 'Collapse stacks' : 'Expand stacks'");
        toggle.addAttribute("(click)", "stacksExpanded = !stacksExpanded");
        var chevron = new WaIcon<>();
        chevron.addAttribute("[name]", "stacksExpanded ? 'chevron-up' : 'chevron-down'");
        chevron.addAttribute("aria-hidden", "true");
        toggle.add(chevron);

        var section = section("Stacks", null, null);
        section.add(toggle);
        section.add(content);
        return section;
    }

    private WaStack<?> buildModuleSelectionSection() {
        var content = new WaStack<>();
        content.addClass("builder-selection");
        content.setGap(PageSize.Medium);

        var modulesColumn = new WaStack<>();
        modulesColumn.addClass("builder-modules");
        modulesColumn.setGap(PageSize.Small);
        //modulesColumn.add(headingText("h3", "m", "Modules"));

        var groups = new DivSimple<>();
        groups.addClass("builder-module-groups");
        groups.addAttribute("role", "group");
        groups.addAttribute("aria-label", "Available modules");

        var webReactive = moduleGroup("Web Reactive");
        webReactive.add(moduleCheckbox("REST Services"));
        webReactive.add(moduleCheckbox("REST Client"));
        webReactive.add(moduleCheckbox("WebSockets"));
        webReactive.add(moduleCheckbox("OpenAPI"));
        webReactive.add(moduleCheckbox("Swagger UI"));
        webReactive.add(moduleCheckbox("Web Services (SOAP)"));
        webReactive.add(moduleCheckbox("HTTP Proxy"));
        webReactive.add(moduleCheckbox("gRPC"));
        webReactive.add(moduleCheckbox("GraphQL"));
        groups.add(webReactive);

        var database = moduleGroup("Database");
        database.add(moduleCheckbox("Persistence (Hibernate Reactive)"));
        database.add(moduleCheckbox("PostgreSQL"));
        database.add(moduleCheckbox("MySQL"));
        database.add(moduleCheckbox("Oracle"));
        database.add(moduleCheckbox("DB2"));
        database.add(moduleCheckbox("SQL Server"));
        database.add(moduleCheckbox("JDBC (generic)"));
        database.add(moduleCheckbox("MongoDB"));
        database.add(moduleCheckbox("Cassandra"));
        database.add(moduleCheckbox("Redis"));
        groups.add(database);

        var messaging = moduleGroup("Messaging");
        messaging.add(moduleCheckbox("RabbitMQ"));
        messaging.add(moduleCheckbox("Kafka"));
        messaging.add(moduleCheckbox("IBM MQ"));
        messaging.add(moduleCheckbox("CloudEvents"));
        groups.add(messaging);

        var caching = moduleGroup("Caching");
        caching.add(moduleCheckbox("Hazelcast"));
        caching.add(moduleCheckbox("Vert.x clustering (Hazelcast)"));
        caching.add(moduleCheckbox("EhCache"));
        groups.add(caching);

        var auth = moduleGroup("Authentication");
        auth.add(moduleCheckbox("OAuth2 / OIDC"));
        auth.add(moduleCheckbox("JWT"));
        auth.add(moduleCheckbox("ABAC"));
        auth.add(moduleCheckbox("OTP / TOTP / HOTP"));
        auth.add(moduleCheckbox("Property File"));
        auth.add(moduleCheckbox("LDAP"));
        auth.add(moduleCheckbox("htpasswd"));
        auth.add(moduleCheckbox("htdigest"));
        auth.add(moduleCheckbox("Azure Identity"));
        groups.add(auth);

        var serviceDiscovery = moduleGroup("Service Discovery");
        serviceDiscovery.add(moduleCheckbox("Service Registry"));
        serviceDiscovery.add(moduleCheckbox("Service Discovery"));
        serviceDiscovery.add(moduleCheckbox("Consul"));
        serviceDiscovery.add(moduleCheckbox("Consul Service Resolver"));
        serviceDiscovery.add(moduleCheckbox("Runtime Autoconfigure"));
        groups.add(serviceDiscovery);

        var microProfile = moduleGroup("MicroProfile");
        microProfile.add(moduleCheckbox("Health"));
        microProfile.add(moduleCheckbox("Config"));
        microProfile.add(moduleCheckbox("Metrics"));
        microProfile.add(moduleCheckbox("Telemetry"));
        microProfile.add(moduleCheckbox("Fault Tolerance"));
        groups.add(microProfile);

        var mail = moduleGroup("Mail");
        mail.add(moduleCheckbox("Mail Client"));
        groups.add(mail);

        var tests = moduleGroup("Tests");
        tests.add(moduleCheckbox("TestContainers"));
        groups.add(tests);

        var serial = moduleGroup("Serial");
        serial.add(moduleCheckbox("Cerial"));
        serial.add(moduleCheckbox("jSerialComm"));
        serial.add(moduleCheckbox("nrjavaserial"));
        groups.add(serial);

        var services = moduleGroup("Services");
        services.add(moduleCheckbox("Firebase Admin"));
        services.add(moduleCheckbox("Commercetools SDK"));
        groups.add(services);

        var documents = moduleGroup("Documents & Reports");
        documents.add(moduleCheckbox("Apache POI (XLS)"));
        documents.add(moduleCheckbox("Apache POI OOXML (XLSX, DOCX, PPTX)"));
        documents.add(moduleCheckbox("OpenPDF"));
        groups.add(documents);

        var files = moduleGroup("Data & Files");
        files.add(moduleCheckbox("Apache Commons CSV"));
        files.add(moduleCheckbox("JSON (org.json)"));
        files.add(moduleCheckbox("Okio"));
        files.add(moduleCheckbox("Zstandard compression"));
        groups.add(files);

        var utilities = moduleGroup("Utilities");
        utilities.add(moduleCheckbox("Apache Commons Collections"));
        utilities.add(moduleCheckbox("Apache Commons Math"));
        groups.add(utilities);

        modulesColumn.add(groups);
        var clusteringNote = new NgIf("isClustered()");
        clusteringNote.add(bodyText(
                "Vert.x clustering adds Hazelcast TCP membership and event-bus configuration. "
                        + "The generated project includes two-node and single-instance environment examples.",
                "s"));
        modulesColumn.add(clusteringNote);
        content.add(modulesColumn);
        return buildSection("Modules", null, null, false, content);
    }

    private WaStack<?> buildPreview() {
        // ── Project preview ──
        var previewColumn = new WaStack<>();
        previewColumn.addClass("builder-preview-card");
        previewColumn.setGap(PageSize.Medium);
        previewColumn.add(headingText("h3", "m", "Preview"));

        var previewNote = bodyTextHtml("Choose modules to see their dependencies and IntelliJ templates in "
                + inlineCode("MODULES.md") + ".", "s");
        previewNote.setWaColorText("quiet");
       // previewColumn.add(previewNote);
        //previewColumn.add(kotlinNote("Kotlin projects automatically include `com.guicedee:kotlin` and `requires com.guicedee.kotlin;` in `module-info.java`."));

        var skills = new WaCheckbox<>();
        skills.setText("Include APM skills");
        skills.addAttribute("name", "includeApmSkills");
        skills.addAttribute("[checked]", "includeApmSkills");
        skills.addAttribute("(checkedChange)", "includeApmSkills = $event");
        previewColumn.add(skills);
        var skillsInfo = new NgIf("includeApmSkills");
        var wasmSkill = new WaCheckbox<>();
        wasmSkill.setText("Include WebAssembly guidance only (keeps the selected runtime)");
        wasmSkill.addAttribute("name", "includeWebAssemblySkill");
        wasmSkill.addAttribute("[checked]", "includeWebAssemblySkill");
        wasmSkill.addAttribute("(checkedChange)", "includeWebAssemblySkill = $event");
        skillsInfo.add(wasmSkill);
        var skillsNote = bodyText("", "s");
        skillsNote.setText("{{ getApmSkills().length }} {{ getApmSkills().length === 1 ? 'skill' : 'skills' }} in "
                + inlineCode("apm.yml") + ". Run " + inlineCode("apm install") + " in the project folder.");
        skillsNote.setWaColorText("quiet");
        skillsNote.addAttribute("aria-live", "polite");
        skillsInfo.add(skillsNote);
        previewColumn.add(skillsInfo);

        var templates = new WaCheckbox<>();
        templates.setText("Include module templates");
        templates.addAttribute("name", "includeModuleTemplates");
        templates.addAttribute("title", "Add starter code for selected modules to src/main/");
        templates.addAttribute("[checked]", "includeModuleTemplates");
        templates.addAttribute("(checkedChange)", "includeModuleTemplates = $event");
        previewColumn.add(templates);
        var aiTemplates = new WaCheckbox<>();
        aiTemplates.setText("Include AI assistant templates");
        aiTemplates.addAttribute("name", "includeAiTemplates");
        aiTemplates.addAttribute("title", "Add reference examples for AI assistants to templates/ without compiling them");
        aiTemplates.addAttribute("[checked]", "includeAiTemplates");
        aiTemplates.addAttribute("(checkedChange)", "includeAiTemplates = $event");
        previewColumn.add(aiTemplates);
        var templateInfo = new NgIf("includeModuleTemplates || includeAiTemplates");
        var templateNote = bodyText("", "s");
        templateNote.setText("{{ templateSummary() }}");
        templateNote.setWaColorText("quiet");
        templateNote.addAttribute("aria-live", "polite");
        templateInfo.add(templateNote);
        previewColumn.add(templateInfo);

        var openFiles = new WaButton<>("Browse project files", Variant.Brand);
        openFiles.addAttribute("(click)", "openProjectPreview()");
        previewColumn.add(openFiles);

        var nativeIf = new NgIf("isNative()");
        var nativeButton = new WaButton<>("Native image setup", Variant.Neutral);
        nativeButton.setAppearance(Appearance.Outlined);
        nativeButton.addAttribute("(click)", "nativeInfoOpen = true");
        nativeIf.add(nativeButton);
        previewColumn.add(nativeIf);

        add(new ProjectFilesDialog("builder-files-dialog",
                "{{ activeStacks.size ? stackSummary + ' · ' : '' }}{{ selectedModules.length }} "
                + "{{ selectedModules.length === 1 ? 'module' : 'modules' }} selected"));

        var nativeDialog = new WaDialog<>("builder-native-dialog");
        nativeDialog.setLabel("Native image setup");
        nativeDialog.setLightDismiss(true);
        nativeDialog.setScrolling(true);
        nativeDialog.addAttribute("[open]", "nativeInfoOpen");
        nativeDialog.addAttribute("(wa-after-hide)", "nativeInfoOpen = false");
        nativeDialog.addClass("builder-native-dialog");
        nativeDialog.addStyle("--width", "min(94vw, 52rem)");

        var nativeContent = new WaStack<>();
        nativeContent.setGap(PageSize.Medium);
        nativeContent.addClass("builder-native-content");
        var nativeIntro = new WaStack<>();
        nativeIntro.setGap(PageSize.Small);
        nativeIntro.addClass("builder-native-intro");
        nativeIntro.add(headingText("h3", "m", "GraalVM for JDK 25"));
        nativeIntro.add(bodyText("Build and run the native executable from your generated project.", "s"));
        nativeContent.add(nativeIntro);

        var nativeGuide = new WaStack<>();
        nativeGuide.setGap(PageSize.Medium);
        nativeGuide.addClass("builder-native-guide");
        var blocks = new NgFor<>("block", "getNativeDialogBlocks()", "$index");
        var prose = new NgIf("!block.shell");
        prose.add(Markdown.fromData("block.text"));
        blocks.add(prose);
        var shell = new NgIf("block.shell");
        var commands = new WaCodeHighlighter<>();
        commands.setLanguage("bash");
        commands.bindCode("block.text");
        commands.setWrap(true);
        shell.add(commands);
        blocks.add(shell);
        nativeGuide.add(blocks);
        nativeContent.add(nativeGuide);
        nativeDialog.add(nativeContent);

        var nativeDone = new WaButton<>("Done", Variant.Brand);
        nativeDone.addAttribute("slot", "footer");
        nativeDone.addAttribute("(click)", "nativeInfoOpen = false");
        nativeDialog.add(nativeDone);
        add(nativeDialog);

        // Download button
        var buildBtn = new WaButton<>("Download ZIP", Variant.Brand);
        buildBtn.setAppearance(Appearance.Outlined);
        buildBtn.addAttribute("(click)", "downloadZip()");
        previewColumn.add(buildBtn);

        var preview = new WaStack<>();
        preview.addClass("builder-preview");
        preview.setGap(PageSize.Medium);
        preview.add(previewColumn);

        var hasSelections = new NgIf("selectedModules.length > 0");
        var selection = new WaStack<>();
        selection.addClass("builder-selected-modules");
        selection.setGap(PageSize.Small);
        var title = new DivSimple<>();
        title.setTag("h3");
        title.addAttribute("aria-live", "polite");
        title.setText("Selected modules ({{ selectedModules.length }})");
        selection.add(title);

        var tags = new DivSimple<>();
        tags.addClass("builder-selected-tags");
        var selected = new NgFor<>("module", "selectedModules", "module");
        var tag = new WaTag<>();
        tag.setVariant(Variant.Brand);
        tag.addAttribute("[withRemove]", "true");
        tag.setText("{{ module }}");
        tag.onRemove("setModuleSelected(module, false)");
        selected.add(tag);
        tags.add(selected);
        selection.add(tags);
        hasSelections.add(builderDivider());
        hasSelections.add(selection);
        preview.add(hasSelections);
        preview.add(builderDivider());

        var deployment = new WaStack<>();
        deployment.addClass("builder-deployment");
        deployment.setGap(PageSize.Small);
       // deployment.add(headingText("h3", "m", "Deployment"));
        var target = new WaSelect<>();
        target.setLabel("Target platform");
        target.addAttribute("name", "deploymentTarget");
        target.bind("deploymentTarget");
        target.add(new WaSelectOption<>().setValue("none").setText("None"));
        var options = new NgFor<>("platform", "deploymentTargets", "platform.id");
        var option = new WaSelectOption<>();
        option.addAttribute("[value]", "platform.id");
        option.setText("{{ platform.name }}");
        options.add(option);
        target.add(options);
        deployment.add(target);
        var hint = bodyTextHtml("Choose a target to include a Dockerfile, infrastructure templates and a GitHub Actions workflow. See " + inlineCode("DEPLOYMENT.md") + " for setup.", "s");
        hint.setWaColorText("quiet");
      //  deployment.add(hint);
        preview.add(deployment);
        return preview;
    }

    private WaDivider<?> builderDivider() {
        var rule = divider();
        rule.addClass("builder-divider");
        return rule;
    }

    private WaDetails<?> moduleGroup(String label) {
        return new WaDetails<>().setSummary(label);
    }

    private WaCheckbox<?> moduleCheckbox(String label) {
        var checkbox = new WaCheckbox<>();
        checkbox.setText(label);
        checkbox.addAttribute("data-module", label);
        checkbox.addAttribute("[checked]", "selectedModules.includes('" + label + "')");
        checkbox.addAttribute("(checkedChange)", "setModuleSelected('" + label + "', $event)");
        return checkbox;
    }
}
