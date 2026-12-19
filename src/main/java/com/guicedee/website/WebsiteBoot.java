package com.guicedee.website;

import com.guicedee.website.builder.ProjectRepositories;
import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportProvider;
import com.jwebmp.core.base.angular.client.annotations.boot.NgBootImportReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportProvider;
import com.jwebmp.core.base.angular.client.annotations.references.NgImportReference;
import com.jwebmp.core.base.angular.client.annotations.references.NgComponentReference;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.angular.components.modules.RouterConfig;
import com.jwebmp.core.base.angular.components.modules.RouterModuleConfig;
import com.jwebmp.core.base.angular.services.RouterOutlet;
import com.jwebmp.core.base.html.DivSimple;
import com.guicedee.website.App;
import com.jwebmp.core.base.html.Link;
import com.jwebmp.core.base.html.Span;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.avatar.WaAvatar;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.button.WaButton;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.callout.WaCallout;
import com.jwebmp.webawesome.components.divider.WaDivider;
import com.jwebmp.webawesome.components.scroller.WaScroller;
import com.jwebmp.webawesome.components.icon.WaIcon;
import com.jwebmp.webawesome.components.image.WaImage;
import com.jwebmp.webawesomepro.components.toast.WaToastDataService;
import com.jwebmp.webawesome.components.tooltip.WaTooltip;
import com.jwebmp.webawesome.components.badge.WaBadge;
import com.jwebmp.webawesome.components.popover.WaPopover;
import com.jwebmp.webawesome.components.popover.WaPopoverPlacements;
import com.jwebmp.core.base.angular.components.NgIf;
import com.jwebmp.webawesome.components.tree.WaTree;
import com.jwebmp.webawesome.components.tree.WaTreeItem;
import com.jwebmp.webawesome.components.page.WaPage;
import com.jwebmp.webawesome.components.waswitch.WaSwitch;
import com.jwebmp.webawesome.components.WaDiv;
import com.jwebmp.webawesome.tokens.WaBorderToken;
import com.jwebmp.webawesome.tokens.WaTypographyToken;

import java.util.ArrayList;
import java.util.List;

/**
 * Top-level boot component for the Guiced website.
 * <p>
 * The WaPage is the outermost shell.  The banner holds a product navigation
 * bar inspired by the Web Awesome "Awesomeverse" pattern — a wa-cluster of
 * links with icons and tooltips for each DevSuite project.  Header, menu,
 * and navigation live in their normal page slots.  The main content area
 * holds the RouterOutlet for page routing.
 */
@NgComponent("guicedee-app")
@NgRoutable(path = "")
@NgImportProvider("{provide: LOCALE_ID, useValue: 'en-ZA'}")
@NgBootImportProvider(value = "{ provide: LOCALE_ID, useValue: 'en-ZA' }")
@NgBootImportReference(value = "provideHttpClient", reference = "@angular/common/http")
@NgBootImportProvider("provideHttpClient()")
@NgBootImportReference(value = "LOCALE_ID", reference = "@angular/core")
@NgBootImportReference(value = "registerLocaleData", reference = "@angular/common")
@NgBootImportReference(value = "localeEnZa", reference = "@angular/common/locales/en-ZA", direct = true)
@NgImportReference(
        value = "localeEnZa",
        reference = "@angular/common/locales/en-ZA",
        direct = true,
        wrapValueInBraces = false)
@NgImportReference(value = "LOCALE_ID", reference = "@angular/core")
@NgImportReference(value = "registerLocaleData", reference = "@angular/common")
@NgImportReference(value = "signal", reference = "@angular/core")
@NgImportReference(value = "DOCUMENT", reference = "@angular/common")
@NgImportReference(value = "NavigationStart, NavigationEnd", reference = "@angular/router")
@NgImportReference(value = "inject", reference = "@angular/core")
@NgImportReference(value = "filter", reference = "rxjs/operators")
@NgComponentReference(value = WaToastDataService.class)
@NgComponentReference(value = StatusService.class)
@NgComponentReference(value = App.class)
@NgComponentReference(RouterModuleConfig.class)
@NgComponentReference(RouterConfig.class)
public class WebsiteBoot extends DivSimple<WebsiteBoot> implements INgComponent<WebsiteBoot> {
    public WebsiteBoot() {
        setTag("ng-container");
        addStyle("width:100%");
        addStyle("height:100%");

        // ── WaPage is the top-level shell ──
        WaPage<?> page = new WaPage<>();
        page.addStyle("width:100%");
        page.addStyle("height:100%");
        page.addClass("no-aside");

        // ── WaPage settings ──
        page.getMain().setPageSize(PageSize.ExtraSmall);

        // ── Banner: product navigation bar ──
        var banner = page.getHeader();

        DivSimple<?> navWrapper = new DivSimple<>();
        navWrapper.addClass("wrapper-nav-products");

        DivSimple<?> nav = new DivSimple<>();
        nav.setTag("nav");
        nav.addClass("nav-products");
        nav.addClass("nav-products-full");
        nav.addAttribute("aria-label", "DevSuite projects");

        // Primary product links
        DivSimple<?> primary = new DivSimple<>();
        primary.addClass("nav-products-primary");
        primary.addClass("wa-split");
        primary.addClass("wa-align-items-stretch");

        DivSimple<?> cluster = new DivSimple<>();
        cluster.addClass("wa-cluster");
        cluster.addClass("wa-align-items-stretch");
        cluster.addClass("wa-gap-xs");

        addProjectLink(cluster, "guicedee", "Guiced", "guicedee-logo.svg",
                null, "guicedee-website");
        addProjectLink(cluster, "jwebmp", "JWebMP", "jwebmp-logo-green-full.svg",
                "https://jwebmp.com/", "jwebmp-website");
        addProjectLink(cluster, "entity-assist", "Entity Assist", "entityassist-logo.svg",
                "https://entityassist.com/", "entity-assist-website");
        addProjectLink(cluster, "activity-master", "Activity Master", "activitymaster-logo.svg",
                "https://activity-master.com/", "activity-master-website");

        primary.add(cluster);
        var selector = new WaDiv<>();
        selector.addClass("version-selector");
        primary.add(selector);

        var versionButton = new WaButton<>("", Variant.Brand);
        versionButton.setID("version-badge");
        versionButton.addClass("version-badge");
        versionButton.setSize(com.jwebmp.webawesome.components.Size.Small);
        versionButton.setAppearance(Appearance.Outlined);
        versionButton.addAttribute("[attr.aria-label]", "'Select Guiced version, ' + app.guicedVersion()");
        var icon = new WaIcon<>("code-branch");
        icon.addAttribute("slot", "start");
        versionButton.add(icon);
        versionButton.add(new Span<>().setText("{{ app.guicedVersion() }}"));
        var caret = new WaIcon<>("chevron-down");
        caret.addAttribute("slot", "end");
        versionButton.add(caret);
        selector.add(versionButton);

        var releasePopover = new WaPopover<>();
        releasePopover.addClass("version-popover");
        releasePopover.setForElement(versionButton);
        releasePopover.setPlacement(WaPopoverPlacements.Bottom);
        releasePopover.setMaxWidth("min(25rem, 94vw)");
        releasePopover.setPopoverBorderRadius(WaBorderToken.RadiusL);
        var panel = new WaDiv<>();
        panel.addClass("version-panel");
        var titleBar = new WaDiv<>();
        titleBar.addClass("version-header");
        var heading = new WaDiv<>().setTag("h2");
        heading.setText("Guiced version");
        titleBar.add(heading);
        var close = new WaDiv<>().setTag("button");
        close.addClass("version-close");
        close.addAttribute("type", "button");
        close.addAttribute("aria-label", "Close version selector");
        close.addAttribute("(click)", "$any($event.currentTarget).closest('wa-popover').open = false");
        close.add(new WaIcon<>("xmark"));
        titleBar.add(close);
        panel.add(titleBar);
        panel.add(new Span<>().setText("Choose a version for snippets and project downloads."));
        for (boolean snapshot : new boolean[]{false, true}) {
            var option = new WaDiv<>().setTag("button");
            option.addAttribute("type", "button");
            option.addAttribute("[attr.aria-pressed]", snapshot ? "app.snapshot()" : "!app.snapshot()");
            option.addAttribute("(click)", "app.selectChannel(" + snapshot + ")");
            option.add(new WaIcon<>(snapshot ? "flask" : "tag"));
            option.add(new Span<>().setText(snapshot ? "Snapshot" : "Latest release"));
            option.add(new WaDiv<>().setTag("code").setText(snapshot ? "{{ app.snapshotVersion }}" : "{{ app.releaseVersion }}"));
            option.add(new WaIcon<>("check"));
            panel.add(option);
        }
        var info = new WaDiv<>();
        info.addClass("version-details");
        info.add(new Span<>().setText("{{ app.snapshot() ? 'Development builds can change. Add the snapshot repository.' : 'Available on Maven Central for JDK 25.' }}"));
        var gradle = new NgIf("app.useGradle()");
        gradle.add(new CodeSample(ProjectRepositories.GRADLE, "kotlin"));
        info.add(gradle);
        var maven = new NgIf("!app.useGradle() && app.snapshot()");
        var repository = new CodeSample("", "xml");
        repository.bindCode("app.mavenSnapshots");
        maven.add(repository);
        info.add(maven);
        panel.add(info);
        var footer = new WaDiv<>();
        footer.addClass("version-links");
        var notes = new Link<>("/releases#v2-7-0");
        notes.addAttribute("[attr.href]", "app.snapshot() ? '/releases#v2-8-0' : '/releases#v2-7-0'");
        notes.setText("Release notes");
        footer.add(notes);
        var browse = new Link<>("https://repo.maven.apache.org/maven2/com/guicedee/bom/2.7.0/");
        browse.addAttribute("[attr.href]", "app.snapshot() ? app.snapshotRepo + 'com/guicedee/bom/' + app.guicedVersion() + '/' : 'https://repo.maven.apache.org/maven2/com/guicedee/bom/2.7.0/'");
        browse.setText("Browse BOM");
        footer.add(browse);
        var sponsor = new Link<>("https://www.patreon.com/GedMarc");
        sponsor.setText("Sponsor Guiced");
        footer.add(sponsor);
        panel.add(footer);
        releasePopover.add(panel);
        selector.add(releasePopover);

        // Secondary links (GitHub, Blog)
        DivSimple<?> secondary = new DivSimple<>();
        secondary.addClass("nav-products-secondary");
        secondary.addClass("wa-cluster");
        secondary.addClass("wa-gap-2xs");

        var preferences = new DivSimple<>();
        preferences.addClass("wa-cluster");
        preferences.addClass("wa-align-items-center");
        preferences.addClass("wa-gap-xs");
        preferences.addStyle("flex-wrap", "nowrap");
        preferences.add(preferenceSwitch("Java", "Kotlin", "useKotlin", "onLanguageChange"));

        var divider = new WaDivider<>();
        divider.setOrientation("vertical");
        divider.setColor("var(--wa-color-brand)");
        divider.setSpacing("0");
        divider.addStyle("height", "1.25rem");
        preferences.add(divider);

        preferences.add(preferenceSwitch("Maven", "Gradle", "useGradle", "onBuildToolChange"));
        secondary.add(preferences);

        WaButton<?> githubBtn = new WaButton<>();
        githubBtn.setAppearance(Appearance.Plain);
        githubBtn.setVariant(Variant.Brand);
        githubBtn.setAsLink("https://github.com/GuicedEE/", "guicedee-github", null);
        githubBtn.addClass("pseudo-product");
        githubBtn.addClass("product-github");
        githubBtn.setID("product-github");
        githubBtn.add(new WaIcon<>("github").addAttribute("family", "brands").addAttribute("label", "GitHub"));
        secondary.add(githubBtn);
        WaTooltip<?> githubTip = new WaTooltip<>();
        githubTip.setForId("product-github");
        githubTip.setText("GitHub");
        secondary.add(githubTip);

        WaButton<?> starBtn = new WaButton<>();
        starBtn.setAppearance(Appearance.Plain);
        starBtn.setVariant(Variant.Brand);
        starBtn.setAsLink("https://github.com/GuicedEE/GuicedInjection", "guicedee-github", null);
        starBtn.addClass("pseudo-product");
        starBtn.addClass("product-star");
        starBtn.setID("product-star");
        var starIcon = new WaIcon<>("star");
        starIcon.addAttribute("family", "sharp-duotone");
        starIcon.setLabel("Star this Repository");
        starIcon.setColor("var(--wa-color-brand-on-quiet)");
        starIcon.setSecondaryOpacity(1d);
        starBtn.add(starIcon);
        secondary.add(starBtn);
        WaTooltip<?> starTip = new WaTooltip<>();
        starTip.setForId("product-star");
        starTip.setText("Star this Repository");
        secondary.add(starTip);

        WaButton<?> docsBtn = new WaButton<>();
        docsBtn.setAppearance(Appearance.Plain);
        docsBtn.setVariant(Variant.Brand);
        docsBtn.setAsLink("https://github.com/GuicedEE/ai-rules", "guicedee-github", null);
        docsBtn.addClass("pseudo-product");
        docsBtn.addClass("product-docs");
        docsBtn.setID("product-docs");
        docsBtn.add(new WaIcon<>("brain-circuit")
                .addAttribute("family", "sharp-duotone")
                .addAttribute("label", "AI Skills Repository"));
        secondary.add(docsBtn);
        WaTooltip<?> docsTip = new WaTooltip<>();
        docsTip.setForId("product-docs");
        docsTip.setText("AI Skills Repository");
        secondary.add(docsTip);

        WaButton<?> patreonBtn = new WaButton<>();
        patreonBtn.setAppearance(Appearance.Plain);
        patreonBtn.setVariant(Variant.Brand);
        patreonBtn.setAsLink("https://www.patreon.com/GedMarc", "guicedee-patreon", null);
        patreonBtn.addClass("pseudo-product");
        patreonBtn.addClass("product-patreon");
        patreonBtn.setID("product-patreon");
        patreonBtn.add(new WaIcon<>("patreon").addAttribute("family", "brands").addAttribute("label", "Patreon"));
        secondary.add(patreonBtn);
        WaTooltip<?> patreonTip = new WaTooltip<>();
        patreonTip.setForId("product-patreon");
        patreonTip.setText("Support me on Patreon");
        secondary.add(patreonTip);

        primary.add(secondary);
        nav.add(primary);
        navWrapper.add(nav);
        banner.add(navWrapper);

        // ── Menu: WaTree navigation with sub-items ──
        var menu = page.getMenu();
        menu.add(new SiteSearch("desktop"));
        var menuTree = SiteNavigation.tree();

        // Support (external)
        menuTree.add(createExternalTreeItem("https://www.patreon.com/GedMarc", "Support", "life-ring"));

        var menuScroller = navigationScroller();
        menuScroller.add(menuTree);

        menuScroller.add(navigationFooter());
        menu.add(menuScroller);

        // ── Navigation Toggle (burger button, slot="navigation-toggle") ──
        var navToggle = page.getNavigationToggle();
        WaButton<?> burgerBtn = new WaButton<>();
        burgerBtn.setAppearance(Appearance.Plain);
        burgerBtn.setVariant(Variant.Neutral);
        burgerBtn.addAttribute("aria-label", "Toggle navigation menu");
        burgerBtn.add(new WaIcon<>("bars").addAttribute("family", "sharp-duotone"));
        navToggle.add(burgerBtn);

        // ── Navigation Toggle Icon (slot="navigation-toggle-icon") ──
        var navToggleIcon = page.getNavigationToggleIcon();
        navToggleIcon.add(new WaIcon<>("bars").addAttribute("family", "sharp-duotone"));

        // ── Navigation Header (branding inside the drawer, slot="navigation-header") ──
        var navHeader = page.getNavigationHeader();
        Link<?> drawerLogo = new Link<>();
        drawerLogo.setTag("a");
        drawerLogo.addAttribute("routerLink", "/home");
        drawerLogo.addAttribute("aria-label", "Guiced Home");
        drawerLogo.addClass("appearance-plain");
        var drawerLogoSpan = new DivSimple<>();
        drawerLogoSpan.setTag("i");
        drawerLogoSpan.addClass("fak");
        drawerLogoSpan.addClass("fa-guicedee-logo");
        drawerLogoSpan.addClass("logo-icon");
        drawerLogoSpan.addClass("logo-guicedee");
        drawerLogo.add(drawerLogoSpan);
        drawerLogo.setText("Guiced");
        drawerLogo.setRenderTextBeforeChildren(false);
        navHeader.add(drawerLogo);

        // ── Burger Menu Navigation (drawer contents, slot="navigation") ──
        var burgerMenuNavigation = page.getNavigation();
        burgerMenuNavigation.add(new SiteSearch("mobile"));
        var navTree = SiteNavigation.tree();
        navTree.add(createExternalTreeItem("https://www.patreon.com/GedMarc", "Support", "life-ring"));
        var drawerScroller = navigationScroller();
        drawerScroller.add(navTree);

        drawerScroller.add(navigationFooter());
        burgerMenuNavigation.add(drawerScroller);

        page.getMain().addAttribute("(input)", "filterModules($event)");
        page.getMain().addAttribute("(wa-clear)", "filterModules($event)");
        page.getMain().add(new RouterOutlet<>());
        page.getAside().addClass("builder-page-aside");
        add(page);
        var backToTop = new WaButton<>("", Variant.Brand);
        backToTop.addClass("back-to-top");
        backToTop.addAttribute("aria-label", "Back to top");
        backToTop.addAttribute("title", "Back to top");
        backToTop.addAttribute("[hidden]", "!showBackToTop");
        backToTop.addAttribute("(window:scroll)", "updateBackToTop()");
        backToTop.addAttribute("(click)", "scrollBackToTop()");
        var upIcon = new WaIcon<>("arrow-up");
        upIcon.addAttribute("aria-hidden", "true");
        backToTop.add(upIcon);
        add(backToTop);
        // Recognize old named-outlet URLs without reserving a sidebar or rendering content.
        var legacyAside = new DivSimple<>();
        legacyAside.addAttribute("hidden", "");
        legacyAside.add(new RouterOutlet<>("aside"));
        add(legacyAside);
    }

    private static WaTreeItem<?> createExternalTreeItem(String url, String text, String icon) {
        WaTreeItem<?> item = new WaTreeItem<>();
        Link<?> link = new Link<>("#");
        item.add(link);
        link.addAttribute("href", url);
        link.addAttribute("target", "guicedee-external");
        link.setRenderTextBeforeChildren(false);
        if (icon != null) {
            WaIcon<?> waIcon =
                    new WaIcon<>(icon).addClass("wa-gap-1").addStyle("color", "var(--wa-color-brand-on-normal)");
            waIcon.setFamily("sharp-duotone");
            link.add(waIcon);
        }
        link.setText("&nbsp;" + text);
        return item;
    }

    private static WaScroller<?> navigationScroller() {
        var scroller = new WaScroller<>();
        scroller.setOrientation("vertical");
        scroller.addClass("navigation-scroller");
        scroller.addAttribute("aria-label", "Site navigation");
        return scroller;
    }

    private static WaDiv<?> navigationFooter() {
        var footer = new WaDiv<>();
        footer.addClass("navigation-footer");
        footer.add(navigationHeading("Built on"));
        var builtOnLinks = new DivSimple<>();
        builtOnLinks.addClass("wa-stack");
        builtOnLinks.addClass("wa-gap-2xs");
        builtOnLinks.addClass("built-on-links");

        Link<?> angularAwesomeLink = new Link<>();
        angularAwesomeLink.setTag("a");
        angularAwesomeLink.addAttribute("href", "https://www.npmjs.com/package/angular-awesome");
        angularAwesomeLink.addAttribute("target", "angular-awesome");
        angularAwesomeLink.add(new WaIcon<>("npm").addAttribute("family", "brands"));
        angularAwesomeLink.setText("Angular Awesome");
        angularAwesomeLink.setRenderTextBeforeChildren(false);
        angularAwesomeLink.addClass("wa-body-xs");
        angularAwesomeLink.addStyle("color", "var(--wa-color-brand-normal)");
        builtOnLinks.add(angularAwesomeLink);

        Link<?> webAwesomeLink = new Link<>();
        webAwesomeLink.setTag("a");
        webAwesomeLink.addAttribute("href", "https://www.webawesome.com");
        webAwesomeLink.addAttribute("target", "web-awesome");
        webAwesomeLink.add(new WaIcon<>("web-awesome").addAttribute("family", "sharp-duotone"));
        webAwesomeLink.setText("Web Awesome");
        webAwesomeLink.setRenderTextBeforeChildren(false);
        webAwesomeLink.addClass("wa-body-xs");
        webAwesomeLink.addStyle("color", "var(--wa-color-brand-normal)");
        builtOnLinks.add(webAwesomeLink);

        Link<?> jwebmpMenuLink = new Link<>();
        jwebmpMenuLink.setTag("a");
        jwebmpMenuLink.addAttribute("href", "https://jwebmp.com");
        jwebmpMenuLink.addAttribute("target", "jwebmp");
        var jwebmpBuiltIcon = new DivSimple<>();
        jwebmpBuiltIcon.setTag("i");
        jwebmpBuiltIcon.addClass("fak");
        jwebmpBuiltIcon.addClass("fa-jwebmp-logo-green");
        jwebmpBuiltIcon.addClass("built-on-logo");
        jwebmpMenuLink.add(jwebmpBuiltIcon);
        jwebmpMenuLink.setText("JWebMP");
        jwebmpMenuLink.setRenderTextBeforeChildren(false);
        jwebmpMenuLink.addClass("wa-body-xs");
        jwebmpMenuLink.addStyle("color", "var(--wa-color-brand-normal)");
        builtOnLinks.add(jwebmpMenuLink);

        Link<?> openFormatterWebAssemblyLink = new Link<>();
        openFormatterWebAssemblyLink.setTag("a");
        openFormatterWebAssemblyLink.addAttribute("href", "https://openjavaformat.dev/playground/");
        openFormatterWebAssemblyLink.addAttribute("target", "open-java-format");
        openFormatterWebAssemblyLink.addAttribute("title", "Try Open Java Format in your browser with WebAssembly");
        openFormatterWebAssemblyLink.add(new WaIcon<>("java").addAttribute("family", "brands"));
        openFormatterWebAssemblyLink.setText("Open Java Format");
        openFormatterWebAssemblyLink.setRenderTextBeforeChildren(false);
        openFormatterWebAssemblyLink.addClass("wa-body-xs");
        openFormatterWebAssemblyLink.addStyle("color", "var(--wa-color-brand-normal)");
        builtOnLinks.add(openFormatterWebAssemblyLink);

        footer.add(builtOnLinks);
        footer.add(navigationHeading("About the Author"));
        footer.add(developerProfile());
        return footer;
    }

    private static DivSimple<?> navigationHeading(String text) {
        var heading = new DivSimple<>();
        heading.setTag("h2");
        heading.setText(text);
        heading.addClass("wa-body-2xs");
        return heading;
    }

    private static Link<?> developerProfile() {
        var profile = new Link<>("https://gravatar.com/wised98608dbec2");
        profile.addClass("nav-developer-profile");
        profile.addAttribute("target", "_blank");
        profile.addAttribute("rel", "noopener noreferrer");
        profile.addAttribute("aria-label", "View Marc Magon on Gravatar (opens in a new tab)");
        var avatar = new WaAvatar<>();
        avatar.setImage("https://0.gravatar.com/avatar/87fc6003c824d1134955ea53285c34f9875aaa34944d766017ad6816ecbaa5f8?s=144&d=404");
        avatar.setInitials("MM");
        avatar.setLabel("Marc Magon");
        profile.add(avatar);
        var name = new DivSimple<>();
        name.setText("Marc Magon");
        var caption = new DivSimple<>();
        caption.setText("View Gravatar profile");
        name.add(caption);
        profile.add(name);
        profile.add(new WaIcon<>("arrow-up-right-from-square"));
        return profile;
    }

    private static WaDiv<?> preferenceSwitch(String disabled, String enabled, String signal, String handler) {
        var toggle = new WaDiv<>();
        toggle.addClass("wa-cluster");
        toggle.addClass("wa-gap-2xs");
        toggle.addClass("wa-align-items-center");
        toggle.setFontSize(WaTypographyToken.FontSizeXS);
        toggle.addStyle("color", "var(--wa-color-text-quiet)");

        var left = new DivSimple<>();
        left.setTag("span");
        left.setText(disabled);
        toggle.add(left);

        WaSwitch<?> control = new WaSwitch<>();
        control.setSize(com.jwebmp.webawesome.components.Size.Small);
        control.setName(signal);
        control.addAttribute("[checked]", "app." + signal + "()");
        control.addAttribute("(wa-change)", handler + "($event)");
        toggle.add(control);

        var right = new DivSimple<>();
        right.setTag("span");
        right.setText(enabled);
        toggle.add(right);

        toggle.addStyle("flex-wrap", "nowrap");
        control.addAttribute("aria-label", "Use " + enabled);
        return toggle;
    }

    private static Link<?> projectLink(String project, String name, String logo, String url) {
        Link<?> link = new Link<>();
        link.setTag("a");
        link.setID("product-" + project);
        link.addClass("product");
        link.addClass("product-" + project);
        if (url == null) {
            link.addClass("product-active");
            link.addAttribute("routerLink", "/home");
            link.addAttribute("aria-current", "true");
        } else {
            link.addAttribute("href", url);
            link.addAttribute("target", project.replace("-", ""));
        }
        WaImage<?> icon = new WaImage<>("/" + logo + "?v=project-links", "");
        icon.addClass("product-logo");
        link.add(icon);
        Span<?, ?, ?> label = new Span<>();
        label.addClass("product-label");
        label.setText(name);
        link.add(label);
        return link;
    }

    private static void addProjectLink(DivSimple<?> cluster, String project, String name,
                                       String logo, String url, String service) {
        Link<?> link = projectLink(project, name, logo, url);
        link.add(createStatusBadge(service));
        String statusDescriptionId = "product-status-" + project;
        String health = "statusService.getHealthTooltip('" + service + "')";
        link.addAttribute("aria-describedby", statusDescriptionId);
        link.addAttribute("[attr.title]", health);
        cluster.add(link);

        Span<?, ?, ?> statusDescription = new Span<>();
        statusDescription.setID(statusDescriptionId);
        statusDescription.addAttribute("hidden", "");
        statusDescription.addAttribute("[textContent]", health);
        cluster.add(statusDescription);
    }

    /**
     * Creates a small status badge dot that reflects the health status of a service.
     * Uses Angular attribute binding to dynamically set the variant based on status.
     */
    private static WaBadge<?> createStatusBadge(String serviceName) {
        WaBadge<?> badge = new WaBadge<>();
        badge.setPill(true);
        badge.addAttribute("[attr.variant]", "statusService.getStatusVariant('" + serviceName + "')");
        badge.addStyle("position", "absolute");
        badge.addStyle("top", "3px");
        badge.addStyle("right", "3px");
        badge.addStyle("z-index", "10");
        badge.addStyle("width", "9px");
        badge.addStyle("height", "9px");
        badge.addStyle("padding", "0");
        badge.addStyle("display", "flex");
        badge.addStyle("align-items", "center");
        badge.addStyle("justify-content", "center");
        badge.addStyle("font-size", "10px");
        badge.setID("status-badge-" + serviceName);
        badge.addAttribute("aria-hidden", "true");
        badge.addStyle("cursor", "help");

        WaIcon<?> tick = new WaIcon<>("check");
        tick.addAttribute("family", "solid");
        tick.addAttribute("*ngIf", "statusService.getServiceStatus('" + serviceName + "') === 'UP'");
        badge.add(tick);

        WaIcon<?> cross = new WaIcon<>("xmark");
        cross.addAttribute("family", "solid");
        cross.addAttribute("*ngIf", "statusService.getServiceStatus('" + serviceName + "') === 'DOWN'");
        badge.add(cross);

        WaIcon<?> warn = new WaIcon<>("exclamation");
        warn.addAttribute("family", "solid");
        warn.addAttribute(
                "*ngIf",
                "statusService.getServiceStatus('" + serviceName
                        + "') === 'DEGRADED' || statusService.getServiceStatus('" + serviceName + "') === 'WARNING'");
        badge.add(warn);

        WaIcon<?> quest = new WaIcon<>("question");
        quest.addAttribute("family", "solid");
        quest.addAttribute("*ngIf", "statusService.getServiceStatus('" + serviceName + "') === 'UNKNOWN'");
        badge.add(quest);

        return badge;
    }

    @Override
    public List<String> host() {
        return List.of("""
                {
                    '[style.width]': '"100%"',
                    '[style.height]': '"100%"',
                 }
                """);
    }

    @Override
    public List<String> providers() {
        var p = INgComponent.super.providers();
        return p;
    }

    @Override
    public List<String> fields() {
        var f = new ArrayList<>(INgComponent.super.fields());
        f.add(SiteSearch.fields());
        f.add("private readonly previewLifetime = new AbortController();");
        // f.add("private router: Router = inject(Router);");
        f.add("private _asideNavigating = false;");
        f.add(SiteNavigation.fields());
        f.add("private document = inject(DOCUMENT);");
        f.add("showBackToTop = false;");
        return f;
    }

    @Override
    public List<String> methods() {
        var m = new ArrayList<>(INgComponent.super.methods());
        m.add(SiteSearch.methods());
        m.add(SiteNavigation.methods());
        m.add(SiteDiscovery.metadataMethod());
        m.add("""
                updateBackToTop() { this.showBackToTop = window.scrollY > 400; }
                scrollBackToTop() {
                    window.scrollTo({ top: 0, behavior: window.matchMedia('(prefers-reduced-motion: reduce)').matches ? 'instant' : 'smooth' });
                }
                """);
        m.add("""
                onLanguageChange(event: any) {
                    const kotlin = event.target.checked;
                    this.app.useKotlin.set(kotlin);
                    localStorage.setItem('guicedee-language', kotlin ? 'kotlin' : 'java');
                }
                onBuildToolChange(event: any) {
                    const value = event.target.checked;
                    this.app.useGradle.set(value);
                    localStorage.setItem('guicedee-build-tool', value ? 'gradle' : 'maven');
                }""");
        return m;
    }

    @Override
    public List<String> onInit() {
        var init = new ArrayList<>(INgComponent.super.onInit());
        init.add("window.addEventListener('scroll', this.navigationScrollListener, {passive: true});");
        init.add("window.addEventListener('resize', this.navigationScrollListener);");
        init.add("registerLocaleData(localeEnZa, 'en-ZA')");
        init.add("""
                this.app.useKotlin.set(localStorage.getItem('guicedee-language') === 'kotlin');
                const gutterUrl = '/example-gutter.js';
                void import(gutterUrl).then(m => m.mountExampleGutters(this.previewLifetime.signal))
                    .catch(error => console.warn('Code preview enhancements unavailable', error));
                const grammarUrl = '/project-grammars.js';
                void import(grammarUrl).then(m => m.registerProjectGrammars()).then(registered => {
                    if (registered) this.app.moduleLanguage.set('jpms');
                }).catch(() => { /* Keep Java highlighting if the kit is unavailable. */ });
                const savedBuildTool = localStorage.getItem('guicedee-build-tool');
                if (savedBuildTool) {
                    this.app.useGradle.set(savedBuildTool === 'gradle');
                }""");
        init.add("""
                this.siteNavigationSubscription = this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe((e: any) => {
                    this.updateSiteMetadata(e.urlAfterRedirects);
                    const parsedUrl = this.router.parseUrl(e.urlAfterRedirects);
                    const primaryPath = (parsedUrl.root.children['primary']?.segments || []).map(s => s.path).join('/') || 'home';
                    const previous = this.activeNavigation();
                    const redirect = this.platformRedirects[primaryPath + '#' + parsedUrl.fragment];
                    if ((primaryPath === 'home' || primaryPath === 'platform/rest-services' || primaryPath === 'guides/end-to-end') && parsedUrl.fragment?.startsWith('find-')) {
                        const oldAnchor = parsedUrl.fragment;
                        const matches = this.searchEntries.filter(item => item.anchor === oldAnchor);
                        if (!matches.some(item => item.route === primaryPath)) {
                            const topic = matches.find(item => item.route.startsWith(primaryPath === 'guides/end-to-end' ? 'guides/' : primaryPath === 'home' ? 'platform/' : 'platform/rest-'));
                            if (topic) {
                                void this.router.navigate(['/' + topic.route], {fragment: oldAnchor, replaceUrl: true, queryParams: parsedUrl.queryParams});
                                return;
                            }
                        }
                    }
                    if (redirect) {
                        void this.router.navigate(['/' + redirect], {replaceUrl: true, queryParams: parsedUrl.queryParams});
                        return;
                    }
                    if (primaryPath !== previous && !parsedUrl.fragment) window.scrollTo({top: 0, behavior: 'instant'});
                    this.activeNavigation.set(primaryPath);
                    this.navigationFragment.set(parsedUrl.fragment || '');
                    this.scheduleNavigationScroll();
                    void this.revealSearchFragment(e.urlAfterRedirects);
                    if (this._asideNavigating || !parsedUrl.root.children['aside']) return;
                    this._asideNavigating = true;
                    delete parsedUrl.root.children['aside'];
                    this.router.navigateByUrl(parsedUrl, {replaceUrl: true})
                        .finally(() => this._asideNavigating = false);
                });""");
        return init;
    }

    @Override
    public List<String> onDestroy() {
        var destroy = new ArrayList<>(INgComponent.super.onDestroy());
        destroy.add(
                "window.removeEventListener('scroll', this.navigationScrollListener); cancelAnimationFrame(this.navigationScrollFrame);");
        destroy.add("window.removeEventListener('resize', this.navigationScrollListener);");
        destroy.add("this.previewLifetime.abort();");
        destroy.add("this.siteNavigationSubscription?.unsubscribe();");
        destroy.add("this.searchRevealToken++; clearTimeout(this.searchHighlightTimer);");
        return destroy;
    }
}
