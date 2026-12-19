package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.util.Comparator;
import java.util.List;

@NgComponent("guicedee-full-services-catalog")
@NgRoutable(path = "platform/full-services-catalog")
public class FullServicesCatalogPage extends WebsitePage<FullServicesCatalogPage>
        implements INgComponent<FullServicesCatalogPage> {
    private static final List<JsonNode> SERVICES = releaseServices();

    public FullServicesCatalogPage() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.add(pageFilter("Filter by artifact or JPMS module", "wa-details"));
        content.add(infoNote("Search by JPMS module name even when entries are closed. Open a match to copy its Maven coordinates."));
        var grid = new WaGrid<>();
        grid.setMinColumnSize("24rem");
        grid.setGap(PageSize.Medium);
        grid.addClass("services-catalog");

        for (var service : SERVICES) {
            String artifact = service.get("artifactId").asString();
            String coordinate = service.get("groupId").asString() + ":" + artifact + ":" + service.get("version").asString();
            var details = pageDetails(artifact).setOpen(false);
            var heading = headingText("h3", "m", artifact);
            heading.addAttribute("slot", "summary");
            details.add(heading);
            var body = new WaStack<>();
            body.setGap(PageSize.Small);
            body.add(coordinateBlock(coordinate));
            var module = service.get("jpmsModule");
            if (module.isTextual()) {
                body.add(bodyTextHtml("JPMS " + brandCode(module.asString()), "s"));
            } else {
                body.add(bodyText("Relocation POM for the IBM Jakarta Messaging client.", "s"));
            }
            String reference = URI.create(service.get("document").asString()).getPath();
            body.add(richText("[Reference](" + reference + ") · [Source POM](" + service.get("source").asString() + ")", "s"));
            details.add(body);
            grid.add(details);
        }
        content.add(grid);
        add(platformPage(PlatformTopic.FULL_SERVICES_CATALOG,
                SERVICES.size() + " service artifacts for modular Java",
                "Find Maven artifacts and module descriptors for third-party libraries.",
                content));
    }

    // Use the same release inventory as the published component references.
    private static List<JsonNode> releaseServices() {
        try (var stream = FullServicesCatalogPage.class.getResourceAsStream("/src/assets/reference/inventory.json")) {
            if (stream == null) throw new IllegalStateException("Missing service reference inventory");
            return JsonMapper.builder().build().readTree(stream).get("components").valueStream()
                    .filter(entry -> "com.guicedee.services".equals(entry.get("groupId").asString()))
                    .sorted(Comparator.comparing(entry -> entry.get("artifactId").asString()))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
