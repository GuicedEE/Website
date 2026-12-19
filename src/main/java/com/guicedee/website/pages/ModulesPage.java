package com.guicedee.website.pages;

import com.guicedee.website.App;
import com.jwebmp.plugins.fontawesome5pro.FontAwesomeSharpDuotoneIcons;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.webawesome.components.dialog.WaDialog;
import com.jwebmp.plugins.markdown.Markdown;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.tooltip.TooltipPlacement;
import com.jwebmp.webawesome.components.tooltip.WaTooltip;

import java.util.ArrayList;
import java.util.List;

@NgComponent("guicedee-modules")
@NgRoutable(path = "modules")
@NgComponentReference(App.class)
public class ModulesPage extends WebsitePage<ModulesPage> implements INgComponent<ModulesPage> {
    public ModulesPage() {
        buildPage();
    }

    private void buildPage() {
        var layout = new WaStack<>();
        layout.setGap(PageSize.Large);
        layout.addClass("platform-guide indexed-guide chapter-guide module-guide");
        getMain().add(layout);
        layout.add(buildIntro());
        layout.add(pageFilter("Filter all modules"));
        var status = new DivSimple<>();
        status.addClass("module-status");
        status.addAttribute("role", "status");
        layout.add(status);
        addChapters(layout,
                new Topic("Core modules", buildCore()),
                new Topic("HTTP & proxy", buildHttp()),
                new Topic("REST and real-time APIs", buildRest(), buildRealtime()),
                new Topic("Persistence", buildPersistence()),
                new Topic("Data formats", buildFormats()),
                new Topic("Observability", buildObservation()),
                new Topic("Messaging", buildBrokers()),
                new Topic("API documentation & SOAP", buildApi()),
                new Topic("Serial ports & mail", buildDevices()),
                new Topic("Clustering & registry", buildCluster()),
                new Topic("Discovery & cloud", buildDiscovery()),
                new Topic("Migration", buildMigration()));

        // Module README dialog
        var dialog = new WaDialog<>("module-readme-dialog");
        dialog.addClass("home-dialog");
        dialog.setLabel("Module Documentation");
        dialog.setLightDismiss(true);
        dialog.setScrolling(true);
        dialog.addAttribute("[open]", "readmeDialogOpen");
        dialog.addAttribute("(wa-after-hide)", "readmeDialogOpen = false");
        dialog.addStyle("--width", "min(90vw, 72rem)");

        var dialogHeader = new DivSimple<>();
        dialogHeader.addAttribute("slot", "label");
        var headerCluster = new WaCluster<>();
        headerCluster.split();
        headerCluster.setGap(PageSize.Small);
        var titleSpan = new DivSimple<>();
        titleSpan.setText("{{readmeModuleTitle}}");
        headerCluster.add(titleSpan);

        var actions = new WaCluster<>();
        actions.setGap(PageSize.ExtraSmall);

        // GitHub repo link
        var repoIcon = new WaIcon<>("github");
        repoIcon.addAttribute("family", "brands");
        repoIcon.addStyle("font-size", "var(--wa-font-size-l)");
        var repoBtn = new WaButton<>();
        repoBtn.setVariant(Variant.Brand);
        repoBtn.setAppearance(Appearance.Plain);
        repoBtn.setSize(com.jwebmp.webawesome.components.Size.Small);
        repoBtn.addAttribute("href", "{{currentRepoUrl}}");
        repoBtn.addAttribute("target", "_blank");
        repoBtn.add(repoIcon);
        actions.add(repoBtn);
        actions.add(new WaTooltip<>(repoBtn).setText("View Repository").setPlacement(TooltipPlacement.Top));

        // Star repo link
        var starIcon = new WaIcon<>("star");
        starIcon.addStyle("font-size", "var(--wa-font-size-l)");
        var starBtn = new WaButton<>();
        starBtn.setVariant(Variant.Brand);
        starBtn.setAppearance(Appearance.Plain);
        starBtn.setSize(com.jwebmp.webawesome.components.Size.Small);
        starBtn.addAttribute("href", "{{currentRepoUrl}}");
        starBtn.addAttribute("target", "_blank");
        starBtn.add(starIcon);
        actions.add(starBtn);
        actions.add(new WaTooltip<>(starBtn).setText("Star Repository").setPlacement(TooltipPlacement.Top));

        // Issues link
        var issuesIcon = new WaIcon<>("bug");
        issuesIcon.addStyle("font-size", "var(--wa-font-size-l)");
        var issuesBtn = new WaButton<>();
        issuesBtn.setVariant(Variant.Brand);
        issuesBtn.setAppearance(Appearance.Plain);
        issuesBtn.setSize(com.jwebmp.webawesome.components.Size.Small);
        issuesBtn.addAttribute("href", "{{currentRepoUrl + '/issues'}}");
        issuesBtn.addAttribute("target", "_blank");
        issuesBtn.add(issuesIcon);
        actions.add(issuesBtn);
        actions.add(new WaTooltip<>(issuesBtn).setText("Log an Issue").setPlacement(TooltipPlacement.Top));

        headerCluster.add(actions);
        dialogHeader.add(headerCluster);
        dialog.add(dialogHeader);

        // Use the Markdown component with [src] binding — ngx-markdown fetches
        // the URL itself and triggers all plugins (Prism, mermaid, clipboard) after load
        var md = new Markdown<>();
        md.setLineNumbers(true);
        md.setEmoji(true);
        md.setMermaid(true);
        md.setClipboard(true);
        md.addAttribute("[src]", "readmeSrc");
        md.addClass("wa-body-s");
        dialog.add(md);

        add(dialog);
    }

    private WaCard<?> buildIntro() {
        var card = new WaCard<>();
        card.setAppearance(Appearance.Filled);
        card.addClass("page-intro-banner");
        var content = new WaStack<>();
        content.setGap(PageSize.Small);
        content.add(homeHeading("Module Reference", FontAwesomeSharpDuotoneIcons.cubes));
        content.add(headingText("h2", "l", "Choose a module for your project"));
        content.add(bodyText("Filter by name, coordinate or feature. Open a card for usage and dependency examples, or choose Documentation to read the module README.", "m"));
        card.add(content);
        return card;
    }

    private WaStack<?> buildCore() {
        var content = new WaStack<>();
        String javaStartup = """
                GuiceApplication.run(() -> {
                    IGuiceContext.registerModule(Main.class);
                });""";
        String kotlinStartup = """
                GuiceApplication.run {
                    IGuiceContext.registerModule(Main::class.java)
                }""";
        content.add(sourceExample("Start the application and resolve a service",
                javaStartup + "\nOrders orders = IGuiceContext.get(Orders.class);",
                kotlinStartup + "\nval orders = IGuiceContext.get(Orders::class.java)"));
        var grid = grid(2);
        grid.add(moduleCard(
                "Inject (Core Engine)",
                "Create the Guice injector, discover components and run startup and shutdown hooks.",
                "com.guicedee:inject",
                "inject",
                "Inject/Basic",
                "Call GuiceApplication.run once from Main.main and register the application module before injection.",
                sourceUsage(javaStartup, kotlinStartup)));
        grid.add(moduleCard(
                "Client API",
                "Use the context, environment and call scope interfaces from a library without starting the runtime.",
                "com.guicedee:client",
                "client",
                null,
                "Resolve a bound service in a running application.",
                sourceUsage("Orders orders = IGuiceContext.get(Orders.class);",
                        "val orders = IGuiceContext.get(Orders::class.java)")));
        content.add(grid);
        return guideStep("core-modules", "find-injection-lifecycle-and-scanning",
                "Start the injector",
                "Use Inject in the executable application and Client in libraries that share the context API. Import the GuicedEE BOM once before adding dependencies.", content);
    }

    private WaStack<?> buildHttp() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Check the listener after adding a ping route",
                "curl -i http://localhost:8080/ping", "bash"));
        var grid = grid(3);
        grid.add(moduleCard(
                "Vert.x Core",
                "@Verticle annotation, VerticleBuilder, EventBus codecs, deployment options. "
                        + "Threading models, HA, worker pool configuration.",
                "com.guicedee:vertx",
                "vertx",
                "Vertx/Basic",
                "Send an event through the injected Vert.x instance.",
                sourceUsage("vertx.eventBus().publish(\"orders.created\", orderId);",
                        "vertx.eventBus().publish(\"orders.created\", orderId)")));
        grid.add(moduleCard(
                "Web Server",
                "HTTP/HTTPS auto-start, Router, BodyHandler, 3 SPI hooks "
                        + "(VertxHttpServerOptionsConfigurator, VertxHttpServerConfigurator, VertxRouterConfigurator).",
                "com.guicedee:web",
                "web",
                "Web/Basic",
                "Add a health route in your router configurator.",
                sourceUsage("router.get(\"/ping\").handler(ctx -> ctx.response().end(\"pong\"));",
                        "router.get(\"/ping\").handler { ctx -> ctx.response().end(\"pong\") }")));
        grid.add(moduleCard(
                "HTTP Proxy",
                "Vert.x 5 reverse proxy. ProxyModule abstract class, ProxyConnectionInfo config, "
                        + "interceptors via Guice, response caching, WebSocket forwarding, @Named multi-proxy.",
                "com.guicedee:vertx + io.vertx:vertx-http-proxy",
                "vertx",
                "Vertx/HttpProxy",
                "Return this connection from your ProxyModule to forward requests to the orders API.",
                sourceUsage("new ProxyConnectionInfo().setProxyPort(8080)\n    .setOriginHost(\"orders\").setOriginPort(3000);",
                        "ProxyConnectionInfo().setProxyPort(8080)\n    .setOriginHost(\"orders\").setOriginPort(3000)")));
        content.add(grid);
        return guideStep("web-rest", "find-http-servers-rest-services-and-real-time-communication",
                "Start an HTTP server",
                "Use Vert.x for event handling, Web for HTTP listeners and the proxy library to forward requests.", content);
    }

    private WaStack<?> buildRest() {
        var content = new WaStack<>();
        content.add(sourceExample("Return a plain text response",
                "@GET @Path(\"/status\")\npublic String status() { return \"ready\"; }",
                "@GET @Path(\"/status\")\nfun status(): String = \"ready\""));
        var grid = grid(2);
        grid.add(moduleCard(
                "REST Services",
                "Jakarta REST (JAX-RS) adapter. @Path, @GET, @POST, all parameter annotations, "
                        + "reactive returns, @Cors, @RolesAllowed, ExceptionMapper, RestInterceptor SPI.",
                "com.guicedee:rest",
                "rest",
                "Rest/Basic",
                "Place this resource inside the application scan scope.",
                sourceUsage("@Path(\"/orders\")\npublic class Orders {\n    @GET public String status() { return \"ready\"; }\n}",
                        "@Path(\"/orders\")\nclass Orders {\n    @GET fun status(): String = \"ready\"\n}")));
        grid.add(moduleCard(
                "REST Client",
                "@Endpoint annotation, typed RestClient<S,R>, path parameters, "
                        + "Bearer/JWT/Basic/ApiKey auth, env-var secrets, RestClientConfigurator SPI.",
                "com.guicedee:rest-client",
                "rest-client",
                "RestClient/Basic",
                "Declare the remote endpoint on a typed client field.",
                sourceUsage("@Endpoint(url = \"https://api.example.com/orders/{id}\", method = \"GET\")\nprivate RestClient<Void, Order> orders;",
                        "@Endpoint(url = \"https://api.example.com/orders/{id}\", method = \"GET\")\nlateinit var orders: RestClient<Void, Order>")));
        content.add(grid);
        return guideStep("rest-modules", "find-rest-modules",
                "Expose and call REST endpoints",
                "Choose REST Services for inbound requests and REST Client for outbound calls.", content);
    }

    private WaStack<?> buildRealtime() {
        var content = new WaStack<>();
        content.add(sourceExample("Join the orders group before receiving updates",
                "ws.addToGroup(\"orders\");",
                "ws.addToGroup(\"orders\")"));
        var grid = grid(2);
        grid.add(moduleCard(
                "WebSockets",
                "RFC 6455 with call-scoped connections, action-based message routing, "
                        + "group join/leave/broadcast, per-message compression (RFC 7692).",
                "com.guicedee:websockets",
                "websockets",
                "WebSockets/Basic",
                "Broadcast to all connections already subscribed to this group.",
                sourceUsage("ws.broadcastMessage(\"orders\", \"shipped\");",
                        "ws.broadcastMessage(\"orders\", \"shipped\")")));
        grid.add(moduleCard(
                "GraphQL",
                "SPI-driven GraphQL with Vert.x Web GraphQL. HTTP + WebSocket endpoints, "
                        + "GraphiQL IDE, DataLoader support. Optional Gateway stitches remote schemas "
                        + "from services in the service registry with environment-filtered discovery. "
                        + "The shaded com.graphqljava module strips GraphQL-Java's embedded Guava and "
                        + "reuses the canonical com.google.common — no duplicate, no stale CVEs.",
                "com.guicedee:graphql",
                "graphql",
                "GraphQL/Basic",
                "Return the schema from your IGraphQLSchemaProvider and wire a resolver for status.",
                sourceUsage("return new SchemaParser().parse(\"type Query { status: String! }\");",
                        "return SchemaParser().parse(\"type Query { status: String! }\")")));
        content.add(grid);
        return guideStep("realtime-modules", "find-realtime-modules",
                "Stream events and query a schema",
                "Broadcast changes to connected clients or let a client select the fields it needs.", content);
    }

    private WaStack<?> buildPersistence() {
        var content = new WaStack<>();
        content.add(sourceExample("Find a product in a reactive session",
                "return sf.withSession(session ->\n    session.find(Product.class, productId));",
                "return sf.withSession { session ->\n    session.find(Product::class.java, productId)\n}"));
        var grid = grid(1);
        grid.add(moduleCard(
                "Persistence",
                "Hibernate Reactive 5.1 CR3 and ORM 8 CR2 with Mutiny. DatabaseModule, ConnectionBaseInfo, "
                        + "env-var driven config, multi-database support, reactive sessions.",
                "com.guicedee:persistence",
                "persistence",
                "Persistence/Basic",
                "Use the injected Mutiny session factory to load an order asynchronously.",
                sourceUsage("Uni<Order> order = sf.withSession(s -> s.find(Order.class, id));",
                        "val order = sf.withSession { it.find(Order::class.java, id) }")));
        content.add(grid);
        return guideStep("data-persistence", "find-database-access-serialization-and-data-formats",
                "Read and write database records",
                "Configure a database module and inject the session factory into a repository.", content);
    }

    private WaStack<?> buildFormats() {
        var content = new WaStack<>();
        content.add(sourceExample("Write a CSV row with quoted fields",
                "try (var csv = new CSVPrinter(writer, CSVFormat.DEFAULT)) {\n    csv.printRecord(\"A-12\", \"Cape Town, ZA\");\n}",
                "CSVPrinter(writer, CSVFormat.DEFAULT).use { csv ->\n    csv.printRecord(\"A-12\", \"Cape Town, ZA\")\n}"));
        var grid = grid(2);
        grid.add(moduleCard(
                "JSON Representation",
                "IJsonRepresentation adds toJson() and fromJson() helpers to your objects. "
                        + "Shared Jackson 3 ObjectMapper bindings keep JSON serialization consistent across DTOs and messages.",
                "com.guicedee.representations:json-representation",
                "json-representation",
                null,
                "Serialize an order that implements IJsonRepresentation.",
                sourceUsage("String json = order.toJson();",
                        "val json = order.toJson()")));
        grid.add(moduleCard(
                "Excel Representation",
                "Read XLSX worksheets into typed objects with IExcelRepresentation.fromExcel() and ExcelReader. "
                        + "The first row supplies field names for mapping spreadsheet records.",
                "com.guicedee.representations:excel-representation",
                "excel-representation",
                null,
                "Read the Orders worksheet using a reader implementing IExcelRepresentation.",
                sourceUsage("List<Order> rows = reader.fromExcel(stream, Order.class, \"Orders\");",
                        "val rows = reader.fromExcel(stream, Order::class.java, \"Orders\")")));
        grid.add(moduleCard(
                "XML Representation",
                "IXmlRepresentation provides toXml() and fromXml() helpers through Jakarta XML Binding (JAXB). "
                        + "Cached JAXB contexts support repeated object serialization and parsing.",
                "com.guicedee.representations:xml-representation",
                "xml-representation",
                null,
                "Serialize a JAXB-mapped order implementing IXmlRepresentation.",
                sourceUsage("String xml = order.toXml();",
                        "val xml = order.toXml()")));
        grid.add(moduleCard(
                "CSV — Apache Commons",
                "Read and write delimited records with CSVFormat, CSVParser and CSVPrinter. "
                        + "CSV support comes from the modular Apache Commons CSV service library.",
                "com.guicedee.services:commons-csv",
                "commons-csv",
                null,
                "Write a record to an open CSVPrinter. The printer handles quoting and delimiters.",
                sourceUsage("printer.printRecord(orderId, \"shipped\");",
                        "printer.printRecord(orderId, \"shipped\")")));
        content.add(grid);
        return guideStep("representations", "find-representations",
                "Choose a data format",
                "Use JSON or XML for service payloads and Excel or CSV for tabular data.", content);
    }

    private WaStack<?> buildObservation() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Check liveness and readiness",
                "curl --fail http://localhost:8080/health/live\ncurl --fail http://localhost:8080/health/ready", "bash"));
        var grid = grid(3);
        grid.add(moduleCard(
                "Health",
                "MicroProfile Health — @Liveness, @Readiness, @Startup. Auto-discovered checks, "
                        + "configurable paths, 2-second timeout, Kubernetes-ready.",
                "com.guicedee:health",
                "health",
                "Health/Basic",
                "Implement a liveness check that returns the current application status.",
                sourceUsage("@Liveness\npublic class Live implements HealthCheck {\n    public HealthCheckResponse call() {\n        return HealthCheckResponse.up(\"orders\");\n    }\n}",
                        "@Liveness\nclass Live : HealthCheck {\n    override fun call() = HealthCheckResponse.up(\"orders\")\n}")));
        grid.add(moduleCard(
                "Metrics",
                "MicroProfile Metrics — @Counted, @Timed, @Gauge. "
                        + "Prometheus and Graphite reporting. Automatic endpoint registration.",
                "com.guicedee:metrics",
                "metrics",
                "Metrics/Basic",
                "Count entries into this injected service method.",
                sourceUsage("@Counted(name = \"orders\")\npublic void submit(Order order) { queue.add(order); }",
                        "@Counted(name = \"orders\")\nopen fun submit(order: Order) { queue.add(order) }")));
        grid.add(moduleCard(
                "Telemetry",
                "@Trace, @SpanAttribute, @TelemetryOptions. OpenTelemetry with OTLP export "
                        + "to Tempo/Jaeger. Log4j2 appender for trace-correlated logs.",
                "com.guicedee:telemetry",
                "telemetry",
                "Telemetry/Basic",
                "Attach the order ID to the span for this operation.",
                sourceUsage("@Trace(\"ship\")\npublic void ship(@SpanAttribute(\"order.id\") String id) {\n    dispatch(id);\n}",
                        "@Trace(\"ship\")\nopen fun ship(@SpanAttribute(\"order.id\") id: String) {\n    dispatch(id)\n}")));
        grid.add(moduleCard(
                "Fault Tolerance",
                "MicroProfile Fault Tolerance — @Retry, @CircuitBreaker, @Timeout, "
                        + "@Bulkhead, @Fallback. Guice AOP interception.",
                "com.guicedee:fault-tolerance",
                "fault-tolerance",
                "FaultTolerance/Basic",
                "Retry an idempotent read with a short delay.",
                sourceUsage("@Retry(maxRetries = 2, delay = 200)\npublic Order lookup(String id) { return client.find(id); }",
                        "@Retry(maxRetries = 2, delay = 200)\nopen fun lookup(id: String): Order = client.find(id)")));
        grid.add(moduleCard(
                "Config",
                "MicroProfile Config with SmallRye — @ConfigProperty, "
                        + "env vars → system props → properties files. Type conversion.",
                "com.guicedee:config",
                "config",
                "Config/Basic",
                "Supply a default value when the application name has no override.",
                sourceUsage("@ConfigProperty(name = \"app.name\", defaultValue = \"orders\")\nprivate String name;",
                        "@ConfigProperty(name = \"app.name\", defaultValue = \"orders\")\nlateinit var name: String")));
        content.add(grid);
        return guideStep("observability", "find-health-metrics-tracing-and-configuration",
                "Monitor and configure a service",
                "Start with a health probe. Add metrics and tracing to diagnose failures, then configure retries for transient errors.", content);
    }

    private WaStack<?> buildBrokers() {
        var content = new WaStack<>();
        content.add(sourceExample("Bind a Kafka consumer to an existing topic",
                "@KafkaTopicDefinition(\"order-events\")\npublic class Orders implements KafkaTopicConsumer<String, String> {\n    public void consume(KafkaConsumerRecord<String, String> record) {\n        System.out.println(record.value());\n    }\n}",
                "@KafkaTopicDefinition(\"order-events\")\nclass Orders : KafkaTopicConsumer<String, String> {\n    override fun consume(record: KafkaConsumerRecord<String, String>) {\n        println(record.value())\n    }\n}"));
        var grid = grid(3);
        grid.add(moduleCard(
                "RabbitMQ",
                "Annotation-driven message queues and exchanges. Auto-recovery, "
                        + "Vert.x RabbitMQ client, @RabbitConnectionOptions.",
                "com.guicedee:rabbitmq",
                "rabbitmq",
                "RabbitMQ/Basic",
                "Place the handler in a class configured with RabbitConnectionOptions.",
                sourceUsage("@RabbitExchange(\"orders\")\n@RabbitQueue(\"order.created\")\npublic void created(Order order) { save(order); }",
                        "@RabbitExchange(\"orders\")\n@RabbitQueue(\"order.created\")\nfun created(order: Order) { save(order) }")));
        grid.add(moduleCard(
                "Kafka",
                "Annotation-driven Apache Kafka integration. @KafkaConnectionOptions, "
                        + "@KafkaTopicDefinition, consumers, publishers, admin client, "
                        + "worker threads, and call-scoped message handling via Vert.x Kafka Client.",
                "com.guicedee:kafka",
                "kafka",
                "Kafka/Basic",
                "Use the topic name declared by your Kafka configuration as the qualifier.",
                sourceUsage("@Inject @Named(\"order-events\")\nprivate KafkaTopicPublisher publisher;",
                        "@Inject @Named(\"order-events\")\nlateinit var publisher: KafkaTopicPublisher")));
        grid.add(moduleCard(
                "IBM MQ",
                "Annotation-driven IBM MQ integration via JMS client. "
                        + "@IBMMQConnectionOptions, @IBMMQQueueDefinition, consumers, "
                        + "publishers, and environment variable overrides.",
                "com.guicedee:ibmmq",
                "ibmmq",
                "IBMMQ/Basic",
                "Use the declared queue name to select the publisher.",
                sourceUsage("@Inject @Named(\"DEV.QUEUE.1\")\nprivate IBMMQPublisher publisher;",
                        "@Inject @Named(\"DEV.QUEUE.1\")\nlateinit var publisher: IBMMQPublisher")));
        content.add(grid);
        return guideStep("integration", "find-messaging-api-documentation-serial-ports-and-web-services",
                "Choose a message broker",
                "Select the integration that matches the broker and destination used by your service.", content);
    }

    private WaStack<?> buildApi() {
        var content = new WaStack<>();
        content.add(codeBlockWithTitle("Download the OpenAPI document",
                "curl --fail http://localhost:8080/openapi.json -o openapi.json", "bash"));
        var grid = grid(3);
        grid.add(moduleCard(
                "OpenAPI",
                "Auto-generated OpenAPI 3.x specification from @Path annotations. "
                        + "Served at /openapi. Runtime schema generation.",
                "com.guicedee:openapi",
                "openapi",
                "OpenAPI/Basic",
                "Inspect the generated API document after starting a REST application.",
                fixedUsage("curl --fail http://localhost:8080/openapi.json", "bash")));
        grid.add(moduleCard(
                "Swagger UI",
                "Interactive API browser at /swagger/. Auto-configured from " + "the OpenAPI specification.",
                "com.guicedee:swagger-ui",
                "swagger-ui",
                "OpenAPI/Basic",
                "Check the interactive documentation endpoint with OpenAPI enabled.",
                fixedUsage("curl --fail --location http://localhost:8080/swagger/", "bash")));
        grid.add(moduleCard(
                "Web Services",
                "Apache CXF SOAP integration. WSDL-first or code-first " + "web services with Guice injection.",
                "com.guicedee:web-services",
                "webservices",
                "WebServices/Basic",
                "Declare a SOAP operation on the service contract and implement it in the endpoint.",
                sourceUsage("@WebService\npublic interface HelloService {\n    @WebMethod String hello(@WebParam(name = \"name\") String name);\n}",
                        "@WebService\ninterface HelloService {\n    @WebMethod fun hello(@WebParam(name = \"name\") name: String): String\n}")));
        content.add(grid);
        return guideStep("api-modules", "find-api-modules",
                "Publish an API contract",
                "Generate an OpenAPI document for REST clients, expose Swagger UI or implement a SOAP contract.", content);
    }

    private WaStack<?> buildDevices() {
        var content = new WaStack<>();
        content.add(sourceExample("Inject the default mail service",
                "@Inject @Named(\"default\")\nprivate MailService mail;",
                "@Inject @Named(\"default\")\nlateinit var mail: MailService"));
        var grid = grid(2);
        grid.add(moduleCard(
                "Cerial",
                "Modular serial port communications in Java. @Named port injection, "
                        + "auto-reconnect, idle monitoring, and health reporting.",
                "com.guicedee:cerial",
                "cerial",
                "Cerial/Basic",
                "Select the serial connection registered under port name 1.",
                sourceUsage("@Inject @Named(\"1\")\nprivate CerialPortConnection<?> port;",
                        "@Inject @Named(\"1\")\nlateinit var port: CerialPortConnection<*>")));
        grid.add(moduleCard(
                "Mail Client",
                "Annotation-driven SMTP mail client with @MailConnectionOptions, "
                        + "MailService, and session pooling.",
                "com.guicedee:mail-client",
                "mail-client",
                "MailClient/Basic",
                "Inject the mail service for the default SMTP connection.",
                sourceUsage("@Inject @Named(\"default\")\nprivate MailService mail;",
                        "@Inject @Named(\"default\")\nlateinit var mail: MailService")));
        content.add(grid);
        return guideStep("device-modules", "find-device-modules",
                "Connect a serial device or mail server",
                "Use named injection to select a configured device or SMTP connection.", content);
    }

    private WaStack<?> buildCluster() {
        var content = new WaStack<>();
        content.add(sourceExample("Look up a registration by name",
                "ServiceRegistry.get(\"orders\").ifPresent(System.out::println);",
                "ServiceRegistry.get(\"orders\").ifPresent { println(it) }"));
        var grid = grid(2);
        grid.add(moduleCard(
                "Hazelcast",
                "Explicit Vert.x cluster activation, owned members/clients and JCache. "
                        + "Shared maps and cross-node events; dependency presence alone stays unclustered.",
                "com.guicedee:hazelcast",
                "hazelcast",
                "Hazelcast/Basic",
                "Read a distributed map from the lifecycle-managed Hazelcast instance.",
                sourceUsage("IMap<String, String> orders = hazelcast.getMap(\"orders\");",
                        "val orders = hazelcast.getMap<String, String>(\"orders\")")));
        grid.add(moduleCard(
                "Service Registry",
                "Named service registry with health-aware resolution. @RegisteredService annotations, "
                        + "auto-constructed URLs from cloud DNS, periodic health monitoring, OpenAPI spec merge, "
                        + "GraphQL schema stitching, and environment-filtered discovery.",
                "com.guicedee:service-registry",
                "service-registry",
                "ServiceRegistry/Basic",
                "Resolve the current address for a registered service.",
                sourceUsage("String url = ServiceRegistry.url(\"orders\");",
                        "val url = ServiceRegistry.url(\"orders\")")));
        content.add(grid);
        return guideStep("cluster-modules", "find-cluster-modules",
                "Share state and register services",
                "Use Hazelcast for shared data and the service registry to locate a named service.", content);
    }

    private WaStack<?> buildDiscovery() {
        var content = new WaStack<>();
        content.add(sourceExample("Read the detected service and region",
                "String name = runtimeInfo.getServiceName();\nString region = runtimeInfo.getRegion();",
                "val name = runtimeInfo.serviceName\nval region = runtimeInfo.region"));
        var grid = grid(2);
        grid.add(moduleCard(
                "Service Discovery",
                "Vert.x Service Resolver integration. Client-side service discovery via "
                        + "Kubernetes endpoints or DNS SRV records, pluggable IServiceResolverProvider SPI, "
                        + "round-robin load balancing, and environment-driven configuration.",
                "com.guicedee:service-discovery",
                "service-discovery",
                "ServiceDiscovery/Basic",
                "Select the resolver when starting the service. Give the deployment access to its namespace.",
                fixedUsage("SERVICE_RESOLVER_TYPE=kubernetes\nSERVICE_RESOLVER_KUBE_NAMESPACE=orders", "properties")));
        grid.add(moduleCard(
                "Consul",
                "HashiCorp Consul integration for Guiced. Annotation-driven @ConsulOptions for connection "
                        + "configuration, automatic service registration with health checks, "
                        + "deregistration on shutdown, ACL token support, and KV config prefix.",
                "com.guicedee:consul",
                "consul",
                null,
                "Point the Consul client at a development agent.",
                sourceUsage("@ConsulOptions(host = \"localhost\", port = 8500)\npublic class Orders {}",
                        "@ConsulOptions(host = \"localhost\", port = 8500)\nclass Orders")));
        grid.add(moduleCard(
                "Consul Service Resolver",
                "Consul-based address resolver for the service-discovery module. Provides "
                        + "IServiceResolverProvider SPI implementation that queries Consul's health API "
                        + "for healthy service instances — enabling client-side load balancing via Consul.",
                "com.guicedee:consul-service-resolver",
                "consul-service-resolver",
                null,
                "Select the Consul provider for the service resolver.",
                sourceUsage("@ServiceResolverOptions(type = \"consul\")\npublic class Orders {}",
                        "@ServiceResolverOptions(type = \"consul\")\nclass Orders")));
        grid.add(moduleCard(
                "Runtime Autoconfigure",
                "Cloud runtime detection SPI. Auto-detects Azure Container Apps, AWS ECS/Lambda, "
                        + "GCP Cloud Run, DigitalOcean App Platform, and Kubernetes — populates service name, "
                        + "hostname, port, region, and replica identity for all Guiced modules.",
                "com.guicedee:runtime-autoconfigure",
                "runtime-autoconfigure",
                null,
                "Read the service name from the injected CloudRuntimeInfo.",
                sourceUsage("String name = runtimeInfo.getServiceName();",
                        "val name = runtimeInfo.serviceName")));
        content.add(grid);
        return guideStep("discovery-modules", "find-discovery-modules",
                "Resolve services in the cloud",
                "Choose a resolver for the deployment platform or use runtime detection. Add the Consul resolver to use a Consul service catalog.", content);
    }

    private WaStack<?> buildMigration() {
        var content = new WaStack<>();
        content.add(sourceExample("Keep request state in a scoped component",
                "@RequestScoped\npublic class RequestState {\n    public String requestId;\n}",
                "@RequestScoped\nopen class RequestState {\n    var requestId: String? = null\n}"));
        var grid = grid(1);
        grid.add(moduleCard(
                "CDI bridge for migration and portability",
                "The optional bridge supports @ApplicationScoped, @RequestScoped, @Dependent and selected BeanManager operations, "
                        + "so shared components can keep their CDI annotations.",
                "com.guicedee:cdi",
                "cdi",
                "CDI/Basic",
                "Keep the existing bean scope when moving a component to the optional CDI bridge.",
                sourceUsage("@ApplicationScoped\npublic class OrderService {}",
                        "@ApplicationScoped\nopen class OrderService")));
        content.add(grid);
        return guideStep("migration-compatibility", "find-reusing-existing-components-with-guice",
                "Reuse CDI components with Guice",
                "Add the optional bridge only to services that need existing CDI scopes or selected BeanManager operations.", content);
    }

    private WaCard<?> moduleCard(
            String title, String description, String artifact, String moduleId, String examplePath,
            String explanation, UsageSample usage) {
        var card = new WaCard<>();
        card.setAppearance(Appearance.Outlined);

        card.addClass("feature-card module-card");
        var header = new DivSimple<>();
        var headerCluster = new WaCluster<>();
        headerCluster.setGap(PageSize.Small);
        headerCluster.split();
        headerCluster.add(headingText("h3", "m", title));
        if (examplePath != null) {
            headerCluster.add(exampleHeaderIcon(examplePath));
        }
        header.add(headerCluster);
        card.withHeader(header);

        var stack = new WaStack<>();
        stack.setGap(PageSize.Small);

        var body = bodyText(description, "m");
        body.setWaColorText("quiet");
        stack.add(body);

        card.add(stack);

        var footer = new WaStack<>();
        footer.setGap(PageSize.Small);

        String[] coordinates = artifact.split(" \\+ ");
        for (String coordinate : coordinates) footer.add(coordinateBlock(coordinate));

        var buttons = new WaCluster<>();
        buttons.setGap(PageSize.ExtraSmall);

        var cta = new WaButton<>();
        cta.setText("Documentation");
        cta.setVariant(Variant.Brand);
        cta.setAppearance(Appearance.Outlined);
        cta.addAttribute("(click)", "openReadme('" + moduleId + "', '" + escapeAngular(title) + "')");
        buttons.add(cta);

        footer.add(buttons);
        card.withFooter(footer);
        return withUsage(card, title, explanation, usage, moduleDependencies(coordinates));
    }

    @Override
    public List<String> fields() {
        var f = new ArrayList<>(super.fields());
        f.add("readmeDialogOpen = false;");
        f.add("readmeModuleTitle = '';");
        f.add("readmeSrc = '';");
        f.add("currentRepoUrl = '';");
        f.add("""
                readmeUrls: Record<string, string> = {
                    'inject': 'https://raw.githubusercontent.com/GuicedEE/GuicedInjection/refs/heads/master/README.md',
                    'client': 'https://raw.githubusercontent.com/GuicedEE/Client/refs/heads/master/README.md',
                    'vertx': 'https://raw.githubusercontent.com/GuicedEE/Guiced-Vert.x/refs/heads/master/README.md',
                    'web': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxWeb/refs/heads/master/README.md',
                    'rest': 'https://raw.githubusercontent.com/GuicedEE/RestServices/refs/heads/master/README.md',
                    'rest-client': 'https://raw.githubusercontent.com/GuicedEE/Rest-Client/refs/heads/master/README.md',
                    'websockets': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxSockets/refs/heads/master/README.md',
                    'persistence': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxPersistence/refs/heads/master/README.md',
                    'json-representation': '/reference/components/com.guicedee.modules.representations.json-representation.md',
                    'excel-representation': '/reference/components/com.guicedee.modules.representations.excel-representation.md',
                    'xml-representation': '/reference/components/com.guicedee.modules.representations.xml-representation.md',
                    'commons-csv': '/reference/components/com.guicedee.modules.services.commons-csv.md',
                    'health': 'https://raw.githubusercontent.com/GuicedEE/Health/refs/heads/master/README.md',
                    'metrics': 'https://raw.githubusercontent.com/GuicedEE/Metrics/refs/heads/master/README.md',
                    'telemetry': 'https://raw.githubusercontent.com/GuicedEE/GuicedTelemetry/refs/heads/master/README.md',
                    'fault-tolerance': 'https://raw.githubusercontent.com/GuicedEE/FaultTolerance/refs/heads/master/README.md',
                    'config': 'https://raw.githubusercontent.com/GuicedEE/microprofile-config/refs/heads/master/README.md',
                    'rabbitmq': 'https://raw.githubusercontent.com/GuicedEE/GuicedRabbit/refs/heads/master/README.md',
                    'kafka': 'https://raw.githubusercontent.com/GuicedEE/GuicedKafka/refs/heads/master/README.md',
                    'ibmmq': 'https://raw.githubusercontent.com/GuicedEE/GuicedIBMMQ/refs/heads/master/README.md',
                    'openapi': 'https://raw.githubusercontent.com/GuicedEE/OpenAPI/refs/heads/master/README.md',
                    'swagger-ui': 'https://raw.githubusercontent.com/GuicedEE/SwaggerUI/refs/heads/master/README.md',
                    'webservices': 'https://raw.githubusercontent.com/GedMarc/Guiced-WebServices/refs/heads/master/README.md',
                    'cerial': 'https://raw.githubusercontent.com/GedMarc/GuicedCerial/refs/heads/master/README.md',
                    'cdi': 'https://raw.githubusercontent.com/GuicedEE/GuicedCDI/refs/heads/master/README.md',
                    'mail-client': 'https://raw.githubusercontent.com/GuicedEE/MailClient/refs/heads/master/README.md',
                    'hazelcast': 'https://raw.githubusercontent.com/GuicedEE/Hazelcast/refs/heads/master/README.md',
                    'graphql': 'https://raw.githubusercontent.com/GuicedEE/GraphQL/refs/heads/master/README.md',
                'service-discovery': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxServiceDiscovery/refs/heads/master/README.md',
                'service-registry': 'https://raw.githubusercontent.com/GuicedEE/ServiceRegistry/refs/heads/master/README.md',
                'consul': 'https://raw.githubusercontent.com/GuicedEE/GuicedConsul/refs/heads/master/README.md',
                'consul-service-resolver': 'https://raw.githubusercontent.com/GuicedEE/GuicedConsulServiceResolver/refs/heads/master/README.md',
                'runtime-autoconfigure': 'https://raw.githubusercontent.com/GuicedEE/RuntimeAutoconfigure/refs/heads/master/README.md'
                };
                """);
        f.add("""
                referenceRepositories: Record<string, string> = {
                    'json-representation': 'https://github.com/GuicedEE/JsonRepresentation',
                    'excel-representation': 'https://github.com/GuicedEE/ExcelRepresentation',
                    'xml-representation': 'https://github.com/GuicedEE/XMLRepresentation',
                    'commons-csv': 'https://github.com/GuicedEE/Services'
                };
                """);
        return f;
    }

    @Override
    public List<String> methods() {
        var m = new ArrayList<>(super.methods());
        m.add("""
                openReadme(moduleId: string, title: string) {
                    this.readmeModuleTitle = title;
                    this.readmeSrc = this.readmeUrls[moduleId] || '';
                    const raw = this.readmeUrls[moduleId] || '';
                    const match = raw.match(/raw\\.githubusercontent\\.com\\/([^\\/]+\\/[^\\/]+)/);
                    this.currentRepoUrl = this.referenceRepositories[moduleId] || (match ? 'https://github.com/' + match[1] : '');
                    this.readmeDialogOpen = true;
                }
                """);
        return m;
    }
}
