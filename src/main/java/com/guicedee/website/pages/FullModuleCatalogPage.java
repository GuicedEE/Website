package com.guicedee.website.pages;

import com.guicedee.website.catalog.ModuleCatalog;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.dialog.WaDialog;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.tooltip.TooltipPlacement;
import com.jwebmp.webawesome.components.tooltip.WaTooltip;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.plugins.markdown.Markdown;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

@NgComponent("guicedee-full-module-catalog")
@NgRoutable(path = "platform/full-module-catalog")
public class FullModuleCatalogPage extends WebsitePage<FullModuleCatalogPage> implements INgComponent<FullModuleCatalogPage> {
    public FullModuleCatalogPage() {
        add(buildModuleCatalogSection());
    }

    private static final Map<String, String> EXAMPLE_PATHS = Map.ofEntries(
            Map.entry("inject", "Inject/Basic"),
            Map.entry("vertx", "Vertx/Basic"),
            Map.entry("web", "Web/Basic"),
            Map.entry("rest", "Rest/Basic"),
            Map.entry("rest-client", "RestClient/Basic"),
            Map.entry("websockets", "WebSockets/Basic"),
            Map.entry("persistence", "Persistence/Basic"),
            Map.entry("persistence-mongodb", "Persistence/MongoDB"),
            Map.entry("persistence-cassandra", "Persistence/Cassandra"),
            Map.entry("rabbitmq", "RabbitMQ/Basic"),
            Map.entry("kafka", "Kafka/Basic"),
            Map.entry("ibmmq", "IBMMQ/Basic"),
            Map.entry("openapi", "OpenAPI/Server"),
            Map.entry("swagger-ui", "OpenAPI/SwaggerUI"),
            Map.entry("webservices", "WebServices/Basic"),
            Map.entry("cerial", "Cerial/Basic"),
            Map.entry("cdi", "CDI/Basic"),
            Map.entry("config", "Config/Basic"),
            Map.entry("telemetry", "Telemetry/Basic"),
            Map.entry("jwt", "JWT/Claims"),
            Map.entry("health", "Health/Basic"),
            Map.entry("metrics", "Metrics/Basic"),
            Map.entry("hazelcast", "Hazelcast/Client"),
            Map.entry("mailclient", "MailClient/Basic"),
            Map.entry("fault-tolerance", "FaultTolerance/Basic"),
            Map.entry("service-discovery", "ServiceDiscovery/Basic"),
            Map.entry("runtime-autoconfigure", "RuntimeAutoconfigure/Basic"));

    private WaStack<?> buildModuleCatalogSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(pageFilter("Filter the catalog", "wa-details"));
        content.add(infoNote("Search by Maven coordinate even when entries are closed. Try `com.guicedee:rest`."));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("24rem");
        grid.setGap(PageSize.Medium);

        var modules = ModuleCatalog.getModules().stream()
                .sorted(Comparator.comparing(module -> "cdi".equals(module.getId())))
                .toList();
        for (var module : modules) {
            var details = pageDetails(module.getName()).setOpen(false);

            var detailContent = new WaStack<>();
            detailContent.setGap(PageSize.Small);

            var description = bodyText(module.getDescription(), "s");
            description.setWaColorText("quiet");
            detailContent.add(description);

            detailContent.add(
                    coordinateBlock(module.getGroupId() + ":" + module.getArtifactId() + ":" + module.getVersion()));

            // Action links row
            var actions = new WaCluster<>();
            actions.setGap(PageSize.ExtraSmall);

            // View Documentation button — opens readme dialog
            var docsBtn = new WaButton<>(escapeAngular("View Docs"), Variant.Brand);
            docsBtn.setAppearance(Appearance.Outlined);
            docsBtn.setSize(com.jwebmp.webawesome.components.Size.Small);
            docsBtn.addAttribute(
                    "(click)", "openReadme('" + module.getId() + "', '" + escapeAngular(module.getName()) + "')");
            actions.add(docsBtn);

            // Example link with tooltip
            var examplePath = EXAMPLE_PATHS.get(module.getId());
            if (examplePath != null) {
                actions.add(exampleHeaderIcon(examplePath));
            }

            detailContent.add(actions);

            details.add(detailContent);
            grid.add(details);
        }

        content.add(grid);

        // Module README dialog
        buildReadmeDialog();

        return platformPage(PlatformTopic.FULL_MODULE_CATALOG,
                "All " + modules.size() + " modules at a glance",
                "Expandable entries with coordinates, documentation, and example links.",
                content);
    }

    private void buildReadmeDialog() {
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

        var headerActions = new WaCluster<>();
        headerActions.setGap(PageSize.ExtraSmall);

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
        headerActions.add(repoBtn);
        headerActions.add(new WaTooltip<>(repoBtn).setText("View Repository").setPlacement(TooltipPlacement.Top));

        headerCluster.add(headerActions);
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
                    'json-representation': 'https://raw.githubusercontent.com/GuicedEE/JsonRepresentation/refs/heads/master/README.md',
                    'excel-representation': 'https://raw.githubusercontent.com/GuicedEE/ExcelRepresentation/refs/heads/master/README.md',
                    'xml-representation': 'https://raw.githubusercontent.com/GuicedEE/XMLRepresentation/refs/heads/master/README.md',
                    'hazelcast': 'https://raw.githubusercontent.com/GuicedEE/Hazelcast/refs/heads/master/README.md',
                    'mailclient': 'https://raw.githubusercontent.com/GuicedEE/MailClient/refs/heads/master/README.md',
                    'service-registry': 'https://raw.githubusercontent.com/GuicedEE/ServiceRegistry/refs/heads/master/README.md',
                    'inject': 'https://raw.githubusercontent.com/GuicedEE/GuicedInjection/refs/heads/master/README.md',
                    'client': 'https://raw.githubusercontent.com/GuicedEE/Client/refs/heads/master/README.md',
                    'vertx': 'https://raw.githubusercontent.com/GuicedEE/Guiced-Vert.x/refs/heads/master/README.md',
                    'web': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxWeb/refs/heads/master/README.md',
                    'rest': 'https://raw.githubusercontent.com/GuicedEE/RestServices/refs/heads/master/README.md',
                    'rest-client': 'https://raw.githubusercontent.com/GuicedEE/Rest-Client/refs/heads/master/README.md',
                    'websockets': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxSockets/refs/heads/master/README.md',
                    'persistence': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxPersistence/refs/heads/master/README.md',
                    'representations': 'https://raw.githubusercontent.com/GuicedEE/Representations/refs/heads/master/README.md',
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
                    'jwt': 'https://raw.githubusercontent.com/GuicedEE/JWT/refs/heads/master/README.md',
                    'graphql': 'https://raw.githubusercontent.com/GuicedEE/GraphQL/refs/heads/master/README.md',
                    'service-discovery': 'https://raw.githubusercontent.com/GuicedEE/GuicedVertxServiceDiscovery/refs/heads/master/README.md',
                    'runtime-autoconfigure': 'https://raw.githubusercontent.com/GuicedEE/RuntimeAutoconfigure/refs/heads/master/README.md'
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
                    this.currentRepoUrl = match ? 'https://github.com/' + match[1] : '';
                    this.readmeDialogOpen = true;
                }
                """);
        return m;
    }
}
