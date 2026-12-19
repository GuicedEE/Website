package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.components.NgIf;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-telemetry")
@NgRoutable(path = "platform/telemetry")
public class TelemetryPage extends WebsitePage<TelemetryPage> implements INgComponent<TelemetryPage> {
    public TelemetryPage() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.addClass("telemetry-guide");

        content.add(headingText("h2", "l", "Connect your service"));
        content.add(bodyTextHtml("Import <code>com.guicedee:bom:GuicedVersionHere</code> and add <code>com.guicedee:telemetry</code>. In <code>module-info.java</code>, declare <code>requires com.guicedee.telemetry;</code> and open traced packages to <code>com.google.guice</code>. Guiced discovers the startup and tracing services through <code>ServiceLoader</code>.", "m"));
        var kotlin = new NgIf("app.useKotlin()");
        kotlin.add(bodyTextHtml("For Kotlin, add <code>com.guicedee:kotlin:GuicedVersionHere</code> to the build and <code>requires com.guicedee.kotlin;</code> to <code>module-info.java</code>.", "s"));
        content.add(kotlin);
        content.add(codeBlockWithTitle("Example environment for an orders service", """
                TELEMETRY_ENABLED=true
                TELEMETRY_SERVICE_NAME=orders
                TELEMETRY_SERVICE_VERSION=1.4.0
                TELEMETRY_DEPLOYMENT_ENVIRONMENT=staging
                OTEL_EXPORTER_OTLP_ENDPOINT=http://collector:4318
                TELEMETRY_EXPORT_LOGS=false""", "properties"));
        content.add(richText("Traces go to http://collector:4318/v1/traces. If the collector accepts logs, enable TELEMETRY_EXPORT_LOGS=true. Set TELEMETRY_CONFIGURE_LOGS=true to install the Log4j2 appender automatically.", "m"));
        content.add(infoNote("Turning off log export also turns off automatic appender installation."));
        content.add(headingText("h2", "l", "Trace a method"));
        content.add(sourceExample("On a Guice-managed service", """
                import com.guicedee.telemetry.annotations.Trace;
                import com.guicedee.telemetry.annotations.SpanAttribute;

                public class OrderService {
                    @Trace("orders.lookup")
                    public String lookup(@SpanAttribute("order.id") String id) {
                        return id;
                    }
                }""", """
                import com.guicedee.telemetry.annotations.Trace
                import com.guicedee.telemetry.annotations.SpanAttribute

                open class OrderService {
                    @Trace("orders.lookup")
                    open fun lookup(@SpanAttribute("order.id") id: String): String {
                        return id
                    }
                }"""));
        content.add(richText("Call lookup() through the injected service so Guice can intercept it. Keep credentials and personal data out of span attributes. For custom HTTP boundaries, use GuicedTelemetry to extract the incoming W3C context and inject it into outbound headers. Use withSpan for Uni and Vert.x Future operations so completion or failure ends the span.", "m"));
        content.add(headingText("h2", "l", "Resolve settings and endpoints"));
        content.add(richText("You can configure telemetry entirely through environment settings. For defaults in code, place @TelemetryOptions on a scanned class. It takes priority over the @Telemetry alias. For each key, Guiced checks system properties, process environment variables, .env.local and .env in that order before using the configured default.", "m"));
        content.add(sourceExample("Optional annotation defaults", """
                @TelemetryOptions(
                    serviceName = "orders",
                    otlpEndpoint = "http://collector:4318",
                    exportLogs = false
                )
                public class OrdersTelemetry {}""", """
                @TelemetryOptions(
                    serviceName = "orders",
                    otlpEndpoint = "http://collector:4318",
                    exportLogs = false
                )
                class OrdersTelemetry {}"""));
        content.add(richText("For traces, OTEL_EXPORTER_OTLP_TRACES_ENDPOINT takes priority over TELEMETRY_TRACES_ENDPOINT. For logs, OTEL_EXPORTER_OTLP_LOGS_ENDPOINT takes priority over TELEMETRY_LOGS_ENDPOINT. Each of these settings takes a complete URL.", "m"));
        content.add(richText("If neither URL is set for a signal, the exporter appends /v1/traces or /v1/logs to the shared base URL. OTEL_EXPORTER_OTLP_ENDPOINT overrides TELEMETRY_OTLP_ENDPOINT. The default HTTP receiver uses port 4318.", "m"));
        content.add(headingText("h2", "l", "Configuration reference"));
        content.add(pageFilter("Filter telemetry settings", ".telemetry-setting"));
        var settings = grid(2);
        for (String[] row : VertxConfigurationCatalog.rows("Telemetry")) {
            if (row[0].startsWith("@Telemetry.")) continue;
            if (row[1].equals("(annotation only)")) {
                var card = settingCard(row[0], "Annotation only");
                card.addClass("telemetry-setting");
                settings.add(card);
                continue;
            }
            String annotation = row[0].startsWith("@TelemetryOptions.") ? inlineCode(row[0]) + " · " : "";
            String defaults = "Default " + displayDefault(row[4]);
            if (!annotation.isEmpty() && !displayDefault(row[3]).equals(displayDefault(row[4]))) {
                defaults += " without an annotation · " + displayDefault(row[3]) + " with an annotation";
            }
            var card = settingCard(row[1], annotation + inlineCode(row[2]) + " · " + defaults);
            card.addClass("telemetry-setting");
            settings.add(card);
        }
        content.add(settings);
        content.add(headingText("h2", "l", "Verify the pipeline"));
        content.add(richText("Send a request through lookup(). Look for the orders.lookup span under the orders service and confirm that downstream spans share the trace ID. If logs are enabled, compare their trace and span IDs. For a missing signal, check its full URL, the collector pipeline and TELEMETRY_USE_IN_MEMORY.", "m"));
        content.add(richText("For programmatic customization, implement GuiceTelemetryRegistration and register it as a JPMS service provider. Its configure method receives the OpenTelemetry instance and returns the instance or wrapper your application should use.", "m"));
        content.add(richText("See [all environment variables](/environment-variables#telemetry), [cloud logging](/platform/cloud-logging) and the [telemetry API reference](/reference/components/com.guicedee.telemetry.md).", "m"));

        add(platformPage(PlatformTopic.TELEMETRY,
                "Trace requests and correlate logs",
                "Connect Guiced GuicedVersionHere to an OpenTelemetry collector over OTLP/HTTP. Start with a service name and endpoint, then tune each signal independently.",
                content));
    }

    private WaCard<?> settingCard(String key, String note) {
        var heading = headingText("h3", "m", key);
        heading.setText(inlineCode(key));
        var card = featureCardHtml(heading, purpose(key), note);
        if (key.startsWith("@")) {
            return withUsage(card, key, "Call the method and look for the region attribute on the orders.lookup span.",
                    sourceUsage("@Trace(\"orders.lookup\")\npublic Order lookup(@SpanAttribute(\"region\") String region) {\n    return orders.find(region);\n}",
                            "@Trace(\"orders.lookup\")\nopen fun lookup(@SpanAttribute(\"region\") region: String): Order =\n    orders.find(region)"));
        }
        String value = switch (key) {
            case "TELEMETRY_SERVICE_NAME" -> "orders";
            case "TELEMETRY_SERVICE_VERSION" -> "1.4.0";
            case "TELEMETRY_DEPLOYMENT_ENVIRONMENT" -> "staging";
            case "TELEMETRY_OTLP_ENDPOINT", "OTEL_EXPORTER_OTLP_ENDPOINT" -> "http://collector:4318";
            case "TELEMETRY_TRACES_ENDPOINT", "OTEL_EXPORTER_OTLP_TRACES_ENDPOINT" -> "http://collector:4318/v1/traces";
            case "TELEMETRY_LOGS_ENDPOINT", "OTEL_EXPORTER_OTLP_LOGS_ENDPOINT" -> "http://collector:4318/v1/logs";
            case "TELEMETRY_MAX_BATCH_SIZE", "TELEMETRY_MAX_LOG_BATCH_SIZE" -> "256";
            case "HOSTNAME" -> "orders-01";
            case "TELEMETRY_ENABLED", "TELEMETRY_EXPORT_LOGS", "TELEMETRY_CONFIGURE_LOGS",
                 "TELEMETRY_USE_IN_MEMORY", "TELEMETRY_LOG_SIGNALS" -> "true";
            default -> null;
        };
        if (value == null) return card;
        return withUsage(card, key, "Set this environment variable before starting the service. " +
                "Send a test request and check the resulting signals in your configured exporter.",
                fixedUsage(key + "=" + value, "properties"));
    }

    private String displayDefault(String value) {
        return switch (value) {
            case "\"\"" -> "unset";
            case "derived from shared base" -> value;
            default -> inlineCode(value.replace("\"", ""));
        };
    }

    private String purpose(String key) {
        return switch (key) {
            case "@Trace.value" -> "Choose a span name. Leave it empty to derive the name from the class and method.";
            case "@SpanAttribute.value" -> "Name the captured parameter or return value. The default uses the parameter name or " + inlineCode("return_value") + ".";
            case "TELEMETRY_ENABLED" -> "Enable the Guiced telemetry SDK and exporters.";
            case "TELEMETRY_SERVICE_NAME" -> "Identify this service in trace and log searches.";
            case "TELEMETRY_SERVICE_VERSION" -> "Compare signals across application versions.";
            case "TELEMETRY_DEPLOYMENT_ENVIRONMENT" -> "Distinguish staging, production and other deployments.";
            case "TELEMETRY_OTLP_ENDPOINT" -> "Set the shared OTLP/HTTP collector base URL.";
            case "TELEMETRY_TRACES_ENDPOINT" -> "Send spans to a complete URL including the trace path.";
            case "TELEMETRY_LOGS_ENDPOINT" -> "Send log records to a complete URL including the logs path.";
            case "TELEMETRY_EXPORT_LOGS" -> "Export log records alongside spans.";
            case "TELEMETRY_CONFIGURE_LOGS" -> "Register the Log4j2 appender when log export is enabled.";
            case "TELEMETRY_USE_IN_MEMORY" -> "Capture signals in memory for tests instead of contacting the collector.";
            case "TELEMETRY_MAX_BATCH_SIZE" -> "Limit the number of spans in each export batch.";
            case "TELEMETRY_MAX_LOG_BATCH_SIZE" -> "Limit the number of log records in each export batch.";
            case "TELEMETRY_LOG_SIGNALS" -> "Enable verbose internal exporter diagnostics for troubleshooting.";
            case "HOSTNAME" -> "Set the " + inlineCode("host.name") + " resource attribute.";
            case "OTEL_EXPORTER_OTLP_ENDPOINT" -> "Override the shared collector base URL for network export.";
            case "OTEL_EXPORTER_OTLP_TRACES_ENDPOINT" -> "Override the complete trace URL, including " + inlineCode("/v1/traces") + ".";
            case "OTEL_EXPORTER_OTLP_LOGS_ENDPOINT" -> "Override the complete log URL, including " + inlineCode("/v1/logs") + ".";
            default -> "See the telemetry environment reference for this setting.";
        };
    }
}
