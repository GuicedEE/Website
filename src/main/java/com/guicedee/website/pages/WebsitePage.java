package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.components.NgIf;
import com.jwebmp.webawesome.components.WaTemplate;
import com.guicedee.website.App;
import com.guicedee.website.builder.DeploymentBuilder;
import com.guicedee.website.CodeSample;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.components.modules.RouterModuleConfig;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.core.base.html.Link;
import com.jwebmp.core.base.interfaces.IComponentHierarchyBase;
import com.jwebmp.plugins.fontawesome5pro.FontAwesomeSharpDuotoneIcons;
import com.jwebmp.webawesome.components.callout.WaCallout;
import com.jwebmp.plugins.markdown.Markdown;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Size;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.webawesome.components.copybutton.WaCopyButton;
import com.jwebmp.webawesome.components.details.WaDetails;
import com.jwebmp.webawesome.components.divider.WaDivider;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.input.WaInput;
import com.jwebmp.webawesome.components.input.InputSize;
import com.jwebmp.webawesome.components.tooltip.WaTooltip;
import com.jwebmp.webawesome.components.tag.WaTag;
import com.jwebmp.webawesome.components.text.WaText;
import com.jwebmp.webawesome.components.SpaceTokenCapable;
import com.jwebmp.webawesome.components.BorderTokenCapable;
import com.jwebmp.webawesome.components.TypographyTokenCapable;
import com.jwebmp.webawesome.tokens.WaSpaceToken;
import org.apache.commons.text.StringEscapeUtils;

import java.util.regex.Pattern;

@NgComponentReference(App.class)
@NgComponentReference(RouterModuleConfig.class)
public abstract class WebsitePage<J extends WebsitePage<J>> extends DivSimple<J>
        implements INgComponent<J>, SpaceTokenCapable<J>, BorderTokenCapable<J>, TypographyTokenCapable<J> {
    private final java.util.Map<String, Integer> anchorCounts = new java.util.HashMap<>();

    protected WebsitePage() {
        addClass("website-content");
        addStyle("padding", "0 var(--wa-spacing-x-large) var(--wa-spacing-x-large) var(--wa-spacing-x-large)");
        addStyle("max-width", "72rem");
    }

    @SuppressWarnings("unchecked")
    protected J getMain() {
        return (J) this;
    }

    @SuppressWarnings("unchecked")
    protected J getAside() {
        return (J) this;
    }

    @SuppressWarnings("unchecked")
    public J setPageSize(PageSize pageSize) {
        return (J) this;
    }

    protected WaGrid<?> grid(int columns) {
        var grid = new WaGrid<>();
        grid.setGap(PageSize.Medium);
        if (columns == 2) {
            grid.setMinColumnSize("20rem");
        } else if (columns >= 3) {
            grid.setMinColumnSize("14rem");
        }
        return grid;
    }

    private WaIcon<?> decorativeIcon(FontAwesomeSharpDuotoneIcons glyph) {
        var icon = new WaIcon<>(glyph.toAngularIconAttributeName(), glyph.getFamily(), glyph.getVariant());
        icon.addAttribute("aria-hidden", "true");
        return icon;
    }

    protected record Topic(String title, WaStack<?>... steps) {
        String anchor() {
            return steps[0].getID();
        }
    }

    protected void addChapters(WaStack<?> layout, Topic... topics) {
        for (int i = 0; i < topics.length; i++) {
            var current = topics[i];
            var previous = i == 0 ? null : topics[i - 1];
            var next = i + 1 == topics.length ? null : topics[i + 1];
            layout.add(chapter(current.title(),
                    previous == null ? null : chapterLink("← " + previous.title(), previous.anchor()),
                    next == null ? null : chapterLink(next.title() + " →", next.anchor()),
                    current.steps()));
        }
    }

    protected Link<?> chapterLink(String label, String fragment) {
        String path = "/" + getClass().getAnnotation(NgRoutable.class).path();
        var link = new Link<>(path + "#" + fragment);
        link.addAttribute("routerLink", path);
        link.addAttribute("fragment", fragment);
        link.setText(escapeAngular(label));
        return link;
    }

    protected WaStack<?> chapter(String title, Link<?> previous, Link<?> next, WaStack<?>... sections) {
        var group = new WaStack<>();
        group.setGap(PageSize.Large);
        group.addAttribute("data-guide-chapter", title);
        if (previous != null) group.addAttribute("hidden", "");
        for (var section : sections) group.add(section);
        var footer = new DivSimple<>();
        footer.setTag("footer");
        footer.addClass("platform-footer");
        if (previous != null) footer.add(previous);
        if (next != null) footer.add(next);
        group.add(footer);
        return group;
    }

    protected WaStack<?> guideStep(String sectionId, String searchId, String title, String introduction,
                                 WaStack<?> content) {
        var step = new WaStack<>();
        step.setID(sectionId);
        step.addClass("content-section");
        step.setGap(PageSize.Large);
        var heading = headingText("h2", "l", title);
        heading.setID(searchId);
        heading.addAttribute("data-search-anchor", searchId);
        step.add(heading);
        step.add(richText(introduction, "m"));
        content.setGap(PageSize.Large);
        step.add(content);
        return step;
    }

    protected WaText<?> homeHeading(String title, FontAwesomeSharpDuotoneIcons glyph) {
        var heading = headingText("h1", "xl", title);
        heading.addClass("home-heading");
        heading.setRenderTextBeforeChildren(false);
        heading.add(decorativeIcon(glyph));
        return heading;
    }

    protected WaCallout<?> infoNote(String markdown) {
        var note = new WaCallout<>();
        note.setVariant(Variant.Brand);
        note.setSize(Size.Small);
        note.setIcon(decorativeIcon(FontAwesomeSharpDuotoneIcons.circle_info));
        note.add(richText(markdown, "s"));
        return note;
    }

    protected WaStack<?> platformPage(PlatformTopic topic, String title, String description,
                                      IComponentHierarchyBase<?, ?> content) {
        var layout = new WaStack<>();
        layout.setGap(PageSize.Large);
        layout.setID(topic.legacyAnchor);
        layout.addClass("platform-guide");
        switch (topic) {
            case FOR_DEVELOPERS, MODULE_CATEGORIES, CONFIGURATION, TELEMETRY, REST_SERVICES, REST_ORDERS,
                    REST_RETRIES, REST_EXTENSIONS, REST_CLIENT, REST_CORS, VERTX_DEPLOYMENT,
                    JLINK_DEPLOYMENT, WEBASSEMBLY_DEPLOYMENT ->
                    layout.addClass("indexed-guide");
        }
        var header = new WaCard<>();
        header.setAppearance(Appearance.Filled);
        header.addClass("page-intro-banner");
        var intro = new WaStack<>();
        intro.setGap(PageSize.Small);
        intro.add(homeHeading(topic.title, topic.icon));
        intro.add(headingText("h2", "l", title));
        intro.add(bodyText(description, "m"));
        header.add(intro);
        layout.add(header);
        layout.add(content);
        layout.add(platformFooter(topic));
        return layout;
    }

    protected DivSimple<?> platformFooter(PlatformTopic topic) {
        var footer = new DivSimple<>();
        footer.setTag("footer");
        footer.addClass("platform-footer");
        var topics = PlatformTopic.values();
        int index = topic == null ? -1 : topic.ordinal();
        if (index > 0) {
            var previous = topics[index - 1];
            footer.add(topicLink("← " + previous.title, previous.route));
        }
        if (topic != null) footer.add(topicLink("Home", "home"));
        else {
            footer.setID("explore-platform");
            footer.add(topicLink("Module categories", PlatformTopic.MODULE_CATEGORIES.route));
            footer.add(topicLink("Full module catalog", PlatformTopic.FULL_MODULE_CATALOG.route));
            footer.add(topicLink("Full services catalog", PlatformTopic.FULL_SERVICES_CATALOG.route));
        }
        if (index + 1 < topics.length) {
            var next = topics[index + 1];
            footer.add(topicLink(next.title + " →", next.route));
        } else {
            footer.add(topicLink("Get started →", "getting-started"));
        }
        return footer;
    }

    private Link<?> topicLink(String label, String route) {
        var link = new Link<>("/" + route);
        link.addAttribute("routerLink", "/" + route);
        link.setText(label);
        return link;
    }

    /** Keeps the former sidebar filters with the content they filter. */
    protected WaInput<?> pageFilter(String label, String selector) {
        var filter = pageFilter(label);
        filter.addAttribute("(wa-input)", "filterPageContent($event, '" + selector + "')");
        filter.addAttribute("(wa-clear)", "filterPageContent($event, '" + selector + "')");
        return filter;
    }

    protected WaInput<?> pageFilter(String label) {
        var filter = new WaInput<>();
        filter.addClass("page-filter");
        filter.setPlaceholder(label + "…");
        filter.addAttribute("aria-label", label);
        filter.setSize(InputSize.Small);
        filter.setClearable(true);
        var icon = new WaIcon<>("magnifying-glass");
        icon.addAttribute("slot", "start");
        filter.add(icon);
        return filter;
    }

    @Override
    public java.util.List<String> methods() {
        var methods = new java.util.ArrayList<>(INgComponent.super.methods());
        methods.add("""
                filterPageContent(event: any, selector: string) {
                    const query = event.type === 'wa-clear' ? '' : (event.target?.value || '').toLowerCase().trim();
                    const content = (event.target as HTMLElement)?.closest('.website-content');
                    content?.querySelectorAll<HTMLElement>(selector).forEach(element => {
                        const text = (element.getAttribute('summary') || '') + ' ' + (element.textContent || '');
                        const matches = !query || text.toLowerCase().includes(query);
                        element.style.display = matches ? '' : 'none';
                        element.toggleAttribute('data-page-filter-hidden', !matches);
                    });
                }
                """);
        return methods;
    }

    // ── Text helpers ──────────────────────────────────

    protected String escapeAngular(String text) {
        if (text == null) {
            return null;
        }
        return StringEscapeUtils.escapeHtml4(text)
                .replace("@", "&#64;")
                .replace("{", "&#123;")
                .replace("}", "&#125;")
                .replace("[", "&#91;")
                .replace("]", "&#93;")
                .replace("(", "&#40;")
                .replace(")", "&#41;")
                .replace("*", "&#42;")
                .replace("_", "&#95;");
    }

    /**
     * Converts a title into a URL-friendly slug for use as an HTML id.
     * E.g. "Injection & Lifecycle" → "injection-lifecycle"
     */
    protected static String slugify(String text) {
        if (text == null) return null;
        return text.toLowerCase().replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
    }

    protected void addGuideSubheading(WaStack<?> content, String title) {
        var heading = headingText("h3", "m", title);
        heading.addClass("guide-subsection");
        content.add(heading);
    }

    protected WaText<?> headingText(String tag, String size, String text) {
        var heading = new WaText<>();
        heading.setTag(tag);
        heading.setWaHeading(size);
        heading.setText(escapeAngular(text));
        if (text != null && !text.contains("{{")) {
            String slug = "find-" + slugify(text);
            int occurrence = anchorCounts.merge(slug, 1, Integer::sum);
            String anchor = slug + (occurrence > 1 ? "-" + occurrence : "");
            heading.setID(anchor);
            heading.addAttribute("data-search-anchor", anchor);
            heading.addAttribute("tabindex", "-1");
        }
        return heading;
    }

    private static final Pattern MAVEN_COORDINATE = Pattern.compile(
            "\\b[a-z][a-z0-9-]*(?:\\.[a-z][a-z0-9-]*)+(?::[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)*){1,2}");

    private String formatProse(String text) {
        if (text == null) return null;
        return MAVEN_COORDINATE.matcher(escapeAngular(text)).replaceAll(match ->
                "<code class=\"inline-coordinate\">" + match.group().replace(":", ":<wbr>") + "</code>");
    }

    private String versionLabel(String text) {
        return text == null ? null : text.replace("GuicedVersionHere", "{{ app.guicedVersion() }}");
    }

    protected WaText<?> bodyText(String text, String size) {
        var body = new WaText<>();
        body.setTag("p");
        body.setWaBody(size == null || size.isBlank() ? "m" : size);
        body.setText(versionLabel(formatProse(text)));
        return body;
    }

    protected WaText<?> bodyTextHtml(String html, String size) {
        var body = new WaText<>();
        body.setTag("p");
        body.setWaBody(size == null || size.isBlank() ? "m" : size);
        body.setText(versionLabel(html.replace("{", "&#123;").replace("}", "&#125;")));
        return body;
    }

    protected String inlineCode(String value) {
        return "<code class=\"inline-coordinate\">" + escapeAngular(value) + "</code>";
    }

    protected static String brandCode(String text) {
        return "<code class=\"wa-body-s\" style=\"color:color-mix(in srgb, var(--wa-color-brand) 70%, var(--wa-color-text));\">"
                + text.replace("{", "&#123;").replace("}", "&#125;")
                + "</code>";
    }

    /**
     * Body text rendered via Markdown so that backtick code spans, bold, italic, and
     * links are preserved.
     */
    protected Markdown<?> richText(String markdownText, String size) {
        var md = new Markdown<>(markdownText);
        return md;
    }

    protected WaText<?> captionText(String text) {
        var caption = new WaText<>();
        caption.setTag("div");
        caption.setWaCaption("s");
        caption.setWaFontWeight("semibold");
        caption.setText(formatProse(text));
        return caption;
    }

    // ── Coordinate block helper ─────────────────────────

    /**
     * Creates a styled coordinate display block with groupId:artifactId above
     * an optional version, alongside a copy button.
     * Handles formats: "groupId:artifactId", "groupId:artifactId:version"
     */
    protected DivSimple<?> coordinateBlock(String coordinate) {
        var wrapper = new DivSimple<>();
        wrapper.addClass("coordinate-block");

        var textArea = new DivSimple<>();
        textArea.addClass("coordinate-text");

        // Split coordinate into parts
        String[] parts = coordinate.split(":");
        String groupArtifact;
        String version = null;
        if (parts.length >= 3) {
            groupArtifact = parts[0] + ":" + parts[1];
            version = parts[2];
        } else {
            groupArtifact = coordinate;
        }

        var line1 = new WaText<>();
        line1.setTag("span");
        line1.setWaCaption("s");
        line1.setWaFontWeight("semibold");
        line1.setText(escapeAngular(groupArtifact).replace(":", ":<wbr>"));
        line1.addClass("coordinate-ga");
        textArea.add(line1);

        if (version != null && !version.isBlank()) {
            var line2 = new WaText<>();
            line2.setTag("span");
            line2.setWaCaption("xs");
            line2.setText("2.7.0".equals(version) ? "{{ app.guicedVersion() }}" : escapeAngular(version));
            line2.addClass("coordinate-version");
            textArea.add(line2);
        }

        wrapper.add(textArea);

        var copyBtn = new WaCopyButton();
        if ("2.7.0".equals(version)) {
            WaTemplate.binding(copyBtn, "value", "app.versioned(" + WaTemplate.literal(coordinate) + ")");
        } else {
            copyBtn.setValue(coordinate);
        }
        copyBtn.setCopyLabel("Copy");
        copyBtn.setSuccessLabel("Copied!");
        copyBtn.setErrorLabel("Failed");
        copyBtn.setTooltipPlacement("top");
        copyBtn.addClass("coordinate-copy");
        wrapper.add(copyBtn);

        return wrapper;
    }

    // ── Component helpers ─────────────────────────────

    protected WaTag<?> buildTag(String label, Variant variant) {
        WaTag<?> tag = new WaTag<>();
        tag.setText(versionLabel(escapeAngular(label)));
        tag.setVariant(variant);
        tag.setPill(true);
        return tag;
    }

    protected WaButton<?> buildCta(String label, String route, Variant variant, Appearance appearance) {
        WaButton<?> button = new WaButton<>(escapeAngular(label), variant);
        if (appearance != null) {
            button.setAppearance(appearance);
        }
        var absoluteRoute = route.startsWith("/") ? route : "/" + route;
        button.addAttribute("[routerLink]", "['" + absoluteRoute + "']");
        return button;
    }

    protected WaCard<?> contentCard(
            String title, String body, String note, Appearance appearance, String headingSize, String bodySize) {
        var card = new WaCard<>();
        card.setAppearance(appearance);

        var stack = new WaStack<>();
        stack.setGap(PageSize.Small);
        stack.add(headingText("h3", headingSize, title));
        var bodyCopy = bodyText(body, bodySize);
        bodyCopy.setWaColorText("quiet");
        stack.add(bodyCopy);
        if (note != null && !note.isBlank()) {
            var noteText = captionText(note);
            noteText.setWaColorText("quiet");
            stack.add(noteText);
        }
        card.add(stack);
        return card;
    }

    protected record UsageSample(String labelExpression, DivSimple<?> content) {}

    protected UsageSample sourceUsage(String java, String kotlin) {
        return new UsageSample("app.useKotlin() ? 'Kotlin' : 'Java'", CodeSample.bilingual(java, kotlin));
    }

    protected UsageSample fixedUsage(String sample, String language) {
        String label = switch (language) {
            case "package" -> "package-info.java";
            case "bash" -> "Shell";
            case "properties" -> "Environment";
            case "dockerfile" -> "Dockerfile";
            case "jpms" -> "module-info.java";
            default -> throw new IllegalArgumentException("Unsupported fixed example format " + language);
        };
        return new UsageSample(WaTemplate.literal(label), codeBlock(sample, language.equals("package") ? "java" : language));
    }

    protected UsageSample moduleUsage(String descriptor) {
        return new UsageSample("'module-info.java'", sourceChoice(
                codeBlock(descriptor, "jpms"), codeBlock(kotlinDescriptor(descriptor), "jpms")));
    }

    protected UsageSample buildUsage(String maven, String gradle, String kotlinMaven, String kotlinGradle) {
        return new UsageSample("app.useGradle() ? 'Gradle · build.gradle.kts' : 'Maven · pom.xml'",
                sourceChoice(buildToolSamples(maven, gradle, "xml", "kotlin"),
                        buildToolSamples(kotlinMaven, kotlinGradle, "xml", "kotlin")));
    }

    protected UsageSample dependencyUsage(String group, String artifact) {
        return moduleDependencies(group + ":" + artifact);
    }

    /** Dependency fragments for a project that already imports the GuicedEE BOM. */
    protected UsageSample moduleDependencies(String... coordinates) {
        var maven = new java.util.StringJoiner("\n");
        var gradle = new java.util.StringJoiner("\n");
        for (String coordinate : coordinates) {
            String[] parts = coordinate.split(":", 2);
            boolean provided = coordinate.equals("com.guicedee.services:keycloak-api");
            maven.add("""
                    <dependency>
                        <groupId>%s</groupId>
                        <artifactId>%s</artifactId>
                    %s</dependency>""".formatted(parts[0], parts[1], provided ? "    <scope>provided</scope>\n" : ""));
            gradle.add((provided ? "compileOnly" : "implementation") + "(\"" + coordinate + "\")");
        }
        return buildUsage(maven.toString(), gradle.toString(), maven + """

                <dependency>
                    <groupId>com.guicedee</groupId>
                    <artifactId>kotlin</artifactId>
                </dependency>""", gradle + "\nimplementation(\"com.guicedee:kotlin:2.7.0\")");
    }

    protected WaCard<?> usageCard(String title, String body, String note,
                                  String explanation, UsageSample sample) {
        return usageCardHtml(title, formatProse(body), formatProse(note), explanation, sample);
    }

    protected WaCard<?> usageCardHtml(String title, String html, String note,
                                      String explanation, UsageSample sample) {
        return withUsage(featureCardHtml(title, html, note), title, explanation, sample);
    }

    protected WaCard<?> withUsage(WaCard<?> card, String title, String explanation, UsageSample... samples) {
        String slug = "usage-" + title.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
        int occurrence = anchorCounts.merge(slug, 1, Integer::sum);
        String id = slug + (occurrence > 1 ? "-" + occurrence : "");
        var trigger = new DivSimple<>();
        trigger.setTag("button");
        trigger.addClass("usage-trigger");
        trigger.addAttribute("type", "button");
        trigger.addAttribute("aria-haspopup", "dialog");
        trigger.addAttribute("aria-label", escapeAngular("View example for " + title));
        trigger.addAttribute("data-dialog", "open " + id);
        trigger.setText("View example");

        var dialog = new com.jwebmp.webawesome.components.dialog.WaDialog<>(id);
        dialog.setLabel(escapeAngular(title));
        dialog.setLightDismiss(true);
        dialog.addClass("home-dialog");
        dialog.addClass("usage-dialog");
        dialog.add(bodyText(explanation, "m"));
        for (var sample : samples) {
            var panel = new DivSimple<>();
            panel.addClass("usage-sample");
            var label = new DivSimple<>();
            label.addClass("usage-language");
            WaTemplate.binding(label, "textContent", sample.labelExpression());
            panel.add(label);
            panel.add(sample.content());
            dialog.add(panel);
        }
        card.addClass("usage-card");
        // Clicks on the card's shadow slots can land on the host. Keep dialog controls independent.
        String background = "!$any($event.target).closest('button, wa-button, wa-copy-button, wa-dialog, a')";
        String button = "$any($event.currentTarget).querySelector('.usage-trigger')";
        card.addAttribute("(click)", background + " && " + button + ".focus({preventScroll: true}); "
                + background + " && " + button + ".click()");
        card.add(trigger);
        card.add(dialog);
        return card;
    }

    protected WaCard<?> featureCard(String title, String body, String note) {
        var card = new WaCard<>();
        card.setAppearance(Appearance.Outlined);
        card.addClass("feature-card");

        var stack = new WaStack<>();
        stack.setGap(PageSize.Small);

        var titleText = headingText("h3", "m", title);
        titleText.addClass("feature-card-title");
        stack.add(titleText);

        var bodyCopy = bodyText(body, "m");
        bodyCopy.addClass("feature-card-body");
        bodyCopy.setWaColorText("quiet");
        stack.add(bodyCopy);
        if (note != null && !note.isBlank()) {
            var noteText = captionText(note);
            noteText.addClass("feature-card-body");
            noteText.addClass("feature-card-note");
            noteText.setWaColorText("quiet");
            stack.add(noteText);
        }
        card.add(stack);
        return card;
    }

    protected WaCard<?> featureCardHtml(String title, String bodyHtml, String note) {
        return featureCardHtml(headingText("h3", "m", title), bodyHtml, note);
    }

    protected WaCard<?> featureCardHtml(WaText<?> titleText, String bodyHtml, String note) {
        var card = new WaCard<>();
        card.setAppearance(Appearance.Outlined);
        card.addClass("feature-card");

        var stack = new WaStack<>();
        stack.setGap(PageSize.Small);

        titleText.addClass("feature-card-title");
        stack.add(titleText);

        var bodyCopy = bodyTextHtml(bodyHtml, "m");
        bodyCopy.addClass("feature-card-body");
        bodyCopy.setWaColorText("quiet");
        stack.add(bodyCopy);
        if (note != null && !note.isBlank()) {
            var noteText = bodyTextHtml(note, "s");
            noteText.setTag("div");
            noteText.addClass("feature-card-body");
            noteText.addClass("feature-card-note");
            noteText.setWaColorText("quiet");
            stack.add(noteText);
        }
        card.add(stack);
        return card;
    }

    /**
     * Feature card variant where the note is a Maven coordinate displayed
     * with a two-line layout and a copy button.
     */
    protected WaCard<?> featureCardWithCoordinate(String title, String body, String coordinate) {
        var card = new WaCard<>();
        card.setAppearance(Appearance.Outlined);
        card.addClass("feature-card");

        var stack = new WaStack<>();
        stack.setGap(PageSize.Small);

        var titleText = headingText("h3", "m", title);
        titleText.addClass("feature-card-title");
        stack.add(titleText);

        var bodyCopy = bodyText(body, "m");
        bodyCopy.addClass("feature-card-body");
        bodyCopy.setWaColorText("quiet");
        stack.add(bodyCopy);
        if (coordinate != null && !coordinate.isBlank()) {
            var coord = coordinateBlock(coordinate);
            coord.addClass("feature-card-body");
            stack.add(coord);
        }
        card.add(stack);
        return card;
    }

    // ── Section helpers ───────────────────────────────

    protected WaStack section(
            String eyebrow,
            String title,
            String subtitle,
            com.jwebmp.core.base.interfaces.IComponentHierarchyBase<?, ?> content) {
        var section = new WaStack<>();
        section.setGap(PageSize.Medium);
        section.addClass("content-section");

        // Set a slugified ID from the eyebrow (or title) so aside anchor links can scroll here
        String idSource = eyebrow != null && !eyebrow.isBlank() ? eyebrow : title;
        if (idSource != null && !idSource.isBlank()) {
            section.setID(slugify(idSource));
        }

        var divider = new WaDivider<>();
        divider.addClass("section-divider");
        section.add(divider);
        section.add(sectionHeader(eyebrow, title, subtitle));
        if (content != null) {
            section.add(content);
        }
        return section;
    }

    protected WaStack section(String eyebrow, String title, String subtitle) {
        return section(eyebrow, title, subtitle, null);
    }

    protected WaStack sectionHeader(String eyebrow, String title, String subtitle) {
        var header = new WaStack<>();
        header.setGap(PageSize.Small);
        if (eyebrow != null && !eyebrow.isBlank()) {
            var eyebrowText = captionText(eyebrow);
            eyebrowText.addClass("hero-eyebrow");
            header.add(eyebrowText);
        }
        if (title != null && !title.isBlank()) {
            header.add(headingText("h2", "l", title));
        }
        if (subtitle != null && !subtitle.isBlank()) {
            var subtitleText = bodyText(subtitle, "m");
            subtitleText.setWaColorText("quiet");
            header.add(subtitleText);
        }
        return header;
    }

    // ── Legacy compat — buildSection delegates to section ──

    protected WaStack buildSection(
            String eyebrow,
            String title,
            String subtitle,
            boolean alt,
            com.jwebmp.core.base.interfaces.IComponentHierarchyBase<?, ?> content) {
        return section(eyebrow, title, subtitle, content);
    }

    // ── Diagram helpers ──────────────────────────────

    protected DivSimple<?> mermaidDiagram(String mermaidCode) {
        var wrapper = new DivSimple<>();
        wrapper.addClass("mermaid-diagram");
        wrapper.addStyle("overflow-x", "auto");
        wrapper.addStyle("width", "100%");

        var darkMd = new Markdown<>("```mermaid\n%%{init: {'theme': 'dark'}}%%\n" + mermaidCode + "\n```");
        darkMd.setMermaid(true);
        var darkIf = new NgIf("app.darkMode()");
        darkIf.add(darkMd);
        wrapper.add(darkIf);

        var lightMd = new Markdown<>("```mermaid\n" + mermaidCode + "\n```");
        lightMd.setMermaid(true);
        var lightIf = new NgIf("!app.darkMode()");
        lightIf.add(lightMd);
        wrapper.add(lightIf);

        return wrapper;
    }

    protected DivSimple<?> mermaidDiagramWithTitle(String title, String mermaidCode) {
        var wrapper = new DivSimple<>();
        wrapper.addClass("mermaid-diagram-wrapper");
        var label = captionText(title);
        label.addClass("mermaid-diagram-label");
        wrapper.add(label);
        wrapper.add(mermaidDiagram(mermaidCode));
        return wrapper;
    }

    // ── Code block helpers ────────────────────────────

    protected DivSimple<?> codeBlock(String code) {
        return codeBlock(code, "java");
    }

    protected DivSimple<?> codeBlock(String code, String language) {
        return new CodeSample(code, language);
    }

    protected WaDetails<?> pageDetails(String summary) {
        var details = new WaDetails<>();
        details.setSummary(summary);
        var route = getClass().getAnnotation(NgRoutable.class);
        if (route != null && (route.path().startsWith("platform/") || route.path().startsWith("guides/") || switch (route.path()) {
            case "home", "getting-started", "capabilities", "modules" -> true;
            default -> false;
        })) {
            details.setOpen(true);
        }
        return details;
    }

    protected DivSimple<?> codeBlockWithTitle(String title, String code) {
        return codeBlockWithTitle(title, code, "java");
    }

    protected DivSimple<?> codeBlockWithTitle(String title, String code, String language) {
        var details = pageDetails(title);
        details.addClass("code-details");

        details.add(codeBlock(code, language));
        return details;
    }

    protected DivSimple<?> languageChoice(String title, DivSimple<?> java, DivSimple<?> kotlin) {
        var wrapper = pageDetails(title);
        wrapper.addClass("code-details");
        wrapper.add(sourceChoice(java, kotlin));
        return wrapper;
    }

    private DivSimple<?> sourceChoice(DivSimple<?> java, DivSimple<?> kotlin) {
        var wrapper = new DivSimple<>();
        var javaOnly = new NgIf("!app.useKotlin()");
        javaOnly.add(java);
        wrapper.add(javaOnly);
        var kotlinOnly = new NgIf("app.useKotlin()");
        kotlinOnly.add(kotlin);
        wrapper.add(kotlinOnly);
        return wrapper;
    }

    /** JPMS descriptors stay in Java for both source languages. */
    protected DivSimple<?> moduleExample(String title, String descriptor) {
        return languageChoice(title, codeBlock(descriptor, "jpms"), codeBlock(kotlinDescriptor(descriptor), "jpms"));
    }

    private String kotlinDescriptor(String descriptor) {
        return descriptor.replaceFirst("(?m)^([ \t]*)requires ", "$1requires com.guicedee.kotlin;\n$1requires ");
    }

    protected NgIf kotlinNote(String text) {
        var note = new NgIf("app.useKotlin()");
        note.add(richText(text, "s"));
        return note;
    }

    protected DivSimple<?> sourceExample(String java, String kotlin) {
        return CodeSample.bilingual(java, kotlin);
    }

    protected DivSimple<?> sourceExample(String title, String java, String kotlin) {
        String kotlinTitle = title.replace(".java", ".kt").replace("plain Java", "plain Kotlin");
        var details = pageDetails(title);
        details.addClass("code-details");
        if (!title.equals(kotlinTitle)) {
            details.removeAttribute("summary");
            var label = new DivSimple<>();
            label.setTag("span");
            label.addAttribute("slot", "summary");
            WaTemplate.binding(label, "textContent", "app.useKotlin() ? " + WaTemplate.literal(kotlinTitle)
                    + " : " + WaTemplate.literal(title));
            details.add(label);
        }
        details.add(sourceExample(java, kotlin));
        return details;
    }

    protected WaDetails<?> optionalSourceExample(String title, String java, String kotlin) {
        var details = pageDetails(title);
        details.setOpen(false);
        details.addClass("code-details");
        details.add(sourceExample(java, kotlin));
        return details;
    }

    protected WaDivider<?> divider() {
        return new WaDivider<>();
    }

    // ── Example link helpers ─────────────────────────

    private static final String EXAMPLES_BASE = "https://github.com/GuicedEE/Examples/tree/master/";
    private static final String SERVICES_BASE = "https://github.com/GuicedEE/Services/tree/master/";

    /**
     * Creates a small "View Example →" button linking to a GitHub example.
     *
     * @param examplePath path within the examples repo, e.g. "Rest/Basic"
     */
    protected WaButton<?> exampleButton(String examplePath) {
        var btn = new WaButton<>(escapeAngular("View Example →"), Variant.Neutral);
        btn.setAppearance(Appearance.Plain);
        btn.setSize(Size.Small);
        btn.setAsLink(EXAMPLES_BASE + examplePath, "_blank", null);
        return btn;
    }

    /**
     * Creates a link to the examples repository root.
     */
    /**
     * Creates a card header action icon linking to a GitHub example.
     */
    protected DivSimple<?> exampleHeaderIcon(String examplePath) {
        return githubHeaderIcon(EXAMPLES_BASE + examplePath, "View Example");
    }

    /**
     * Creates a card header action icon linking to a GitHub service.
     */
    protected DivSimple<?> serviceHeaderIcon(String servicePath) {
        return githubHeaderIcon(SERVICES_BASE + servicePath, "View Source");
    }

    private DivSimple<?> githubHeaderIcon(String url, String tooltipText) {
        var wrapper = new DivSimple<>();

        var icon = new WaIcon<>("up-right-from-square");
        icon.addStyle("font-size", "var(--wa-font-size-m)");

        var btn = new WaButton<>();
        btn.setVariant(Variant.Brand);
        btn.setAppearance(Appearance.Plain);
        btn.setSize(com.jwebmp.webawesome.components.Size.Small);
        btn.addAttribute("href", url);
        btn.addAttribute("target", "_blank");
        btn.add(icon);

        var tooltip = new WaTooltip<>(btn);
        tooltip.setText(tooltipText);

        wrapper.add(btn);
        wrapper.add(tooltip);
        return wrapper;
    }

    protected WaButton<?> browseExamplesButton() {
        var btn = new WaButton<>(escapeAngular("Browse All Examples"), Variant.Neutral);
        btn.setAppearance(Appearance.Outlined);
        btn.setAsLink(EXAMPLES_BASE, "_blank", null);
        return btn;
    }

    protected NgIf mavenJlinkBundle(String mainClass) {
        var maven = new NgIf("!app.useGradle()");
        maven.add(mavenJlinkDetails(mainClass));
        return maven;
    }

    protected WaDetails<?> mavenJlinkDetails(String mainClass) {
        var details = pageDetails("Build a separate runtime with maven-jlink-plugin");
        var steps = new WaStack<>();
        steps.setGap(PageSize.Medium);
        steps.add(bodyText("Keep the service as a modular JAR. Create a sibling bundle project with jlink packaging and declare the service as a dependency. Replace the example coordinates and set the launcher to name=module/mainClass.", "m"));
        steps.add(codeBlock(DeploymentBuilder.resolveJlinkVersions("""
                <!-- bundle/pom.xml -->
                <project xmlns="http://maven.apache.org/POM/4.0.0">
                    <modelVersion>4.0.0</modelVersion>
                    <groupId>com.example</groupId>
                    <artifactId>my-service-bundle</artifactId>
                    <version>1.0.0</version>
                    <packaging>jlink</packaging>
                    <dependencies>
                        <dependency>
                            <groupId>com.example</groupId>
                            <artifactId>my-service</artifactId>
                            <version>1.0.0</version>
                        </dependency>
                    </dependencies>
                    <build>
                        <plugins>
                            <plugin>
                                <groupId>org.apache.maven.plugins</groupId>
                                <artifactId>maven-jlink-plugin</artifactId>
                                <version>${maven.jlink.version}</version>
                                <extensions>true</extensions>
                                <configuration>
                                    <launcher>myservice=my.service/%s</launcher>
                                    <noHeaderFiles>true</noHeaderFiles>
                                    <noManPages>true</noManPages>
                                    <stripDebug>true</stripDebug>
                                    <compress>zip-9</compress>
                                </configuration>
                                <dependencies>
                                    <dependency>
                                        <groupId>org.ow2.asm</groupId>
                                        <artifactId>asm</artifactId>
                                        <version>${maven.asm.version}</version>
                                    </dependency>
                                </dependencies>
                            </plugin>
                        </plugins>
                    </build>
                </project>""".formatted(mainClass)), "xml"));
        steps.add(bodyText("From the directory containing service and bundle, install the service first. Maven creates the runtime during package. Use verify to include any launcher customizations bound to that phase.", "m"));
        steps.add(codeBlock("""
                mvn -f service/pom.xml clean install
                mvn -f bundle/pom.xml clean verify
                bundle/target/maven-jlink/default/bin/java --validate-modules
                bundle/target/maven-jlink/default/bin/myservice""", "bash"));
        steps.add(bodyText("For a Linux container, build the runtime on Linux and copy the entire image. Invoke Java directly so the container can run without a shell.", "m"));
        steps.add(codeBlock("""
                FROM gcr.io/distroless/base-nossl-debian12
                COPY bundle/target/maven-jlink/default /app/jrt
                ENV CLOUD=true
                ENTRYPOINT ["/app/jrt/bin/java", "-m", "my.service/%s"]""".formatted(mainClass), "dockerfile"));
        details.add(steps);
        return details;
    }

    // ── Maven / Gradle dual code block helpers ────────

    /**
     * Creates a pair of code blocks — one for Maven (XML) and one for Gradle (Groovy) —
     * toggled by the useGradle field. Both share the same title.
     */
    protected DivSimple<?> mavenGradleCodeBlock(String title, String mavenCode, String gradleCode) {
        return mavenGradleCodeBlock(title, mavenCode, gradleCode, "groovy");
    }

    protected DivSimple<?> mavenGradleCodeBlock(
            String title, String mavenCode, String gradleCode, String gradleLanguage) {
        return mavenGradleCodeBlock(title, mavenCode, gradleCode, "xml", gradleLanguage);
    }

    protected DivSimple<?> mavenGradleCodeBlock(
            String title, String mavenCode, String gradleCode, String mavenLanguage, String gradleLanguage) {
        var details = pageDetails(title);
        details.addClass("code-details");
        details.add(buildToolSamples(mavenCode, gradleCode, mavenLanguage, gradleLanguage));
        return details;
    }

    protected DivSimple<?> mavenGradleCodeBlock(String mavenCode, String gradleCode) {
        return buildToolSamples(mavenCode, gradleCode, "xml", "groovy");
    }

    protected DivSimple<?> buildToolSamples(String mavenCode, String gradleCode, String mavenLanguage, String gradleLanguage) {
        var wrapper = new DivSimple<>();
        var mavenIf = new NgIf("!app.useGradle()");
        mavenIf.add(codeBlock(mavenCode, mavenLanguage));
        wrapper.add(mavenIf);
        var gradleIf = new NgIf("app.useGradle()");
        gradleIf.add(codeBlock(gradleCode, gradleLanguage));
        wrapper.add(gradleIf);
        return wrapper;
    }

    // ── Shared CTA section ──────────────────────────────

    /**
     * Builds the standard "Ready to Build?" call-to-action section
     * with radial gradient background, centered layout, and consistent copy.
     */
    protected WaStack buildCallToAction() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(bodyText(
                "Stop wrestling with configuration files and boilerplate. Build reactive microservices "
                        + "with the annotations and patterns you already know.",
                "l"));

        var ctas = new WaCluster<>();
        ctas.setGap(PageSize.Small);
        ctas.addClass("hero-ctas");
        ctas.add(buildCta("Get Started", "/getting-started", Variant.Brand, Appearance.Outlined));
        ctas.add(buildCta("Capabilities", "/capabilities", Variant.Neutral, Appearance.Outlined));

        var githubCta = new WaButton<>(escapeAngular("View on GitHub"), Variant.Neutral);
        githubCta.setAppearance(Appearance.Outlined);
        githubCta.setAsLink("https://github.com/GuicedEE/", "_blank", null);
        ctas.add(githubCta);
        content.add(ctas);

        var section = buildSection(
                null, "Ready to Build?", "From zero to production microservice — with zero XML.", false, content);
        section.addClass("cta-section");
        return section;
    }
}
