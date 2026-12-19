package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.tooltip.TooltipPlacement;
import com.jwebmp.webawesome.components.tooltip.WaTooltip;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.webawesome.components.dialog.WaDialog;
import com.jwebmp.plugins.markdown.Markdown;

import java.util.ArrayList;
import java.util.List;

@NgComponent("guicedee-module-categories")
@NgRoutable(path = "platform/module-categories")
public class ModuleCategoriesPage extends WebsitePage<ModuleCategoriesPage> implements INgComponent<ModuleCategoriesPage> {
    public ModuleCategoriesPage() {
        add(buildPluginSection());
        buildReadmeDialog();
    }

    private WaStack<?> buildPluginSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);
        content.add(infoNote("Know the artifact name? Search the [full module catalog](/platform/full-module-catalog) for its Maven coordinates."));
        content.add(category("Web APIs",
                pluginCard(
                        "REST (JAX-RS)",
                        brandCode("@Path") + "/" + brandCode("@GET") + "/" + brandCode("@POST")
                                + " routes auto-registered on Vert.x Router via " + brandCode("ClassGraph")
                                + ". Full parameter binding.",
                        "rest",
                        "Rest/Basic"),
                pluginCard(
                        "WebSockets",
                        "RFC 6455 with call-scoped connections, action-based routing, and group broadcasting.",
                        "websockets",
                        "WebSockets/Basic"),
                pluginCard(
                        "GraphQL",
                        "SPI-driven schema at " + brandCode("/graphql") + " with HTTP + WebSocket + optional "
                                + brandCode("GraphiQL") + " IDE.",
                        "graphql",
                        "GraphQL/Basic"),
                pluginCard(
                        "Web Services",
                        "SOAP/JAX-WS via Apache CXF. " + brandCode("@WebService") + " endpoints, WS-Security.",
                        "webservices",
                        "WebServices/Basic"),
                pluginCard(
                        "OpenAPI",
                        "OpenAPI 3.1 spec at " + brandCode("/openapi.json") + " + " + brandCode("/openapi.yaml")
                                + " from JAX-RS annotations.",
                        "openapi",
                        "OpenAPI/Basic"),
                pluginCard(
                        "Swagger UI",
                        "Browsable UI at " + brandCode("/swagger/") + " with zero code. Just add the dependency.",
                        "swagger-ui",
                        "OpenAPI/Basic")));

        content.add(category("Data and messaging",
                pluginCard(
                        "Persistence",
                        brandCode("Hibernate Reactive 5.1 CR3 and ORM 8 CR2") + " + " + brandCode("Mutiny.SessionFactory")
                                + ". Multi-database, env-var driven.",
                        "persistence",
                        "Persistence/Basic"),
                pluginCard(
                        "RabbitMQ",
                        "Annotate connections, exchanges, queues, consumers, and publishers. Auto-recovery included.",
                        "rabbitmq",
                        "RabbitMQ/Basic"),
                pluginCard(
                        "Kafka",
                        "Annotation-driven Apache Kafka with Vert.x Kafka Client. " + brandCode("@KafkaConnectionOptions")
                                + ", " + brandCode("@KafkaTopicDefinition") + ", consumers, and publishers.",
                        "kafka",
                        "Kafka/Basic"),
                pluginCard(
                        "IBM MQ",
                        "Annotation-driven IBM MQ via JMS client. " + brandCode("@IBMMQConnectionOptions") + ", "
                                + brandCode("@IBMMQQueueDefinition") + ", consumers, and publishers.",
                        "ibmmq",
                        "IBMMQ/Basic")));

        content.add(category("Observability",
                pluginCard(
                        "Health",
                        brandCode("@Liveness") + ", " + brandCode("@Readiness") + ", " + brandCode("@Startup") + " checks at "
                                + brandCode("/health") + " as JSON.",
                        "health",
                        "Health/Basic"),
                pluginCard(
                        "Metrics",
                        "Dropwizard + MicroProfile. " + brandCode("@Counted") + ", " + brandCode("@Timed")
                                + ", Prometheus endpoint.",
                        "metrics",
                        "Metrics/Basic"),
                pluginCard(
                        "Telemetry",
                        "OpenTelemetry tracing with " + brandCode("@Trace") + ", OTLP export, Log4j2 correlation.",
                        "telemetry",
                        "Telemetry/Basic")));

        content.add(category("Configuration and integration",
                pluginCard(
                        "Config",
                        brandCode("@ConfigProperty") + " injection from env vars, system props, and properties files.",
                        "config",
                        "Config/Basic"),
                pluginCard(
                        "Fault Tolerance",
                        brandCode("@Retry") + ", " + brandCode("@CircuitBreaker") + ", " + brandCode("@Timeout") + ", "
                                + brandCode("@Bulkhead") + " via Guice AOP.",
                        "fault-tolerance",
                        "FaultTolerance/Basic"),
                pluginCard(
                        "Optional CDI bridge",
                        brandCode("@ApplicationScoped") + ", " + brandCode("@RequestScoped") + ", " + brandCode("BeanManager")
                                + " for migration or code portability on Guice.",
                        "cdi",
                        "CDI/Basic"),
                pluginCard(
                        "Serial (Cerial)",
                        brandCode("@Named") + " port injection, auto-reconnect, idle monitoring, health reporting.",
                        "cerial",
                        "Cerial/Basic")));

        return platformPage(PlatformTopic.MODULE_CATEGORIES,
                "Choose modules by task",
                "Open a module for documentation or follow its example link to see it in use.",
                content);
    }

    private void buildReadmeDialog() {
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
        var issuesLink = new com.jwebmp.core.base.html.Link<>("{{currentRepoUrl + '/issues'}}", "_blank");
        var issuesIcon = new WaIcon<>("bug");
        issuesIcon.addStyle("cursor", "pointer");
        issuesIcon.addStyle("font-size", "var(--wa-font-size-l)");
        issuesLink.add(issuesIcon);
        issuesLink.add(new WaTooltip<>(issuesIcon).setText("Log an Issue").setPlacement(TooltipPlacement.Top));
        actions.add(issuesLink);

        headerCluster.add(actions);
        dialogHeader.add(headerCluster);
        dialog.add(dialogHeader);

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

    @Override
    public List<String> fields() {
        var f = new ArrayList<>(super.fields());
        f.add("readmeDialogOpen = false;");
        f.add("readmeModuleTitle = '';");
        f.add("readmeSrc = '';");
        f.add("currentRepoUrl = '';");
        f.add("""
                readmeUrls: Record<string, string> = {
                    'rest': 'https://raw.githubusercontent.com/GuicedEE/RestServices/refs/heads/master/README.md',
                    'websockets': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxSockets/refs/heads/master/README.md',
                    'persistence': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxPersistence/refs/heads/master/README.md',
                    'rabbitmq': 'https://raw.githubusercontent.com/GuicedEE/GuicedRabbit/refs/heads/master/README.md',
                    'kafka': 'https://raw.githubusercontent.com/GuicedEE/GuicedKafka/refs/heads/master/README.md',
                    'ibmmq': 'https://raw.githubusercontent.com/GuicedEE/GuicedIBMMQ/refs/heads/master/README.md',
                    'health': 'https://raw.githubusercontent.com/GuicedEE/Health/refs/heads/master/README.md',
                    'metrics': 'https://raw.githubusercontent.com/GuicedEE/Metrics/refs/heads/master/README.md',
                    'telemetry': 'https://raw.githubusercontent.com/GuicedEE/GuicedTelemetry/refs/heads/master/README.md',
                    'openapi': 'https://raw.githubusercontent.com/GuicedEE/OpenAPI/refs/heads/master/README.md',
                    'swagger-ui': 'https://raw.githubusercontent.com/GuicedEE/SwaggerUI/refs/heads/master/README.md',
                    'config': 'https://raw.githubusercontent.com/GuicedEE/microprofile-config/refs/heads/master/README.md',
                    'fault-tolerance': 'https://raw.githubusercontent.com/GuicedEE/FaultTolerance/refs/heads/master/README.md',
                    'webservices': 'https://raw.githubusercontent.com/GedMarc/Guiced-WebServices/refs/heads/master/README.md',
                    'cdi': 'https://raw.githubusercontent.com/GuicedEE/GuicedCDI/refs/heads/master/README.md',
                    'cerial': 'https://raw.githubusercontent.com/GedMarc/GuicedCerial/refs/heads/master/README.md',
                    'hazelcast': 'https://raw.githubusercontent.com/GuicedEE/Hazelcast/refs/heads/master/README.md',
                    'graphql': 'https://raw.githubusercontent.com/GuicedEE/GraphQL/refs/heads/master/README.md'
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
                    this.readmeDialogOpen = true;

                    const match = this.readmeSrc.match(/https:\\/\\/raw\\.githubusercontent\\.com\\/([^\\/]+)\\/([^\\/]+)/);
                    if (match) {
                        this.currentRepoUrl = `https://github.com/${match[1]}/${match[2]}`;
                    } else {
                        this.currentRepoUrl = 'https://github.com/GuicedEE';
                    }
                }
                """);
        return m;
    }

    private WaStack<?> category(String title, WaCard<?>... cards) {
        var section = new WaStack<>();
        section.setGap(PageSize.Medium);
        section.add(headingText("h2", "l", title));
        var grid = new WaGrid<>();
        grid.setMinColumnSize("16rem");
        grid.setGap(PageSize.Medium);
        for (var card : cards) grid.add(card);
        section.add(grid);
        return section;
    }

    private WaCard<?> pluginCard(String title, String htmlBody, String moduleId, String examplePath) {
        var card = new WaCard<>();
        card.setAppearance(Appearance.Outlined);
        card.addClass("feature-card");
        var description = bodyTextHtml(htmlBody, "m");
        description.addClass("feature-card-body");
        description.setWaColorText("quiet");
        card.add(description);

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

        var buttons = new com.jwebmp.webawesome.components.WaCluster<>();
        buttons.setGap(PageSize.ExtraSmall);

        var cta = new WaButton<>();
        cta.setText(escapeAngular("View module →"));
        cta.setVariant(Variant.Brand);
        cta.setAppearance(Appearance.Outlined);
        cta.addAttribute("(click)", "openReadme('" + moduleId + "', '" + escapeAngular(title) + "')");
        card.addClass("module-choice");
        card.addAttribute("(click)", "!$any($event.target).closest('a, button, wa-button, wa-icon-button') && openReadme('"
                + moduleId + "', '" + escapeAngular(title) + "')");
        buttons.add(cta);

        var footer = new DivSimple<>();
        footer.add(buttons);
        card.withFooter(footer);

        return card;
    }
}
