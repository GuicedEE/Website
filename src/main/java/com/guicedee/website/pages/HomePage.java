package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.fontawesome5pro.FontAwesomeSharpDuotoneIcons;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;

import com.jwebmp.webawesome.components.carousel.WaCarousel;
import com.jwebmp.webawesome.components.carousel.WaCarouselItem;
import com.jwebmp.webawesome.components.scroller.WaScroller;
import com.jwebmp.webawesomepro.components.chart.WaChart;
import com.jwebmp.webawesomepro.components.datagrid.WaDataGrid;
import java.util.ArrayList;
import java.util.List;

@NgComponent("guicedee-home")
@NgRoutable(path = "home", isDefault = true)
public class HomePage extends WebsitePage<HomePage> implements INgComponent<HomePage> {
    public HomePage() {
        removeClass("website-content");
        addClass("home-page");
        addStyle("max-width", "none");
        buildLandingPage();
    }

    @Override
    public List<String> afterViewInit() {
        var a = new ArrayList<>(super.afterViewInit());
        a.add("void this.loadBenchmarks();");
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
    public List<String> fields() {
        var f = new ArrayList<>(super.fields());
        f.add(BenchmarkShowcase.fields());
        return f;
    }

    @Override
    public List<String> methods() {
        var m = new ArrayList<>(super.methods());
        m.add(BenchmarkShowcase.methods());
        return m;
    }

    private void buildLandingPage() {
        var pageLayout = new WaGrid<>();
        pageLayout.addClass("home-page-layout");
        pageLayout.setGap(PageSize.Large);
        getMain().add(pageLayout);

        var introduction = new WaStack<>();
        introduction.addClass("home-page-main");
        introduction.setGap(PageSize.ExtraLarge);
        introduction.add(buildPerformanceCarousel());
        introduction.add(buildThreeLinesPitch());
        introduction.add(buildIntelliJPluginSection());
        introduction.add(platformFooter(null));
        pageLayout.add(introduction);

        var widgetWrapper = new DivSimple<>();
        widgetWrapper.setTag("aside");
        widgetWrapper.addClass("home-plugin-widget");
        widgetWrapper.addAttribute("aria-label", "IntelliJ plugin");
        var marketplace = new DivSimple<>();
        marketplace.setID("jetbrains-plugin-widget");
        widgetWrapper.add(marketplace);

        pageLayout.add(widgetWrapper);
    }

    private WaStack<?> buildPerformanceCarousel() {
        var section = new WaStack<>();
        section.addClass("performance-showcase");
        section.setID("highlights");
        var nav = new WaCluster<>();
        nav.addClass("showcase-navigation");
        nav.addAttribute("aria-label", "Homepage highlights");
        String[] labels = {
            "Discover", "Performance", "Developer", "Native-Image", "Persistence", "CDI migration", "Kotlin", "WebAssembly"
        };
        String[] icons = {"discover", "performance", "builds", "native", "persistence", "cdi", "kotlin", "wasm"};
        for (int i = 0; i < labels.length; i++) {
            var button = new WaButton<>(labels[i], Variant.Neutral);
            button.setAppearance(Appearance.Plain);
            var icon = new WaIcon<>();
            icon.setSrc("/showcase-" + icons[i] + ".svg");
            icon.addClass("showcase-icon");
            icon.addAttribute("aria-hidden", "true");
            button.setPrefix(icon);
            button.addAttribute("(click)", "$any(showcase).goToSlide(" + i + ")");
            button.addAttribute("[attr.aria-current]", "showcaseIndex === " + i + " ? 'true' : null");
            nav.add(button);
        }
        section.add(nav);
        var carousel = new WaCarousel<>();
        carousel.addAttribute("#showcase", "");
        carousel.addAttribute("aria-label", "Discover Guiced performance and capabilities");
        carousel.addAttribute("(wa-slide-change)", "showcaseIndex = $any($event).detail.index");
        carousel.setNavigation(true);
        carousel.setPagination(true);
        carousel.addClass("performance-carousel");
        var intro = new WaCarouselItem<>();
        intro.add(showcaseScroller(buildHero(), "Discover Guiced"));
        carousel.add(intro);
        carousel.add(benchmarkSlide(
                0,
                "01 / MEASURED PERFORMANCE",
                "Keeping pace with the best.",
                "Quarkus is our primary comparison because both frameworks build on Vert.x. Different application models, the same stack example: startup, OAuth, REST, GraphQL and a Firestore write/read. Explore the measurements and setup.",
                "Stack example startup · milliseconds",
                "Guiced, Quarkus and Micronaut native · median startup through the stack example · 0.25 CPU / 500 MiB.",
                "native-standard"));
        carousel.add(benchmarkSlide(
                1,
                "02 / DEVELOPER EXPERIENCE",
                "Build. Run. Keep your flow.",
                "Small build cycles leave more room for ideas. Compare clean JVM compilation with the same application workload.",
                "Clean JVM compile · seconds",
                "Guiced modular JARs run with " + inlineCode("java -m") + " on the full JDK, using SPI or scanner discovery. Clean offline builds with dependencies cached.",
                "build-performance"));
        carousel.add(benchmarkSlide(
                2,
                "03 / NATIVE IMAGE",
                "Your Guice application. Ahead of time.",
                "Opt-in " + inlineCode("native-image") + " support keeps runtime injection, scopes and interceptors. SPI discovery and application reachability metadata prepare your application for a closed world.",
                "Peak container memory · MiB",
                "Guiced, Quarkus and Micronaut native · whole-container charged memory, not heap. Support is workload-specific; JVM and application " + inlineCode("jlink") + " remain options.",
                "native-standard"));
        carousel.add(benchmarkSlide(
                3,
                "04 / PERSISTENCE",
                "Real transactions. Real evidence.",
                "A PostgreSQL workload across 15 related entities: committed writes, joined reads, updates and rollbacks.",
                "Launch to committed graph · seconds",
                "0.25 CPU / 500 MiB per app. Startup includes the first committed 15-entity graph. CRUD cycles include three write transactions and one read. Guiced uses reactive stateless sessions; Quarkus and Micronaut use ORM transactions.",
                "postgresql-persistence"));
        carousel.add(buildCdiSlide());
        carousel.add(buildKotlinSlide());
        carousel.add(buildWebAssemblySlide());
        var carouselFrame = new DivSimple<>();
        carouselFrame.addClass("showcase-carousel-frame");
        carouselFrame.add(carousel);
        for (int direction : new int[] {-1, 1}) {
            var arrow = new WaButton<>(direction < 0 ? "‹" : "›", Variant.Brand);
            arrow.addClass("showcase-overlay-arrow "
                    + (direction < 0 ? "showcase-overlay-previous" : "showcase-overlay-next"));
            arrow.addAttribute("aria-label", direction < 0 ? "Previous slide" : "Next slide");
            arrow.addAttribute(
                    "(click)", "$any(showcase).goToSlide(showcaseIndex " + (direction < 0 ? "- 1" : "+ 1") + ")");
            arrow.addAttribute("[disabled]", direction < 0 ? "showcaseIndex === 0" : "showcaseIndex === 7");
            carouselFrame.add(arrow);
        }
        section.add(carouselFrame);
        return section;
    }

    private WaScroller<?> showcaseScroller(DivSimple<?> content, String label) {
        var scroller = new WaScroller<>();
        scroller.setOrientation("vertical");
        scroller.addClass("showcase-scroller");
        scroller.addAttribute("aria-label", label);
        scroller.add(content);
        return scroller;
    }

    private WaCarouselItem<?> buildWebAssemblySlide() {
        var slide = new WaCarouselItem<>();
        slide.addClass("wasm-slide");
        var panel = new DivSimple<>();
        panel.addClass("benchmark-panel wasm-panel");
        var copy = new WaStack<>();
        copy.addClass("benchmark-copy");
        copy.add(captionText("07 / WEBASSEMBLY").addClass("hero-eyebrow"));
        var status = new WaCluster<>();
        status.add(buildTag("GuicedVersionHere", Variant.Neutral));
        copy.add(status);
        copy.add(headingText("h2", "xl", "Run Guice in WebAssembly"));
        copy.add(bodyText(
                "WebAssembly is a core GuicedEE capability. Run Java with Guice injection and JWebMP in Chrome or Firefox, or deploy a standalone WASI command on Wasmtime.",
                "l"));
        var explore = buildCta("Deploy WebAssembly →", "/platform/webassembly-deployment", Variant.Brand, Appearance.Outlined);
        copy.add(explore);
        panel.add(copy);

        var progress = new WaStack<>();
        progress.addClass("benchmark-visual wasm-progress");
        progress.add(captionText("RUNNING TODAY").addClass("hero-eyebrow"));
        progress.add(headingText("h3", "m", "Verified in Chrome and Firefox"));
        progress.add(contentCard(
                "Guice injection",
                "Providers, singletons and custom scopes — including cleanup and failure recovery.",
                null,
                Appearance.Outlined,
                "m",
                "m"));
        progress.add(contentCard(
                "Typed HTTP and rendering",
                "Typed browser Fetch, a Bootstrap badge and collapse, and an Angular action backed by Wasm.",
                null,
                Appearance.Outlined,
                "m",
                "m"));
        panel.add(progress);
        slide.add(showcaseScroller(panel, "WebAssembly support in Guiced"));
        return slide;
    }

    private WaCarouselItem<?> buildKotlinSlide() {
        var slide = new WaCarouselItem<>();
        slide.addClass("kotlin-slide");
        var panel = new DivSimple<>();
        panel.addClass("benchmark-panel kotlin-panel");
        var copy = new WaStack<>();
        copy.addClass("benchmark-copy");
        copy.add(captionText("06 / KOTLIN SUPPORT").addClass("hero-eyebrow"));
        copy.add(headingText("h2", "xl", "Your stack. Now in Kotlin."));
        copy.add(bodyText(
                "Kotlin across your Guiced stack — from REST and persistence to messaging and integrations. Keep the modules you know, with concise Kotlin code and coroutines for asynchronous work.",
                "l"));
        var features = new WaCluster<>();
        features.setGap(PageSize.ExtraSmall);
        for (String feature : new String[] {"Constructor injection", "Coroutines", "Kotlin data classes"}) {
            features.add(buildTag(feature, Variant.Neutral));
        }
        copy.add(features);
        copy.add(bodyText(
                "Guice handles injection. Vert.x runs your asynchronous work. Guiced manages coroutine scope and shutdown.",
                "m"));
        var examples = exampleButton("Kotlin");
        examples.setText("Explore Kotlin examples →");
        copy.add(examples);
        panel.add(copy);

        var example = new WaStack<>();
        example.addClass("benchmark-visual kotlin-example");
        example.add(captionText("KOTLIN + GUICED").addClass("kotlin-code-label"));
        example.add(headingText("h3", "m", "Familiar endpoints. Suspending services."));
        example.add(codeBlock("""
                @Path("/hello")
                class HelloResource @Inject constructor(
                    private val coroutines: GuicedCoroutines,
                    private val service: GreetingService
                ) {
                    @GET
                    fun hello(): Future<Greeting> =
                        coroutines.future {
                            service.greet("Kotlin")
                        }
                }
                """, "kotlin"));
        example.add(bodyTextHtml(
                "Call a suspending service inside " + inlineCode("coroutines.future { … }") + " and return a Vert.x " + inlineCode("Future") + " through the normal REST pipeline.",
                "s"));
        panel.add(example);
        slide.add(showcaseScroller(panel, "Kotlin support"));
        return slide;
    }

    private WaCarouselItem<?> buildCdiSlide() {
        var slide = new WaCarouselItem<>();
        var panel = new DivSimple<>();
        panel.addClass("benchmark-panel");
        var copy = new WaStack<>();
        copy.addClass("benchmark-copy");
        copy.add(captionText("05 / OPTIONAL CDI BRIDGE").addClass("hero-eyebrow"));
        copy.add(headingText("h2", "xl", "Bring existing CDI code to Guice."));
        copy.add(bodyText(
                "Moving an existing service to Guice and Vert.x? The optional CDI bridge lets you keep familiar scope annotations, even when you share the same code across runtimes.",
                "l"));
        var annotations = new WaCluster<>();
        annotations.setGap(PageSize.ExtraSmall);
        for (String name : new String[] {"@ApplicationScoped", "@Inject", "@PostConstruct", "@ConfigProperty"}) {
            annotations.add(buildTag(name, Variant.Neutral));
        }
        copy.add(annotations);
        panel.add(copy);
        var evidence = new WaStack<>();
        evidence.addClass("benchmark-visual");
        evidence.add(headingText("h3", "m", "CDI/config capability checks"));
        var results = new WaDataGrid<>();
        results.setLabel("CDI and configuration capability validation");
        results.setRowKey("key");
        results.setSize(com.jwebmp.webawesome.components.Size.Small);
        results.setRowHeight("2rem");
        results.setHeaderRowHeight("2rem");
        results.setCellPadding("0.25rem 0.4rem");
        results.bindColumns("cdiColumns");
        results.bindData("cdiValidation");
        results.addClass("benchmark-grid cdi-validation-grid");
        evidence.add(results);
        evidence.add(bodyText(
                "Each CDI variant passed all 16 checks, including injected properties, environment override and Jakarta initialization.",
                "s"));
        evidence.add(
                captionText(
                        "Local validation · 15 November 2026 · one start per variant, one warmup, three measured requests. Capability evidence, not a performance ranking."));
        panel.add(evidence);
        var setup = pageDetails("Annotations, configuration and benchmark setup");
        setup.addClass("build-comparison-grid cdi-setup");
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.add(bodyText(
                "This comparison exercises the optional bridge. Both applications use Vert.x. The Guiced variant adds CDI scope handling to Guice so it can share the same annotated service with the Quarkus variant. These checks cover that migration scenario.",
                "m"));
        content.add(sourceExample("Guiced CDI service — excerpt", """
                @ApplicationScoped
                public class Service {
                    @ConfigProperty(name = "bench.upstream")
                    private String upstream;

                    @ConfigProperty(name = "bench.phase.diagnostics")
                    private boolean diagnostics;

                    @ConfigProperty(name = "bench.config.marker")
                    private String configMarker;

                    private Workload workload;

                    @PostConstruct
                    public void initialize() {
                        if (!"application-properties".equals(configMarker))
                            throw new IllegalStateException("application.properties was not injected");
                        workload = new Workload(upstream, diagnostics);
                    }
                }
                """, """
                @ApplicationScoped
                open class Service {
                    @field:ConfigProperty(name = "bench.upstream")
                    private lateinit var upstream: String

                    @field:ConfigProperty(name = "bench.phase.diagnostics")
                    private var diagnostics: Boolean = false

                    @field:ConfigProperty(name = "bench.config.marker")
                    private lateinit var configMarker: String

                    private lateinit var workload: Workload

                    @PostConstruct
                    fun initialize() {
                        check(configMarker == "application-properties") {
                            "application.properties was not injected"
                        }
                        workload = Workload(upstream, diagnostics)
                    }
                }
                """));
        content.add(codeBlockWithTitle("Packaged application.properties", """
                bench.upstream=http://127.0.0.1:18089
                bench.phase.diagnostics=false
                bench.config.marker=application-properties
                """, "properties"));
        content.add(bodyTextHtml(
                inlineCode("BENCH_UPSTREAM") + " overrides " + inlineCode("bench.upstream") + " and "
                        + inlineCode("BENCH_PHASE_DIAGNOSTICS") + " overrides " + inlineCode("bench.phase.diagnostics")
                        + ". The " + inlineCode("/configuration") + " endpoint checks the marker from "
                        + inlineCode("application.properties") + ", the effective upstream and whether initialization completed.",
                "m"));
        content.add(bodyTextHtml(
                "HTTP, Vert.x and observability settings come from the benchmark " + inlineCode(".env")
                        + " file. The Quarkus variant reads workload settings with " + inlineCode("ConfigProvider")
                        + " and initializes " + inlineCode("Workload") + " in a field initializer. The Guiced variant uses "
                        + inlineCode("@ConfigProperty") + " and " + inlineCode("@PostConstruct") + ".",
                "m"));
        content.add(sourceExample("Guiced bootstrap", """
                GuiceApplication.run(() -> {
                    IGuiceContext.registerModule(Main.class);
                });
                """, """
                GuiceApplication.run {
                    IGuiceContext.registerModule(Main::class.java)
                }
                """));
        content.add(moduleExample("module-info.java — CDI migration example", """
                requires com.guicedee.cdi;
                requires com.guicedee.microprofile.config;
                requires com.guicedee.rest;
                opens bench.guicedee.service to com.google.guice, com.guicedee.vertx;
                """));
        content.add(richText("Scanner and SPI runs use separate application modules. SPI registers `BenchmarkDiscovery` through JPMS and `META-INF/services`. Linked images include the full module graph.", "m"));
        content.add(infoNote("Native builds use SPI discovery and reject runtime scanning."));
        content.add(richText("Linux checks run with 0.25 CPU and 500 MiB. They cover vendor SDKs, Firestore, retries, timeouts, metrics, OpenAPI and Swagger UI. These checks shared the host with other jobs. Timed comparisons ran separately.", "m"));
        var source = new WaButton<>("Explore the benchmark repository", Variant.Brand);
        source.setAsLink("https://github.com/GuicedEE/benchmarks", "_blank", null);
        source.addAttribute("rel", "noopener noreferrer");
        content.add(source);
        setup.add(content);
        panel.add(setup);
        slide.add(showcaseScroller(panel, "CDI annotations and setup"));
        return slide;
    }

    private WaCarouselItem<?> benchmarkSlide(
            int index, String eyebrow, String title, String description, String metric, String context, String anchor) {
        var slide = new WaCarouselItem<>();
        var panel = new DivSimple<>();
        panel.addClass("benchmark-panel");
        var copy = new WaStack<>();
        copy.addClass("benchmark-copy");
        copy.add(captionText(eyebrow).addClass("hero-eyebrow"));
        copy.add(headingText("h2", "xl", title));
        copy.add(bodyTextHtml(description, "l"));
        var link = new WaButton<>("Explore the measurements", Variant.Brand);
        link.setAsLink("https://github.com/GuicedEE/benchmarks/blob/master/RESULTS.md#" + anchor, "_blank", null);
        link.addAttribute("rel", "noopener noreferrer");
        copy.add(link);
        panel.add(copy);
        var visual = new WaStack<>();
        visual.addClass("benchmark-visual");
        visual.add(headingText(
                "h3",
                "m",
                index == 1
                        ? "{{ buildTitles[buildMode] }}"
                        : index == 3 ? "{{ persistenceTitles[persistenceMode] }}" : metric));
        if (index == 1 || index == 3) {
            var modes = new WaCluster<>();
            modes.addClass("benchmark-modes");
            String[] choices = index == 1
                    ? new String[] {"Compile", "JVM package", "Native build"}
                    : new String[] {"Startup", "Read", "CRUD cycle"};
            for (int i = 0; i < choices.length; i++) {
                var choice = new WaButton<>(choices[i], Variant.Neutral);
                choice.setSize(com.jwebmp.webawesome.components.Size.Small);
                choice.setAppearance(Appearance.Plain);
                choice.addAttribute("(click)", (index == 1 ? "selectBuildMode(" : "selectPersistenceMode(") + i + ")");
                choice.addAttribute(
                        "[attr.aria-pressed]", (index == 1 ? "buildMode" : "persistenceMode") + " === " + i);
                modes.add(choice);
            }
            visual.add(modes);
        }
        var chart = new WaChart<>();
        chart.setConfig("benchmarkCharts[" + index + "]");
        chart.addAttribute("[hidden]", "!benchmarkValues[" + index + "]");
        chart.addAttribute("aria-label", metric + "; exact values below");
        if (index == 1) chart.addAttribute("[attr.aria-label]", "buildTitles[buildMode] + '; exact values below'");
        if (index == 3)
            chart.addAttribute("[attr.aria-label]", "persistenceTitles[persistenceMode] + '; exact values below'");
        chart.addClass("benchmark-chart");
        if (index == 1) chart.addClass("benchmark-build-chart");
        visual.add(chart);
        var table = new WaDataGrid<>();
        table.setLabel(
                index == 1
                        ? "Complete build comparison: compilation, packaging, ranges and baselines"
                        : metric + " comparison");
        table.setSize(com.jwebmp.webawesome.components.Size.Small);
        table.setRowKey("key");
        table.setRowHeight("1.85rem");
        table.setHeaderRowHeight("1.85rem");
        table.setCellPadding("0.25rem 0.4rem");
        table.bindColumns(index == 1 ? "buildGridColumns" : "benchmarkColumns");
        table.bindData(index == 1 ? "buildGridRows" : "benchmarkRows[" + index + "]");
        if (index == 3) table.addAttribute("[label]", "persistenceTitles[persistenceMode] + ' comparison'");
        table.addAttribute("[hidden]", "!benchmarkValues[" + index + "]");
        table.addClass("benchmark-grid");
        if (index != 1) visual.add(table);
        var pending = bodyText("{{ benchmarkSummaries[" + index + "] }}", "m");
        pending.addAttribute("[hidden]", "!!benchmarkValues[" + index + "]");
        visual.add(pending);
        visual.add(bodyTextHtml(context, "s"));
        var source = captionText("{{ benchmarkSources[" + index + "] }}");
        source.addAttribute("aria-live", "polite");
        visual.add(source);
        panel.add(visual);
        if (index == 1) {
            var gridSection = new WaStack<>();
            gridSection.addClass("build-comparison-grid");
            gridSection.add(headingText("h3", "m", "Every build. The full picture."));
            table.addClass("build-grid");
            table.addAttribute("data-wa-preload", "wa-progress-bar");
            table.setHeaderRowHeight("3.5rem");
            table.setRowHeight("2.5rem");
            gridSection.add(table);
            gridSection.add(
                    captionText(
                            "Artifact shading shows the size of the package difference; full width is 100%. Signed percentages remain in the Difference column."));
            panel.add(gridSection);
        }
        if (index == 0) {
            var runtime = new WaStack<>();
            runtime.addClass("build-comparison-grid");
            runtime.add(headingText("h3", "m", "Every runtime. The full picture."));
            var profiles = new WaCluster<>();
            profiles.addClass("benchmark-modes");
            String[] names = {"Default JVM", "C1 JVM"};
            for (int i = 0; i < names.length; i++) {
                var profile = new WaButton<>(names[i], Variant.Neutral);
                profile.setSize(com.jwebmp.webawesome.components.Size.Small);
                profile.setAppearance(Appearance.Plain);
                profile.addAttribute("(click)", "runtimeProfile = " + i);
                profile.addAttribute("[attr.aria-pressed]", "runtimeProfile === " + i);
                profiles.add(profile);
            }
            runtime.add(profiles);
            var runtimeTable = new WaDataGrid<>();
            runtimeTable.setLabel(
                    "Runtime comparison: stack example startup, range, latency, memory and cohort baseline");
            runtimeTable.setSize(com.jwebmp.webawesome.components.Size.Small);
            runtimeTable.setRowKey("key");
            runtimeTable.addAttribute("data-wa-preload", "wa-progress-bar");
            runtimeTable.setRowHeight("2.5rem");
            runtimeTable.setHeaderRowHeight("2.5rem");
            runtimeTable.setCellPadding("0.25rem 0.4rem");
            runtimeTable.bindColumns("runtimeColumns");
            runtimeTable.bindData("runtimeGrids[runtimeProfile]");
            runtimeTable.addClass("benchmark-grid build-grid runtime-grid");
            runtime.add(runtimeTable);
            runtime.add(
                    captionText(
                            "Artifact shading shows the size of the startup difference; full width is 100%. Signed percentages remain in the Startup Δ column."));
            runtime.add(bodyText(
                    "Startup includes the first complete response from the stack example. Warm p50 is per-start request latency; peak memory covers the whole container. 0.25 CPU / 500 MiB. Native results use their separate cohort and remain unchanged when switching JVM profiles.",
                    "s"));
            runtime.add(captionText("{{ runtimeSources[runtimeProfile] }}"));
            panel.add(runtime);
        }
        if (index == 2) {
            var nativeResults = new WaStack<>();
            nativeResults.addClass("build-comparison-grid");
            nativeResults.add(headingText("h3", "m", "Native runtime results"));
            var nativeTable = new WaDataGrid<>();
            nativeTable.setLabel("Native runtime comparison: first stack result, latency and peak memory");
            nativeTable.setSize(com.jwebmp.webawesome.components.Size.Small);
            nativeTable.setRowKey("key");
            nativeTable.addAttribute("data-wa-preload", "wa-progress-bar");
            nativeTable.setRowHeight("2.5rem");
            nativeTable.setHeaderRowHeight("2.5rem");
            nativeTable.setCellPadding("0.25rem 0.4rem");
            nativeTable.bindColumns("runtimeColumns");
            nativeTable.bindData("runtimeGrids[0].slice(-3)");
            nativeTable.addClass("benchmark-grid build-grid runtime-grid");
            nativeResults.add(nativeTable);
            nativeResults.add(bodyText(
                    "Startup is the time to the first complete stack example response; peak MiB is whole-container charged memory. Warm p50 is request latency. Results use 0.25 CPU / 500 MiB.",
                    "s"));
            nativeResults.add(captionText("{{ runtimeSources[0] }}"));
            var examples = buildCta("Run the native examples", "capabilities", Variant.Brand, Appearance.Outlined);
            examples.addAttribute("fragment", "find-native-examples-on-linux");
            nativeResults.add(examples);
            panel.add(nativeResults);
        }
        if (index == 3) panel.add(buildPersistenceExample());
        slide.add(showcaseScroller(panel, title));
        return slide;
    }

    private DivSimple<?> buildPersistenceExample() {
        var example = new DivSimple<>();
        example.addClass("build-comparison-grid persistence-example");
        var copy = new WaStack<>();
        copy.setGap(PageSize.Medium);
        copy.add(captionText("POSTGRESQL + HIBERNATE REACTIVE").addClass("hero-eyebrow"));
        copy.add(headingText("h3", "l", "One transaction. An asynchronous result."));
        copy.add(bodyTextHtml(
                "Inject a session factory, compose your writes and return a " + inlineCode("Uni") + ". Hibernate owns the session and completes the transaction before the result is delivered.",
                "m"));
        copy.add(bodyTextHtml(
                "Adapted from the benchmark store: " + inlineCode("Graph.create") + " builds the 15 related entities, and " + inlineCode("Graph.PROJECTED_QUERY") + " reads them back with joins. The stateless session uses explicit writes; a failed operation rolls the transaction back.",
                "s"));
        var source = new WaButton<>("View the persistence example", Variant.Brand);
        source.setAsLink(
                "https://github.com/GuicedEE/benchmarks/blob/master/persistence/guicedee/src/main/java/bench/persistence/guicedee/Store.java",
                "_blank",
                null);
        source.addAttribute("rel", "noopener noreferrer");
        copy.add(source);
        example.add(copy);
        var code = new WaStack<>();
        code.addClass("benchmark-visual persistence-code");
        code.add(sourceExample("""
                @Inject
                private Mutiny.SessionFactory factory;

                public Uni<List<Object[]>> create(long id) {
                    return factory.withStatelessSession(session ->
                        session.withTransaction(tx ->
                            session.insertAll(0, Graph.create(id).toArray())
                                .chain(() -> session.createQuery(
                                    Graph.PROJECTED_QUERY, Object[].class)
                                    .setParameter("id", id)
                                    .getResultList())));
                }
                """, """
                @Inject lateinit var factory: Mutiny.SessionFactory

                fun create(id: Long): Uni<List<Array<Any>>> =
                    factory.withStatelessSession { session ->
                        session.withTransaction { _ ->
                            session.insertAll(0, *Graph.create(id).toTypedArray())
                                .chain {
                                    session.createQuery(Graph.PROJECTED_QUERY, Array<Any>::class.java)
                                        .setParameter("id", id)
                                        .resultList
                                }
                        }
                    }"""));
        example.add(code);
        return example;
    }

    // ── Hero ──────────────────────────────────────────

    private WaStack<?> buildHero() {
        var hero = new WaStack<>();
        hero.setGap(PageSize.Large);
        hero.setID("hero");
        hero.addClass("hero-banner");

        // Eyebrow
        var eyebrow = captionText("MODULAR ENTERPRISE JAVA");
        eyebrow.addClass("hero-eyebrow");
        hero.add(eyebrow);

        // Main heading
        var heading = homeHeading("E2E Modular Enterprise Java, reactive by nature.", FontAwesomeSharpDuotoneIcons.house);
        heading.addClass("hero-heading");
        hero.add(heading);

        // Subtitle
        var subtitle = bodyTextHtml(
                "Build reactive microservices and " + brandCode("moduliths") + " with " + brandCode("Google Guice")
                        + ", " + brandCode("Vert.x 5") + " — "
                        + "all on the Java Module System. Zero XML. Zero boilerplate. Just annotate and go.",
                "l");
        subtitle.setWaColorText("quiet");
        subtitle.addClass("hero-subtitle");
        hero.add(subtitle);

        var tags = new WaCluster();
        tags.setGap(PageSize.Small);
        tags.addClass("hero-tags");
        tags.add(buildTag("Guiced", Variant.Brand));
        tags.add(buildTag("Vert.x 5", Variant.Success));
        tags.add(buildTag("Jackson 3", Variant.Success));
        tags.add(buildTag("Java 25+", Variant.Neutral));
        tags.add(buildTag("JPMS Level 3", Variant.Neutral));
        tags.add(buildTag("Zero Config", Variant.Warning));
        tags.add(buildTag("MicroProfile", Variant.Success));
        hero.add(tags);

        var ctas = new WaCluster();
        ctas.setGap(PageSize.Small);
        ctas.addClass("hero-ctas");
        ctas.add(buildCta("Get Started", "/getting-started", Variant.Neutral, Appearance.Outlined));

        var pluginBtn = new WaButton<>(escapeAngular("IntelliJ Plugin"), Variant.Neutral);
        pluginBtn.setAppearance(Appearance.Outlined);
        pluginBtn.setAsLink("https://plugins.jetbrains.com/plugin/31112-guiced", "_blank", null);
        ctas.add(pluginBtn);

        ctas.add(buildCta("End-to-end Guide", "/guides/end-to-end", Variant.Neutral, Appearance.Outlined));
        ctas.add(buildCta("Browse Modules", "/modules", Variant.Neutral, Appearance.Outlined));
        hero.add(ctas);

        return hero;
    }

    private WaStack<?> buildIntelliJPluginSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        var description = bodyTextHtml(
                "Create a Guiced application right inside IntelliJ IDEA. "
                        + "Choose your modules and let the project wizard generate your "
                        + brandCode("pom.xml") + ", " + brandCode("module-info.java")
                        + " and application bootstrap.",
                "m");
        description.setWaColorText("quiet");
        content.add(description);

        var actions = new WaCluster<>();
        actions.setGap(PageSize.Small);
        var marketplace = new WaButton<>(escapeAngular("Get the IntelliJ plugin"), Variant.Brand);
        marketplace.setAsLink("https://plugins.jetbrains.com/plugin/31112-guiced", "_blank", null);
        actions.add(marketplace);
        actions.add(buildCta("Plugin setup guide", "/getting-started", Variant.Neutral, Appearance.Outlined));
        content.add(actions);

        var section = buildSection(
                "IntelliJ Plugin",
                "Start your next project in IntelliJ IDEA",
                "From idea to a modular application, with the Guiced project wizard.",
                true,
                content);
        section.setID("intellij-plugin");
        return section;
    }

    // ── Three-line pitch ─────────────────────────────

    private UsageSample restDependencyUsage() {
        String maven = """
                <dependency>
                    <groupId>com.guicedee</groupId>
                    <artifactId>rest</artifactId>
                </dependency>""";
        String gradle = "implementation(\"com.guicedee:rest\")";
        return buildUsage(maven, gradle, maven + """

                <dependency>
                    <groupId>com.guicedee</groupId>
                    <artifactId>kotlin</artifactId>
                    <version>2.7.0</version>
                </dependency>""", gradle + "\nimplementation(\"com.guicedee:kotlin:2.7.0\")");
    }

    private WaStack<?> buildThreeLinesPitch() {
        var grid = new WaGrid<>();
        grid.setMinColumnSize("16rem");
        grid.setGap(PageSize.Medium);

        grid.add(usageCard(
                "1. Add a dependency",
                "Import the BOM, pick the modules you need, and your build tool handles the rest. Maven, Gradle, or any Java compiler — no plugin zoo, no starter generators.",
                "One BOM, zero surprises.",
                "With the GuicedEE BOM imported, add these entries to your dependencies block.",
                restDependencyUsage()));

        grid.add(usageCardHtml(
                "2. Write your code",
                "Use standard annotations — " + brandCode("@Path") + ", " + brandCode("@Inject") + ", "
                        + brandCode("@Liveness") + ", " + brandCode("@ConfigProperty") + ". "
                        + "Guiced discovers everything via " + brandCode("ClassGraph") + " and wires it through "
                        + brandCode("Guice") + ".",
                "Standards you already know.",
                "Place a resource in your application module. Once the service starts, request /hello to check route discovery.",
                sourceUsage("@Path(\"/hello\")\npublic class Greeting {\n    @GET public String hello() { return \"Hello\"; }\n}",
                        "@Path(\"/hello\")\nclass Greeting {\n    @GET fun hello(): String = \"Hello\"\n}")));

        grid.add(usageCardHtml(
                "3. Run it",
                "Call one line and your HTTP server, REST routes, WebSocket handlers, "
                        + "and persistence units all light up automatically.",
                "One line to launch.",
                "Start GuicedEE from Main.main and register the application module for discovery. Check the listener before calling /hello.",
                sourceUsage("GuiceApplication.run(() -> {\n    IGuiceContext.registerModule(Main.class);\n});",
                        "GuiceApplication.run {\n    IGuiceContext.registerModule(Main::class.java)\n}")));

        return buildSection(
                "How it works",
                "Three steps to modular applications",
                "No code generators, no runtime reflection hacks, no XML plumbing.",
                true,
                grid);
    }

}
