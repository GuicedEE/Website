package com.guicedee.website.pages;

import com.guicedee.website.builder.ProjectRepositories;
import com.guicedee.website.App;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.components.NgIf;
import com.jwebmp.core.base.angular.components.NgFor;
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
import com.jwebmp.webawesome.components.details.WaDetails;
import com.jwebmp.webawesome.components.dialog.WaDialog;

@NgComponent("guicedee-getting-started")
@NgRoutable(path = "getting-started")
@NgImportReference(value = "inject", reference = "@angular/core")
@NgComponentReference(App.class)
public class GettingStartedPage extends WebsitePage<GettingStartedPage> implements INgComponent<GettingStartedPage> {
    public GettingStartedPage() {
        buildGettingStartedPage();
    }

    @Override
    public List<String> fields() {
        var fields = new ArrayList<>(super.fields());
        fields.add("private marketplaceAsideCleanup?: () => void;");
        fields.add(
                "helloDialogOpen = false; helloSelected = ''; helloContent = ''; helloFiles: Array<{name: string; path: string; depth: number; directory: boolean; content: string}> = [];");
        return fields;
    }

    @Override
    public List<String> methods() {
        var methods = new ArrayList<>(super.methods());
        methods.add("""
                openHelloExample() {
                    const read = (id: string) => document.querySelector('#' + id + ' pre code')?.textContent || '';
                    const build = this.app.useGradle() ? 'build.gradle.kts' : 'pom.xml';
                    this.helloFiles = [
                        {name: build, path: build, depth: 0, directory: false, content: read('step-1')},
                        {name: 'src/main/java', path: 'src/main/java', depth: 0, directory: true, content: ''},
                        {name: 'module-info.java', path: 'src/main/java/module-info.java', depth: 1, directory: false, content: read('step-2')},
                        {name: 'com/example/hello', path: 'src/main/java/com/example/hello', depth: 1, directory: true, content: ''},
                        {name: 'Boot.java', path: 'src/main/java/com/example/hello/Boot.java', depth: 2, directory: false, content: read('step-3')},
                        {name: 'HelloResource.java', path: 'src/main/java/com/example/hello/HelloResource.java', depth: 2, directory: false, content: read('step-4')}
                    ];
                    this.selectHelloFile(this.helloFiles[0]);
                    this.helloDialogOpen = true;
                }
                selectHelloFile(file: {path: string; content: string}) {
                    this.helloSelected = file.path;
                    this.helloContent = file.content;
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
                    const widget = home?.querySelector('#jetbrains-plugin-widget');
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
        return lifecycle;
    }

    private void buildGettingStartedPage() {
        var layout = new WaStack<>();
        layout.setGap(PageSize.ExtraLarge);
        getMain().add(layout);

        layout.add(buildIntro());
        layout.add(buildQuickestStart());
        layout.add(buildPrerequisites());
        layout.add(buildStep1Project());
        layout.add(buildStep2ModuleInfo());
        layout.add(buildStep3Bootstrap());
        layout.add(buildStep4Endpoint());
        layout.add(buildStep5Run());
        layout.add(buildWhatsHappening());
        layout.add(buildNextSteps());
        add(buildHelloDialog());
    }

    // ── Intro ─────────────────────────────────────────

    private WaCard<?> buildIntro() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(headingText("h1", "xl", "Hello World with Guiced"));

        var intro = bodyText(
                "Get a reactive REST endpoint running in under 5 minutes. "
                        + "The quickest way is to use the IntelliJ plugin — or follow the manual steps below. "
                        + "Either way: one endpoint, zero XML, zero configuration files. Just Java.",
                "l");
        intro.setWaColorText("quiet");
        content.add(intro);

        var tags = new WaCluster<>();
        tags.setGap(PageSize.Small);
        tags.add(buildTag("5 minutes", Variant.Brand));
        tags.add(buildTag("Zero XML", Variant.Warning));
        var helloButton = new WaButton<>("Hello World", Variant.Success);
        helloButton.setAppearance(Appearance.Outlined);
        helloButton.setSize(com.jwebmp.webawesome.components.Size.Small);
        helloButton.addAttribute("(click)", "openHelloExample()");
        helloButton.addAttribute("aria-label", "View Hello World project files");
        tags.add(helloButton);
        content.add(tags);

        var card = new WaCard<>();
        card.setAppearance(Appearance.Filled);
        card.addClass("page-intro-banner");
        card.add(content);
        return card;
    }

    private WaDialog<?> buildHelloDialog() {
        var dialog = new WaDialog<>("hello-world-files-dialog");
        dialog.setLabel("Hello World project files");
        dialog.setLightDismiss(true);
        dialog.setScrolling(true);
        dialog.addAttribute("[open]", "helloDialogOpen");
        dialog.addAttribute("(wa-after-hide)", "helloDialogOpen = false");
        dialog.addStyle("--width", "min(94vw, 76rem)");
        var browser = new DivSimple<>();
        browser.addClass("builder-file-browser");
        var tree = new DivSimple<>();
        tree.addClass("builder-file-tree");
        tree.addAttribute("aria-label", "Hello World project files");
        var rows = new NgFor<>("file", "helloFiles", "file.path");
        var row = new WaButton<>();
        row.setVariant(Variant.Neutral);
        row.setAppearance(Appearance.Plain);
        row.setSize(com.jwebmp.webawesome.components.Size.Small);
        row.addClass("builder-file-row");
        row.addAttribute("[style.padding-inline-start.px]", "file.depth * 10");
        row.addAttribute("[attr.aria-current]", "helloSelected === file.path ? 'true' : null");
        row.addAttribute("[disabled]", "file.directory");
        row.addAttribute("(click)", "selectHelloFile(file)");
        row.setText("{{ file.directory ? '📁 ' + file.name : file.name }}");
        rows.add(row);
        tree.add(rows);
        browser.add(tree);
        var view = new DivSimple<>();
        view.addClass("builder-file-content");
        var path = new DivSimple<>();
        path.addClass("builder-file-path");
        path.setText("{{ helloSelected }}");
        view.add(path);
        var code = new DivSimple<>();
        code.setTag("pre");
        code.addAttribute("[textContent]", "helloContent");
        view.add(code);
        browser.add(view);
        dialog.add(browser);
        return dialog;
    }

    // ── Quickest Start: IntelliJ Plugin ─────────────────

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

        // JetBrains Marketplace plugin widget
        var widgetWrapper = new DivSimple<>();
        widgetWrapper.setID("jetbrains-plugin-widget");
        widgetWrapper.addClass("getting-started-marketplace-widget");
        widgetWrapper.addStyle("display:flex;justify-content:center");
        var widgetHome = new DivSimple<>();
        widgetHome.addClass("getting-started-widget-home");
        widgetHome.add(widgetWrapper);
        content.add(widgetHome);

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
                "Start with the Guiced BOM and REST module. The build file includes the public Guiced repositories.",
                "m");
        desc.setWaColorText("quiet");
        content.add(desc);

        content.add(mavenGradleCodeBlock(
                "Project build file",
                """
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
                                <guiced.version>2.7.0-SNAPSHOT</guiced.version>
                            </properties>

                        @MAVEN_REPOSITORIES@

                            <dependencyManagement>
                                <dependencies>
                                    <dependency>
                                        <groupId>guiced.net</groupId>
                                        <artifactId>bom</artifactId>
                                        <version>${guiced.version}</version>
                                        <type>pom</type>
                                        <scope>import</scope>
                                    </dependency>
                                </dependencies>
                            </dependencyManagement>

                            <dependencies>
                                <dependency>
                                    <groupId>guiced.net</groupId>
                                    <artifactId>rest</artifactId>
                                </dependency>
                            </dependencies>
                        </project>""".replace(
                                "@MAVEN_REPOSITORIES@",
                                ProjectRepositories.MAVEN.indent(4).stripTrailing()),
                """
                        // build.gradle.kts
                        plugins {
                            java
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
                            implementation(platform("guiced.net:bom:2.7.0-SNAPSHOT"))
                            implementation("guiced.net:rest")
                        }

                        tasks.jar {
                            archiveFileName.set("hello-guicedee-1.0.0-SNAPSHOT.jar")
                        }

                        tasks.register<Copy>("copyRuntimeDependencies") {
                            from(configurations.runtimeClasspath)
                            into(layout.buildDirectory.dir("runtime-libs"))
                        }""".replace("@GRADLE_REPOSITORIES@", ProjectRepositories.GRADLE.stripTrailing()),
                "kotlin"));

        var tip = new WaDetails<>();
        tip.setSummary("Why just one dependency?");
        tip.add("The rest module transitively brings in inject (" + brandCode("Guice") + " + " + brandCode("ClassGraph")
                + ") and web (" + brandCode("Vert.x") + " HTTP server). "
                + "The BOM aligns all versions. You only declare what you directly use.");
        content.add(tip);

        return buildSection(
                "Step 1", "Create the project", "One BOM, one dependency. That's the entire pom.xml.", true, content);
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

        content.add(codeBlockWithTitle("src/main/java/module-info.java", """
                        module hello.guicedee {
                            requires transitive com.guicedee.rest;
                            requires com.guicedee.guicedinjection;
                            opens com.example.hello to com.google.guice, com.guicedee.rest;
                        }"""));

        var explain = bodyTextHtml(
                "The module descriptor reads the REST and injection modules. " + brandCode("opens") + " lets "
                        + brandCode("Guice") + " inject your classes and the REST module invoke your endpoint methods.",
                "s");
        explain.setWaColorText("quiet");
        content.add(explain);

        return buildSection(
                "Step 2",
                "Create the module descriptor",
                "Three lines. Explicit, safe, and JLink-ready.",
                false,
                content);
    }

    // ── Step 3: Bootstrap ─────────────────────────────

    private WaStack<?> buildStep3Bootstrap() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(codeBlockWithTitle("Boot.java", """
                        package com.example.hello;

                        import com.guicedee.client.IGuiceContext;
                        import com.guicedee.guicedinjection.GuiceApplication;

                        public class Boot {
                            public static void main(String[] args) {
                                GuiceApplication.run(() -> {
                                    IGuiceContext.registerModule("hello.guicedee");
                                });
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

        content.add(codeBlockWithTitle("HelloResource.java", """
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
                        }"""));

        var explain = bodyTextHtml(
                "Standard Jakarta REST annotations. " + brandCode("ClassGraph") + " finds this class at startup, "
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

        content.add(mavenGradleCodeBlock("Build and run", """
                        mvn clean package dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/dependency
                        java --module-path "target/hello-guicedee-1.0.0-SNAPSHOT.jar:target/dependency" \\
                             --module hello.guicedee/com.example.hello.Boot""", """
                        gradle clean build copyRuntimeDependencies
                        java --module-path "build/libs/hello-guicedee-1.0.0-SNAPSHOT.jar:build/runtime-libs" \\
                             --module hello.guicedee/com.example.hello.Boot"""));

        content.add(bodyText(
                "The module path includes the application JAR and its runtime dependencies. On Windows, replace the colon between the two paths with a semicolon; run the command on one line in PowerShell.",
                "s"));

        content.add(codeBlockWithTitle("Test it", """
                        curl http://localhost:8080/hello
                        # => Hello, Guiced!

                        curl http://localhost:8080/hello/World
                        # => Hello, World!"""));

        var congrats = bodyTextHtml(
                "That's it. A reactive REST service running on " + brandCode("Vert.x 5") + ", " + "with "
                        + brandCode("Guice") + " DI, JPMS modules, and zero configuration files. "
                        + "The entire project is 4 files: "
                        + brandCode("pom.xml") + ", " + brandCode("module-info.java") + ", " + brandCode("Boot.java")
                        + ", " + brandCode("HelloResource.java") + ".",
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
                        "Try WebAssembly",
                        "Follow the pinned fixture guides to run a browser client in Chrome and Firefox or a standalone Guice probe in Wasmtime.",
                        "/capabilities#webassembly"),
                "/capabilities#webassembly"));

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
        link.addClass("next-step-card-link");
        link.add(card);
        return link;
    }
}
