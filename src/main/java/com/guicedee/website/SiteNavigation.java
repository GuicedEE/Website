package com.guicedee.website;

import com.guicedee.website.pages.PlatformTopic;
import com.guicedee.website.pages.ConnectionGuide;
import com.jwebmp.core.base.html.Link;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.tree.WaTree;
import com.jwebmp.webawesome.components.tree.WaTreeItem;
import com.jwebmp.webawesome.components.text.WaText;
import org.apache.commons.text.StringEscapeUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Shared page and section navigation for the desktop menu and mobile drawer. */
final class SiteNavigation {
    private record Section(String anchor, String label, List<Section> children) {
        Section(String anchor, String label) {
            this(anchor, label, List.of());
        }
    }

    private record Page(String route, String label, String icon, List<Section> sections) {}

    private static final List<Page> PAGES = List.of(
            new Page(
                    "home",
                    "Home",
                    "house",
                    List.of(new Section("highlights", "Highlights & benchmarks"))),
            new Page("builder", "App Builder", "wand-magic-sparkles", List.of()),
            new Page(
                    "releases",
                    "Releases",
                    "tag",
                    List.of(
                            new Section("v2-8-0", "v2.8.0-SNAPSHOT"),
                            new Section("v2-7-0", "v2.7.0"),
                            new Section("v2-6-0", "v2.6.0"),
                            new Section("v2-5-1", "v2.5.1"),
                            new Section("v2-5-0", "v2.5.0"),
                            new Section("v2-4-2", "v2.4.2"),
                            new Section("v2-4-1", "v2.4.1"),
                            new Section("v2-4-0", "v2.4.0"),
                            new Section("v2-3-0", "v2.3.0"),
                            new Section("v2-2-3", "v2.2.3"),
                            new Section("v2-2-2", "v2.2.2"),
                            new Section("v2-2-1", "v2.2.1"),
                            new Section("v2-2-0", "v2.2.0"),
                            new Section("v2-1-0", "v2.1.0"),
                            new Section("v2-0-2", "v2.0.2"),
                            new Section("v2-0-1", "v2.0.1"),
                            new Section("what-s-new", "v2.0"))),
            new Page(
                    "getting-started",
                    "Getting Started",
                    "rocket",
                    List.of(
                            new Section("quickest-start", "IntelliJ plugin"),
                            new Section("prerequisites", "Prerequisites"),
                            new Section("step-1", "Step 1: Create the project"),
                            new Section("step-2", "Step 2: Module descriptor"),
                            new Section("step-3", "Step 3: Bootstrap"),
                            new Section("step-4", "Step 4: REST endpoint"),
                            new Section("step-5", "Step 5: Run it"),
                            new Section("what-just-happened", "What just happened?"),
                            new Section("what-s-next", "Next steps"))),
            new Page(
                    "guides/end-to-end",
                    "End-to-End Guide",
                    "route",
                    List.of(
                            new Section("setup", "Build the service", List.of(
                                    new Section("project-setup", "Project setup"),
                                    new Section("module-descriptor", "Module descriptor"),
                                    new Section("guice-module-bootstrap", "Guice module & bootstrap"))),
                            new Section("api", "Expose an API", List.of(
                                    new Section("rest-endpoints", "REST endpoints"),
                                    new Section("security", "Security"),
                                    new Section("cors", "CORS"),
                                    new Section("rest-client", "REST client"))),
                            new Section("data", "Connect the service", ConnectionGuide.TOPICS.stream()
                                    .map(topic -> new Section(topic.slug(), topic.title())).toList()),
                            new Section("operations", "Run & deploy", List.of(
                                    new Section("verticle-isolation", "Verticle isolation"),
                                    new Section("cloud-aware-logging", "Cloud logging"),
                                    new Section("jlink-deployment", "JLink deployment"),
                                    new Section("lifecycle-environment", "Lifecycle & env vars"))),
                            new Section("modules", "Module deep-dives", List.of(
                                    new Section("module-deep-dives", "Find a module"),
                                    new Section("service-modules", "Service essentials"),
                                    new Section("network-modules", "HTTP & messaging"),
                                    new Section("operations-modules", "Operations & APIs"),
                                    new Section("injection-modules", "Injection & CDI"))))),
            new Page(
                    "capabilities",
                    "Capabilities",
                    "star",
                    List.of(
                            new Section(
                                    "core",
                                    "Core & configuration",
                                    List.of(
                                            new Section("architecture", "Architecture"),
                                            new Section("injection-lifecycle", "Injection & Lifecycle"),
                                            new Section("configuration", "Configuration"))),
                            new Section(
                                    "web",
                                    "Web & security",
                                    List.of(
                                            new Section("http-server", "HTTP Server"),
                                            new Section("http-proxy", "HTTP Proxy"),
                                            new Section("apis", "REST APIs", List.of(
                                                    new Section("rest-jax-rs", "REST (JAX-RS)"),
                                                    new Section("rest-client", "REST Client"))),
                                            new Section("security", "Security", List.of(
                                                    new Section("security-authentication", "Authentication"),
                                                    new Section("security-providers", "Identity providers"),
                                                    new Section("security-authorization", "Authorization"))),
                                            new Section("websockets", "WebSockets"))),
                            new Section(
                                    "data",
                                    "Data & messaging",
                                    List.of(
                                            new Section("persistence", "Persistence"),
                                            new Section("redis", "Redis"),
                                            new Section("brokers", "Messaging", List.of(
                                                    new Section("messaging", "RabbitMQ"),
                                                    new Section("kafka", "Apache Kafka"),
                                                    new Section("ibm-mq", "IBM MQ"))),
                                            new Section("modular-sdks", "Firebase & Commercetools"))),
                            new Section(
                                    "cloud",
                                    "Cloud & deployment",
                                    List.of(
                                            new Section("service-discovery", "Service Discovery"),
                                            new Section("runtime-autoconfigure", "Runtime Autoconfigure"),
                                            new Section("runtime", "Runtime topology", List.of(
                                                    new Section("verticles-deployment", "Verticles"),
                                                    new Section("clustering-websocket-continuity", "Clustering & Continuity"))),
                                            new Section("targets", "Deployment targets", List.of(
                                                    new Section("jlink-deployment", "JLink & Deployment"),
                                                    new Section("webassembly", "WebAssembly support"))))),
                            new Section(
                                    "operations",
                                    "Observability & resilience",
                                    List.of(
                                            new Section("observability", "Observability"),
                                            new Section("logging", "Logging"),
                                            new Section("fault-tolerance", "Fault Tolerance"))))),
            new Page(
                    "modules",
                    "Modules",
                    "cubes",
                    List.of(
                            new Section("core-modules", "Core modules"),
                            new Section("web", "Web & REST", List.of(
                                    new Section("web-rest", "HTTP & proxy"),
                                    new Section("rest-modules", "REST services & clients"),
                                    new Section("realtime-modules", "WebSockets & GraphQL"))),
                            new Section("data", "Data & persistence", List.of(
                                    new Section("data-persistence", "Persistence"),
                                    new Section("representations", "Data formats"))),
                            new Section("observability", "Observability"),
                            new Section("integration-modules", "Integration", List.of(
                                    new Section("integration", "Messaging"),
                                    new Section("api-modules", "API documentation & SOAP"),
                                    new Section("device-modules", "Serial ports & mail"),
                                    new Section("cluster-modules", "Clustering & registry"),
                                    new Section("discovery-modules", "Discovery & cloud"))),
                            new Section("migration-compatibility", "Migration"))),
            new Page(
                    "services",
                    "Services",
                    "puzzle-piece",
                    List.of(
                            new Section("how-to-use", "How to use"),
                            new Section("cloud-sdks", "Firebase / Commercetools"),
                            new Section("apache-commons", "Apache Commons"),
                            new Section("apache-cxf-web-services", "Apache CXF"),
                            new Section("apache-poi", "Apache POI"),
                            new Section("database-driver", "Database"),
                            new Section("google", "Google"),
                            new Section("hibernate", "Hibernate"),
                            new Section("jakarta", "Jakarta"),
                            new Section("jcache", "JCache"),
                            new Section("jni", "JNI"),
                            new Section("library", "Library"),
                            new Section("microprofile", "MicroProfile"),
                            new Section("security", "Security / Nimbus"),
                            new Section("vert-x", "Vert.x"))),
            new Page(
                    "cloud",
                    "Cloud",
                    "cloud",
                    List.of(
                            new Section("overview", "Overview", List.of(
                                    new Section("architecture", "How it works"),
                                    new Section("platforms", "Platform detection"))),
                            new Section("setup", "Project setup", List.of(
                                    new Section("installation", "Getting started"),
                                    new Section("declaration", "Declare services"),
                                    new Section("configuration", "Configuration"))),
                            new Section("discovery", "Clients & discovery", List.of(
                                    new Section("resolution", "URL resolution"),
                                    new Section("rest-client", "REST clients"),
                                    new Section("spi", "Registry providers"),
                                    new Section("consul", "Consul"))),
                            new Section("gateways", "API gateways", List.of(
                                    new Section("openapi", "OpenAPI"),
                                    new Section("graphql-gateway", "GraphQL gateway"))),
                            new Section("monitoring", "Health checks", List.of(
                                    new Section("health", "Health monitoring"),
                                    new Section("backoff", "Retry intervals"),
                                    new Section("downstream-health", "Downstream readiness"))),
                            new Section("lifecycle", "Lifecycle", List.of(
                                    new Section("status-events", "Status events"),
                                    new Section("shutdown", "Graceful shutdown"),
                                    new Section("ready-to-build", "Next steps"))))),
            new Page(
                    "environment-variables",
                    "All Properties",
                    "sliders",
                    List.of(
                            new Section("injection-runtime", "Inject"),
                            new Section("json", "JSON"),
                            new Section("http-server", "Web"),
                            new Section("vert-x-runtime-consumers", "Vert.x"),
                            new Section("eventbus", "EventBus"),
                            new Section("verticle-deployment", "Deployment"),
                            new Section("redis", "Redis"),
                            new Section("grpc", "gRPC"),
                            new Section("hazelcast-clustering", "Hazelcast"),
                            new Section("filesystem", "FileSystem"),
                            new Section("address-resolver", "Address Resolver"),
                            new Section("rest-client", "REST Client"),
                            new Section("rest-cors", "REST CORS"),
                            new Section("authentication-authorization", "Auth"),
                            new Section("health-checks", "Health"),
                            new Section("metrics", "Metrics"),
                            new Section("telemetry", "Telemetry"),
                            new Section("programmatic-options", "Programmatic Options"),
                            new Section("rabbitmq", "RabbitMQ"),
                            new Section("graphql", "GraphQL"),
                            new Section("kafka", "Kafka"),
                            new Section("ibm-mq", "IBM MQ"),
                            new Section("persistence", "Persistence"),
                            new Section("web-services", "Web Services"),
                            new Section("service-discovery", "Service Discovery"),
                            new Section("service-registry", "Service Registry"),
                            new Section("consul", "Consul"),
                            new Section("mcp", "MCP"),
                            new Section("configuration-search-order", "Search Order"),
                            new Section("annotation-text-across-modules", "Annotation Text"))));

    private SiteNavigation() {}

    static WaTree<?> tree() {
        var tree = new WaTree<>();
        tree.addClass("site-navigation-tree");
        tree.addAttribute("aria-label", "Page navigation");
        tree.setIndentSize("0px");
        for (var page : PAGES) {
            var item = new WaTreeItem<>();
            item.addClass("page-navigation");
            item.addAttribute("data-navigation-route", page.route());
            if (!page.sections().isEmpty()) {
                item.setExpanded(true);
                item.addAttribute("(keydown)", "keepNavigationExpanded($event)");
            }
            var link = new Link<>("/" + page.route());
            link.addAttribute("routerLink", "/" + page.route());
            link.addAttribute("(click)", "onNavigationPageClick($event)");
            link.addAttribute("[attr.aria-current]", "activeNavigation() === '" + page.route() + "' ? 'page' : null");
            var icon = new WaIcon<>(page.icon());
            icon.setFamily("sharp-duotone");
            icon.addStyle("color", "var(--wa-color-brand-on-normal)");
            link.add(icon);
            link.setText("&nbsp;" + page.label());
            link.setRenderTextBeforeChildren(false);
            item.add(link);
            if (page.route().equals("releases") && page.sections().size() > 5) {
                for (var section : page.sections().subList(0, 5)) item.add(sectionItem(page, section, page.route()));
                item.add(sectionItem(page, new Section(page.sections().get(5).anchor(), "…"), page.route()));
            } else {
                for (var section : page.sections()) item.add(sectionItem(page, section, page.route()));
            }
            if (page.route().equals("home")) {
                var rest = new WaTreeItem<>();
                rest.addClass("navigation-group");
                rest.addAttribute("data-navigation-group", "home:rest-services");
                rest.setExpanded(true);
                var label = new WaText<>().setTag("span").setWaBody("s").setText("REST services");
                label.addClass("navigation-group-label");
                rest.add(label);
                for (var topic : PlatformTopic.values()) {
                    if (topic == PlatformTopic.REST_SERVICES) item.add(rest);
                    if (topic.route.startsWith("platform/rest-")) {
                        rest.add(pageLink(topic.route, topic == PlatformTopic.REST_SERVICES ? "First request" : topic.title));
                    } else {
                        item.add(pageLink(topic.route, topic.title));
                    }
                }
            }
            tree.add(item);
        }
        return tree;
    }

    private static WaTreeItem<?> pageLink(String route, String title) {
        var child = new WaTreeItem<>();
        child.addClass("navigation-section");
        var link = new Link<>("/" + route);
        link.setText(title);
        link.addAttribute("routerLink", "/" + route);
        link.addAttribute("(click)", "onNavigationPageClick($event)");
        link.addAttribute("[attr.aria-current]", "activeNavigation() === '" + route + "' ? 'page' : null");
        child.add(link);
        return child;
    }

    private static WaTreeItem<?> sectionItem(Page page, Section section, String parent) {
        var item = new WaTreeItem<>();
        if (!section.children().isEmpty()) {
            String key = parent + ":" + section.anchor();
            item.addClass("navigation-group");
            item.addAttribute("data-navigation-group", key);
            item.setExpanded(true);
            var label = new WaText<>().setTag("span").setWaBody("s").setText(section.label());
            label.addClass("navigation-group-label");
            item.add(label);
            if (key.equals("guides/end-to-end:data")) {
                for (var topic : ConnectionGuide.TOPICS) item.add(pageLink(topic.route(), topic.title()));
            } else {
                for (var child : section.children()) item.add(sectionItem(page, child, key));
            }
        } else {
            item.addClass("navigation-section");
            var link = new Link<>("/" + page.route() + "#" + section.anchor());
            link.setText(section.label());
            if (section.label().equals("…")) link.addAttribute("aria-label", "More releases");
            link.addAttribute(
                    "(click)", "openNavigationSection($event, '" + page.route() + "', '" + section.anchor() + "')");
            link.addAttribute(
                    "[attr.aria-current]",
                    "activeNavigation() === '" + page.route() + "' && navigationFragment() === '" + section.anchor()
                            + "' ? 'location' : null");
            item.add(link);
        }
        return item;
    }

    private static Stream<Section> leaves(List<Section> sections) {
        return sections.stream()
                .flatMap(section -> section.children().isEmpty() ? Stream.of(section) : leaves(section.children()));
    }

    static String fields() {
        // Keep direct Home bookmarks working even for sections omitted from the menu.
        String anchors = PAGES.stream()
                .map(page -> quote(page.route()) + (page.route().equals("home") ? ":['explore-platform','how-it-works','intellij-plugin'," : ":[")
                        + leaves(page.sections())
                                .map(section -> quote(section.anchor()))
                                .collect(Collectors.joining(","))
                        + "]")
                .collect(Collectors.joining(","));
        String redirects = java.util.Arrays.stream(PlatformTopic.values())
                .map(topic -> quote((topic == PlatformTopic.FULL_MODULE_CATALOG ? "capabilities#" : "home#")
                        + topic.legacyAnchor) + ":" + quote(topic.route))
                .collect(Collectors.joining(","));
        for (var topic : ConnectionGuide.TOPICS) {
            redirects += "," + quote("guides/end-to-end#" + topic.slug()) + ":" + quote(topic.route());
        }
        redirects += ",\"guides/end-to-end#find-microprofile-health-kubernetes-ready\":\"guides/health-checks\""
                + ",\"guides/end-to-end#find-microprofile-config-no-files-required\":\"guides/configuration\"";
        return "private platformRedirects: Record<string, string> = {" + redirects + "};\n"
                + "activeNavigation = signal('home');\nnavigationFragment = signal('');\n"
                + "private navigationScrollFrame = 0;\n"
                + "private navigationScrollListener = () => this.scheduleNavigationScroll();\n"
                + "private navigationAnchors: Record<string, string[]> = {" + anchors + "};";
    }

    static String methods() {
        try (var input = SiteNavigation.class.getResourceAsStream("/site-navigation-methods.ts")) {
            if (input == null) throw new IllegalStateException("Missing site navigation methods");
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException error) {
            throw new IllegalStateException(error);
        }
    }

    private static String quote(String value) {
        return "\"" + StringEscapeUtils.escapeJson(value) + "\"";
    }
}
