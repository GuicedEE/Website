private addDeployment(zip: JSZip, base: string, useGradle: boolean) {
    const target = this.deploymentTargets.find(item => item.id === this.deploymentTarget);
    if (!target) return;
    const service = ('app-' + base.toLowerCase().replace(/[^a-z0-9]+/g, '-'))
        .replace(/-+/g, '-').slice(0, 32).replace(/-$/, '');
    const put = (path: string, text: string) => zip.file(base + '/' + path, text.replace(/^\t/gm, '').trimEnd() + '\n');
    const render = (text: string) => text.replaceAll('@SERVICE@', service);
    const main = base.replace(/-/g, '.') + '/' + this.packageName + '.Boot';
    if (!/^[A-Za-z0-9_$.]+\/[A-Za-z0-9_$.]+$/.test(main)) {
        throw new Error('Use a valid module and package name for deployment.');
    }
    const linked = this.runtimeTarget === 'jlink';
    const build = linked ? (useGradle ? `FROM gradle:9-jdk25 AS build
WORKDIR /home/gradle/project
COPY --chown=gradle:gradle . .
RUN gradle --no-daemon clean jlink`
        : `FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /project
COPY . .
RUN mvn -B -ntp -Dmaven.test.skip=true clean package`)
        : useGradle ? `FROM gradle:9-jdk25 AS build
WORKDIR /home/gradle/project
COPY --chown=gradle:gradle . .
RUN gradle --no-daemon jar -I infra/runtime.gradle collectRuntime \\
    && cp build/libs/*.jar /tmp/app.jar`
        : `FROM maven:3.9-eclipse-temurin-25 AS build
WORKDIR /project
COPY . .
RUN mvn -B -ntp -Dmaven.test.skip=true package \\
    org.apache.maven.plugins:maven-dependency-plugin:3.9.0:copy-dependencies \\
    -DincludeScope=runtime -DoutputDirectory=/tmp/lib \\
    && cp target/*.jar /tmp/app.jar`;
    if (useGradle && !linked) put('infra/runtime.gradle', `rootProject {
    tasks.register('collectRuntime', Copy) {
        from configurations.runtimeClasspath
        into '/tmp/lib'
    }
}`);
    const native = this.isNative();
    const runtime = linked ? `FROM gcr.io/distroless/cc-debian13:nonroot
WORKDIR /app
COPY --from=build ${useGradle ? '/home/gradle/project/build/jlink-image' : '/project/JLink/target/maven-jlink/default'}/ .`
        : native ? `FROM ghcr.io/graalvm/native-image-community:25 AS native
WORKDIR /work
COPY --from=build /tmp/lib/ lib/
COPY --from=build /tmp/app.jar .
COPY NativeBuild.java .
RUN java NativeBuild.java app.jar lib '${main}' \\
    && native-image @target/native-image.args

FROM gcr.io/distroless/cc-debian13:nonroot
WORKDIR /app
COPY --from=native /work/target/native/application .`
        : `FROM gcr.io/distroless/java25-debian13:nonroot
WORKDIR /app
COPY --from=build /tmp/lib/ lib/
COPY --from=build /tmp/app.jar .`;
    const entrypoint = linked ? `["/app/bin/java", "-m", "${main}"]`
        : native ? '["/app/application"]'
        : `["/usr/bin/java", "--module-path", "app.jar:lib", "-m", "${main}"]`;
    put('Dockerfile', `${build}

${runtime}

ENV CLOUD=true HTTP_PORT=8080 HTTP_ENABLED=true
EXPOSE 8080
USER 10001:10001
ENTRYPOINT ${entrypoint}`);
    put('.dockerignore', ['**', '!src/', '!src/**', '!pom.xml', '!build.gradle.kts',
        '!settings.gradle.kts', '!infra/', 'infra/*', '!infra/runtime.gradle', ...this.protobufBridges().flatMap(b => ['!' + b.dir + '/', '!' + b.dir + '/**']), ...(linked ? ['!app/', '!app/pom.xml', '!app/src/', '!app/src/**', '!JLink/', '!JLink/pom.xml', '!JLink/ModuleAdapters.java', '!ModuleAdapters.java'] : ['!NativeBuild.java'])].join('\n'));

    let workflow = render(@@workflow.yml@@).replace('@PERMISSION@',
        target.id === 'kubernetes' ? 'packages: write' : 'id-token: write');
    let setup: string;
    switch (target.id) {
        case 'azure':
            put('infra/azure.bicep', @@azure.bicep@@);
            workflow += @@azure.yml@@;
            setup = 'Use an existing Container Apps environment and ACR. Grant the user-assigned identity registry pull access. Grant the federated workflow identity registry push, resource group deployment and identity assignment permissions. Set AZURE_LOCATION to the environment region and provide full resource IDs for the environment and pull identity. Ingress is internal.';
            break;
        case 'aws':
            put('infra/ecs.yaml', @@ecs.yaml@@);
            workflow += @@aws.yml@@;
            setup = 'Create an ECR repository named ' + service + ' and an ECS cluster. Provide comma-separated private subnet IDs with ECR and CloudWatch Logs connectivity, a security group ID and an ECS execution role for image pulls and logging. The federated workflow role needs ECR push, CloudFormation, ECS, logging and PassRole permissions. The service has no public load balancer.';
            break;
        case 'gcp':
        case 'firebase': {
            const hosting = target.id === 'firebase';
            put('infra/cloud-run.yaml', render(@@cloud-run.yaml@@).replace('@PUBLIC@', String(hosting)));
            workflow += @@gcp.yml@@.replace('@REGION@', hosting ? 'us-central1' : '$' + '{{ vars.GCP_REGION }}');
            setup = 'Enable Cloud Run and Artifact Registry. Create a Docker repository in the deployment region. Use Workload Identity Federation with a service account allowed to push images, deploy Cloud Run services and act as the runtime identity.';
            if (hosting) {
                workflow += @@firebase.yml@@;
                put('firebase.json', render(@@firebase.json@@));
                put('public/index.html', '<!doctype html><title>' + service + '</title><p>API routes are under /api/.</p>');
                setup += ' Use us-central1 and enable Firebase Hosting on the project. Grant Hosting deployment permissions. This publishes a PUBLIC Cloud Run endpoint and replaces the default Hosting site. Review public access and merge existing site files and rewrites first. Requests retain the /api/ prefix.';
            } else setup += ' Cloud Run requires authenticated invocation by default.';
            break;
        }
        case 'kubernetes':
            put('infra/kubernetes.yaml', render(@@kubernetes.yaml@@));
            workflow += @@kubernetes.yml@@;
            setup = 'Allow the repository to publish to GHCR. In the target namespace create a ghcr-pull registry secret for private packages. Store a base64-encoded, namespace-scoped kubeconfig as the KUBE_CONFIG_BASE64 environment secret. The runner must reach the cluster API. The Service is internal.';
            break;
        default: throw new Error('Unknown deployment target');
    }
    put('.github/workflows/deploy.yml', workflow);
    const variables = [...new Set(Array.from(workflow.matchAll(/vars\.([A-Z_]+)/g), match => match[1]))];
    put('DEPLOYMENT.md', [
        '# Deploy ' + base + ' to ' + target.name, '',
        'Service name: ' + service + '. Check for existing resources with this name before running the workflow.', '',
        '## Test the container', '',
        'The Dockerfile builds the ' + (useGradle ? 'Gradle' : 'Maven') + ' project with JDK 25. ' +
        (linked ? 'The distroless container runs ' + main + ' with the custom runtime described in JLINK.md.' : native ? 'The native stage uses NativeBuild.java. The distroless C/C++ runtime carries the compiled executable without a JRE. Review NATIVE.md and size your runner for native-image.' : 'The distroless Java 25 JRE launches ' + main + ' on the module path.'),
        'These templates assume an HTTP service listening on 0.0.0.0:8080. Add a route before testing. Adapt ingress, probes and scaling for workers or other protocols. Supply application secrets and database settings through your platform.', '',
        '~~~sh', 'docker build -t ' + service + ' .', 'docker run --rm -p 8080:8080 ' + service, '~~~', '',
        '## Configure GitHub Actions', '', setup, '',
        'Create a protected production environment. Restrict deployment to trusted branches and configure these environment variables:', '',
        ...variables.map(name => '- ' + name), '',
        target.id === 'kubernetes' ? '' : 'Configure GitHub OIDC trust for this repository and its production environment. Do not put credentials in the repository.',
        'Commit the project at the repository root. Review infra/ and .github/workflows/deploy.yml. Run the Deploy workflow manually from Actions. It builds and pushes a uniquely tagged image, then applies the infrastructure template. Cloud charges may apply.', '',
        '[Deployment instructions](' + target.docs + ')'
    ].join('\n'));
}

private jlinkTemplate(template: string): string {
    const module = this.artifactId.replace(/-/g, '.');
    return template.replaceAll('@GROUP@', this.groupId).replaceAll('@ARTIFACT@', this.artifactId)
        .replaceAll('@VERSION@', this.version).replaceAll('@MODULE@', module)
        .replaceAll('@MAIN@', module + '/' + this.packageName + '.Boot');
}

private needsAdapters(): boolean {
    if (this.selectedModules.includes('Kafka') && (this.selectedModules.includes('Zstandard compression') ||
        this.selectedModules.includes('Commercetools SDK'))) return true;
    return ['gRPC', 'Oracle', 'Cassandra', 'IBM MQ', 'Azure Identity', 'TestContainers']
        .some(name => this.selectedModules.includes(name));
}

private hasSignedLibraries(): boolean {
    return ['IBM MQ', 'Azure Identity', 'Commercetools SDK', 'OpenPDF']
        .some(name => this.selectedModules.includes(name));
}

// Replace the upstream dependencies only on the edges that pull them in.
private jlinkReplacements(artifact: string): [string, string, string][] {
    if (this.runtimeTarget !== 'jlink') return [];
    if (artifact === 'vertx-cassandra') return [
        ['org.reactivestreams', 'reactive-streams', 'reactive-streams'],
        ['io.dropwizard.metrics', 'metrics-core', 'metrics-core']
    ];
    if (artifact === 'azure-identity') return [
        ['org.reactivestreams', 'reactive-streams', 'reactive-streams'],
        ['io.projectreactor', 'reactor-core', 'reactor-core'],
        ['net.java.dev.jna', 'jna', 'jna-platform'],
        ['net.java.dev.jna', 'jna-platform', 'jna-platform-bridge']
    ];
    return [];
}

private sharedWoodstox(): boolean {
    return this.runtimeTarget === 'jlink' && this.selectedModules.includes('Web Services (SOAP)') &&
        this.selectedModules.includes('Firebase Admin');
}

private jlinkExclusions(artifact: string, gradle: boolean): string {
    const replacements = this.jlinkReplacements(artifact).map(([group, id]) => [group, id]);
    // Firebase already provides the Woodstox StAX implementation used by SOAP.
    if (artifact === 'web-services' && this.sharedWoodstox()) {
        replacements.push(['com.fasterxml.woodstox', 'woodstox-core']);
    }
    if (this.protobufBridges().length && ['vertx-grpc-server', 'vertx-grpc-client'].includes(artifact)) {
        replacements.push(['com.google.protobuf', 'protobuf-java'], ['com.google.protobuf', 'protobuf-java-util']);
    }
    if (!replacements.length) return '';
    if (gradle) return ' {\n' + replacements.map(([group, id]) =>
        `        exclude(group = "${group}", module = "${id}")`).join('\n') + '\n    }';
    return '\n            <exclusions>\n' + replacements.map(([group, id]) =>
        `                <exclusion><groupId>${group}</groupId><artifactId>${id}</artifactId></exclusion>`
    ).join('\n') + '\n            </exclusions>';
}

private jlinkServices(deps: {artifactId: string}[], gradle: boolean): string {
    const services = new Set(deps.flatMap(dep => this.jlinkReplacements(dep.artifactId).map(r => r[2])));
    // CXF still requires the StAX2 API normally brought in by woodstox-core.
    const stax = this.sharedWoodstox() ? (gradle
        ? '\n    implementation("org.codehaus.woodstox:stax2-api:4.3.1")'
        : '\n        <dependency><groupId>org.codehaus.woodstox</groupId><artifactId>stax2-api</artifactId><version>4.3.1</version></dependency>') : '';
    return stax + [...services].map(id => gradle
        ? `\n    implementation("com.guicedee.services:${id}")`
        : `\n        <dependency><groupId>com.guicedee.services</groupId><artifactId>${id}</artifactId></dependency>`
    ).join('') + this.protobufBridges().map(b => gradle
        ? '\n    implementation(project(":' + b.dir + '"))'
        : `\n        <dependency><groupId>${this.groupId}</groupId><artifactId>${b.dir}</artifactId><version>${this.version}</version></dependency>`
    ).join('');
}

private jlinkGradleTasks(): string {
    if (this.runtimeTarget !== 'jlink') return '';
    const automatic = this.selectedModules.includes('Cassandra') ? @@jlink-cassandra.gradle.kts@@ : '';
    const adapters = this.needsAdapters();
    const task = this.jlinkTemplate(@@jlink.gradle.kts@@)
        // Azure discovers its HTTP transport through ServiceLoader.
        .replace('@PROVIDERS@', this.selectedModules.includes('Azure Identity') ? 'com.azure.http.netty,' : '')
        .replace('@ADAPTERS@', adapters ? 'adaptModules, ' : '')
        .replace('@LINK_OPTIONS@', this.hasSignedLibraries() ? '"--ignore-signing-information", ' : '');
    return '\n\n' + (adapters ? @@adapters.gradle.kts@@ : '') + task + automatic;
}

private excludeOptionalOracleDriver(): boolean {
    return this.selectedModules.includes('JDBC (generic)') && !this.selectedModules.includes('Oracle');
}

// Keep Vert.x's required module names while sharing Firebase's exported Protobuf classes.
private protobufBridges() {
    if (this.runtimeTarget !== 'jlink' || !this.selectedModules.includes('Firebase Admin') ||
        !this.selectedModules.includes('gRPC')) return [];
    return [
        {dir: 'protobuf-bridge', module: 'com.google.protobuf'},
        {dir: 'protobuf-util-bridge', module: 'com.google.protobuf.util'}
    ];
}

private addJlinkFiles(zip: JSZip, base: string, useGradle: boolean) {
    if (this.runtimeTarget !== 'jlink') return;
    const dir = useGradle ? 'build/jlink-image' : 'JLink/target/maven-jlink/default';
    const adapters = this.needsAdapters();
    const bridges = this.protobufBridges();
    for (const {dir, module} of bridges) {
        const folder = base + '/' + dir + '/';
        zip.file(folder + 'src/main/java/module-info.java', `module ${module} {\n    requires transitive firebase.admin;\n}\n`);
        if (useGradle) {
            zip.file(folder + 'build.gradle.kts', `plugins { id("java-library") }
java { toolchain.languageVersion.set(JavaLanguageVersion.of(25)) }
${this.gradleRepositories()}
dependencies {
    api(platform("com.guicedee:bom:${this.app.guicedVersion()}"))
    api("com.guicedee.services:firebase-admin")
}
`);
        } else {
            zip.file(folder + 'pom.xml', `<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>${this.groupId}</groupId>
        <artifactId>${base}-parent</artifactId>
        <version>${this.version}</version>
    </parent>
    <artifactId>${dir}</artifactId>
    <properties><maven.compiler.release>25</maven.compiler.release></properties>
    ${this.app.snapshot() ? this.app.mavenSnapshots : ''}
    <dependencies>
        <dependency>
            <groupId>com.guicedee.services</groupId>
            <artifactId>firebase-admin</artifactId>
            <version>${this.app.guicedVersion()}</version>
        </dependency>
    </dependencies>
</project>
`);
        }
    }
    if (adapters) zip.file(base + (useGradle ? '/' : '/JLink/') + 'ModuleAdapters.java', @@adapters.java@@);
    if (!useGradle) {
        // Generic JDBC does not require the automatic Oracle driver pulled in by Vert.x.
        const exclusions = this.excludeOptionalOracleDriver() ? `
            <exclusions>
                <exclusion>
                    <groupId>com.oracle.database.jdbc</groupId>
                    <artifactId>ojdbc11</artifactId>
                </exclusion>
            </exclusions>` : '';
        const options = [
            ...(adapters ? ['<modulePaths><modulePath>${project.build.directory}/named-modules</modulePath></modulePaths>'] : []),
            ...(this.hasSignedLibraries() ? ['<ignoreSigningInformation>true</ignoreSigningInformation>'] : [])
        ].map(line => '\n                    ' + line).join('');
        zip.file(base + '/JLink/pom.xml', this.jlinkTemplate(@@jlink.xml@@)
            .replace('@EXCLUSIONS@', exclusions).replace('@LINK_OPTIONS@', options)
            .replace('@ADAPTERS@', adapters ? '\n' + @@adapters.xml@@.trimEnd() : ''));
        zip.file(base + '/pom.xml', `<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>${this.groupId}</groupId>
    <artifactId>${base}-parent</artifactId>
    <version>${this.version}</version>
    <packaging>pom</packaging>
    <modules>${bridges.map(b => '\n        <module>' + b.dir + '</module>').join('')}
        <module>app</module>
        <module>JLink</module>
    </modules>
</project>
`);
    }
    zip.file(base + '/JLINK.md', [
        '# Custom runtime for ' + base, '',
        ...(adapters ? ['ModuleAdapters.java adds JPMS descriptors to automatic modules during the build. The original artifacts remain in the dependency cache. Review descriptors when upgrading libraries.', ''] : []),
        ...(this.hasSignedLibraries() ? ['The linker omits JAR signature metadata for signed dependencies. Verify the original artifacts before linking and sign the final distribution separately.', ''] : []),
        ...(bridges.length ? ['Firebase Admin exports the Protobuf runtime and JSON utilities. The two descriptor-only bridge modules expose these classes to Vert.x gRPC without duplicating packages.', ''] : []),
        ...(!useGradle && this.excludeOptionalOracleDriver() ? ['The generic JDBC bundle excludes the optional Oracle driver. Supply a modular driver for your database.', ''] : []),
        ...(!useGradle ? ['The root build packages the application in app/ and links it with maven-jlink-plugin in JLink/.', ''] : []),
        'Use JDK 25 on the target OS and architecture. Run from the project root.', '',
        '~~~sh', useGradle ? 'gradle clean jlink' : 'mvn clean package',
        dir + '/bin/launch', '~~~', '',
        'On Windows run ' + dir + '/bin/launch.bat. Ship the entire ' + dir + ' directory.',
        'The image includes the application and its modules. jlink requires explicit module descriptors for all linked dependencies.', ''
    ].join('\n'));
}

// GraphQL creates its executable schema at startup, even before the first request.
private starterGraphQL(): string {
    if (this.runtimeTarget !== 'jlink' || !this.selectedModules.includes('GraphQL')) return '';
    return `package ${this.packageName};

import com.guicedee.vertx.graphql.services.IGraphQLSchemaProvider;
import graphql.schema.idl.RuntimeWiring;
import graphql.schema.idl.SchemaParser;
import graphql.schema.idl.TypeDefinitionRegistry;

public final class StarterSchema implements IGraphQLSchemaProvider<StarterSchema> {
    @Override
    public TypeDefinitionRegistry getTypeDefinitions() {
        return new SchemaParser().parse("type Query { hello: String! }");
    }

    @Override
    public RuntimeWiring.Builder configureWiring(RuntimeWiring.Builder builder) {
        return builder.type("Query", query -> query.dataFetcher("hello", env -> "Hello, GraphQL!"));
    }
}
`;
}
