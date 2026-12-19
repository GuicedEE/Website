package com.guicedee.website.pages;

import com.guicedee.website.builder.KotlinBuilderSupport;
import com.guicedee.website.builder.ProjectRepositories;
import com.guicedee.website.App;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.components.NgIf;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Link;
import com.jwebmp.webawesome.components.PageSize;

import java.util.ArrayList;
import java.util.List;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.card.WaCard;

@NgComponent("guicedee-getting-started")
@NgRoutable(path = "getting-started")
@NgImportReference(value = "inject", reference = "@angular/core")
@NgComponentReference(App.class)
@TsDependency(value = "jszip", version = "^3.10.1")
@NgImportReference(value = "JSZip", reference = "jszip", wrapValueInBraces = false)
public class GettingStartedPage extends WebsitePage<GettingStartedPage> implements INgComponent<GettingStartedPage> {
    public GettingStartedPage() {
        buildGettingStartedPage();
    }

    @Override
    public List<String> fields() {
        var fields = new ArrayList<>(super.fields());
        fields.add("private marketplaceAsideCleanup?: () => void;");
        fields.add(ProjectFilesDialog.previewFields());
        return fields;
    }

    @Override
    public List<String> methods() {
        var methods = new ArrayList<>(super.methods());
        methods.add(ProjectFilesDialog.previewMethods());
        methods.add("""
                openHelloExample() {
                    const read = (id: string) => {
                        const sample = document.querySelector<HTMLElement & {code: string, fullSource?: () => string}>('#' + id + ' wa-code-highlighter');
                        return sample?.fullSource?.() ?? sample?.code ?? '';
                    };
                    const build = this.app.useGradle() ? 'build.gradle.kts' : 'pom.xml';
                    const language = this.app.useKotlin() ? 'kotlin' : 'java';
                    const extension = this.app.useKotlin() ? '.kt' : '.java';
                    const folder = 'src/main/' + language + '/com/example/hello';
                    const zip = new JSZip();
                    const name = 'hello-guicedee';
                    const project = zip.folder(name)!;
                    project.file(build, read('step-1'));
                    project.file('src/main/java/module-info.java', read('step-2'));
                    project.file(folder + '/Boot' + extension, read('step-3'));
                    project.file(folder + '/HelloResource' + extension, read('step-4'));
                    return this.openProjectFiles(zip, name);
                }
                """);
        methods.add("""
                selectBuildTool(gradle: boolean) {
                    this.app.useGradle.set(gradle);
                    localStorage.setItem('guicedee-build-tool', gradle ? 'gradle' : 'maven');
                }
                """);
        return methods;
    }

    @Override
    public List<String> afterViewInit() {
        var a = new ArrayList<>(super.afterViewInit());
        a.add("""
                (() => {
                    this.marketplaceAsideCleanup?.();
                    const home = document.querySelector('guicedee-getting-started .getting-started-widget-home');
                    const widget = home?.querySelector('.getting-started-marketplace-widget');
                    const aside = document.querySelector('wa-page > [slot="aside"]');
                    if (home && widget && aside) {
                        const place = () => (window.innerWidth >= 1100 ? aside : home).appendChild(widget);
                        window.addEventListener('resize', place);
                        place();
                        this.marketplaceAsideCleanup = () => {
                            window.removeEventListener('resize', place);
                            home.appendChild(widget);
                        };
                    }
                })();
                """);
        a.add("""
                const script = document.createElement('script');
                script.src = 'https://plugins.jetbrains.com/assets/scripts/mp-widget.js';
                script.onload = () => {
                    (window as any).MarketplaceWidget?.setupMarketplaceWidget('card', 31112, '#jetbrains-plugin-widget');
                };
                document.body.appendChild(script);""");
        return a;
    }

    @Override
    public List<String> onDestroy() {
        var lifecycle = new ArrayList<>(super.onDestroy());
        lifecycle.add("this.marketplaceAsideCleanup?.();");
        lifecycle.add(ProjectFilesDialog.CLEANUP);
        return lifecycle;
    }

    private void buildGettingStartedPage() {
        var layout = new WaStack<>();
        layout.setGap(PageSize.ExtraLarge);
        getMain().add(layout);

        layout.add(buildIntro());
        layout.addClass("chapter-guide");
        addChapters(layout,
                new Topic("IntelliJ plugin", buildQuickestStart()),
                new Topic("Prerequisites", buildPrerequisites()),
                new Topic("Step 1: Create the project", buildStep1Project()),
                new Topic("Step 2: Module descriptor", buildStep2ModuleInfo()),
                new Topic("Step 3: Bootstrap", buildStep3Bootstrap()),
                new Topic("Step 4: REST endpoint", buildStep4Endpoint()),
                new Topic("Step 5: Run it", buildStep5Run()),
                new Topic("What just happened?", buildWhatsHappening()),
                new Topic("Next steps", buildNextSteps()));
        layout.add(buildStarterLinks());
        add(new ProjectFilesDialog("hello-world-files-dialog",
                "Hello World · {{ app.useKotlin() ? 'Kotlin' : 'Java' }} · {{ app.useGradle() ? 'Gradle' : 'Maven' }}"));
    }

    // ── Intro ─────────────────────────────────────────

    private WaCard<?> buildIntro() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(headingText("h1", "xl", "Hello World with Guiced"));

        var intro = bodyText(
                "Get a reactive REST endpoint running in under 5 minutes. "
                        + "The quickest way is to use the IntelliJ plugin — or follow the manual steps starting with Prerequisites. "
                        + "Write your first endpoint in Java or Kotlin. Choose your language and build tool in the header.",
                "l");
        intro.setWaColorText("quiet");
        content.add(intro);

        var tags = new WaCluster<>();
        tags.setGap(PageSize.Small);
        tags.add(buildTag("5 minutes", Variant.Brand));
        tags.add(buildTag("Zero XML", Variant.Warning));
        var helloButton = new WaButton<>("Browse Project", Variant.Brand);
        helloButton.setAppearance(Appearance.Filled);
        helloButton.setSize(com.jwebmp.webawesome.components.Size.Small);
        helloButton.addAttribute("(click)", "openHelloExample()");
        helloButton.addAttribute("aria-label", "Browse Project files for Hello World");
        tags.add(helloButton);
        content.add(tags);

        var card = new WaCard<>();
        card.setAppearance(Appearance.Filled);
        card.addClass("page-intro-banner");
        card.add(content);
        return card;
    }

    // ── Quickest Start: IntelliJ Plugin ─────────────────

    private DivSimple<?> buildStarterLinks() {
        var home = new DivSimple<>();
        home.addClass("getting-started-widget-home");
        var links = new WaStack<>();
        links.addClass("getting-started-marketplace-widget");
        links.setGap(PageSize.Medium);
        var widget = new DivSimple<>();
        widget.setID("jetbrains-plugin-widget");
        widget.addStyle("display:flex;justify-content:center");
        links.add(widget);
        links.add(buildCta("App Builder", "/builder", Variant.Brand, Appearance.Outlined));
        home.add(links);
        return home;
    }

    private WaStack<?> buildQuickestStart() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var desc = bodyTextHtml(
                "The fastest way to get a Guiced project running is to install the " + brandCode("Guiced")
                        + " IntelliJ IDEA plugin. It creates a fully configured project — " + brandCode("pom.xml")
                        + ", " + brandCode("module-info.java") + ", bootstrap class, and REST endpoint — "
                        + "in a single wizard. No manual setup required.",
                "m");
        desc.setWaColorText("quiet");
        content.add(desc);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(featureCardHtml(
                "1. Install the plugin",
                "Open <strong>Settings → Plugins → Marketplace</strong> and search for " + brandCode("Guiced")
                        + ", or install directly from the <a href=\"https://plugins.jetbrains.com/plugin/com.guicedee.intellij.GEEIntelliJPlugin\" "
                        + "target=\"_blank\" style=\"color:var(--wa-color-brand)\">JetBrains Marketplace</a>.",
                null));

        grid.add(featureCard(
                "2. New Project → Guiced",
                "Use File → New Project and select the Guiced template. "
                        + "Pick your modules (REST, Persistence, WebSockets, etc.) and the wizard generates everything.",
                null));

        grid.add(featureCard(
                "3. Run",
                "Click the green play button next to your Boot class. "
                        + "Your REST endpoints are live at localhost:8080.",
                null));

        content.add(grid);

        var tags = new WaCluster<>();
        tags.setGap(PageSize.Small);
        tags.add(buildTag("30 seconds", Variant.Brand));
        tags.add(buildTag("Zero manual setup", Variant.Success));
        tags.add(buildTag("IntelliJ 2025+", Variant.Neutral));
        content.add(tags);

        return buildSection(
                "Quickest Start",
                "IntelliJ Plugin",
                "30 seconds to a running project — zero manual setup.",
                true,
                content);
    }

    // ── Prerequisites ─────────────────────────────────

    private WaStack<?> buildPrerequisites() {
        var content = new WaStack<>();
        content.setGap(PageSize.Small);

        // Maven prerequisites
        var mavenPrereqs = new NgIf("!app.useGradle()");

        var mavenGrid = new WaGrid<>();
        mavenGrid.setMinColumnSize("14rem");
        mavenGrid.setGap(PageSize.Small);
        mavenGrid.add(featureCard("JDK 25+", "Download from adoptium.net or use SDKMAN.", "Required"));
        mavenGrid.add(buildToolCard(
                "Maven 3.9+ / 4+", "Any modern Maven version works. Guiced itself is built with Maven 4.", true));
        mavenGrid.add(featureCard("Your IDE", "IntelliJ IDEA, VS Code, or Eclipse — all work.", "Recommended"));
        mavenPrereqs.add(mavenGrid);
        content.add(mavenPrereqs);

        // Gradle prerequisites
        var gradlePrereqs = new NgIf("app.useGradle()");

        var gradleGrid = new WaGrid<>();
        gradleGrid.setMinColumnSize("14rem");
        gradleGrid.setGap(PageSize.Small);
        gradleGrid.add(featureCard("JDK 25+", "Download from adoptium.net or use SDKMAN.", "Required"));
        gradleGrid.add(buildToolCard("Gradle 8.6+", "Any modern Gradle version with JPMS support.", false));
        gradleGrid.add(featureCard("Your IDE", "IntelliJ IDEA, VS Code, or Eclipse — all work.", "Recommended"));
        gradlePrereqs.add(gradleGrid);
        content.add(gradlePrereqs);

        return buildSection(
                "Prerequisites", "What you need", "Guiced targets the latest Java and tooling.", false, content);
    }

    private WaCard<?> buildToolCard(String title, String description, boolean switchToGradle) {
        var card = featureCard(title, description, null);
        var footer = new DivSimple<>();
        footer.addAttribute("slot", "footer");
        footer.addClass("build-tool-card-footer");
        var required = captionText("Required");
        required.setWaColorText("quiet");
        footer.add(required);
        var change = new WaButton<>(switchToGradle ? "Use Gradle" : "Use Maven", Variant.Brand);
        change.setAppearance(Appearance.Plain);
        change.setSize(com.jwebmp.webawesome.components.Size.Small);
        change.addAttribute("(click)", "selectBuildTool(" + switchToGradle + ")");
        footer.add(change);
        card.add(footer);
        return card;
    }

    // ── Step 1: Create the project ────────────────────

    private WaStack<?> buildStep1Project() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var desc = bodyText(
                "Start with the Guiced BOM and REST module. Selecting Kotlin adds the compiler plugin and Guiced Kotlin support.",
                "m");
        desc.setWaColorText("quiet");
        content.add(desc);

        String mavenTemplate = """
                        <?xml version="1.0" encoding="UTF-8"?>
                        <project xmlns="http://maven.apache.org/POM/4.0.0"
                                 xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
                                 xsi:schemaLocation="http://maven.apache.org/POM/4.0.0
                                 http://maven.apache.org/xsd/maven-4.0.0.xsd">
                            <modelVersion>4.0.0</modelVersion>

                            <groupId>com.example</groupId>
                            <artifactId>hello-guicedee</artifactId>
                            <version>1.0.0-SNAPSHOT</version>

                            <properties>
                                <maven.compiler.release>25</maven.compiler.release>
                                <guiced.version>2.7.0</guiced.version>
                            </properties>

                            <dependencyManagement>
                                <dependencies>
                                    <dependency>
                                        <groupId>com.guicedee</groupId>
                                        <artifactId>bom</artifactId>
                                        <version>${guiced.version}</version>
                                        <type>pom</type>
                                        <scope>import</scope>
                                    </dependency>
                                </dependencies>
                            </dependencyManagement>

                            <dependencies>
                                <dependency>
                                    <groupId>com.guicedee</groupId>
                                    <artifactId>rest</artifactId>
                                </dependency>
                        %s    </dependencies>
                        %s</project>""";
        String gradleTemplate = """
                        // build.gradle.kts
                        plugins {
                            %s
                        }

                        group = "com.example"
                        version = "1.0.0-SNAPSHOT"

                        @GRADLE_REPOSITORIES@

                        java {
                            toolchain {
                                languageVersion.set(JavaLanguageVersion.of(25))
                            }
                        }

                        dependencies {
                            implementation(platform("com.guicedee:bom:2.7.0"))
                            implementation("com.guicedee:rest")%s
                        }

                        tasks.jar {
                            archiveFileName.set("hello-guicedee-1.0.0-SNAPSHOT.jar")
                        }

                        tasks.register<Copy>("copyRuntimeDependencies") {
                            from(configurations.runtimeClasspath)
                            into(layout.buildDirectory.dir("runtime-libs"))
                        }""".replace("@GRADLE_REPOSITORIES@", ProjectRepositories.GRADLE.stripTrailing());
        String maven = mavenTemplate.formatted("", "");
        String kotlinMaven = mavenTemplate.formatted("""
                        <dependency>
                            <groupId>com.guicedee</groupId>
                            <artifactId>kotlin</artifactId>
                            <version>${guiced.version}</version>
                        </dependency>
                """, "    <build>\n        <plugins>\n"
                + KotlinBuilderSupport.template("maven-plugins.xml.txt").indent(12)
                + "        </plugins>\n    </build>\n");
        String gradle = gradleTemplate.formatted("java", "");
        String kotlinGradle = gradleTemplate.formatted("kotlin(\"jvm\") version \"2.4.21\"",
                "\n    implementation(\"com.guicedee:kotlin:2.7.0\")")
                + "\n\n" + KotlinBuilderSupport.template("gradle-tasks.txt").split("tasks.test", 2)[0]
                        .replace("@MODULE@", "hello.guicedee").stripTrailing();
        content.add(languageChoice("Project build file",
                buildToolSamples(maven, gradle, "xml", "kotlin"),
                buildToolSamples(kotlinMaven, kotlinGradle, "xml", "kotlin")));

        var tip = pageDetails("What does the REST module include?");
        tip.add("The rest module transitively brings in inject (" + brandCode("Guice") + " + " + brandCode("ClassGraph")
                + ") and web (" + brandCode("Vert.x") + " HTTP server). "
                + "The BOM aligns all versions. You only declare what you directly use.");
        content.add(tip);

        return buildSection(
                "Step 1", "Create the project", "Use the Guiced BOM to align your dependencies.", true, content);
    }

    // ── Step 2: Module descriptor ─────────────────────

    private WaStack<?> buildStep2ModuleInfo() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var desc = bodyTextHtml(
                "Guiced uses the Java Platform Module System. Create a " + brandCode("module-info.java")
                        + " that opens your package for injection.",
                "m");
        desc.setWaColorText("quiet");
        content.add(desc);

        String descriptor = """
                        module hello.guicedee {
                            requires transitive com.guicedee.rest;
                            requires com.guicedee.guicedinjection;
                            opens com.example.hello to com.google.guice, com.guicedee.rest;
                        }""";
        String title = "src/main/java/module-info.java";
        content.add(moduleExample(title, descriptor));

        var explain = bodyTextHtml(
                "The module descriptor reads the REST and injection modules. " + brandCode("opens") + " lets "
                        + brandCode("Guice") + " inject your classes and the REST module invoke your endpoint methods.",
                "s");
        explain.setWaColorText("quiet");
        content.add(explain);

        return buildSection(
                "Step 2",
                "Create the module descriptor",
                "Explicit, safe, and JLink-ready.",
                false,
                content);
    }

    // ── Step 3: Bootstrap ─────────────────────────────

    private WaStack<?> buildStep3Bootstrap() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(sourceExample("Boot.java", """
                        package com.example.hello;

                        import com.guicedee.client.IGuiceContext;
                        import com.guicedee.guicedinjection.GuiceApplication;

                        public class Boot {
                            public static void main(String[] args) {
                                GuiceApplication.run(() -> {
                                    IGuiceContext.registerModule("hello.guicedee");
                                });
                            }
                        }""", """
                        package com.example.hello

                        import com.guicedee.client.IGuiceContext
                        import com.guicedee.guicedinjection.GuiceApplication

                        object Boot {
                            @JvmStatic
                            fun main(args: Array<String>) {
                                GuiceApplication.run {
                                    IGuiceContext.registerModule("hello.guicedee")
                                }
                            }
                        }"""));

        var explain = bodyTextHtml(
                "Call " + brandCode("GuiceApplication.run(Runnable)") + " and register the module name from "
                        + brandCode("module-info.java")
                        + " in its preparation callback. " + "Guiced discovers your classes, creates the "
                        + brandCode("Guice") + " injector, starts the " + brandCode("Vert.x") + " HTTP server, "
                        + "and registers your REST routes — all automatically. The call returns after asynchronous startup completes. "
                        + "Failed startup triggers cleanup and exits the process unsuccessfully. Use this runner in your application's main entry point.",
                "m");
        explain.setWaColorText("quiet");
        content.add(explain);

        return buildSection("Step 3", "Write the bootstrap", "Two lines. Everything else is automatic.", true, content);
    }

    // ── Step 4: REST endpoint ─────────────────────────

    private WaStack<?> buildStep4Endpoint() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(sourceExample("HelloResource.java", """
                        package com.example.hello;

                        import jakarta.ws.rs.GET;
                        import jakarta.ws.rs.Path;
                        import jakarta.ws.rs.PathParam;
                        import jakarta.ws.rs.Produces;
                        import jakarta.ws.rs.core.MediaType;

                        @Path("/hello")
                        public class HelloResource {

                            @GET
                            @Produces(MediaType.TEXT_PLAIN)
                            public String hello() {
                                return "Hello, Guiced!";
                            }

                            @GET
                            @Path("/{name}")
                            @Produces(MediaType.TEXT_PLAIN)
                            public String greet(@PathParam("name") String name) {
                                return "Hello, " + name + "!";
                            }
                        }""", """
                        package com.example.hello

                        import jakarta.ws.rs.GET
                        import jakarta.ws.rs.Path
                        import jakarta.ws.rs.PathParam
                        import jakarta.ws.rs.Produces
                        import jakarta.ws.rs.core.MediaType

                        @Path("/hello")
                        class HelloResource {

                            @GET
                            @Produces(MediaType.TEXT_PLAIN)
                            fun hello(): String {
                                return "Hello, Guiced!"
                            }

                            @GET
                            @Path("/{name}")
                            @Produces(MediaType.TEXT_PLAIN)
                            fun greet(@PathParam("name") name: String): String {
                                return "Hello, " + name + "!"
                            }
                        }"""));

        var explain = bodyTextHtml(
                "Place the bootstrap and resource in com/example/hello under src/main/java or src/main/kotlin. Use standard Jakarta REST annotations. " + brandCode("ClassGraph") + " finds this class at startup, "
                        + "the REST module maps it to " + brandCode("Vert.x")
                        + " routes, and it's live. No registration code.",
                "m");
        explain.setWaColorText("quiet");
        content.add(explain);

        return buildSection(
                "Step 4", "Write a REST endpoint", "Standard @Path, @GET — nothing proprietary.", false, content);
    }

    // ── Step 5: Run it ────────────────────────────────

    private WaStack<?> buildStep5Run() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var commands = pageDetails("Build and run");
        commands.addClass("code-details");
        commands.add(buildToolSamples("""
                        mvn clean package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/dependency
                        java --module-path "target/hello-guicedee-1.0.0-SNAPSHOT.jar:target/dependency" \\
                             --module hello.guicedee/com.example.hello.Boot""", """
                        gradle clean build copyRuntimeDependencies
                        java --module-path "build/libs/hello-guicedee-1.0.0-SNAPSHOT.jar:build/runtime-libs" \\
                             --module hello.guicedee/com.example.hello.Boot""", "bash", "bash"));
        content.add(commands);

        content.add(bodyText(
                "The module path includes the application JAR and its runtime dependencies. On Windows, replace the colon between the two paths with a semicolon; run the command on one line in PowerShell.",
                "s"));

        content.add(codeBlockWithTitle("Test it", """
                        curl http://localhost:8080/hello
                        # => Hello, Guiced!

                        curl http://localhost:8080/hello/World
                        # => Hello, World!""", "bash"));

        var congrats = bodyTextHtml(
                "That's it. A reactive REST service running on " + brandCode("Vert.x 5") + ", " + "with "
                        + brandCode("Guice") + " DI, JPMS modules, and zero configuration files. "
                        + "The four files are the build script, module descriptor, bootstrap and REST resource.",
                "m");
        content.add(congrats);

        return buildSection("Step 5", "Run it", "Build, run, test. Your Hello World is live.", true, content);
    }

    // ── What just happened? ───────────────────────────

    private WaStack<?> buildWhatsHappening() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var desc = bodyTextHtml(
                "When you called " + brandCode("GuiceApplication.run(Runnable)") + ", Guiced executed this lifecycle:",
                "m");
        desc.setWaColorText("quiet");
        content.add(desc);

        content.add(mermaidDiagramWithTitle("Guiced Bootstrap Lifecycle", """
                        graph LR
                            subgraph Discovery
                                A["🚀 Start"] --> B["🔍 Scan"]
                                B --> C["📦 Found @Path"]
                                B --> D["⚙️ Load SPI"]
                            end
                            subgraph Wiring
                                C --> E["💉 Injector"]
                                D --> E
                            end
                            subgraph Serving
                                E --> F["🌐 Vert.x"]
                                F --> G["🔗 Routes"]
                                G --> H["✅ Ready"]
                            end

                            style Discovery fill:#29202a,stroke:#a94f78,color:#f5edf2
                            style Wiring fill:#202434,stroke:#777bc1,color:#f1f1f8
                            style Serving fill:#192b27,stroke:#459e85,color:#eaf7f2"""));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("14rem");
        grid.setGap(PageSize.Small);

        grid.add(featureCardHtml(
                "No Application class",
                "No framework-specific base class to extend. Just a " + brandCode("main()") + " method.",
                null));

        grid.add(featureCardHtml(
                "No registration code",
                "Routes are discovered from " + brandCode("@Path") + " annotations. No manual route wiring.",
                null));

        grid.add(featureCardHtml(
                "No XML / YAML",
                "No " + brandCode("web.xml") + ", no " + brandCode("application.yml") + ", no " + brandCode("beans.xml")
                        + ". Configuration is code + env vars.",
                null));

        /*
                grid.add(featureCardHtml("JPMS Level 3",
                        "Real " + brandCode("module-info.java") + " with explicit " + brandCode("requires") + "/" + brandCode("opens") + ". JLink-ready from day one.",
                        null));
        */

        content.add(grid);

        return buildSection(
                "What just happened?",
                "Zero-magic bootstrapping",
                "Everything is discovered through ClassGraph scanning and SPI — no reflection hacks.",
                false,
                content);
    }

    // ── Next steps ────────────────────────────────────

    private WaStack<?> buildNextSteps() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var desc = bodyText("Now that you have a running Hello World, explore what Guiced can really do.", "m");
        desc.setWaColorText("quiet");
        content.add(desc);

        var grid = new WaGrid<>();
        grid.setMinColumnSize("16rem");
        grid.setGap(PageSize.Medium);

        grid.add(nextStepLink(
                featureCard(
                        "End-to-end guide",
                        "Build a real-world microservice with security, persistence, "
                                + "REST clients, CORS, cloud logging, and JLink deployment.",
                        "/guides/end-to-end"),
                "/guides/end-to-end"));

        grid.add(nextStepLink(
                featureCardHtml(
                        "REST services",
                        "Full JAX-RS adapter — CORS, security, reactive returns, " + "exception mapping, and "
                                + brandCode("RestInterceptor") + " SPI.",
                        "/guides/end-to-end#rest-endpoints"),
                "/guides/end-to-end#rest-endpoints"));

        grid.add(nextStepLink(
                featureCardHtml(
                        "REST client",
                        brandCode("@Endpoint") + " annotation, typed " + brandCode("RestClient&lt;S,R&gt;")
                                + ", path parameters, " + "Bearer/Basic/ApiKey auth, env-var secrets.",
                        "/guides/end-to-end#rest-client"),
                "/guides/end-to-end#rest-client"));

        grid.add(nextStepLink(
                featureCardHtml(
                        "Persistence",
                        brandCode("Hibernate Reactive 5.1 CR3 and ORM 8 CR2") + " with " + brandCode("Mutiny")
                                + ". Multi-database, " + "env-var driven, fully managed by " + brandCode("Guice") + ".",
                        "/guides/end-to-end#persistence"),
                "/guides/end-to-end#persistence"));

        grid.add(nextStepLink(
                featureCardHtml(
                        "Security",
                        brandCode("@RolesAllowed") + ", " + brandCode("@PermitAll") + ", pluggable "
                                + brandCode("Vert.x") + " auth handlers, " + "HTTPS/TLS, call-scoped isolation.",
                        "/guides/end-to-end#security"),
                "/guides/end-to-end#security"));

        grid.add(nextStepLink(
                featureCardHtml(
                        "Cloud & deployment",
                        brandCode("CLOUD=true") + " for JSON logging, JLink custom runtimes, "
                                + "distroless Docker, ~300 ms cold start.",
                        "/guides/end-to-end#jlink-deployment"),
                "/guides/end-to-end#jlink-deployment"));

        grid.add(nextStepLink(
                featureCardHtml(
                        "Verticles & SPI",
                        brandCode("@Verticle") + " isolation, 3 server SPI hooks, " + "per-pool threading, "
                                + brandCode("VertxRouterConfigurator") + ".",
                        "/guides/end-to-end#verticle-isolation"),
                "/guides/end-to-end#verticle-isolation"));

        grid.add(nextStepLink(
                featureCard(
                        "Deploy WebAssembly",
                        "Build and serve a Java browser example or run a Guice command on Wasmtime. Follow each step and check the expected output.",
                        "/platform/webassembly-deployment"),
                "/platform/webassembly-deployment"));

        grid.add(nextStepLink(
                featureCard(
                        "All modules",
                        "Health, Metrics, Telemetry, Config, WebSockets, RabbitMQ, "
                                + "Kafka, IBM MQ, OpenAPI, Swagger UI, Fault Tolerance, and more.",
                        "/modules"),
                "/modules"));

        content.add(grid);

        var ctas = new WaCluster<>();
        ctas.setGap(PageSize.Small);
        ctas.add(buildCta("End-to-end guide", "guides/end-to-end", Variant.Brand, Appearance.Outlined));
        ctas.add(buildCta("Explore capabilities", "capabilities", Variant.Neutral, Appearance.Outlined));
        ctas.add(buildCta("Open the app builder", "builder", Variant.Neutral, Appearance.Outlined));
        ctas.add(browseExamplesButton());
        content.add(ctas);

        return buildSection(
                "What's next?",
                "Go deeper",
                "Hello World was just the beginning. Each module has its own dedicated guide.",
                true,
                content);
    }

    private Link<?> nextStepLink(WaCard<?> card, String destination) {
        var link = new Link<>(destination);
        var route = destination.split("#", 2);
        link.addAttribute("routerLink", route[0]);
        if (route.length == 2) {
            link.addAttribute("fragment", route[1]);
        }
        link.addClass("next-step-card-link");
        link.add(card);
        return link;
    }
}
