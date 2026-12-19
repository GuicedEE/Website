package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.card.WaCard;

@NgComponent("guicedee-releases")
@NgRoutable(path = "releases")
public class ReleasesPage extends WebsitePage<ReleasesPage> implements INgComponent<ReleasesPage> {
    public ReleasesPage() {
        buildReleasesPage();
    }

    private WaGrid<?> releaseHighlights() {
        var highlights = new WaGrid<>();
        highlights.setMinColumnSize("18rem");
        highlights.setGap(PageSize.Medium);
        highlights.addClass("release-highlights");
        return highlights;
    }

    private void buildReleasesPage() {

        var layout = new WaStack<>();
        layout.setGap(PageSize.ExtraLarge);
        getMain().add(layout);

        // Header
        var introContent = new WaStack<>();
        introContent.setGap(PageSize.Medium);
        introContent.add(headingText("h1", "xl", "Releases & Changelog"));
        var desc = bodyText(
                "Track Guiced releases, version history, and what's coming next. "
                        + "All modules are versioned together through the BOM.",
                "l");
        desc.setWaColorText("quiet");
        introContent.add(desc);

        var introCard = new WaCard<>();
        introCard.setAppearance(Appearance.Filled);
        introCard.addClass("page-intro-banner");
        introCard.add(introContent);
        layout.add(introCard);

        var preview = releaseHighlights();
        preview.add(featureCard(
                "Configure persistence in Java",
                "Supply connection details in DatabaseModule to start Hibernate Reactive without persistence.xml. If a matching XML unit exists, Guiced keeps its settings and entity list.",
                "Persistence"));
        preview.add(featureCard(
                "Sort and page query results",
                "The PostgreSQL example uses a generated Jakarta Data repository to sort results, jump to a numbered page and follow cursors in either direction. A unique ID breaks ties when scores match.",
                "Hibernate Reactive · Jakarta Data"));
        preview.add(featureCard(
                "Cache selected entities",
                "Guiced enables selective second-level caching when it detects either Ehcache with JCache or the Hazelcast Hibernate integration. If both are present, choose a region factory. Query caching stays off by default.",
                "Hibernate"));
        preview.add(featureCard(
                "Portable service discovery",
                "Guiced Client now iterates over ServiceLoader providers directly. Applications can use SPI discovery on runtimes that implement the iterator API but lack ServiceLoader.stream().",
                "Guiced Client"));
        preview.add(featureCard(
                "Two WebAssembly walkthroughs",
                "Build an Angular button that doubles a counter in the browser, or run a Guice command in Wasmtime. Each walkthrough includes the expected output so you can check your build.",
                "Examples · Pinned 2.7 snapshot inputs"));
        preview.add(featureCard(
                "Reactive persistence",
                "Hibernate Reactive moves to 5.1.0.CR4 alongside Hibernate ORM 8.0.0.CR3. The BOM aligns the bytecode enhancer with ORM and updates the MongoDB driver to 5.17.0.",
                "Persistence"));
        preview.add(featureCard(
                "Networking and JSON",
                "Vert.x moves from 5.2.3 to 5.2.5 and Jackson from 3.3.0 to 3.3.1. The same BOM manages Reactor Core 3.9.1 and Protobuf 4.37.0.",
                "Application runtime"));
        preview.add(featureCard(
                "Metrics and tracing",
                "Applications that export metrics and traces now pick up Micrometer 1.18.1 and OpenTelemetry 1.69.1 through the BOM.",
                "Observability"));
        preview.add(featureCard(
                "Service integrations",
                "The managed libraries include Commercetools SDK 20.6.0, Keycloak 26.8.3, Azure Identity 1.19.1 and Azure Key Vault Keys 4.13.2.",
                "Commerce and identity"));
        var snapshot = new WaStack<>();
        snapshot.setGap(PageSize.Medium);
        snapshot.add(preview);
        snapshot.add(richText(
                "Try [sorting and paging orders](/guides/end-to-end#persistence) in Java or Kotlin. "
                        + "For WebAssembly, follow the [deployment guide](/platform/webassembly-deployment) or run the [browser and WASI examples](https://github.com/GuicedEE/Examples/tree/master/WebAssembly).",
                "m"));
        var previewSection = buildSection(
                "v2.8.0-SNAPSHOT",
                "Java persistence configuration, reactive paging and portable service discovery",
                "The development BOM is com.guicedee:bom:2.8.0-SNAPSHOT. Features and dependency versions may change before release. For stable builds from Maven Central, use 2.7.0.",
                true,
                snapshot);
        previewSection.setID("v2-8-0"); // Keep existing release bookmarks when the version label changes.
        layout.add(previewSection);

        // v2.7.0 release
        var currentContent = new WaStack<>();
        currentContent.setGap(PageSize.Medium);
        var highlights = releaseHighlights();
        highlights.add(featureCard(
                "Restart in the same JVM",
                "An embedded application can destroy its Guice context and start a fresh one in the same process. Restart tests check that the second application gets fresh configuration and that owned Vert.x instances and worker executors shut down.",
                "Application lifecycle"));
        highlights.add(featureCard(
                "Keep data across restarts",
                "Persistence tests wrote data, restarted the application and read it back against PostgreSQL, MySQL, SQL Server, Oracle and Cassandra.",
                "Persistence lifecycle"));
        highlights.add(featureCard(
                "Choose CDI per application",
                "Vert.x and MicroProfile Config can run without CDI. Applications that opt in can use CDI producers and build-compatible extensions. Guiced checks injection targets at deployment and clears request contexts on restart.",
                "Guice and CDI"));
        highlights.add(featureCard(
                "A smaller REST dependency graph",
                "Guiced REST handles Jakarta REST resources and routing without requiring RESTEasy or CDI. Jackson handles JSON by default and applications can opt into JSON-B.",
                "Jakarta REST"));
        highlights.add(featureCard(
                "Connect an MCP client",
                "The Guiced Model Context Protocol server exposes tools, resources, prompts and completions. Use standard input and output for a local process or Streamable HTTP for a network service.",
                "Java 25 · Vert.x 5"));
        highlights.add(featureCard(
                "Fault tolerance and context propagation",
                "Compatibility work covered MicroProfile Fault Tolerance 4.1 and standalone Context Propagation. The fault tolerance module drains its executors when the application shuts down.",
                "MicroProfile"));
        highlights.add(featureCard(
                "Native executables and linked JVMs",
                "All 67 Guiced examples ran both ways on Linux x86-64. Of the linked builds, 63 include the application in the runtime image and four load application modules separately.",
                "GraalVM Native Image · jlink"));
        highlights.add(featureCard(
                "Start a native project",
                "The IntelliJ wizard generates SPI bootstrap code, reachability metadata and build instructions for Maven and Gradle. Choose a single module or a multi-module project.",
                "IntelliJ IDEA"));
        highlights.add(featureCard(
                "Java in the browser and Wasmtime",
                "Chrome and Firefox exercised Guice injection, typed Fetch requests and WebSocket reconnection. Standalone WASI probes covered providers, scopes and method interception with build-time registration.",
                "WebAssembly · Verified operations"));
        currentContent.add(highlights);
        currentContent.add(richText(
                "Explore the [native examples](/capabilities#find-native-examples-on-linux) and check [which WebAssembly operations each host supports](/capabilities#webassembly).",
                "m"));
        currentContent.add(headingText("h3", "m", "Guiced 2.7.0 dependencies and requirements"));

        var currentGrid = new WaGrid<>();
        currentGrid.setMinColumnSize("14rem");
        currentGrid.setGap(PageSize.Small);
        currentGrid.add(featureCard("Version", "2.7.0", "Maven Central"));
        currentGrid.add(featureCard("Java baseline", "JDK 25+", "Latest LTS target"));
        currentGrid.add(featureCard("MicroProfile Config", "3.1.3", "Actionable source diagnostics"));
        currentGrid.add(featureCard("Vert.x", "5.2.3", "Mutiny 3.3.2"));
        currentGrid.add(featureCard("Jackson", "3.3.0", "Managed application runtime"));
        currentGrid.add(featureCard("Hibernate ORM", "8.0.0.CR2", "Reactive 5.1.0.CR3 + Models 1.3.5"));
        currentGrid.add(featureCard("GraphQL Java", "26.2", "Java DataLoader 6.0.0"));
        currentGrid.add(featureCard("Guice", "7.0.0", "Dependency injection"));
        currentGrid.add(featureCard("ClassGraph", "6.0.2", "Java 25+ scanner"));
        currentContent.add(currentGrid);

        layout.add(buildSection(
                "v2.7.0",
                "In-process restarts, optional CDI, MCP and new deployment targets",
                "Guiced 2.7.0 is available on Maven Central. Import com.guicedee:bom:2.7.0 to align your application dependencies.",
                true,
                currentContent));

        var v260Content = releaseHighlights();
        v260Content.add(featureCard(
                "Keeping pace with the best",
                "Guiced 2.6.0 brings a public benchmark suite covering SDK stack examples, startup, memory, developer builds and PostgreSQL persistence. Compare Guiced, Quarkus and Micronaut with reproducible scripts and retained samples.",
                "Open benchmarks"));
        v260Content.add(featureCard(
                "Developer experience",
                "Guiced SPI records a 3.52 s clean compile and a 4.10 s complete runnable JVM package. The suite compares JVM builds with Quarkus fast-JAR and Micronaut JVM; full native packaging takes 67.86 s for Guiced.",
                "Clean offline build medians · 15 November 2026"));
        v260Content.add(featureCard(
                "Native runtime performance",
                "655 ms median startup through the cold SDK stack example, 4.93 ms warm request p50 and 68.57 MiB median peak container memory. The native comparison includes Guiced, Quarkus and Micronaut, with 18 starts and 270 passing capability checks.",
                "0.25 CPU / 500 MiB per app · 15 November 2026"));
        v260Content.add(featureCard(
                "Reactive persistence benchmarks",
                "A PostgreSQL workload across a 15-entity graph records 2.41 ms joined-read p50 and 80.31 ms CRUD-cycle p50 for Guiced reactive stateless sessions. The retained three-run batch includes 450 samples per operation and 42 passing correctness checks for Guiced.",
                "0.25 CPU / 500 MiB per app · 16 November 2026"));
        v260Content.add(featureCard(
                "Modular Firebase and Commercetools SDKs",
                "Firebase Admin 9.12.0 and Commercetools SDK 20.4.0 are grouped behind their existing module names. Use Firebase independently or add the Commercetools API and GraphQL client for commerce integrations.",
                "2.6.0"));
        v260Content.add(featureCard(
                "Shared modular dependencies",
                "Commercetools now uses external Netty, Bouncy Castle, Javassist, Zstd, logging and other modular libraries. Its resolved graph uses Jackson 3 core/databind only, with shared Jackson annotations. New Zstd and Okio wrappers complete the linkable graph.",
                "JPMS"));
        v260Content.add(featureCard(
                "SDK API documentation",
                "Firebase Admin and Commercetools SDK Javadocs build against the current shaded binaries, clear stale generated sources and fail on documentation errors. Commercetools includes GraphQL, HTTP and RMF APIs.",
                "Javadoc"));
        v260Content.add(featureCard(
                "Complete application jlink images",
                "Builds link the application and its dependency graph with generated module launchers. Complete SPI and scanner jlink packages record medians of 18.25 s and 17.88 s. These images include a JVM runtime; native builds produce ahead-of-time executables.",
                "Clean offline build medians · 15 November 2026"));
        v260Content.add(featureCard(
                "Kotlin project generation",
                "Choose Java or Kotlin in the website Application Builder and IntelliJ wizard. Kotlin starters include Maven or Gradle builds, JUnit tests and JPMS descriptors; IntelliJ also includes Kotlin file templates for the framework integrations.",
                "Developer tools"));
        var v260 = new WaStack<>();
        v260.setGap(PageSize.Medium);
        v260.add(v260Content);
        var benchmarkContext = bodyText(
                "Benchmark snapshot: 15–16 November 2026. Quarkus is our primary comparison because both frameworks build on Vert.x; Micronaut provides another comparison. "
                        + "Build figures are medians of three clean, offline builds with prepared dependencies and no runtime CPU/memory cap. Persistence uses default JVMs; a CRUD cycle covers three write transactions and one read across four HTTP requests. "
                        + "Full results retain ranges, sample details and the separate build/runtime cohorts.",
                "s");
        benchmarkContext.setWaColorText("quiet");
        v260.add(benchmarkContext);
        var benchmarkLinks = new WaCluster<>();
        benchmarkLinks.setGap(PageSize.Small);
        var benchmarkResults = new WaButton<>("View the release benchmark results", Variant.Brand);
        benchmarkResults.setAsLink(
                "https://github.com/GuicedEE/benchmarks/blob/f5770f264815ca06b121599d327768bf43e7bb45/RESULTS.md",
                "_blank",
                null);
        benchmarkLinks.add(benchmarkResults);
        var benchmarkRepository = new WaButton<>("Explore the benchmark repository", Variant.Neutral);
        benchmarkRepository.setAppearance(Appearance.Outlined);
        benchmarkRepository.setAsLink("https://github.com/GuicedEE/benchmarks", "_blank", null);
        benchmarkLinks.add(benchmarkRepository);
        v260.add(benchmarkLinks);
        layout.add(buildSection(
                "v2.6.0",
                "Performance, native images and modular SDKs",
                "JVM and native-image benchmarks, plus modular Firebase and Commercetools SDKs.",
                true,
                v260));

        var v251Content = releaseHighlights();
        v251Content.add(featureCard(
                "Guiced 2.5.1 on Maven Central",
                "117 components published with 423 POM/JAR files verified against the signed release manifest. Import com.guicedee:guicedee-bom:2.5.1.",
                "Production release"));
        v251Content.add(featureCard(
                "Dependency refresh",
                "Vert.x 5.2.3, Jackson 3.3.0, Hibernate ORM 7.4.15.Final, Hibernate Reactive 4.5.14.Final and ClassGraph 6.0.2.",
                "Reactive runtime"));
        v251Content.add(featureCard(
                "Build and compatibility checks",
                "Updated third-party build plugins, verified Hibernate enhancement and passing client and persistence checks. Official Apache Maven plugin versions remain pinned.",
                "Maintenance release"));
        layout.add(buildSection(
                "v2.5.1",
                "Dependency maintenance release",
                "8 November 2026 — refreshed runtime dependencies and verified Maven Central artifacts.",
                true,
                v251Content));

        var v250Content = releaseHighlights();
        v250Content.add(featureCard(
                "Guiced 2.5.0 on Maven Central",
                "All 117 BOMs, parents, runtime modules and JPMS service wrappers are published. "
                        + "Import com.guicedee:guicedee-bom:2.5.0 to align application dependencies.",
                "Production release"));
        v250Content.add(featureCard(
                "Official Swagger Core 3 release",
                "OpenAPI integration uses Swagger Core 3.0.0 with Jackson 3 and Jakarta REST 4.",
                "OpenAPI"));
        v250Content.add(featureCard(
                "Verified release artifacts",
                "All 423 published POM/JAR files were downloaded from Maven Central and verified against the release hashes.",
                "Release verification"));
        layout.add(buildSection(
                "v2.5.0",
                "Coordinated platform release",
                "November 2026 — Java 25 and Maven 4 with updated application examples.",
                false,
                v250Content));

        var v242Content = releaseHighlights();
        v242Content.add(featureCard(
                "Updated reactive runtime",
                "Vert.x 5.2.2, Mutiny 3.3.1, Jackson 3.2.4, Hibernate ORM 7.4.14.Final and Hibernate Reactive 4.5.12.Final are managed together by the Guiced BOM.",
                "Dependency refresh"));
        v242Content.add(featureCard(
                "Official Swagger Core 3 integration",
                "OpenAPI generation now uses the official io.swagger.core.v3 artifacts with Jackson 3 and Jakarta REST 4. "
                        + "The runtime remains available through com.guicedee.modules.services:swagger. "
                        + "Swagger Core is pinned to upstream snapshot 3.0.0-20261023.100341-12.",
                "OpenAPI"));
        v242Content.add(featureCard(
                "Maven 4 project model",
                "Project POMs use model 4.1.0 and its matching XML schema. Build with Maven 4.0.0-rc-7 or newer and JDK 25; "
                        + "the published consumer POMs remain available for dependency resolution.",
                "Build baseline"));
        v242Content.add(featureCard(
                "Published together",
                "All 117 BOMs, parents, runtime modules and JPMS service wrappers are available on Maven Central as 2.4.2. "
                        + "Import com.guicedee:guicedee-bom:2.4.2 to align your application dependencies.",
                "Maven Central"));
        layout.add(buildSection(
                "v2.4.2",
                "Reactive runtime refresh & official Swagger Core 3",
                "26 October 2026 — coordinated runtime dependencies, official Swagger integration and the Maven 4 project model.",
                true,
                v242Content));

        var jacksonPatchContent = releaseHighlights();
        jacksonPatchContent.add(featureCard(
                "Cloud startup without Jackson 2",
                "CLOUD=true and explicit JSON console logging use Log4j JSON Template Layout. This removes the missing FilterProvider startup failure without adding Jackson 2.",
                "Startup fix"));
        jacksonPatchContent.add(featureCard(
                "Hazelcast uses managed Jackson 3",
                "Removed the unused embedded Jackson 2 runtime and replaced Hazelcast's old private Jackson 3 core/databind with the shared 3.2.3 modules. Jackson Jr is aligned to the same version.",
                "Packaging fix"));
        jacksonPatchContent.add(featureCard(
                "Console logs reach their destinations",
                "Corrected console level ranges so INFO/DEBUG and WARN/ERROR messages are emitted. Fresh-JVM cloud startup and two-member JSON replication have regression coverage.",
                "Runtime verified"));
        jacksonPatchContent.add(featureCard(
                "Migration scope",
                "The Jackson annotations artifact remains shared with Jackson 3. Optional Azure, Cassandra, CXF OpenAPI, CloudEvents and test tooling still need separate Jackson 2 migrations.",
                "Dependency inventory"));
        layout.add(buildSection(
                "v2.4.1",
                "Cloud logging & Hazelcast JSON fixes",
                "16 October 2026 - maintenance release for Jackson 3 applications and cloud startup.",
                true,
                jacksonPatchContent));

        var refreshContent = releaseHighlights();
        refreshContent.add(featureCard(
                "Reviewed major updates",
                "Spring 7.0.9 follows the Apache CXF 4.2.4 dependency baseline. FastDoubleParser 2.0.1 adds configurable number parsing while retaining the existing parser classes.",
                "Compatibility reviewed"));
        refreshContent.add(featureCard(
                "Stable dependency refresh",
                "Kafka clients 4.4.0, IBM MQ 10.0.1.0, CloudEvents 5.1.0, Keycloak 26.8.1, Hibernate Validator 9.1.5.Final, Byte Buddy 1.18.15 and ASM 9.11.",
                "Minor and patch updates"));
        layout.add(buildSection(
                "v2.4.0",
                "Final dependency refresh",
                "Stable dependency updates for the Java 25 release, with selected major versions checked against their consumers.",
                false,
                refreshContent));

        var classGraphContent = new WaStack<>();
        classGraphContent.setGap(PageSize.Medium);
        var classGraphCards = releaseHighlights();
        classGraphCards.add(featureCard(
                "ClassGraph 6.0.0",
                "The BOM now targets the Java 25+ scanner. Classpath and module sources are enabled explicitly, "
                        + "and hierarchy queries use the new getAll and getDirect APIs.",
                "Dependency upgrade"));
        classGraphCards.add(featureCard(
                "Application-owned class loading",
                "Guiced and JWebMP load discovered classes without initialization through application-owned classloaders. "
                        + "Package configuration continues to read directly declared annotations.",
                "Migration"));
        classGraphCards.add(featureCard(
                "Consumer migration",
                "ClassGraph 6 changes the public metadata API and splits scanning, classpath discovery and the virtual filesystem "
                        + "into separate modules. Rebuild dependent libraries together and follow the upstream porting guide.",
                "Java 25+"));
        classGraphContent.add(classGraphCards);
        var portingGuide =
                new com.jwebmp.webawesome.components.button.WaButton<>("ClassGraph 4.x to 6.x porting guide");
        portingGuide.setAsLink(
                "https://github.com/classgraph/classgraph/wiki/Porting-ClassGraph-4.x-code-to-ClassGraph-6.x",
                "_blank",
                null);
        classGraphContent.add(portingGuide);
        var classGraphSection = buildSection(
                "v2.4.0",
                "ClassGraph 6 migration",
                "14 October 2026 — ClassGraph 6.0.0 and coordinated Java 25 consumer migration.",
                false,
                classGraphContent);
        classGraphSection.setID("v2-4-0-classgraph");
        layout.add(classGraphSection);

        var continuityContent = releaseHighlights();
        continuityContent.add(featureCard(
                "Explicit clustering and lifecycle",
                "Intentional activation, prepared member configuration, shared Vert.x options, owned JCache and ordered shutdown with failed-startup rollback.",
                null));
        continuityContent.add(featureCard(
                "WebSocket continuity",
                "Cross-node raw group broadcast, socket-owner STOMP commands, private replies/storage, bounded slow-client closure and fresh-capability reconnect recovery.",
                null));
        continuityContent.add(featureCard(
                "IntelliJ scaffolding",
                "Separate cache-only and clustered Hazelcast options, TCP node examples, shared-options configurator templates and explicit shutdown ordering.",
                null));
        continuityContent.add(featureCard(
                "Application Builder",
                "Cache-only and Vert.x clustering choices now generate package configuration and node environment examples in Maven and Gradle ZIPs. "
                        + "Website and IntelliJ entry points use GuiceApplication.run to await startup and handle failure.",
                "2.4.0"));
        var continuitySection = buildSection(
                "v2.4.0",
                "Clustering & WebSocket continuity",
                "Explicit cluster configuration, WebSocket recovery and synchronized application scaffolding.",
                false,
                continuityContent);
        continuitySection.setID("v2-4-0-clustering");
        layout.add(continuitySection);

        // v2.3.0 release
        var v230Content = new WaStack<>();
        v230Content.setGap(PageSize.Medium);

        var v230Grid = new WaGrid<>();
        v230Grid.setMinColumnSize("16rem");
        v230Grid.setGap(PageSize.Medium);

        v230Grid.add(featureCard(
                "One synchronized 2.3.0 train",
                "Config, BOMs, parent, runtime modules and shaded services now share version 2.3.0. "
                        + "Consumers can import one BOM version across the complete Guiced stack.",
                "Release alignment"));

        v230Grid.add(featureCard(
                "Keycloak provider API module",
                "The new com.guicedee.modules.services:keycloak-api artifact combines the provider-facing Keycloak 26.7.4 "
                        + "APIs behind the named module org.keycloak.api. Binary Jackson references are relocated to Jackson 3, "
                        + "with qualified opens for model binding. The artifact is compile-only and must not be deployed into Keycloak.",
                "New JPMS service"));

        v230Grid.add(featureCard(
                "Vert.x 5.2.1",
                "The Vert.x runtime dependency chain is aligned on 5.2.1 with Netty 4.2.19.Final, SmallRye Mutiny bindings 4.0.2 and Mutiny 3.3.0. "
                        + "The Guiced BOM imports the Vert.x BOM so applications and IntelliJ-generated projects inherit the same managed versions.",
                "Dependency upgrade"));

        v230Grid.add(featureCard(
                "Stable dependency refresh",
                "Jackson 3.2.3, MongoDB 5.12.0, RabbitMQ 5.36.0, IBM MQ 10.0.0.5, SmallRye Commons 2.21.1, "
                        + "Nimbus JOSE/JWT 10.10, ClassGraph 4.8.196, Byte Buddy 1.18.14 and Joda-Time 2.14.4.",
                "Dependency upgrade"));

        v230Grid.add(featureCard(
                "Cleaner module paths",
                "JPMS descriptors were trimmed to the packages and dependency edges each wrapper actually owns. "
                        + "This removes stale exports, reduces module-path noise and gives consumers clearer transitive dependency management.",
                "JPMS"));

        v230Grid.add(featureCard(
                "Current secure Keycloak baseline",
                "Keycloak 26.7.4 includes the current 26.7 patch fixes. The shaded API build is validated as a named JPMS module "
                        + "against Jackson 3.2.3.",
                "Security maintenance"));

        v230Grid.add(featureCard(
                "Build tool updates",
                "Maven publishing, dependency, install, deploy, resources, enforcer, plugin, flatten, JaCoCo, Sonar and supporting "
                        + "plugins were advanced to their latest stable patch or minor versions.",
                "Build"));

        v230Content.add(v230Grid);
        layout.add(buildSection(
                "v2.3.0",
                "Synchronized platform and Keycloak JPMS API",
                "The coordinated Guiced release with Vert.x 5.2.1, current stable dependencies and the new Keycloak provider API service.",
                true,
                v230Content));

        // v2.2.3 release
        var v223Content = new WaStack<>();
        v223Content.setGap(PageSize.Medium);

        var v223Grid = new WaGrid<>();
        v223Grid.setMinColumnSize("16rem");
        v223Grid.setGap(PageSize.Medium);

        v223Grid.add(featureCard(
                "Config stays one version ahead",
                "The 2.2.3 platform BOM selects com.guicedee.microprofile:config 2.2.4. This includes the "
                        + "source-aware startup diagnostics introduced in 2.2.1 while preserving a deliberate "
                        + "independent patch lane for configuration fixes.",
                "Dependency management"));

        v223Grid.add(featureCard(
                "Hibernate ORM 7.4.7 + Hibernate Reactive 4.5.5",
                "Hibernate ORM, its bytecode enhancer and annotation processor are aligned on 7.4.7.Final, "
                        + "with Hibernate Reactive 4.5.5.Final, Hibernate Models 1.3.1 and Validator 9.1.3.Final. "
                        + "The BOM tracks stable minor and patch releases, with compatibility checked across the stack.",
                "Dependency upgrade"));

        v223Grid.add(featureCard(
                "Platform dependency refresh",
                "Managed versions now include Jackson 3.2.2, Vert.x 5.1.8, Apache CXF 4.2.3, SmallRye "
                        + "Mutiny 3.3.0, Vert.x bindings 4.0.2, SmallRye Config 3.18.3, Micrometer 1.17.1 "
                        + "and RabbitMQ 5.35.0. OpenTelemetry remains on 1.64.0.",
                "Dependency upgrade"));

        v223Grid.add(featureCard(
                "GraphQL Java 26.1",
                "GraphQL Java moves to 26.1 with Java DataLoader 6.0.0. Jackson 3.2.2 is managed through "
                        + "a single BOM, ahead of the older Jackson baseline in the Vert.x dependency chain.",
                "Dependency upgrade"));

        v223Grid.add(featureCard(
                "Runtime libraries and developer tools",
                "The refresh includes ClassGraph 4.8.195, Byte Buddy 1.18.13, Guava 33.7.1-jre, "
                        + "Protobuf 4.36.1, Lombok 1.18.48, Selenium 4.49.0 and SpotBugs 4.10.4.",
                "Dependency upgrade"));

        v223Grid.add(featureCard(
                "MongoDB modules for jlink",
                "Five new shaded JPMS services cover bson, bson-record-codec, mongodb-driver-core, "
                        + "mongodb-driver-reactivestreams and reactor-core. Vert.x MongoDB applications can now "
                        + "include the full driver chain in custom jlink runtime images. The managed versions "
                        + "are MongoDB 5.11.1 and Reactor Core 3.8.7.",
                "New modules"));

        v223Grid.add(featureCard(
                "Build and module-path fixes",
                "The release corrects shaded module descriptors and source/javadoc inputs across PostgreSQL, "
                        + "CloudEvents, RabbitMQ, Swagger, Hibernate, MongoDB, Hazelcast and OpenTelemetry, and makes BOM import "
                        + "precedence deterministic under Maven 4.",
                "Build"));

        v223Grid.add(featureCard(
                "Consistent shaded dependencies",
                "Config, CXF, Ehcache, SCRAM, XML Security and supporting libraries now follow the BOM "
                        + "inside their shaded service modules.",
                "Dependency alignment"));

        v223Grid.add(featureCard(
                "Security maintenance",
                "Managed updates include Bouncy Castle 1.86, netty-tcnative 2.0.84.Final, jose4j 0.9.7, "
                        + "Log4j2 2.26.1 and SLF4J 2.0.19. Dependency updates use stable minor and patch "
                        + "releases; prereleases receive a separate review.",
                "Security"));

        v223Grid.add(featureCard(
                "Telemetry logging stability",
                "OpenTelemetry internal logs are excluded from the telemetry appender before dispatch, "
                        + "preventing recursive logging. Reconfiguration removes and stops previous appenders.",
                "Runtime fix"));

        v223Grid.add(featureCard(
                "Oracle service-name connections",
                "Oracle JDBC service-name URLs now use the explicit //host:port/service format. "
                        + "SID connections retain their host:port:SID format.",
                "Persistence fix"));

        v223Grid.add(featureCard(
                "IBM MQ 10 Jakarta provider",
                "Connection factories select IBM MQ's Jakarta provider explicitly. Messaging integration "
                        + "checks cover transactional consumption, correlation IDs and multiple messages.",
                "Compatibility fix"));

        v223Grid.add(featureCard(
                "Native reactive SQL Server pools",
                "SQL Server pools consistently use Vert.x MSSQLConnectOptions. Pool lifetimes retain "
                        + "their explicit time unit, avoiding integer overflow during pool creation.",
                "Persistence fix"));

        v223Content.add(v223Grid);
        layout.add(buildSection(
                "v2.2.3",
                "Dependency refresh and expanded JPMS coverage",
                "A complete Guiced release train with refreshed runtime dependencies, five new MongoDB "
                        + "service modules and Config 2.2.4 selected by the BOM.",
                true,
                v223Content));

        // v2.2.2 release
        var v222Content = new WaStack<>();
        v222Content.setGap(PageSize.Medium);
        v222Content.add(featureCard(
                "Coordinated platform release",
                "Guiced runtime and shaded service modules use 2.2.2, with Config 2.2.3 selected by the BOM. "
                        + "Includes expanded JPMS service coverage and module-path packaging fixes.",
                "Release history"));
        layout.add(buildSection(
                "v2.2.2",
                "Platform and service modules",
                "The previous coordinated Guiced release.",
                false,
                v222Content));

        // v2.2.1 release
        var v221Content = new WaStack<>();
        v221Content.setGap(PageSize.Medium);

        var v221Grid = new WaGrid<>();
        v221Grid.setMinColumnSize("16rem");
        v221Grid.setGap(PageSize.Medium);

        v221Grid.add(featureCard(
                "Actionable Config startup failures",
                "Malformed Unicode escapes in META-INF/microprofile-config.properties now report the "
                        + "offending resource URL, line, column and source text. Startup no longer stops at SmallRye's "
                        + "context-free Malformed \\uXXXX encoding message.",
                "Bug fix"));

        v221Grid.add(featureCard(
                "Config source validator",
                "The Config module can scan every visible MicroProfile Config properties resource before or "
                        + "outside application startup. It distinguishes valid escaped Windows paths, identifies "
                        + "truncated Unicode escapes and reports UTF-16 byte-order marks with a corrective hint.",
                "Diagnostics"));

        v221Grid.add(featureCard(
                "Scoped patch BOM",
                "guicedee-bom 2.2.1 selects com.guicedee.microprofile:config 2.2.1 while keeping the rest of "
                        + "the Guiced runtime and shaded service modules on the compatible 2.2.0 release train.",
                "Dependency management"));

        v221Content.add(v221Grid);
        layout.add(buildSection(
                "v2.2.1",
                "MicroProfile Config diagnostics",
                "A focused patch that turns opaque properties parsing failures into precise, fixable startup "
                        + "diagnostics and exposes the update through the Guiced BOM.",
                true,
                v221Content));

        // v2.2.0 release
        var v220Content = new WaStack<>();
        v220Content.setGap(PageSize.Medium);

        var v220Grid = new WaGrid<>();
        v220Grid.setMinColumnSize("16rem");
        v220Grid.setGap(PageSize.Medium);

        v220Grid.add(featureCard(
                "Jackson 3 across the board",
                "Migrated the entire platform from Jackson 2 (com.fasterxml.jackson) to Jackson 3 "
                        + "(tools.jackson). The shared DefaultObjectMapper, IJsonRepresentation, REST request/response "
                        + "serialization, event-bus codecs, and all modules now run on Jackson 3.2.1. The stable "
                        + "com.fasterxml.jackson.annotation annotations (2.x, per JSTEP-1) are retained, so "
                        + "@JsonProperty, @JsonInclude, @JsonAutoDetect, @JsonIdentityInfo, and the reference "
                        + "annotations continue to work unchanged. Guiced tracks the latest Jackson 3 release "
                        + "rather than the older LTS pinned by vertx-dependencies: standalone-bom imports the "
                        + "Jackson BOM ahead of the Vert.x depchain, so the whole graph resolves from one Jackson.",
                "Migration · Breaking change"));

        v220Grid.add(featureCard(
                "Vert.x JSON uses our Jackson 3 mapper",
                "Vert.x is now explicitly configured to use the Guiced Jackson 3 ObjectMapper via the "
                        + "io.vertx.core.spi.JsonFactory SPI. All Vert.x JSON — Json.encode/decode, "
                        + "JsonObject.mapTo/mapFrom, and event-bus payloads — flows through the same mapper, "
                        + "avoiding Vert.x's Jackson 2 fallback codec.",
                "Enhancement"));

        v220Grid.add(featureCard(
                "GraphQL instrumentation fix",
                "GraphQL.newGraphQL now combines the VertxFutureAdapter and JsonObjectAdapter through a single "
                        + "ChainedInstrumentation. Previously the second instrumentation() call silently replaced the first, "
                        + "dropping the Vert.x future adapter — now both instrumentations are applied correctly.",
                "Bug fix"));

        v220Grid.add(featureCard(
                "GraphQL dependency hygiene",
                "GraphQL-Java ships a shaded copy of Guava under graphql.com.google.common. The com.graphqljava "
                        + "shade module now strips that embedded copy and rewrites references back to the canonical "
                        + "com.google.common module. This removes duplicate Guava from the module path, tracks centrally "
                        + "managed Guava CVE fixes, and yields a clean JPMS graph (com.graphqljava requires transitive "
                        + "com.google.common).",
                "Enhancement · Security"));

        v220Grid.add(featureCard(
                "Telemetry — 3 new endpoints",
                "The telemetry module now supports 3 new endpoints, with its underlying dependency "
                        + "upgraded to the latest version.",
                "Enhancement · Dependency upgrade"));

        v220Content.add(v220Grid);
        layout.add(buildSection(
                "v2.2.0",
                "Jackson 3 migration",
                "Platform-wide migration to Jackson 3 (tools.jackson) with Vert.x JSON routed through the "
                        + "same mapper, plus GraphQL chained-instrumentation and Guava de-shading fixes.",
                true,
                v220Content));

        // v2.1.0 release
        var v203Content = new WaStack<>();
        v203Content.setGap(PageSize.Medium);

        var v203Grid = new WaGrid<>();
        v203Grid.setMinColumnSize("16rem");
        v203Grid.setGap(PageSize.Medium);

        v203Grid.add(featureCard(
                "Service Discovery",
                "New module: Vert.x Service Resolver integration providing client-side service discovery "
                        + "via Kubernetes endpoints or DNS SRV records. Pluggable IServiceResolverProvider SPI, "
                        + "round-robin load balancing, and environment-driven configuration.",
                "New module"));

        v203Grid.add(featureCard(
                "Runtime Autoconfigure",
                "New module family: cloud runtime detection SPI with providers for Azure Container Apps, "
                        + "AWS ECS/Fargate/Lambda, GCP Cloud Run, DigitalOcean App Platform, and generic Kubernetes. "
                        + "Auto-detects platform, infers service name/port/hostname/region, and fills missing Guiced config. "
                        + "Pairs with service-discovery 'auto' resolver type for zero-config multi-cloud resolution.",
                "New module"));

        v203Grid.add(featureCard(
                "Jackson → 2.21.3",
                "Upgraded Jackson core, databind, and all modules to 2.21.3. Patch-level bug fixes.",
                "Dependency upgrade"));

        v203Grid.add(
                featureCard("JUnit → 6.1.0", "Upgraded JUnit Jupiter and Platform to 6.1.0.", "Dependency upgrade"));

        v203Grid.add(featureCard(
                "Dropwizard Metrics → 4.2.39",
                "Upgraded all Dropwizard Metrics modules to 4.2.39.",
                "Dependency upgrade"));

        v203Grid.add(featureCard(
                "SmallRye Common → 2.18.1", "Upgraded SmallRye Common libraries to 2.18.1.", "Dependency upgrade"));

        v203Grid.add(featureCard(
                "Mutiny → 3.2.1", "Upgraded SmallRye Mutiny reactive library to 3.2.1.", "Dependency upgrade"));

        v203Grid.add(featureCard("Kafka → 4.3.0", "Upgraded Apache Kafka clients to 4.3.0.", "Dependency upgrade"));

        v203Grid.add(featureCard("Selenium → 4.44.0", "Upgraded Selenium WebDriver to 4.44.0.", "Dependency upgrade"));

        v203Grid.add(
                featureCard("Protobuf → 4.35.0", "Upgraded Google Protocol Buffers to 4.35.0.", "Dependency upgrade"));

        v203Grid.add(featureCard(
                "CloudEvents → 4.1.0", "Upgraded CloudEvents API and core to 4.1.0.", "Dependency upgrade"));

        v203Grid.add(featureCard(
                "RabbitMQ Client → 5.31.0", "Upgraded RabbitMQ AMQP client to 5.31.0.", "Dependency upgrade"));

        v203Grid.add(featureCard(
                "Oracle JDBC → 23.26.2.0.0",
                "Upgraded Oracle JDBC driver (ojdbc11) to 23.26.2.0.0.",
                "Dependency upgrade"));

        v203Grid.add(featureCard("IBM MQ → 9.4.5.1", "Upgraded IBM MQ client to 9.4.5.1.", "Dependency upgrade"));

        v203Grid.add(featureCard("Woodstox → 7.2.0", "Upgraded Woodstox XML parser to 7.2.0.", "Dependency upgrade"));

        v203Grid.add(featureCard("ASM → 9.10.1", "Upgraded ASM bytecode library to 9.10.1.", "Dependency upgrade"));

        v203Grid.add(featureCard(
                "JAXB Runtime → 4.0.9", "Upgraded GlassFish JAXB core and runtime to 4.0.9.", "Dependency upgrade"));

        v203Grid.add(featureCard(
                "Other upgrades",
                "OpenPDF 3.0.5, JavaParser 3.28.1, org.json 20260522, Jaxen 2.0.4, "
                        + "Glassfish Faces 4.1.9, context-propagation 1.2.1, saslprep/stringprep 2.3.",
                "Dependency upgrades"));

        v203Content.add(v203Grid);
        layout.add(buildSection(
                "v2.1.0",
                "Dependency update release",
                "Batch update of third-party dependencies — all non-major, stable releases keeping the platform current.",
                true,
                v203Content));

        // v2.0.2 release
        var v202Content = new WaStack<>();
        v202Content.setGap(PageSize.Medium);

        var v202Grid = new WaGrid<>();
        v202Grid.setMinColumnSize("16rem");
        v202Grid.setGap(PageSize.Medium);

        v202Grid.add(featureCard(
                "Log4j2 → 2.26.0",
                "Upgraded Apache Log4j2 to 2.26.0. "
                        + "Resolves CVE-2025-68161 — the Socket Appender in Log4j Core versions 2.0-beta9 through 2.25.2 "
                        + "does not perform TLS hostname verification, allowing man-in-the-middle interception of log traffic.",
                "Security fix · CVE-2025-68161"));

        v202Grid.add(featureCard(
                "checker-qual → 4.1.0",
                "Upgraded Checker Framework qualifier annotations (checker-qual) to 4.1.0. "
                        + "Keeps annotation-processing toolchain current and aligned with Guava and ErrorProne dependencies.",
                "Dependency upgrade"));

        v202Content.add(v202Grid);
        layout.add(buildSection(
                "v2.0.2",
                "Security patch release",
                "Dependency upgrades addressing CVE-2025-68161 (Log4j2 TLS hostname verification) and checker-qual alignment.",
                true,
                v202Content));

        // v2.0.1 release
        var patchContent = new WaStack<>();
        patchContent.setGap(PageSize.Medium);

        var patchGrid = new WaGrid<>();
        patchGrid.setMinColumnSize("16rem");
        patchGrid.setGap(PageSize.Medium);

        patchGrid.add(featureCard(
                "MongoDB support",
                "Native MongoDB integration via Vert.x MongoClient. "
                        + "Extend MongoModule, configure MongoConnectionInfo with connection string or host/port/auth, "
                        + "and inject @Named MongoClient instances. Environment variable driven configuration.",
                "New feature"));

        patchGrid.add(featureCard(
                "Cassandra support",
                "Native Cassandra integration via Vert.x CassandraClient. "
                        + "Extend CassandraModule, configure CassandraConnectionInfo with contact points, keyspace, and auth, "
                        + "and inject @Named CassandraClient instances. Environment variable driven configuration.",
                "New feature"));

        patchGrid.add(featureCard(
                "IntelliJ plugin templates",
                "New file templates for MongoDB Module and Cassandra Module in the IntelliJ plugin, "
                        + "plus Application Builder integration for scaffolding MongoDB and Cassandra projects.",
                "Enhancement"));

        patchGrid.add(featureCard(
                "Testcontainers fix",
                "Fixed org.reactivestreams package split conflict in the Testcontainers shade jar, "
                        + "enabling Testcontainers-based integration tests for MongoDB and Cassandra.",
                "Bug fix"));

        patchGrid.add(featureCard(
                "HTTP Proxy support",
                "Vert.x HttpProxy reverse proxy integration. Extend ProxyModule, configure ProxyConnectionInfo "
                        + "with proxy/origin host and port, interceptors, caching, and WebSocket support. "
                        + "Inject @Named HttpProxy instances.",
                "New feature"));

        patchGrid.add(featureCard(
                "Redis support",
                "Comprehensive Vert.x Redis integration with @RedisOptions annotation-driven config, "
                        + "all 4 modes (Standalone, Sentinel, Cluster, Replication), connection pooling, TLS/SSL, "
                        + "RESP2/RESP3 protocol selection, ${ENV_VAR:default} placeholders, pub/sub, "
                        + "and @Named multi-connection injection. Zero-code setup via annotation or full programmatic control.",
                "New feature"));

        patchGrid.add(featureCard(
                "ConnectionBaseInfoFactory",
                "New factory API for creating database-specific ConnectionBaseInfo implementations. "
                        + "Use ConnectionBaseInfoFactory.createConnectionBaseInfo(\"postgresql\") instead of "
                        + "instantiating DB-specific classes directly. Supports postgresql, mysql, sqlserver, oracle, and db2.",
                "Enhancement"));

        patchGrid.add(featureCard(
                "Updated persistence examples",
                "All persistence examples (Basic, DB2, MySQL, MSSQL, Oracle) updated to use "
                        + "ConnectionBaseInfoFactory instead of DB-specific ConnectionBaseInfo subclasses. "
                        + "IntelliJ plugin persistence template updated with DATABASE_TYPE variable.",
                "Enhancement"));

        patchContent.add(patchGrid);
        layout.add(buildSection(
                "v2.0.1",
                "Patch release",
                "MongoDB, Cassandra, HTTP Proxy, Redis support, ConnectionBaseInfoFactory, IntelliJ plugin enhancements, and Testcontainers fixes.",
                false,
                patchContent));

        // What's new in 2.0
        var whatsNewContent = new WaStack<>();
        whatsNewContent.setGap(PageSize.Medium);

        var newGrid = new WaGrid<>();
        newGrid.setMinColumnSize("16rem");
        newGrid.setGap(PageSize.Medium);

        newGrid.add(featureCard(
                "Vert.x 5 migration",
                "Complete migration from Vert.x 4 to Vert.x 5 across all modules. "
                        + "New event loop model, improved WebSocket support, and reactive SQL clients.",
                "Breaking change from 1.x"));

        newGrid.add(featureCard(
                "JDK 25 baseline",
                "All modules compile with --release 25. "
                        + "Takes advantage of sealed classes, pattern matching, and virtual threads.",
                "Minimum JDK 25 required"));

        newGrid.add(featureCard(
                "MicroProfile Fault Tolerance",
                "New module implementing @Retry, @CircuitBreaker, @Timeout, @Bulkhead, @Fallback "
                        + "through Guice AOP interception.",
                "New module"));

        newGrid.add(featureCard(
                "OpenTelemetry integration",
                "New telemetry module with @Trace, @SpanAttribute, OTLP export, " + "and Uni-aware span completion.",
                "New module"));

        newGrid.add(featureCard(
                "REST Client",
                "Annotation-driven REST client with @Endpoint, typed RestClient<Send, Receive>, "
                        + "and reactive Uni responses.",
                "New module"));

        whatsNewContent.add(newGrid);
        layout.add(buildSection(
                "What's new",
                "Major changes in 2.0",
                "The 2.0 release is a significant evolution with new modules and platform upgrades.",
                false,
                whatsNewContent));

        // Roadmap
        var roadmapContent = new WaStack<>();
        roadmapContent.setGap(PageSize.Medium);

        var roadmapGrid = new WaGrid<>();
        roadmapGrid.setMinColumnSize("16rem");
        roadmapGrid.setGap(PageSize.Medium);

        roadmapGrid.add(featureCard(
                "Expanded DB support",
                "CockroachDB and ClickHouse service modules with dedicated connection info and module patterns.",
                "Planned"));

        roadmapGrid.add(featureCard(
                "Enhanced CallScope",
                "Richer call-scope propagation across async boundaries — automatic context "
                        + "carry through Uni chains, event bus messages, and worker verticles.",
                "In progress"));

        roadmapGrid.add(featureCard(
                "AI sanity checks",
                "Automated AI-driven analysis of module configurations, dependency graphs, "
                        + "and module-info declarations to catch misconfigurations before startup.",
                "Planned"));

        roadmapGrid.add(featureCard(
                "Version maintenance automation",
                "AI-assisted dependency upgrades, CVE scanning, and compatibility verification "
                        + "across the entire BOM with automated PR generation.",
                "Planned"));

        roadmapContent.add(roadmapGrid);

        var ctas = new WaCluster<>();
        ctas.setGap(PageSize.Small);
        ctas.add(buildCta("View on GitHub", "github", Variant.Neutral, Appearance.Outlined));
        ctas.add(buildCta("Get started", "getting-started", Variant.Brand, Appearance.Outlined));
        roadmapContent.add(ctas);

        layout.add(buildSection(
                "Roadmap",
                "What's coming next",
                "Planned features and capabilities for future releases.",
                true,
                roadmapContent));
    }
}
