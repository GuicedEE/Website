package com.guicedee.website.pages;

import com.guicedee.website.builder.ProjectRepositories;
import com.guicedee.website.App;
import com.guicedee.website.builder.NativeBuilderSupport;
import com.guicedee.website.builder.KotlinBuilderSupport;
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
        f.add("selectedModules: string[] = [];");
        f.add(
                "filePreviewOpen = false; nativeInfoOpen = false; previewFiles: Array<{path: string, name: string, depth: number, directory: boolean}> = []; previewSelected = ''; previewContent = ''; private previewZip: any;");
        f.add("private previewAsideCleanup?: () => void;");
        f.add("""
                moduleMap: Record<string, {groupId: string, artifactId: string, moduleName: string}> = {
                    'Firebase Admin': {groupId: 'com.guicedee.services', artifactId: 'firebase-admin', moduleName: 'firebase.admin'},
                    'Commercetools SDK': {groupId: 'com.guicedee.services', artifactId: 'commercetools', moduleName: 'commercetools.sdk.java.api'},
                    'REST Services': {groupId: 'com.guicedee', artifactId: 'rest', moduleName: 'com.guicedee.rest'},
                    'REST Client': {groupId: 'com.guicedee', artifactId: 'rest-client', moduleName: 'com.guicedee.rest.client'},
                    'WebSockets': {groupId: 'com.guicedee', artifactId: 'websockets', moduleName: 'com.guicedee.vertx.sockets'},
                    'OpenAPI + Swagger UI': {groupId: 'com.guicedee', artifactId: 'openapi', moduleName: 'com.guicedee.openapi'},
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
                    'Kafka': {groupId: 'com.guicedee', artifactId: 'kafka', moduleName: 'com.guicedee.kafka'},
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
                    'Cerial': {groupId: 'com.guicedee', artifactId: 'cerial', moduleName: 'com.guicedee.cerial'},
                    'Service Registry': {groupId: 'com.guicedee', artifactId: 'service-registry', moduleName: 'com.guicedee.service.registry'},
                    'Service Discovery': {groupId: 'com.guicedee', artifactId: 'service-discovery', moduleName: 'com.guicedee.vertx.servicediscovery'},
                    'Consul': {groupId: 'com.guicedee', artifactId: 'consul', moduleName: 'com.guicedee.consul'},
                    'Consul Service Resolver': {groupId: 'com.guicedee', artifactId: 'consul-service-resolver', moduleName: 'com.guicedee.consul.resolver'},
                    'Runtime Autoconfigure': {groupId: 'com.guicedee', artifactId: 'runtime-autoconfigure', moduleName: 'com.guicedee.runtime.autoconfigure'},
                    'TestContainers': {groupId: 'com.guicedee.services', artifactId: 'testcontainers', moduleName: 'org.testcontainers'}
                };

                """);
        f.addAll(NativeBuilderSupport.fields());
        f.addAll(KotlinBuilderSupport.fields());
        return f;
    }

    @Override
    public List<String> methods() {
        var m = new ArrayList<>(super.methods());
        m.add(NativeBuilderSupport.methods());
        m.add(KotlinBuilderSupport.methods());
        m.add("""
                setModuleSelected(module: string, checked: boolean) {
                    if (checked) {
                        if (!this.selectedModules.includes(module)) {
                            this.selectedModules.push(module);
                        }
                    } else {
                        this.selectedModules = this.selectedModules.filter(selected => selected !== module);
                    }
                }
                """);
        m.add("""
                getSelectedDeps(): {groupId: string, artifactId: string, moduleName: string}[] {
                    const seen = new Set<string>(['inject']);
                    const deps: {groupId: string, artifactId: string, moduleName: string}[] = [
                        {groupId: 'com.guicedee', artifactId: 'inject', moduleName: 'com.guicedee.guicedinjection'}
                    ];
                    for (const name of this.selectedModules) {
                        const dep = this.moduleMap[name];
                        if (dep && !seen.has(dep.artifactId)) {
                            seen.add(dep.artifactId);
                            deps.push(dep);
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
                        : deps.map(d => `        <dependency>\\n            <groupId>${d.groupId}</groupId>\\n            <artifactId>${d.artifactId}</artifactId>\\n        </dependency>`).join('\\n');
                    return `<?xml version="1.0" encoding="UTF-8"?>
                <project xmlns="http://maven.apache.org/POM/4.0.0"
                         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
                    <modelVersion>4.0.0</modelVersion>

                    <groupId>${this.groupId}</groupId>
                    <artifactId>${this.artifactId}</artifactId>
                    <version>${this.version}</version>

                    <properties>
                        <maven.compiler.release>25</maven.compiler.release>
                        <guiced.version>2.7.0</guiced.version>
                    </properties>

                @MAVEN_REPOSITORIES@

                    <dependencyManagement>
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
                ${depXml}${this.getNativePomDeps()}${this.getKotlinPomDeps()}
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
                """.replace(
                "@MAVEN_REPOSITORIES@", ProjectRepositories.MAVEN.indent(4).stripTrailing()));
        m.add("""
                getRawGradle(): string {
                    const deps = this.getSelectedDeps();
                    const depLines = deps.length === 0
                        ? '    // Select modules from the tree'
                        : deps.map(d => `    implementation("${d.groupId}:${d.artifactId}")`).join('\\n');
                    return `plugins {
                    java
                    ${this.isKotlin() ? 'kotlin("jvm") version "2.4.21"' : ''}
                }

                group = "${this.groupId}"
                version = "${this.version}"

                @GRADLE_REPOSITORIES@

                java {
                    toolchain {
                        languageVersion.set(JavaLanguageVersion.of(25))
                    }
                }

                dependencies {
                    implementation(platform("com.guicedee:bom:2.7.0"))
                ${depLines}${this.getNativeGradleDeps()}${this.getKotlinGradleDeps()}
                }${this.getNativeGradleTask()}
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
                    let extras = '';
                    if (this.selectedModules.includes('MongoDB')) {
                        extras += '\\n    requires io.vertx.client.mongo;';
                    }
                    if (this.selectedModules.includes('Cassandra')) {
                        extras += '\\n    requires io.vertx.cassandra.client;';
                    }
                    if (this.selectedModules.includes('HTTP Proxy')) {
                        extras += '\\n    requires io.vertx.httpproxy;';
                    }
                    if (this.selectedModules.includes('Redis')) {
                        extras += '\\n    requires io.vertx.redis.client;';
                    }
                    if (this.selectedModules.includes('gRPC')) {
                        extras += '\\n    requires io.vertx.grpc.server;';
                        extras += '\\n    requires io.vertx.grpc.client;';
                    }
                    return `module ${modName} {
                ${requires}${extras}${this.getNativeModuleInfo()}
                ${this.isKotlin() ? '    requires com.guicedee.kotlin;\\n    exports ' + this.packageName + ';' : ''}

                    opens ${this.packageName} to com.google.guice;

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
                getRawAppModule(): string {
                    if (this.isKotlin()) return this.getKotlinAppModule();
                    return `package ${this.packageName};

                import com.google.inject.AbstractModule;
                import com.guicedee.client.services.lifecycle.IGuiceModule;

                public class AppModule extends AbstractModule implements IGuiceModule<AppModule> {
                    @Override
                    protected void configure() {
                        // Bind your services here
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
                createProjectZip(): any {
                    const zip = new JSZip();
                    const base = this.artifactId;
                    const pkgPath = this.packageName.replace(/\\./g, '/');

                    const useGradle = this.app.useGradle();

                    if (useGradle) {
                        zip.file(base + '/build.gradle.kts', this.getRawGradle());
                        zip.file(base + '/settings.gradle.kts', `rootProject.name = "${this.artifactId}"\\n`);
                    } else {
                        zip.file(base + '/pom.xml', this.getRawPom());
                    }

                    zip.file(base + '/src/main/java/module-info.java', this.getRawModuleInfo());
                    const sourceRoot = this.isKotlin() ? '/src/main/kotlin/' : '/src/main/java/';
                    const extension = this.isKotlin() ? '.kt' : '.java';
                    zip.file(base + sourceRoot + pkgPath + '/Boot' + extension, this.getRawBoot());
                    this.addKotlinFiles(zip, base, pkgPath);
                    if (this.hasHazelcast()) {
                        zip.file(base + '/src/main/java/' + pkgPath + '/cluster/package-info.java', this.getRawClusterOptions());
                    }
                    if (this.isClustered()) {
                        zip.file(base + '/cluster-a.env.example', this.getNodeEnvironment(1));
                        zip.file(base + '/cluster-b.env.example', this.getNodeEnvironment(2));
                        zip.file(base + '/single-instance.env.example', this.getSingleInstanceEnvironment());
                        zip.file(base + '/CLUSTERING.md', this.getClusteringGuide());
                    }

                    this.addNativeFiles(zip, base, pkgPath);
                    return zip;
                }
                async openProjectPreview() {
                    this.previewZip = this.createProjectZip();
                    const base = this.artifactId + '/';
                    const root: any = {children: new Map()};
                    for (const [path, entry] of Object.entries(this.previewZip.files) as Array<[string, any]>) {
                        if (!path.startsWith(base) || path === base || entry.dir) continue;
                        const parts = path.substring(base.length).split('/');
                        let node = root;
                        for (const part of parts) {
                            if (!node.children.has(part)) node.children.set(part, {name: part, children: new Map(), path: ''});
                            node = node.children.get(part);
                        }
                        node.path = path;
                    }
                    this.previewFiles = [];
                    const visit = (node: any, depth: number) => {
                        let label = node.name;
                        while (!node.path && node.children.size === 1) {
                            const child: any = node.children.values().next().value;
                            if (child.path) break;
                            label += '/' + child.name;
                            node = child;
                        }
                        this.previewFiles.push({path: node.path || base + label + ':' + this.previewFiles.length, name: label, depth, directory: !node.path});
                        for (const child of [...node.children.values()].sort((a: any, b: any) => Number(!a.path) - Number(!b.path) || a.name.localeCompare(b.name))) visit(child, depth + 1);
                    };
                    for (const child of [...root.children.values()].sort((a: any, b: any) => Number(!a.path) - Number(!b.path) || a.name.localeCompare(b.name))) visit(child, 0);
                    this.filePreviewOpen = true;
                    const first = this.previewFiles.find(file => !file.directory);
                    if (first) await this.selectPreviewFile(first.path);
                }
                async selectPreviewFile(path: string) {
                    const file = this.previewZip?.file(path);
                    if (!file) return;
                    this.previewSelected = path;
                    this.previewContent = await file.async('string');
                }
                async downloadZip() {
                    const zip = this.createProjectZip();
                    const base = this.artifactId;
                    const blob = await zip.generateAsync({type: 'blob', platform: 'UNIX'});
                    const url = URL.createObjectURL(blob);
                    const a = document.createElement('a');
                    a.href = url;
                    a.download = base + '.zip';
                    a.click();
                    URL.revokeObjectURL(url);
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
        runtime.add(new WaSelectOption<>().setValue("native").setText("Native image starter (SPI)"));
        metadataGrid.add(runtime);
        content.add(metadataGrid);
        content.add(bodyText(
                "Native image adds SPI discovery, reflection registration and a GraalVM build guide. "
                        + "JVM builds remain available; selected integrations may need additional native metadata.",
                "s"));

        return buildSection(
                "Configure",
                "Project metadata",
                "Maven/Gradle coordinates and base package for your generated project.",
                true,
                content);
    }

    // ── Module selection + Preview ────────────────────

    private WaStack<?> buildModuleSelectionSection() {
        var content = new WaStack<>();
        content.addClass("builder-selection");
        content.setGap(PageSize.Medium);

        var modulesColumn = new WaStack<>();
        modulesColumn.addClass("builder-modules");
        modulesColumn.setGap(PageSize.Small);
        modulesColumn.add(headingText("h3", "m", "Modules"));

        var groups = new DivSimple<>();
        groups.addClass("builder-module-groups");
        groups.addAttribute("role", "group");
        groups.addAttribute("aria-label", "Available modules");

        var webReactive = moduleGroup("Web Reactive");
        webReactive.add(moduleCheckbox("REST Services"));
        webReactive.add(moduleCheckbox("REST Client"));
        webReactive.add(moduleCheckbox("WebSockets"));
        webReactive.add(moduleCheckbox("OpenAPI + Swagger UI"));
        webReactive.add(moduleCheckbox("Web Services (SOAP)"));
        webReactive.add(moduleCheckbox("HTTP Proxy"));
        webReactive.add(moduleCheckbox("gRPC"));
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
        groups.add(auth);

        var sdks = moduleGroup("Cloud SDKs");
        sdks.add(moduleCheckbox("Firebase Admin"));
        sdks.add(moduleCheckbox("Commercetools SDK"));

        var serviceDiscovery = moduleGroup("Service Discovery");
        serviceDiscovery.add(moduleCheckbox("Service Registry"));
        serviceDiscovery.add(moduleCheckbox("Service Discovery"));
        serviceDiscovery.add(moduleCheckbox("Consul"));
        serviceDiscovery.add(moduleCheckbox("Consul Service Resolver"));
        serviceDiscovery.add(moduleCheckbox("Runtime Autoconfigure"));
        sdks.add(serviceDiscovery);
        groups.add(sdks);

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

        var serial = moduleGroup("Serial");
        serial.add(moduleCheckbox("Cerial"));
        groups.add(serial);

        var tests = moduleGroup("Tests");
        tests.add(moduleCheckbox("TestContainers"));
        groups.add(tests);

        modulesColumn.add(groups);
        var clusteringNote = new NgIf("isClustered()");
        clusteringNote.add(bodyText(
                "Vert.x clustering adds Hazelcast TCP membership and event-bus configuration. "
                        + "The generated project includes two-node and single-instance environment examples.",
                "s"));
        modulesColumn.add(clusteringNote);
        content.add(modulesColumn);
        return buildSection("Select", "Modules", "Choose the modules for your generated project.", false, content);
    }

    private WaStack<?> buildPreview() {
        // ── Project preview ──
        var previewColumn = new WaStack<>();
        previewColumn.addClass("builder-preview");
        previewColumn.setGap(PageSize.Medium);
        previewColumn.add(headingText("h3", "m", "Preview"));

        var previewNote = bodyText("Key files that will be generated in your project ZIP.", "s");
        previewNote.setWaColorText("quiet");
        previewColumn.add(previewNote);

        var openFiles = new WaButton<>("Browse project files", Variant.Brand);
        openFiles.addAttribute("(click)", "openProjectPreview()");
        previewColumn.add(openFiles);

        var nativeIf = new NgIf("isNative()");
        var nativeButton = new WaButton<>("Native image setup", Variant.Neutral);
        nativeButton.setAppearance(Appearance.Outlined);
        nativeButton.addAttribute("(click)", "nativeInfoOpen = true");
        nativeIf.add(nativeButton);
        previewColumn.add(nativeIf);

        var filesDialog = new WaDialog<>("builder-files-dialog");
        filesDialog.setLabel("Project files");
        filesDialog.setLightDismiss(true);
        filesDialog.setScrolling(true);
        filesDialog.addAttribute("[open]", "filePreviewOpen");
        filesDialog.addAttribute("(wa-after-hide)", "filePreviewOpen = false");
        filesDialog.addStyle("--width", "min(94vw, 76rem)");
        var browser = new DivSimple<>();
        browser.addClass("builder-file-browser");
        var tree = new DivSimple<>();
        tree.addClass("builder-file-tree");
        tree.addAttribute("aria-label", "Generated project files");
        var rows = new NgFor<>("file", "previewFiles", "file.path");
        var row = new WaButton<>();
        row.setVariant(Variant.Neutral);
        row.setAppearance(Appearance.Plain);
        row.setSize(com.jwebmp.webawesome.components.Size.Small);
        row.addClass("builder-file-row");
        row.addAttribute("[style.padding-inline-start.px]", "file.depth * 10");
        row.addAttribute("[attr.aria-current]", "previewSelected === file.path ? 'true' : null");
        row.addAttribute("[disabled]", "file.directory");
        row.addAttribute("(click)", "selectPreviewFile(file.path)");
        row.setText("{{ file.directory ? '📁 ' + file.name : file.name }}");
        rows.add(row);
        tree.add(rows);
        browser.add(tree);
        var fileView = new DivSimple<>();
        fileView.addClass("builder-file-content");
        var filename = new DivSimple<>();
        filename.addClass("builder-file-path");
        filename.setText("{{ previewSelected }}");
        fileView.add(filename);
        var code = new DivSimple<>();
        code.setTag("pre");
        code.addAttribute("[textContent]", "previewContent");
        fileView.add(code);
        browser.add(fileView);
        filesDialog.add(browser);
        add(filesDialog);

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

        var nativeGuide = Markdown.fromData("getNativeDialogGuide()");
        nativeGuide.setClipboard(true);
        nativeGuide.addClass("builder-native-guide");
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

        return previewColumn;
    }

    private WaDetails<?> moduleGroup(String label) {
        return new WaDetails<>().setSummary(label);
    }

    private WaCheckbox<?> moduleCheckbox(String label) {
        var checkbox = new WaCheckbox<>();
        checkbox.setText(label);
        checkbox.addAttribute("[checked]", "selectedModules.includes('" + label + "')");
        checkbox.addAttribute("(checkedChange)", "setModuleSelected('" + label + "', $event)");
        return checkbox;
    }
}
