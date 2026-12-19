package com.guicedee.website;

import com.guicedee.website.pages.*;
import com.jwebmp.core.base.ComponentHierarchyBase;
import com.jwebmp.plugins.markdown.Markdown;
import com.jwebmp.core.base.angular.components.NgIf;
import org.apache.commons.text.StringEscapeUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Builds search data from the same Java component trees as the displayed pages. */
final class SiteSearchIndex {
    record Page(String route, String title, Supplier<WebsitePage<?>> create) {}

    static final List<Page> PAGES = pages();

    private static List<Page> pages() {
        var pages = new ArrayList<Page>();
        pages.add(new Page("home", "Home", HomePage::new));
        for (var topic : PlatformTopic.values()) {
            pages.add(new Page(topic.route, topic.title, topic.create));
        }
        for (var topic : ConnectionGuide.TOPICS) {
            pages.add(new Page(topic.route(), topic.title(), topic.create()));
        }
        pages.addAll(List.of(
            new Page("releases", "Releases", ReleasesPage::new),
            new Page("builder", "App Builder", AppBuilderPage::new),
            new Page("getting-started", "Getting Started", GettingStartedPage::new),
            new Page("guides/end-to-end", "End-to-End Guide", EndToEndGuidePage::new),
            new Page("capabilities", "Capabilities", CapabilitiesPage::new),
            new Page("modules", "Modules", ModulesPage::new),
            new Page("services", "Services", ServicesPage::new),
            new Page("cloud", "Cloud", CloudPage::new),
            new Page("environment-variables", "All Properties", EnvironmentVariablesPage::new)));
        return List.copyOf(pages);
    }

    private static final class Entry {
        final String anchor, title;
        final StringBuilder text = new StringBuilder();

        Entry(String anchor, String title) {
            this.anchor = anchor;
            this.title = title;
        }
    }

    static String javascript() {
        List<String> json = new ArrayList<>();
        for (Page page : PAGES) {
            List<Entry> entries = new ArrayList<>();
            collect(page.create.get(), entries);
            for (Entry entry : entries) {
                json.add("{route:" + quote(page.route) + ",page:" + quote(page.title)
                        + ",anchor:" + quote(entry.anchor) + ",title:" + quote(entry.title)
                        + ",text:" + quote(entry.text.toString().strip()) + "}");
            }
        }
        return "[" + String.join(",", json) + "]";
    }

    /** Static documentation keeps code blocks and both build-tool examples. */
    static String markdown(Page page) {
        var output = new StringBuilder("# " + page.title + "\n\nSource: https://guicedee.com/" + page.route + "\n\n");
        markdown(page.create.get(), output);
        return output.toString();
    }

    private static void markdown(ComponentHierarchyBase<?, ?, ?, ?, ?> node, StringBuilder output) {
        // Keep local code examples in the exported guide, including its build dependencies.
        if (node.getTag().equals("wa-dialog") && !node.getClasses().contains("usage-dialog")) return;
        if (node.getClasses().contains("usage-trigger")) return;
        if (List.of("footer", "wa-tooltip", "wa-popover", "wa-chart", "wa-data-grid")
                .contains(node.getTag())) return;
        if (node instanceof CodeSample sample) {
            output.append(sample.markdown()).append("\n\n");
            return;
        }
        String value = node instanceof Markdown<?> md ? md.getMarkdownContent() : node.getText();
        if (value != null && !value.isBlank()) {
            String text = node instanceof Markdown<?>
                    ? value
                    : plainText(value);
            text = text.replaceAll("\\{\\{.*?}}", "").strip();
            if (!text.isBlank()) {
                String tag = node.getTag();
                if (tag.matches("h[1-6]"))
                    output.append("#".repeat(Integer.parseInt(tag.substring(1))))
                            .append(' ');
                boolean code = "code".equals(tag);
                if (code) output.append("```\n");
                output.append(text).append('\n');
                if (code) output.append("```\n");
                output.append('\n');
            }
        }
        for (Object child : node.getChildren())
            if (child instanceof ComponentHierarchyBase<?, ?, ?, ?, ?> component) markdown(component, output);
    }

    // Optional line breaks and inline code boundaries must not split searchable coordinates.
    private static String plainText(String html) {
        return StringEscapeUtils.unescapeHtml4(html.replace("<wbr>", "")
                .replaceAll("</?code(?: [^>]*)?>", "")
                .replaceAll("<[^>]*>", " "));
    }

    private static void collect(ComponentHierarchyBase<?, ?, ?, ?, ?> node, List<Entry> entries) {
        // Remote README dialogs are not page content, and their contents are not shipped locally.
        if (List.of("footer", "wa-dialog", "wa-tooltip", "wa-popover").contains(node.getTag())) return;
        // Search must not change builder selections or the Maven/Gradle preference to reveal a hit.
        // The examples picker can reveal these four snippets by their original search anchors.
        if (node instanceof NgIf<?> && !node.getClasses().contains("example-quick-start")) return;
        if (node.getClasses().contains("hero-eyebrow")) return;
        String anchor = node.getAttributes().get("data-search-anchor");
        if (anchor != null) entries.add(new Entry(anchor, plain(node.getText())));
        if (!entries.isEmpty()) {
            String text = node instanceof CodeSample sample ? sample.markdown()
                    : node instanceof Markdown<?> markdown ? markdown.getMarkdownContent() : node.getText();
            String clean = plain(text);
            if (!clean.isBlank()) entries.getLast().text.append(clean).append(' ');
        }
        for (Object child : node.getChildren()) {
            if (child instanceof ComponentHierarchyBase<?, ?, ?, ?, ?> component) collect(component, entries);
        }
    }

    private static String plain(String text) {
        if (text == null) return "";
        return plainText(text)
                .replaceAll("\\{\\{.*?}}", " ")
                .replaceAll("\\s+", " ")
                .strip();
    }

    private static String quote(String text) {
        return "\"" + StringEscapeUtils.escapeJson(text).replace("<", "\\u003c") + "\"";
    }
}
