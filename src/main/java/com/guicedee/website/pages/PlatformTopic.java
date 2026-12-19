package com.guicedee.website.pages;

import com.jwebmp.plugins.fontawesome5pro.FontAwesomeSharpDuotoneIcons;

import java.util.function.Supplier;

/** Reading order shared by the Home menu, topic footers, search and crawler output. */
public enum PlatformTopic {
    AI_SKILLS("ai-skills", "AI skills", FontAwesomeSharpDuotoneIcons.book_sparkles, AiSkillsPage.class, AiSkillsPage::new),
    CODE_EXAMPLES("see-the-code", "Code examples", FontAwesomeSharpDuotoneIcons.brackets_curly, CodeExamplesPage.class, CodeExamplesPage::new),
    FOR_DEVELOPERS("for-developers", "For developers", FontAwesomeSharpDuotoneIcons.laptop_code, ForDevelopersPage.class, ForDevelopersPage::new),
    FOUNDATIONS("foundations", "Foundations", FontAwesomeSharpDuotoneIcons.layer_group, FoundationsPage.class, FoundationsPage::new),
    MODULAR_DESIGN("modular-by-design", "Modular design", FontAwesomeSharpDuotoneIcons.puzzle_piece, ModularDesignPage.class, ModularDesignPage::new),
    MODULE_CATEGORIES("module-catalog", "Module categories", FontAwesomeSharpDuotoneIcons.grid_2, ModuleCategoriesPage.class, ModuleCategoriesPage::new),
    FULL_MODULE_CATALOG("full-module-catalog", "Full module catalog", FontAwesomeSharpDuotoneIcons.cubes, FullModuleCatalogPage.class, FullModuleCatalogPage::new),
    FULL_SERVICES_CATALOG("full-services-catalog", "Full services catalog", FontAwesomeSharpDuotoneIcons.books, FullServicesCatalogPage.class, FullServicesCatalogPage::new),
    CONFIGURATION("zero-file-based-config-philosophy", "Configuration", FontAwesomeSharpDuotoneIcons.sliders, ConfigurationPage.class, ConfigurationPage::new),
    REST_SERVICES("rest-services", "REST services", FontAwesomeSharpDuotoneIcons.network_wired, RestServicesPage.class, RestServicesPage::new),
    REST_ORDERS("rest-orders", "Orders API", FontAwesomeSharpDuotoneIcons.network_wired, RestOrdersPage.class, RestOrdersPage::new),
    REST_RETRIES("rest-retries", "Order retries", FontAwesomeSharpDuotoneIcons.network_wired, RestRetriesPage.class, RestRetriesPage::new),
    REST_EXTENSIONS("rest-extensions", "REST extensions", FontAwesomeSharpDuotoneIcons.network_wired, RestExtensionsPage.class, RestExtensionsPage::new),
    REST_CLIENT("rest-client", "REST client", FontAwesomeSharpDuotoneIcons.network_wired, RestClientPage.class, RestClientPage::new),
    REST_CORS("rest-cors", "Browser access (CORS)", FontAwesomeSharpDuotoneIcons.network_wired, RestCorsPage.class, RestCorsPage::new),
    SECURITY("security", "Security", FontAwesomeSharpDuotoneIcons.shield_check, SecurityPage.class, SecurityPage::new),
    VERTX_DEPLOYMENT("vert-x-deployment", "Vert.x deployment", FontAwesomeSharpDuotoneIcons.server, VertxDeploymentPage.class, VertxDeploymentPage::new),
    MICRO_PROFILE("microprofile-native", "MicroProfile", FontAwesomeSharpDuotoneIcons.gauge_high, MicroProfilePage.class, MicroProfilePage::new),
    TELEMETRY("telemetry", "Telemetry", FontAwesomeSharpDuotoneIcons.wave_pulse, TelemetryPage.class, TelemetryPage::new),
    JLINK_DEPLOYMENT("ship-as-jlink-artifacts", "JLink deployment", FontAwesomeSharpDuotoneIcons.link_simple, JlinkDeploymentPage.class, JlinkDeploymentPage::new),
    NATIVE_IMAGE_DEPLOYMENT("native-image-deployment", "Native Image deployment", FontAwesomeSharpDuotoneIcons.microchip, NativeImageDeploymentPage.class, NativeImageDeploymentPage::new),
    WEBASSEMBLY_DEPLOYMENT("webassembly-deployment", "WebAssembly deployment", FontAwesomeSharpDuotoneIcons.browser, WebAssemblyDeploymentPage.class, WebAssemblyDeploymentPage::new),
    CLOUD_LOGGING("cloud-aware-logging", "Cloud-aware logging", FontAwesomeSharpDuotoneIcons.cloud_arrow_up, CloudLoggingPage.class, CloudLoggingPage::new);

    public final String legacyAnchor;
    public final String title;
    final FontAwesomeSharpDuotoneIcons icon;
    public final String route;
    public final Supplier<WebsitePage<?>> create;

    PlatformTopic(String legacyAnchor, String title, FontAwesomeSharpDuotoneIcons icon, Class<?> page, Supplier<WebsitePage<?>> create) {
        this.legacyAnchor = legacyAnchor;
        this.title = title;
        this.icon = icon;
        this.route = page.getAnnotation(com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable.class).path();
        this.create = create;
    }
}
