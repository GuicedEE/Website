package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Link;
import com.jwebmp.plugins.fontawesome5pro.FontAwesomeSharpDuotoneIcons;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.card.WaCard;

import java.util.List;
import java.util.function.Supplier;

public abstract class ConnectionGuide<J extends ConnectionGuide<J>> extends WebsitePage<J> {
    public record Topic(String slug, String title, String description, Supplier<WebsitePage<?>> create) {
        public String route() { return "guides/" + slug; }
    }

    public static final List<Topic> TOPICS = List.of(
            new Topic("health-checks", "Health checks",
                    "Register a Vert.x check and decide when the orders API can accept traffic.", HealthChecksGuidePage::new),
            new Topic("configuration", "Configuration",
                    "Read an order limit once and inject the same validated value into every handler.", OrderConfigurationGuidePage::new),
            new Topic("persistence", "Persistence",
                    "Connect PostgreSQL, save an order and page through the results.", PersistenceGuidePage::new),
            new Topic("event-bus", "Event bus",
                    "Ask a consumer to look up an order and handle a missing reply.", EventBusGuidePage::new),
            new Topic("service-discovery", "Service discovery",
                    "Resolve the payments API by name and check its availability before checkout.", ServiceDiscoveryGuidePage::new));

    protected void renderGuide(WaStack<?> content) {
        var path = getClass().getAnnotation(NgRoutable.class).path();
        var topic = TOPICS.stream().filter(entry -> entry.route().equals(path)).findFirst().orElseThrow();
        int index = TOPICS.indexOf(topic);
        var layout = new WaStack<>();
        layout.addClass("platform-guide indexed-guide");
        layout.setGap(PageSize.Large);
        var header = new WaCard<>();
        header.setAppearance(Appearance.Filled);
        header.addClass("page-intro-banner");
        header.add(homeHeading(topic.title(), FontAwesomeSharpDuotoneIcons.book_sparkles));
        header.add(bodyText(topic.description(), "m"));
        layout.add(header);
        content.setGap(PageSize.Large);
        layout.add(content);
        var footer = new DivSimple<>();
        footer.setTag("footer");
        footer.addClass("platform-footer");
        footer.add(link(index - 1, true));
        footer.add(link(index + 1, false));
        layout.add(footer);
        add(layout);
    }

    static Link<?> link(int index, boolean back) {
        boolean boundary = index < 0 || index >= TOPICS.size();
        String path = boundary ? "/guides/end-to-end" : "/" + TOPICS.get(index).route();
        String label = boundary ? (back ? "Expose an API" : "Run and deploy") : TOPICS.get(index).title();
        String fragment = back ? "rest-endpoints" : "verticle-isolation";
        var link = new Link<>(boundary ? path + "#" + fragment : path);
        link.addAttribute("routerLink", path);
        if (boundary) link.addAttribute("fragment", fragment);
        link.setText(back ? "← " + label : label + " →");
        return link;
    }
}
