package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-cloud-logging")
@NgRoutable(path = "platform/cloud-logging")
public class CloudLoggingPage extends WebsitePage<CloudLoggingPage> implements INgComponent<CloudLoggingPage> {
    public CloudLoggingPage() {
        add(buildCloudAwareLoggingSection());
    }

    private WaStack<?> buildCloudAwareLoggingSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(richText("Keep your Log4j2 calls and Lombok’s `@Log4j2`. Guiced configures logging before Guice modules load.", "m"));
        content.add(infoNote("An existing `log4j2.xml` or `log4j2.properties` on the classpath takes precedence over Guiced’s logging defaults."));

        content.add(codeBlockWithTitle("Cloud logging in action", """
                        # Local development — colorized, human-readable:
                        [2026-03-06 14:23:01.123] [c.e.myservice.OrderService ] [vert.x-eventloop-0 ] [INFO ] - Order 42 placed

                        # Cloud deployment — set one env var:
                        # CLOUD=true

                        # Same log line becomes structured JSON:
                        {"instant":{"epochSecond":1741270981,"nanoOfSecond":123000000},
                         "thread":"vert.x-eventloop-0",
                         "level":"INFO",
                         "loggerName":"com.example.myservice.OrderService",
                         "message":"Order 42 placed",
                         "contextMap":{"traceId":"abc123","spanId":"def456"}}""", "bash"));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("15rem");
        grid.setGap(PageSize.Medium);

        grid.add(usageCardHtml(
                "CLOUD=true → JSON logs",
                "Set the " + brandCode("CLOUD")
                        + " environment variable to 'true' and all console appenders switch to compact JSON layout automatically. "
                        + "No " + brandCode("log4j2.xml") + " required, no code changes — it's built into the "
                        + brandCode("GuiceContext") + " static initializer.",
                "One env var for production logging.",
                "Start the service in cloud mode. Check that each console record parses as JSON in your log collector.",
                fixedUsage("CLOUD=true java -jar orders.jar", "bash")));

        grid.add(usageCard(
                "Highlighted local output",
                "When CLOUD is not set, console output uses ANSI-highlighted patterns with colored log levels, "
                        + "fixed-width logger names, and thread identifiers. Debug and trace are easy to spot.",
                "Developer-friendly by default.",
                "Remove the cloud flag for a local run. Compare levels and thread names in an ANSI-capable terminal.",
                fixedUsage("env -u CLOUD java -jar orders.jar", "bash")));

        grid.add(usageCardHtml(
                "Rolling file appenders",
                brandCode("LogUtils.addFileRollingLogger()") + " creates daily/size-based rolling appenders. "
                        + "100 MB per file, 30 files retained, automatic rollover. "
                        + "In cloud mode, file loggers are skipped — only console JSON is emitted.",
                "Zero-config file rotation.",
                "In local mode, choose a writable log directory. Emit a test record and check the active file before testing rollover.",
                sourceUsage("LogUtils.addFileRollingLogger(\"orders\", \"logs\");",
                        "LogUtils.addFileRollingLogger(\"orders\", \"logs\")")));

        grid.add(usageCardHtml(
                "@InjectLogger",
                "Inject named Log4j2 loggers into any Guice-managed class with " + brandCode("@InjectLogger(\"name\")")
                        + ". " + "No static Logger fields, no LoggerFactory calls. The "
                        + brandCode("Log4JTypeListener") + " wires them automatically.",
                "Clean, testable logging.",
                "Inject a named logger into a Guice-managed service. Filter by orders to follow its messages.",
                sourceUsage("@InjectLogger(\"orders\")\nprivate Logger log;",
                        "@field:InjectLogger(\"orders\")\nprivate lateinit var log: Logger")));

        grid.add(usageCardHtml(
                "Log4JConfigurator SPI",
                "Need custom appenders or filters? Implement " + brandCode("Log4JConfigurator") + " and register via "
                        + brandCode("ServiceLoader") + ". "
                        + "Your configurator runs during static initialization — before any application code logs.",
                "Full programmatic control.",
                "Register the configurator in module-info.java. Confirm the first application message uses its layout.",
                fixedUsage("provides com.guicedee.client.services.Log4JConfigurator\n    with example.OrdersLogging;", "jpms")));

        grid.add(usageCardHtml(
                "Dynamic layout switching",
                "Call " + brandCode("GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON)")
                        + " at any time to switch all console appenders "
                        + "between CURRENT, FIXED, HIGHLIGHT, and JSON layouts. No restart required.",
                "Runtime control.",
                "Change the console layout during a diagnostic run. Inspect the next record to confirm the switch.",
                sourceUsage("GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON);",
                        "GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON)")));

        grid.add(usageCardHtml(
                "Log level via environment",
                "Set " + brandCode("LOG_LEVEL") + ", " + brandCode("GUICEDEE_LOG_LEVEL") + ", or "
                        + brandCode("guicedee.log.level") + " to control the root logger level. " + "Or use "
                        + brandCode("DEBUG=true") + " / " + brandCode("TRACE=true")
                        + " for quick toggle. All resolved at startup, overridable at deploy time.",
                "No log4j2.xml needed.",
                "Enable debug output for a single process. Return to the usual level after reproducing the issue.",
                fixedUsage("LOG_LEVEL=DEBUG java -jar orders.jar", "bash")));

        grid.add(usageCard(
                "OpenTelemetry log correlation",
                "When the telemetry module is active, an OpenTelemetry Log4j2 appender is auto-registered. "
                        + "Log records are correlated with active trace spans and exported via OTLP alongside your traces.",
                "Logs + traces in one view.",
                "Enable log export with tracing. Log inside a traced method and compare its trace ID with the corresponding span in the collector.",
                fixedUsage("TELEMETRY_ENABLED=true\nTELEMETRY_EXPORT_LOGS=true\nTELEMETRY_CONFIGURE_LOGS=true", "properties")));

        content.add(grid);

        content.add(codeBlockWithTitle("Common logging environment variables", """
                        # Switch to JSON for cloud log aggregators
                        CLOUD=true

                        # Control the root log level (choose one)
                        LOG_LEVEL=INFO
                        GUICEDEE_LOG_LEVEL=DEBUG

                        # Quick toggles
                        DEBUG=true
                        TRACE=true

                        # Programmatic switch at runtime (no restart)
                        GuiceContext.setConsoleLayout(ConsoleLayoutOption.JSON);
                        GuiceContext.setDefaultLogLevel(Level.DEBUG);""", "properties"));

        content.add(richText("With `CLOUD=true`, capture DEBUG and INFO on stdout, and WARN, ERROR and FATAL on stderr. Guiced skips the rolling file appender, so the container needs no log volume.", "m"));

        return platformPage(PlatformTopic.CLOUD_LOGGING,
                "Send JSON logs to your collector",
                "Set CLOUD=true for compact JSON. Local runs use colour-coded console output.",
                content);
    }
}
