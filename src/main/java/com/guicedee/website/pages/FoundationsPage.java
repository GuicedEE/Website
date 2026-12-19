package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-foundations")
@NgRoutable(path = "platform/foundations")
public class FoundationsPage extends WebsitePage<FoundationsPage> implements INgComponent<FoundationsPage> {
    public FoundationsPage() {
        add(buildFoundationSection());
    }

    private WaStack<?> buildFoundationSection() {
        var grid = new WaGrid<>();
        grid.setMinColumnSize("15rem");
        grid.setGap(PageSize.Medium);

        grid.add(usageCardHtml(
                "Guice-first DI",
                "All lifecycle, routing, persistence, messaging, and telemetry are wired through a single "
                        + brandCode("Guice") + " injector. " + brandCode("@Inject")
                        + " works everywhere — in REST resources, health checks, WebSocket receivers, even in event bus consumers.",
                "One injector to rule them all.",
                "Ask Guice for the service in the constructor. A unit test can supply its own implementation directly.",
                sourceUsage("@Inject\npublic Orders(OrderService service) {\n    this.service = service;\n}",
                        "class Orders @Inject constructor(private val service: OrderService)")));

        grid.add(usageCardHtml(
                "Vert.x 5 reactive core",
                "Non-blocking HTTP, WebSockets, event bus, SQL clients, RabbitMQ, Kafka, and IBM MQ — all on the "
                        + brandCode("Vert.x") + " event loop " + "with " + brandCode("Mutiny") + " " + brandCode("Uni")
                        + "/" + brandCode("Multi") + " support throughout the stack.",
                "Built for modern runtime constraints.",
                "Transform an asynchronous lookup while the event loop continues serving other requests.",
                sourceUsage("return orders.findAsync(id).map(Order::status);",
                        "return orders.findAsync(id).map { it.status() }")));

        grid.add(usageCardHtml(
                "JPMS Level 3",
                "Every module ships a proper " + brandCode("module-info.java") + " with explicit "
                        + brandCode("exports") + ", " + brandCode("requires") + ", " + brandCode("provides") + ", and "
                        + brandCode("uses") + ". " + "Build JLink and JPackage distributables confidently.",
                "Real modules, not automatic modules.",
                "Give callers access to the public API while keeping implementation classes internal.",
                moduleUsage("module example.orders {\n    requires com.guicedee.rest;\n    exports example.orders.api;\n}")));

        grid.add(usageCardHtml(
                "SPI + ClassGraph",
                "Startup discovery finds modules, lifecycle hooks, REST resources, health checks and consumers.",
                "No manual registration required.",
                "Declare a provider in module-info.java. The consumer declares uses for the same service interface.",
                fixedUsage("provides example.api.Prices with example.store.StorePrices;", "jpms")));

        grid.add(usageCardHtml(
                "Defaults beside the code",
                "GuicedEE Web listens on port 8080 by default. Change it with "
                        + brandCode("@HttpServerOptions") + " on your service or supply "
                        + brandCode("HTTP_PORT") + " when you deploy.",
                "No extra configuration module required.",
                "Override the port for a second instance and request its health route if the health module is installed.",
                fixedUsage("HTTP_PORT=8081 java -jar orders.jar", "bash")));

        grid.add(usageCardHtml(
                "Your settings in Java",
                "Use the built-in " + brandCode("Environment") + " helper to keep each setting, its fallback and its validation together. "
                        + "Keep credentials in a secret store.",
                "Review the defaults alongside the code that uses them.",
                "Validate a numeric override at startup. Reject invalid values before accepting requests.",
                sourceUsage("int limit = Integer.parseInt(Environment.getSystemPropertyOrEnvironment(\"ORDER_LIMIT\", \"50\"));\nif (limit < 1) throw new IllegalArgumentException(\"ORDER_LIMIT\");",
                        "val limit = Environment.getSystemPropertyOrEnvironment(\"ORDER_LIMIT\", \"50\").toInt()\nrequire(limit > 0) { \"ORDER_LIMIT\" }")));

        grid.add(usageCardHtml(
                "One language, end to end",
                "Define REST endpoints, persistence, messaging and deployment logic in " + brandCode("Java") + ".",
                "Check types and refactor in your IDE.",
                "Return a typed result from a resource. Renaming the service method now updates the caller through your IDE.",
                sourceUsage("@GET\npublic List<Order> list() {\n    return orders.findAll();\n}",
                        "@GET\nfun list(): List<Order> = orders.findAll()")));

        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.add(grid);
        content.add(infoNote("Migrating existing CDI components? The [optional CDI bridge](/platform/micro-profile) lets you keep their scopes."));
        return platformPage(PlatformTopic.FOUNDATIONS,
                "Guice and Vert.x at the core",
                "Guice wires your services together. Vert.x handles reactive I/O.",
                content);
    }
}
