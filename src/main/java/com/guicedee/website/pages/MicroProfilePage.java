package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-micro-profile")
@NgRoutable(path = "platform/micro-profile")
public class MicroProfilePage extends WebsitePage<MicroProfilePage> implements INgComponent<MicroProfilePage> {
    public MicroProfilePage() {
        add(buildMicroProfileSection());
    }

    private WaStack<?> buildMicroProfileSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(headingText("h2", "l", "Add a health check to a Guice service"));
        content.add(richText("Add `com.guicedee:health` to your Guiced application. With discovery enabled, Guiced finds the check at startup and registers it on the Vert.x router. Open `/health/live` to see the result.", "m"));
        content.add(sourceExample("OrdersLiveness.java · A check for the orders service", """
                package example.orders;

                import org.eclipse.microprofile.health.HealthCheck;
                import org.eclipse.microprofile.health.HealthCheckResponse;
                import org.eclipse.microprofile.health.Liveness;

                @Liveness
                public final class OrdersLiveness implements HealthCheck {
                    @Override
                    public HealthCheckResponse call() {
                        return HealthCheckResponse.named("orders").up().build();
                    }
                }""", """
                package example.orders

                import org.eclipse.microprofile.health.HealthCheck
                import org.eclipse.microprofile.health.HealthCheckResponse
                import org.eclipse.microprofile.health.Liveness

                @Liveness
                class OrdersLiveness : HealthCheck {
                    override fun call(): HealthCheckResponse {
                        return HealthCheckResponse.named("orders").up().build()
                    }
                }"""));
        content.add(moduleExample("module-info.java · Guiced Web and Health", """
                module example.orders {
                    requires com.guicedee.guicedinjection;
                    requires com.guicedee.vertx.web;
                    requires com.guicedee.health;
                    opens example.orders to com.google.guice;
                }"""));
        content.add(headingText("h2", "l", "Choose the integrations you need"));
        content.add(richText("Keep your existing Guice bindings. Add individual modules for the APIs your service uses. For everyday settings, start with [Guiced’s built-in defaults](/platform/configuration).", "m"));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("16rem");
        grid.setGap(PageSize.Medium);

        grid.add(usageCardHtml(
                "MicroProfile Config",
                "Inject configuration with " + brandCode("@ConfigProperty")
                        + ". Default sources include system properties, environment variables and "
                        + brandCode("META-INF/microprofile-config.properties") + ". Profile support included.",
                "SmallRye Config under the hood.",
                "Inject a timeout with a fallback. Set orders.timeout in your config source and restart to check the override.",
                sourceUsage("@Inject @ConfigProperty(name = \"orders.timeout\", defaultValue = \"500\")\nint timeoutMillis;",
                        "@field:Inject\n@field:ConfigProperty(name = \"orders.timeout\", defaultValue = \"500\")\nvar timeoutMillis: Int = 500")));

        grid.add(usageCardHtml(
                "MicroProfile Health",
                "Standard " + brandCode("@Liveness") + ", " + brandCode("@Readiness") + ", and " + brandCode("@Startup")
                        + " health checks. " + "Discovered by " + brandCode("ClassGraph") + " and exposed as "
                        + brandCode("/health") + " JSON endpoints on the " + brandCode("Vert.x Router") + ".",
                "Kubernetes-ready out of the box.",
                "Implement HealthCheck on a class marked with @Liveness. Look for orders in the health response.",
                sourceUsage("public HealthCheckResponse call() {\n    return HealthCheckResponse.up(\"orders\");\n}",
                        "override fun call(): HealthCheckResponse = HealthCheckResponse.up(\"orders\")")));

        grid.add(usageCardHtml(
                "MicroProfile Metrics",
                brandCode("@Counted") + ", " + brandCode("@Timed") + ", " + brandCode("@Gauge")
                        + " — backed by Dropwizard Metrics with a Prometheus scrape endpoint. "
                        + "Add the module and your metrics are live.",
                "Prometheus + Graphite reporting.",
                "Count service calls. Invoke the method twice and check the change in the exported counter.",
                sourceUsage("@Counted(name = \"ordersCreated\")\npublic Order create(Order order) { return repository.save(order); }",
                        "@Counted(name = \"ordersCreated\")\nopen fun create(order: Order): Order = repository.save(order)")));

        grid.add(usageCardHtml(
                "MicroProfile Fault Tolerance",
                brandCode("@Retry") + ", " + brandCode("@CircuitBreaker") + ", " + brandCode("@Timeout") + ", "
                        + brandCode("@Bulkhead") + ", " + brandCode("@Fallback") + " — "
                        + "resilience patterns wired through " + brandCode("Guice") + " AOP interception.",
                "Production resilience, zero effort.",
                "Retry a read after a transient failure. Two retries allow at most three attempts including the initial call.",
                sourceUsage("@Retry(maxRetries = 2)\npublic Stock lookup() { return inventory.fetch(); }",
                        "@Retry(maxRetries = 2)\nopen fun lookup(): Stock = inventory.fetch()")));

        grid.add(usageCardHtml(
                "MicroProfile OpenAPI",
                "OpenAPI 3.1 spec generation from your JAX-RS annotations. " + "Served at " + brandCode("/openapi.json")
                        + " and " + brandCode("/openapi.yaml") + " with zero configuration.",
                "Swagger UI auto-mounts at /swagger/.",
                "After adding an annotated resource, inspect paths in the generated document and check the expected HTTP operation.",
                fixedUsage("curl -fsS http://localhost:8080/openapi.json", "bash")));

        grid.add(usageCardHtml(
                "OpenTelemetry",
                brandCode("@Trace") + " and " + brandCode("@SpanAttribute")
                        + " for distributed tracing. OTLP export to Tempo, Jaeger, or any collector. "
                        + brandCode("Uni") + "-aware — spans complete when the reactive chain resolves.",
                "Correlated logs via Log4j2 appender.",
                "Name a span and attach a non-sensitive region code. Filter the trace viewer by that region.",
                sourceUsage("@Trace(\"stock.lookup\")\npublic Stock lookup(@SpanAttribute(\"region\") String region) {\n    return inventory.fetch(region);\n}",
                        "@Trace(\"stock.lookup\")\nopen fun lookup(@SpanAttribute(\"region\") region: String): Stock =\n    inventory.fetch(region)")));

        content.add(grid);
        content.add(richText("See the [telemetry guide](/platform/telemetry) for OTLP endpoints, trace propagation and log export.", "m"));

        content.add(headingText("h2", "l", "Porting an existing CDI application?"));
        content.add(richText("Guice supports `jakarta.inject.Inject` directly. You can keep your Jakarta REST resources.", "m"));
        content.add(infoNote("For `@ApplicationScoped` or `@RequestScoped`, add the [optional CDI bridge](/reference/components/com.guicedee.cdi.md). It handles scope discovery and lifecycle events."));

        return platformPage(PlatformTopic.MICRO_PROFILE,
                "Guice for injection. Vert.x for reactive I/O.",
                "You can bring familiar MicroProfile APIs into a Guice service one at a time, from a single health check to distributed tracing.",
                content);
    }
}
