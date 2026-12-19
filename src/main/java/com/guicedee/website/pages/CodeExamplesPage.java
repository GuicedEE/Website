package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.typescript.TsDependency;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;

import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.components.NgFor;
import com.jwebmp.core.base.angular.components.NgIf;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.webawesome.components.codehighlighter.WaCodeHighlighter;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.details.WaDetails;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.Variant;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@NgImportReference(value = "signal", reference = "@angular/core")
@NgImportReference(value = "effect", reference = "@angular/core")
@TsDependency(value = "jszip", version = "^3.10.1")
@NgImportReference(value = "JSZip", reference = "jszip", wrapValueInBraces = false)
@NgComponent("guicedee-code-examples")
@NgRoutable(path = "platform/code-examples")
public class CodeExamplesPage extends WebsitePage<CodeExamplesPage> implements INgComponent<CodeExamplesPage> {
    public CodeExamplesPage() {
        add(buildCodeShowcaseSection());
        var files = new ProjectFilesDialog("example-files-dialog", "{{ selected.title }} · {{ selected.lang }} · Maven");
        add(files);
    }

    @Override
    public List<String> fields() {
        var fields = new ArrayList<>(super.fields());
        try (var index = CodeExamplesPage.class.getResourceAsStream("/example-index.json")) {
            fields.add("readonly catalog = " + new String(index.readAllBytes(), StandardCharsets.UTF_8) + ";");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        fields.add(ProjectFilesDialog.previewFields());
        fields.add("""
                readonly projects = this.catalog.projects;
                readonly categories = [...new Set(this.projects.map(p => p.group))];
                readonly repository = 'https://github.com/GuicedEE/Examples';
                readonly quickStarts = ['Rest/Basic', 'Health/Basic', 'WebSockets/Basic', 'Telemetry/Basic'];
                private readonly initialPath = new URLSearchParams(location.search).get('example');
                selected = this.projects.find(p => p.path === this.initialPath) ?? this.projects[0];
                searchTerm = '';
                openCategory = this.selected.group;
                pickerOpen = false;
                sourceCode = signal('');
                downloading = signal(false);
                browsing = signal(false);
                archiveFailed = signal(false);
                chosenFile = signal('');
                loadFailed = signal(false);
                private request?: AbortController;
                private restorePicker?: () => void;
                get languageProjects() {
                    const language = this.app.useKotlin() ? 'Kotlin' : 'Java';
                    return this.projects.filter(p => p.lang === language);
                }
                private followLanguage = effect(() => {
                    const available = this.languageProjects;
                    if (available.includes(this.selected)) return;
                    const matches = this.matches;
                    const candidates = matches.length ? matches : available;
                    const area = this.selected.path.split('/')[0];
                    const next = candidates.find(p => p.path.startsWith(area + '/')) ?? candidates[0];
                    this.chooseProject(next.path, false);
                });
                """);
        return fields;
    }

    @Override
    public List<String> methods() {
        var methods = new ArrayList<>(super.methods());
        methods.add(ProjectFilesDialog.previewMethods());
        try (var download = CodeExamplesPage.class.getResourceAsStream("/example-download.ts")) {
            methods.add(new String(download.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        methods.add("""
                private mountPicker() {
                    if (this.restorePicker) return;
                    if (!this.revealQuickStart(location.hash.slice(1)) && !this.request && this.languageProjects.includes(this.selected)) this.loadExample();
                    const home = document.querySelector('.example-picker-home');
                    const picker = home?.querySelector('.example-picker');
                    const aside = document.querySelector('wa-page > [slot="aside"]');
                    if (home && picker && aside) {
                        const wide = matchMedia('(min-width: 1100px)');
                        const place = () => (wide.matches ? aside : home).appendChild(picker);
                        place();
                        wide.addEventListener('change', place);
                        this.restorePicker = () => {
                            wide.removeEventListener('change', place);
                            home.appendChild(picker);
                        };
                    }
                }
                get matches() {
                    const words = this.searchTerm.trim().toLowerCase().split(/\\s+/);
                    return this.languageProjects.filter(p => words.every(w => [p.title, p.path, p.lang, p.description].join(' ').toLowerCase().includes(w)));
                }
                get exampleGroups() {
                    const matches = this.matches;
                    return this.categories.map(name => ({name, items: matches.filter(p => p.group === name)}))
                        .filter(group => group.items.length);
                }
                closeCategory(name: string) {
                    // Returning false from an Angular handler cancels Web Awesome's hide event.
                    if (this.openCategory === name) this.openCategory = '';
                }
                searchExamples(term: string) {
                    this.searchTerm = term;
                    const matches = this.matches;
                    this.openCategory = matches.find(p => p === this.selected)?.group ?? matches[0]?.group ?? '';
                }
                revealQuickStart(anchor: string) {
                    const targets: Record<string, string> = {
                        'find-rest-endpoint-standard-jakarta-annotations': 'Rest/Basic',
                        'find-health-checks-microprofile-standard': 'Health/Basic',
                        'find-websockets-action-based-routing': 'WebSockets/Basic',
                        'find-distributed-tracing-just-add-trace': 'Telemetry/Basic'
                    };
                    const project = this.languageProjects.find(p => p.path === targets[anchor]);
                    if (!project) return false;
                    this.searchTerm = '';
                    this.openCategory = project.group;
                    if (this.request && this.selected === project && !this.chosenFile()) return true;
                    this.selected = project;
                    this.pickerOpen = false;
                    this.loadExample();
                    return true;
                }
                chooseProject(path: string, focus = true) {
                    const project = this.languageProjects.find(p => p.path === path);
                    if (!project) return;
                    this.openCategory = project.group;
                    if (focus && !this.matches.includes(project)) this.searchTerm = '';
                    this.selected = project;
                    this.pickerOpen = false;
                    const url = new URL(location.href);
                    url.searchParams.set('example', path);
                    url.hash = '';
                    history.replaceState(history.state, '', url);
                    this.loadExample();
                    if (focus) requestAnimationFrame(() => {
                        const heading = document.querySelector<HTMLElement>('.example-title');
                        if (!heading) return;
                        heading.focus({preventScroll: true});
                        const header = document.querySelector('wa-page > [slot="header"]');
                        const top = (header?.getBoundingClientRect().bottom ?? 0) + 12;
                        const mobile = window.innerWidth < 1100;
                        const target = mobile ? document.querySelector<HTMLElement>('.example-picker-home') : heading;
                        if (target && (mobile || heading.getBoundingClientRect().top < top)) {
                            target.style.scrollMarginTop = top + 'px';
                            target.scrollIntoView({block: 'start'});
                        }
                    });
                }
                async loadExample() {
                    this.request?.abort();
                    const request = this.request = new AbortController();
                    this.sourceCode.set('');
                    this.downloading.set(false);
                    this.browsing.set(false);
                    this.archiveFailed.set(false);
                    this.filePreviewOpen = false;
                    this.chosenFile.set('');
                    this.loadFailed.set(false);
                    const project = this.selected;
                    if (this.quickStarts.includes(project.path)) return;
                    try {
                        const bytes = await this.rawFile(project.path + '/' + project.primary, request.signal);
                        if (request.signal.aborted) return;
                        this.sourceCode.set(new TextDecoder().decode(bytes));
                        this.chosenFile.set(project.primary);
                    } catch {
                        if (!request.signal.aborted) this.loadFailed.set(true);
                    }
                }
                get projectUrl() {
                    return this.repository + '/tree/' + this.catalog.revision + '/' + this.selected.path;
                }
                get archiveName() {
                    return 'guicedee-' + this.selected.path.replace('/', '-').toLowerCase() + '.zip';
                }
                async prepareExample(download: boolean) {
                    const signal = this.request?.signal;
                    if (!signal || signal.aborted || this.browsing() || this.downloading()) return;
                    const name = this.archiveName.slice(0, -4);
                    const busy = download ? this.downloading : this.browsing;
                    busy.set(true);
                    this.archiveFailed.set(false);
                    try {
                        const zip = await this.exampleZip(signal);
                        if (signal.aborted) return;
                        if (download) await this.saveProjectZip(zip, name);
                        else await this.openProjectFiles(zip, name, signal);
                    } catch {
                        if (!signal.aborted) this.archiveFailed.set(true);
                    } finally {
                        if (!signal.aborted) busy.set(false);
                    }
                }
                get buildCommand() {
                    return './mvnw -Dmoditect.skip=true compile';
                }
                """);
        return methods;
    }

    @Override
    public List<String> afterViewInit() {
        var hooks = new ArrayList<>(super.afterViewInit());
        hooks.add("""
                this.mountPicker();
                """);
        return hooks;
    }

    @Override
    public List<String> onDestroy() {
        var hooks = new ArrayList<>(super.onDestroy());
        hooks.add("this.request?.abort(); this.restorePicker?.();");
        hooks.add(ProjectFilesDialog.CLEANUP);
        return hooks;
    }

    private DivSimple<?> examplePicker() {
        var home = new DivSimple<>();
        home.addClass("example-picker-home");
        var picker = new DivSimple<>();
        picker.addClass("example-picker");
        picker.addAttribute("[class.is-open]", "pickerOpen");
        var toggle = new WaButton<>("Browse examples ({{ languageProjects.length }})", Variant.Brand);
        toggle.addClass("example-picker-toggle");
        toggle.addAttribute("(click)", "pickerOpen = !pickerOpen");
        toggle.addAttribute("[attr.aria-expanded]", "pickerOpen");
        toggle.addAttribute("aria-controls", "example-library");
        picker.add(toggle);
        var panel = new DivSimple<>();
        panel.setID("example-library");
        panel.addClass("example-library");
        var controls = new DivSimple<>();
        controls.addClass("example-controls");
        controls.setText("""
                <h2><wa-icon name="layer-group" aria-hidden="true"></wa-icon>Browse examples</h2>
                <input type="search" placeholder="Search Kafka, JWT, Redis…" aria-label="Search examples"
                       [value]="searchTerm" (input)="searchExamples($any($event.target).value)">
                """);
        panel.add(controls);
        var count = new DivSimple<>();
        count.addClass("example-count");
        count.addAttribute("aria-live", "polite");
        count.setText("{{ matches.length }} of {{ languageProjects.length }} projects");
        panel.add(count);
        var list = new DivSimple<>();
        list.addClass("example-list");
        var empty = new NgIf("!matches.length");
        empty.add(bodyText("Try another keyword or clear the search.", "s"));
        list.add(empty);
        var groups = new NgFor<>("group", "exampleGroups", "group.name");
        var details = new WaDetails<>();
        details.addAttribute("[open]", "openCategory === group.name");
        details.addAttribute("(wa-show)", "openCategory = group.name");
        details.addAttribute("(wa-hide)", "closeCategory(group.name)");
        var summary = new DivSimple<>();
        summary.addAttribute("slot", "summary");
        summary.addClass("example-group-title");
        summary.setText("<span>{{ group.name }}</span><small>{{ group.items.length }}</small>");
        details.add(summary);
        var rows = new NgFor<>("project", "group.items", "project.path");
        var row = new DivSimple<>();
        row.setTag("button");
        row.addAttribute("type", "button");
        row.addAttribute("[attr.aria-pressed]", "selected.path === project.path");
        row.addAttribute("(click)", "chooseProject(project.path)");
        row.setText("<span>{{ project.title }}</span><small>{{ project.lang }}</small>");
        rows.add(row);
        details.add(rows);
        groups.add(details);
        list.add(groups);
        panel.add(list);
        picker.add(panel);
        home.add(picker);
        return home;
    }

    private WaStack<?> buildCodeShowcaseSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.addClass("example-workspace");
        content.addAttribute("(reveal-example)", "revealQuickStart($any($event).detail)");
        content.add(examplePicker());
        var heading = headingText("h2", "l", "Selected project");
        heading.addClass("example-title");
        heading.addAttribute("tabindex", "-1");
        heading.setText("{{ selected.title }}");
        content.add(heading);
        var intro = new DivSimple<>();
        intro.addClass("example-intro");
        intro.setText("<p>{{ selected.description }}</p>");
        content.add(intro);
        var actions = new DivSimple<>();
        actions.addClass("example-actions");
        var browse = new WaButton<>("Browse Project", Variant.Brand);
        browse.addAttribute("(click)", "prepareExample(false)");
        browse.addAttribute("[loading]", "browsing()");
        var folder = new WaIcon<>("folder-open");
        folder.addAttribute("slot", "start");
        folder.addAttribute("aria-hidden", "true");
        browse.add(folder);
        actions.add(browse);
        var link = new WaButton<>("View on GitHub", Variant.Brand);
        link.setAppearance(Appearance.Outlined);
        link.addAttribute("[href]", "projectUrl");
        var github = new WaIcon<>("github");
        github.addAttribute("slot", "start");
        github.addAttribute("family", "brands");
        github.addAttribute("aria-hidden", "true");
        link.add(github);
        link.addAttribute("target", "_blank");
        link.addAttribute("rel", "noopener");
        actions.add(link);
        var download = new WaButton<>("Download ZIP", Variant.Brand);
        download.setAppearance(Appearance.Outlined);
        browse.addAttribute("[disabled]", "downloading()");
        download.addAttribute("(click)", "prepareExample(true)");
        download.addAttribute("[loading]", "downloading()");
        download.addAttribute("[disabled]", "browsing()");
        var icon = new WaIcon<>("download");
        icon.addAttribute("slot", "start");
        icon.addAttribute("aria-hidden", "true");
        download.add(icon);
        actions.add(download);
        content.add(actions);
        var archiveError = new NgIf("archiveFailed()");
        archiveError.add(bodyText("The project couldn’t open. Try again or view the files on GitHub.", "s"));
        content.add(archiveError);
        var failed = new NgIf("loadFailed()");
        failed.add(bodyText("The source couldn’t load. Open the project on GitHub or try selecting it again.", "s"));
        content.add(failed);
        var source = new NgIf("chosenFile()");
        var fileView = new WaStack<>();
        fileView.setGap(PageSize.Small);
        var filename = new DivSimple<>();
        filename.addClass("example-filename");
        filename.setText("{{ selected.path }}/{{ chosenFile() }}");
        fileView.add(filename);
        var highlighter = new WaCodeHighlighter<>();
        highlighter.bindCode("chosenFile().endsWith('.java') ? app.formatJava(sourceCode()) : sourceCode()");
        highlighter.addAttribute("[language]", "chosenFile().endsWith('module-info.java') ? app.moduleLanguage() : chosenFile().endsWith('.kt') ? 'kotlin' : chosenFile().endsWith('.xml') ? 'html' : 'java'");
        highlighter.setWithoutDedent(true);
        highlighter.addAttribute("wrap", "");
        fileView.add(highlighter);
        source.add(fileView);
        content.add(source);

        // REST example
        var restStack = new WaStack<>();
        restStack.setGap(PageSize.Small);
        restStack.add(headingText("h3", "m", "REST endpoint — standard Jakarta annotations"));
        restStack.add(sourceExample("""
                        @Path("/api/products")
                        public class ProductResource {

                            @Inject
                            private ProductService products;

                            @GET
                            @Produces(MediaType.APPLICATION_JSON)
                            public List<Product> list() {
                                return products.findAll();
                            }

                            @POST
                            @Consumes(MediaType.APPLICATION_JSON)
                            @Produces(MediaType.APPLICATION_JSON)
                            public Product create(Product product) {
                                return products.save(product);
                            }
                        }""", """
                        @Path("/api/products")
                        class ProductResource {

                            @Inject
                            lateinit var products: ProductService

                            @GET
                            @Produces(MediaType.APPLICATION_JSON)
                            fun list(): List<Product> {
                                return products.findAll()
                            }

                            @POST
                            @Consumes(MediaType.APPLICATION_JSON)
                            @Produces(MediaType.APPLICATION_JSON)
                            fun create(product: Product): Product {
                                return products.save(product)
                            }
                        }"""));
        var restNote = bodyTextHtml(
                "Routes are discovered by " + brandCode("ClassGraph") + " at startup and registered on the "
                        + brandCode("Vert.x Router") + ". "
                        + "The annotations define the HTTP methods and paths.",
                "s");
        restNote.setWaColorText("quiet");
        restStack.add(restNote);
        var restQuick = new NgIf("!chosenFile() && selected.path === 'Rest/Basic'");
        restQuick.addClass("example-quick-start");
        restQuick.add(restStack);
        content.add(restQuick);


        // Health check example
        var healthStack = new WaStack<>();
        healthStack.setGap(PageSize.Small);
        healthStack.add(headingText("h3", "m", "Health checks — MicroProfile standard"));
        healthStack.add(sourceExample("""
                        @Liveness
                        public class DatabaseHealth implements HealthCheck {

                            @Inject
                            private Mutiny.SessionFactory sessionFactory;

                            @Override
                            public HealthCheckResponse call() {
                                return HealthCheckResponse.named("database")
                                    .status(sessionFactory != null)
                                    .build();
                            }
                        }
                        // Exposed at /health/live automatically""", """
                        @Liveness
                        class DatabaseHealth : HealthCheck {

                            @Inject
                            lateinit var sessionFactory: Mutiny.SessionFactory

                            override fun call(): HealthCheckResponse {
                                return HealthCheckResponse.named("database")
                                    .status(sessionFactory != null)
                                    .build()
                            }
                        }
                        // Exposed at /health/live automatically"""));
        var healthQuick = new NgIf("!chosenFile() && selected.path === 'Health/Basic'");
        healthQuick.addClass("example-quick-start");
        healthQuick.add(healthStack);
        content.add(healthQuick);


        // WebSocket example
        var wsStack = new WaStack<>();
        wsStack.setGap(PageSize.Small);
        wsStack.add(headingText("h3", "m", "WebSockets — action-based routing"));
        wsStack.add(sourceExample("""
                        public class ChatReceiver
                            implements IWebSocketMessageReceiver<Void, ChatReceiver> {

                            @Override
                            public Set<String> messageNames() {
                                return Set.of("chat");
                            }

                            @Override
                            public Uni<Void> receiveMessage(
                                    WebSocketMessageReceiver<?> message) {
                                // broadcast to all group members
                                return IGuicedWebSocket.broadcastGroup(
                                    message.getData().toString());
                            }
                        }""", """
                        class ChatReceiver : IWebSocketMessageReceiver<Void, ChatReceiver> {

                            override fun messageNames(): Set<String> {
                                return setOf("chat")
                            }

                            override fun receiveMessage(
                                    message: WebSocketMessageReceiver<*>): Uni<Void> {
                                // broadcast to all group members
                                return IGuicedWebSocket.broadcastGroup(
                                    message.getData().toString())
                            }
                        }"""));
        var wsQuick = new NgIf("!chosenFile() && selected.path === 'WebSockets/Basic'");
        wsQuick.addClass("example-quick-start");
        wsQuick.add(wsStack);
        content.add(wsQuick);


        // Telemetry example
        var telemetryStack = new WaStack<>();
        telemetryStack.setGap(PageSize.Small);
        telemetryStack.add(headingText("h3", "m", "Distributed tracing — just add @Trace"));
        telemetryStack.add(sourceExample("""
                        @TelemetryOptions(
                            serviceName = "order-service",
                            otlpEndpoint = "http://tempo:4318"
                        )
                        public class OrderService {

                            @Trace
                            public Uni<Order> placeOrder(
                                    @SpanAttribute("customer.id") String customerId) {
                                // This method is automatically traced.
                                // Spans are exported to Tempo/Jaeger via OTLP.
                                return processOrder(customerId);
                            }
                        }""", """
                        @TelemetryOptions(
                            serviceName = "order-service",
                            otlpEndpoint = "http://tempo:4318"
                        )
                        open class OrderService {

                            @Trace
                            open fun placeOrder(
                                    @SpanAttribute("customer.id") customerId: String): Uni<Order> {
                                // This method is automatically traced.
                                // Spans are exported to Tempo/Jaeger via OTLP.
                                return processOrder(customerId)
                            }
                        }"""));
        var telemetryQuick = new NgIf("!chosenFile() && selected.path === 'Telemetry/Basic'");
        telemetryQuick.addClass("example-quick-start");
        telemetryQuick.add(telemetryStack);
        content.add(telemetryQuick);

        content.add(headingText("h2", "l", "Build this project"));
        content.add(richText("Extract the ZIP and run the Maven wrapper from the project root with JDK 25. Java and Kotlin archives include the required Examples projects.", "m"));
        var command = new WaCodeHighlighter<>();
        command.bindCode("buildCommand");
        command.setLanguage("bash");
        command.addAttribute("wrap", "");
        content.add(command);
        content.add(infoNote("On Windows, replace `./mvnw` with `mvnw.cmd`."));
        content.add(richText("For a new Maven or Gradle project, [choose your stack in App Builder](/builder). For browser or WASI targets, see [WebAssembly deployment](/platform/webassembly-deployment).", "s"));
        return platformPage(PlatformTopic.CODE_EXAMPLES,
                "Explore a working project",
                "Search by task or technology, then browse the source files, tests and Maven build. Each project links to the same revision on GitHub.",
                content);
    }
}
