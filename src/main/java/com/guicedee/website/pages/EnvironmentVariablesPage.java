package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.core.base.html.DivSimple;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.Size;
import com.jwebmp.webawesome.components.Variant;
import com.jwebmp.webawesome.components.WaCluster;
import com.jwebmp.webawesome.components.WaStack;
import com.jwebmp.webawesome.components.button.Appearance;
import com.jwebmp.webawesome.components.card.WaCard;
import com.jwebmp.webawesome.components.waswitch.WaSwitch;

import java.util.ArrayList;
import java.util.List;

@NgComponent("guicedee-environment-variables")
@NgRoutable(path = "environment-variables")
public class EnvironmentVariablesPage extends WebsitePage<EnvironmentVariablesPage>
        implements INgComponent<EnvironmentVariablesPage> {
    private static final String NO_ANNOTATION = "No annotation equivalent";
    private int tableSequence;

    public EnvironmentVariablesPage() {
        renderContent();
    }

    @Override
    public List<String> fields() {
        var fields = new ArrayList<>(super.fields());
        fields.add("wrappedTables: Record<string, boolean> = {};");
        return fields;
    }

    @Override
    public List<String> methods() {
        var methods = new ArrayList<>(super.methods());
        methods.add("""
                setTableWrap(id: string, event: Event) {
                    this.wrappedTables[id] = !!(event.target as HTMLElement & {checked: boolean}).checked;
                }
                """);
        return methods;
    }

    private void renderContent() {
        var layout = new WaStack<>();
        layout.setGap(PageSize.ExtraLarge);
        getMain().add(layout);

        // Intro
        var introContent = new WaStack<>();
        introContent.setGap(PageSize.Medium);
        introContent.add(headingText("h1", "xl", "All Properties"));
        var intro = bodyText(
                "Find environment keys, their annotation equivalents and defaults across Guiced modules. "
                        + "The Vert.x configuration tables below are generated from the Guiced annotation and runtime lookup inventory for Vert.x 5.2.5.",
                "l");
        intro.setWaColorText("quiet");
        introContent.add(intro);

        var tags = new WaCluster<>();
        tags.setGap(PageSize.Small);
        tags.add(buildTag("Deploy-time config", Variant.Brand));
        tags.add(buildTag("No code changes", Variant.Neutral));
        tags.add(buildTag("12-factor ready", Variant.Success));
        introContent.add(tags);

        var introCard = new WaCard<>();
        introCard.setAppearance(Appearance.Filled);
        introCard.addClass("page-intro-banner");
        introCard.add(introContent);
        layout.add(introCard);
        layout.add(pageFilter("Filter properties", ".content-section"));

        layout.add(buildInjectSection());
        layout.add(buildJsonSection());
        layout.add(buildWebSection());
        layout.add(buildVertxSection());
        layout.add(buildVertxEventBusSection());
        layout.add(
                configurationSection(
                        "Verticle Deployment",
                        "Deployment options apply to default and annotated verticles. Named worker limits require a worker pool name. Capability prefixes select startup hooks."));
        layout.add(
                configurationSection(
                        "Redis",
                        "RedisOptions discovers connection definitions. Register a concrete RedisModule to create clients. Database -1 preserves the URI; explicit database selection applies to all endpoints. Connection keys are global overrides across repeated definitions."));
        layout.add(
                configurationSection(
                        "gRPC",
                        "GrpcOptions discovers connection definitions. Register a concrete GrpcModule and service providers to create listeners. Message size, gRPC-Web and transcoding controls configure the actual server options. Connection keys are global overrides across repeated definitions."));
        layout.add(buildHazelcastSection());
        layout.add(buildVertxFileSystemSection());
        layout.add(buildVertxAddressResolverSection());
        layout.add(buildRestClientSection());
        layout.add(buildRestCorsSection());
        layout.add(buildAuthSection());
        layout.add(buildHealthSection());
        layout.add(buildMetricsSection());
        layout.add(buildTelemetrySection());
        layout.add(
                configurationSection(
                        "Programmatic Options",
                        "Complete declared setter inventory for the six reviewed Vert.x 5.2.5 core option classes. Entries without an annotation remain programmatic; they have no implied environment key. Nested option objects are available through VertxConfigurator.options. Inherited and integration-specific APIs are outside this declared-method inventory."));
        layout.add(buildRabbitMQSection());
        layout.add(buildGraphQLSection());
        layout.add(buildKafkaSection());
        layout.add(buildIbmMqSection());
        layout.add(buildPersistenceSection());
        layout.add(buildWebServicesSection());
        layout.add(buildServiceDiscoverySection());
        layout.add(buildServiceRegistrySection());
        layout.add(buildConsulSection());
        layout.add(buildMcpSection());
        layout.add(configurationOrderSection());
        layout.add(moduleAnnotationTextSection());
    }

    private WaStack<?> configurationOrderSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.add(bodyText(
                "For each key: JVM system property > OS environment > .env.local > .env > registered application defaults > option annotation or runtime default. Resolution does not copy values into JVM properties, so defaults from one lookup cannot mask another declaration.",
                "m"));
        content.add(bodyText(
                "Dot-env lookup starts in the working directory, walks up at most five parents independently for each file, then falls back to a file resource at the classpath root. An empty nearest file stops the search. OS and dot-env lookup accept the exact name, then its uppercase form with dots/hyphens replaced by underscores. Explicit empty strings remain values; options documented as empty/inherit retain their native default.",
                "m"));
        content.add(bodyText(
                "GuiceApplication.run(Main.class) registers @GuiceOptions and repeatable @EnvironmentProperty defaults before bootstrap. Class defaults override package defaults. Both ${NAME:default} and ${NAME:-default} placeholders are supported, including nested values. Missing placeholders without a fallback remain unresolved.",
                "m"));
        content.add(bodyText(
                "Text annotation entries also accept bare property names: @HttpServerOptions(host = \"APP_BIND_HOST\") first checks HTTP_HOST across its normal sources, then looks up APP_BIND_HOST in JVM properties, OS environment, .env.local, .env and application defaults. If neither exists, the annotation text remains literal. Each string-array entry resolves separately. Found values can contain placeholders, but are not followed recursively as bare names; explicit external overrides and placeholder results remain values.",
                "m"));
        content.add(bodyText(
                "Module option annotations work on classes and packages. SPI mode requires their declaring class or package in IGuiceDiscovery; scanner mode requires the application module/package to be scanned. Singleton configurations reject duplicates. VertxConfigurator.options and HTTP server configurators run after declarative options and can deliberately override them.",
                "m"));
        content.add(bodyText(
                "The tables separate annotation defaults from behavior without an annotation. Guiced orchestration controls and intentional defaults are distinguished from raw Vert.x 5.2.5 options. Reserved event metadata has no built-in runtime effect. Complex options, callbacks, classloaders and transport objects remain programmatic SPI settings.",
                "m"));
        return section(
                "Configuration Search Order",
                "Vert.x 5.2.5 configuration contract",
                "Annotations, sources, activation and extension points",
                content);
    }

    private WaStack<?> moduleAnnotationTextSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.add(bodyText(
                "The shared text lookup applies across Guiced configuration annotations: normal scoped key, normal global key, then the annotation text as a property name, then its literal value. Each key uses the source order above. Scope selectors use the declared name; registries store the resolved name. Arrays resolve entry by entry, and explicit overrides are not interpreted again as bare names.",
                "m"));
        content.add(bodyText(
                "The inventory covers 266 text members in 69 owned annotations across 31 runtime modules. EnvironmentProperty.name identifies a literal configuration key. InjectLogger level/file hints have no built-in consumer; its logger name resolves normally. Standard and third-party annotations such as Named qualifiers and Jakarta REST paths retain their defined semantics. Cloud metadata defaults do not create or reconfigure cloud resources.",
                "m"));
        content.add(envTable(
                "Module annotation text coverage",
                AnnotationTextCatalog.rows(),
                "Module",
                "Annotation equivalent",
                "Text members",
                "Resolution / scope"));
        return section(
                "Annotation Text Across Modules",
                "Shared property lookup",
                "Bare names, placeholders, arrays and scope",
                content);
    }

    private WaStack<?> configurationSection(String group, String description) {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        boolean programmatic = "Programmatic Options".equals(group);
        content.add(envTable(
                programmatic ? "Vert.x setters and extension points" : "Annotation and environment contract",
                VertxConfigurationCatalog.rows(group),
                programmatic ? "Vert.x setter" : "Annotation equivalent",
                programmatic ? "Annotation equivalent" : "Environment key",
                "Type / unit",
                "Annotation default",
                "Without annotation",
                "Application / status"));
        return section(group, "Vert.x 5.2.5", description, content);
    }

    // ── Inject ──────────────────────────────────────────

    private WaStack<?> buildInjectSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("Logging & Runtime", new String[][] {
            {"GUICEDEE_LOG_LEVEL", "@GuiceOptions.logLevel", "Log level for Guiced internals", "INFO"},
            {
                "GUICEDEE_DISCOVERY_MODE", "@GuiceOptions.discoveryMode",
                "scan or spi. Register the application before bootstrap",
                "scan"
            },
            {
                "GUICEDEE_STARTUP_TIMEOUT_SECONDS", NO_ANNOTATION,
                "Startup wait timeout; GuiceApplication.run supplies 300 seconds, lower-level context startup uses 60",
                "300 / 60"
            },
            {"LOG_LEVEL", NO_ANNOTATION, "Global application log level", "INFO"},
            {"DEBUG", NO_ANNOTATION, "Enable debug logging (set to true; also: guicedee.debug)", "false"},
            {"TRACE", NO_ANNOTATION, "Enable trace logging (set to true; also: guicedee.trace)", "false"},
            {"CLOUD", NO_ANNOTATION, "Switch log layout to compact JSON for log aggregators", "false"},
        }));

        return section(
                "Injection & Runtime",
                "Guiced Inject",
                "Core bootstrap, classpath scanning, and logging configuration.",
                content);
    }

    // ── JSON ────────────────────────────────────────────

    private WaStack<?> buildJsonSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("JSON Serialization", new String[][] {
            {"JSON_MAX_STRING_LENGTH", NO_ANNOTATION, "Maximum JSON string length for Jackson ObjectMapper (bytes)", "262144000"},
        }));

        return section(
                "JSON",
                "Guiced JSON Representations",
                "Jackson ObjectMapper configuration via environment variables.",
                content);
    }

    // ── Web ─────────────────────────────────────────────

    private WaStack<?> buildWebSection() {
        return configurationSection(
                "HTTP Server",
                "Guiced HTTP defaults are intentionally larger than upstream request limits. HTTPS ALPN and cleartext H2C have independent controls; keystores remain environment settings. Complex TLS, network, HTTP/2 and WebSocket options use VertxHttpServerOptionsConfigurator.");
    }

    // ── Vert.x ──────────────────────────────────────────

    private WaStack<?> buildVertxSection() {
        return configurationSection(
                "Vert.x Runtime & Consumers",
                "Core configuration works with environment values alone. Class/package option declarations are singletons. Event-specific keys precede global keys; normalize addresses to uppercase and replace dots and hyphens with underscores. Ordering, batching and resume fields are reserved metadata.");
    }

    // ── Vert.x EventBus ─────────────────────────────────

    private WaStack<?> buildVertxEventBusSection() {
        return configurationSection(
                "EventBus",
                "These configure event-bus networking. A cluster manager must be enabled separately for clustering. TLS certificates, trust options and additional network controls use VertxConfigurator.options.");
    }

    // ── Vert.x FileSystem ───────────────────────────────

    private WaStack<?> buildHazelcastSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);
        content.add(envTable("Activation and membership", new String[][] {
            {
                "VERTX_CLUSTER_ENABLED", "@HazelcastServerOptions.clustered",
                "Explicit true/false override; absent uses intentional server configuration, not dependency presence",
                "intentional config"
            },
            {
                "HAZELCAST_CLIENT_ENABLED", NO_ANNOTATION,
                "Independent client gate; absent starts only an intentionally configured client",
                "intentional config"
            },
            {
                "HAZELCAST_CLUSTER_NAME", "@HazelcastServerOptions.clusterName",
                "Server annotation cluster name override; isolate application/environment",
                "annotation / guicedee-local"
            },
            {
                "HAZELCAST_START_LOCAL", "@HazelcastServerOptions.startLocal",
                "Request an externally owned embedded member; independent of event-bus cluster activation",
                "annotation / false"
            },
            {"HAZELCAST_PORT", "@HazelcastServerOptions.port", "Membership listen port", "5701"},
            {
                "HAZELCAST_PORT_AUTO_INCREMENT", "@HazelcastServerOptions.portAutoIncrement",
                "Allow an alternate membership port; use false for explicit node examples",
                "true"
            },
            {"HAZELCAST_PUBLIC_ADDRESS", "@HazelcastServerOptions.publicAddress", "Membership endpoint advertised to peers (host:port)", "annotation / empty"},
            {"HAZELCAST_INTERFACES", "@HazelcastServerOptions.interfaces", "Comma-separated bind interfaces", "annotation / empty"},
            {"HAZELCAST_INTERFACES_ENABLED", "@HazelcastServerOptions.interfacesEnabled", "Apply membership interface filtering", "false"},
            {"HAZELCAST_JOIN_TYPE", "@HazelcastServerOptions.joinType", "Server annotation discovery: TCP, MULTICAST, KUBERNETES or NONE", "annotation"},
            {"HAZELCAST_TCP_MEMBERS", "@HazelcastServerOptions.tcpMembers", "Comma-separated membership endpoints for TCP join", "annotation / empty"}
        }));
        content.add(bodyText(
                "Server network overrides require @HazelcastServerOptions; use a server configuration SPI "
                        + "for programmatic configuration. No incidental dependency starts a member or client. An explicit cache-only "
                        + "startLocal=true, clustered=false member can still run with VERTX_CLUSTER_ENABLED=false. Use VERTX_EVENTBUS_HOST/PORT "
                        + "and VERTX_EVENTBUS_CLUSTER_PUBLIC_HOST/PORT separately for event-bus transport. No HAZELCAST_CLUSTERED override exists.",
                "m"));
        return section(
                "Hazelcast Clustering",
                "Intentional activation and member endpoints",
                "Membership discovery and event-bus networking have separate configuration and lifecycle ownership.",
                content);
    }

    private WaStack<?> buildVertxFileSystemSection() {
        return configurationSection(
                "FileSystem",
                "An empty cache path inherits Vert.x settings. The exact-path flag controls whether Vert.x appends a generated suffix.");
    }

    // ── Vert.x Address Resolver ─────────────────────────

    private WaStack<?> buildVertxAddressResolverSection() {
        return configurationSection(
                "Address Resolver",
                "DNS servers and search domains are comma-separated. The hosts refresh value and unit are applied together; Guiced uses milliseconds by default. Empty lists and paths inherit system defaults.");
    }

    // ── REST Client ─────────────────────────────────────

    private WaStack<?> buildRestClientSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(bodyText(
                "Variables are scoped by endpoint name. Replace <name> with the @Named value (uppercased, hyphens/dots replaced with underscores).",
                "s"));

        content.add(envTable("Authentication Type", new String[][] {
            {
                "REST_CLIENT_AUTH_TYPE_<name>", "@EndpointSecurity.value",
                "Override auth type (None, Bearer, JWT, Basic, ApiKey, OAuth2, MutualTLS)",
                "None"
            },
        }));

        content.add(envTable("Bearer / JWT Security", new String[][] {
            {"REST_CLIENT_TOKEN_<name>", "@EndpointSecurity.token", "Override Bearer/JWT token", "—"},
        }));

        content.add(envTable("Basic Auth Security", new String[][] {
            {"REST_CLIENT_USERNAME_<name>", "@EndpointSecurity.username", "Override Basic username", "—"},
            {"REST_CLIENT_PASSWORD_<name>", "@EndpointSecurity.password", "Override Basic password", "—"},
        }));

        content.add(envTable("API Key Security", new String[][] {
            {"REST_CLIENT_API_KEY_<name>", "@EndpointSecurity.apiKey", "Override API key value", "—"},
            {"REST_CLIENT_API_KEY_HEADER_<name>", "@EndpointSecurity.apiKeyHeader", "Override API key header name", "X-API-Key"},
        }));

        content.add(envTable("OAuth2 / OIDC Security", new String[][] {
            {"REST_CLIENT_OAUTH2_TOKEN_URL_<name>", "@EndpointSecurity.oauth2TokenUrl", "OAuth2 token endpoint URL", "—"},
            {"REST_CLIENT_OAUTH2_CLIENT_ID_<name>", "@EndpointSecurity.oauth2ClientId", "OAuth2 client ID", "—"},
            {"REST_CLIENT_OAUTH2_CLIENT_SECRET_<name>", "@EndpointSecurity.oauth2ClientSecret", "OAuth2 client secret", "—"},
            {"REST_CLIENT_OAUTH2_SCOPES_<name>", "@EndpointSecurity.oauth2Scopes", "OAuth2 scopes (space-separated)", "—"},
            {"REST_CLIENT_OAUTH2_GRANT_TYPE_<name>", "@EndpointSecurity.oauth2GrantType", "OAuth2 grant type", "client_credentials"},
        }));

        content.add(envTable("Mutual TLS (mTLS) Security", new String[][] {
            {"REST_CLIENT_CLIENT_CERT_PATH_<name>", "@EndpointSecurity.clientCertPath", "Client certificate keystore path", "—"},
            {"REST_CLIENT_CLIENT_CERT_PASSWORD_<name>", "@EndpointSecurity.clientCertPassword", "Client certificate keystore password", "—"},
            {"REST_CLIENT_CLIENT_CERT_TYPE_<name>", "@EndpointSecurity.clientCertType", "Client certificate keystore type (JKS, PKCS12)", "PKCS12"},
        }));

        content.add(envTable("Connection Overrides", new String[][] {
            {"REST_CLIENT_URL_<name>", "@Endpoint.url", "Override endpoint URL", "—"},
            {"REST_CLIENT_METHOD_<name>", "@Endpoint.method", "Override HTTP method", "—"},
            {"REST_CLIENT_PROTOCOL_<name>", "@Endpoint.protocol", "Override protocol (HTTP / HTTP2)", "—"},
            {"REST_CLIENT_CONTENT_TYPE_<name>", "@EndpointOptions.defaultContentType", "Override default content type", "application/json"},
            {"REST_CLIENT_ACCEPT_<name>", "@EndpointOptions.defaultAccept", "Override default Accept header", "application/json"},
            {"REST_CLIENT_CONNECT_TIMEOUT_<name>", "@EndpointOptions.connectTimeout", "Override connect timeout (ms)", "0"},
            {"REST_CLIENT_IDLE_TIMEOUT_<name>", "@EndpointOptions.idleTimeout", "Override idle timeout (ms)", "0"},
            {"REST_CLIENT_READ_TIMEOUT_<name>", "@EndpointOptions.readTimeout", "Override read/response timeout (ms)", "0"},
            {"REST_CLIENT_TRUST_ALL_<name>", "@EndpointOptions.trustAll", "Override trust-all flag (dev only)", "false"},
            {"REST_CLIENT_VERIFY_HOST_<name>", "@EndpointOptions.verifyHost", "Override hostname verification", "true"},
            {"REST_CLIENT_SSL_<name>", "@EndpointOptions.ssl", "Override SSL flag", "false"},
            {"REST_CLIENT_MAX_POOL_SIZE_<name>", "@EndpointOptions.maxPoolSize", "Override connection pool size", "0"},
            {"REST_CLIENT_KEEP_ALIVE_<name>", "@EndpointOptions.keepAlive", "Override keep-alive flag", "true"},
            {"REST_CLIENT_DECOMPRESSION_<name>", "@EndpointOptions.decompression", "Override response decompression", "true"},
            {"REST_CLIENT_FOLLOW_REDIRECTS_<name>", "@EndpointOptions.followRedirects", "Override follow-redirects flag", "true"},
            {"REST_CLIENT_MAX_REDIRECTS_<name>", "@EndpointOptions.maxRedirects", "Override max redirect hops", "0"},
            {"REST_CLIENT_USER_AGENT_<name>", "@EndpointOptions.userAgent", "Override User-Agent header", "GuicedEE-RestClient/2.0"},
            {"REST_CLIENT_PIPELINING_<name>", "@EndpointOptions.pipelining", "Enable HTTP pipelining", "false"},
            {"REST_CLIENT_MAX_WAIT_QUEUE_SIZE_<name>", "@EndpointOptions.maxWaitQueueSize", "Max queued requests when pool is full", "0"},
            {"REST_CLIENT_MAX_WS_FRAME_SIZE_<name>", "@EndpointOptions.maxWebSocketFrameSize", "Max WebSocket frame size (bytes)", "0"},
        }));

        content.add(envTable("Resilience", new String[][] {
            {"REST_CLIENT_RETRY_ATTEMPTS_<name>", "@EndpointOptions.retryAttempts", "Number of retry attempts on failure (0 = none)", "0"},
            {"REST_CLIENT_RETRY_DELAY_<name>", "@EndpointOptions.retryDelay", "Delay between retries (ms)", "1000"},
        }));

        return section(
                "REST Client", "Guiced REST Client", "Annotation-driven REST client with Vert.x WebClient.", content);
    }

    // ── REST CORS ───────────────────────────────────────

    private WaStack<?> buildRestCorsSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("CORS Configuration", new String[][] {
            {"REST_CORS_ENABLED", "@Cors.enabled", "Enable CORS handler on REST endpoints", "false (true with @Cors)"},
            {"REST_CORS_ALLOWED_ORIGINS", "@Cors.allowedOrigins", "Comma-separated allowed origins", "*"},
            {
                "REST_CORS_ALLOWED_METHODS", "@Cors.allowedMethods",
                "Comma-separated allowed HTTP methods",
                "GET,POST,PUT,DELETE,PATCH,OPTIONS"
            },
            {"REST_CORS_ALLOWED_HEADERS", "@Cors.allowedHeaders", "Comma-separated allowed request headers", "Content-Type,Authorization,..."},
            {"REST_CORS_ALLOW_CREDENTIALS", "@Cors.allowCredentials", "Allow credentials in CORS requests", "true"},
            {"REST_CORS_MAX_AGE", "@Cors.maxAgeSeconds", "Preflight cache max age (seconds)", "3600"},
        }));

        return section(
                "REST CORS",
                "Guiced REST — CORS",
                "Cross-Origin Resource Sharing configuration for Jakarta REST endpoints.",
                content);
    }

    // ── Auth ────────────────────────────────────────────

    private WaStack<?> buildAuthSection() {
        return configurationSection(
                "Authentication & Authorization",
                "Providers require their class/package annotation and optional Vert.x auth dependency. Duplicate global configurations fail explicitly. Provider leeway inherits the global value only when set to -1; zero overrides it. OAuth request scopes and redirect URI apply only when omitted by the caller.");
    }

    // ── Health ───────────────────────────────────────────

    private WaStack<?> buildHealthSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("Health Endpoints", new String[][] {
            {"HEALTH_ENABLED", "@HealthOptions.enabled", "Enable health endpoints", "true"},
            {"HEALTH_PATH", "@HealthOptions.path", "Root health endpoint path", "/health"},
            {"HEALTH_LIVENESS_PATH", "@HealthOptions.livenessPath", "Liveness probe path", "/health/live"},
            {"HEALTH_READINESS_PATH", "@HealthOptions.readinessPath", "Readiness probe path", "/health/ready"},
            {"HEALTH_STARTUP_PATH", "@HealthOptions.startupPath", "Startup probe path", "/health/started"},
            {"HEALTH_DOWNSTREAM_ENABLED", NO_ANNOTATION, "Enable downstream service health aggregation in readiness checks", "true"},
        }));

        return section(
                "Health Checks",
                "Guiced Health",
                "MicroProfile Health integration with Vert.x — includes downstream health aggregation.",
                content);
    }

    // ── Metrics ─────────────────────────────────────────

    private WaStack<?> buildMetricsSection() {
        return configurationSection(
                "Metrics",
                "Environment-only configuration is supported. Prometheus port -1 shares the application listener; a non-negative port creates an isolated lifecycle-owned listener. Exporters require their enabled flags.");
    }

    // ── Telemetry ───────────────────────────────────────

    private WaStack<?> buildTelemetrySection() {
        return configurationSection(
                "Telemetry",
                "Environment-only configuration is supported. TelemetryOptions takes priority over the Telemetry alias. OTEL_EXPORTER_OTLP signal keys precede TELEMETRY signal keys, then the shared endpoint. Full signal endpoints are used verbatim.");
    }

    // ── RabbitMQ ────────────────────────────────────────

    private WaStack<?> buildRabbitMQSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(bodyText(
                "Variables are scoped by name. Replace {name} with the connection/exchange/queue name "
                        + "(uppercased, hyphens/dots replaced with underscores). Falls back to global key without name prefix.",
                "s"));

        content.add(envTable("Connection (@RabbitConnectionOptions)", new String[][] {
            {"RABBITMQ_{name}_HOST / RABBITMQ_HOST", "@RabbitConnectionOptions.host", "RabbitMQ host", "localhost"},
            {"RABBITMQ_{name}_PORT / RABBITMQ_PORT", "@RabbitConnectionOptions.port", "RabbitMQ port", "5672"},
            {"RABBITMQ_{name}_USER / RABBITMQ_USER", "@RabbitConnectionOptions.user", "Username", "guest"},
            {"RABBITMQ_{name}_PASSWORD / RABBITMQ_PASSWORD", "@RabbitConnectionOptions.password", "Password", "guest"},
            {"RABBITMQ_{name}_URI / RABBITMQ_URI", "@RabbitConnectionOptions.uri", "Full AMQP URI", "—"},
            {"RABBITMQ_{name}_VIRTUAL_HOST / RABBITMQ_VIRTUAL_HOST", "@RabbitConnectionOptions.virtualHost", "Virtual host", "/"},
            {"RABBITMQ_{name}_ADDRESSES / RABBITMQ_ADDRESSES", "@RabbitConnectionOptions.addresses", "Comma-separated host:port pairs", "—"},
            {"RABBITMQ_{name}_CONNECTION_TIMEOUT", "@RabbitConnectionOptions.connectionTimeout", "Connection timeout (ms)", "—"},
            {"RABBITMQ_{name}_REQUESTED_HEARTBEAT", "@RabbitConnectionOptions.requestedHeartbeat", "Requested heartbeat (seconds)", "—"},
            {"RABBITMQ_{name}_HANDSHAKE_TIMEOUT", "@RabbitConnectionOptions.handshakeTimeout", "Handshake timeout (ms)", "—"},
            {"RABBITMQ_{name}_REQUESTED_CHANNEL_MAX", "@RabbitConnectionOptions.requestedChannelMax", "Max channels per connection", "—"},
            {"RABBITMQ_{name}_NETWORK_RECOVERY_INTERVAL", "@RabbitConnectionOptions.networkRecoveryInterval", "Network recovery interval (ms)", "—"},
            {"RABBITMQ_{name}_AUTOMATIC_RECOVERY_ENABLED", "@RabbitConnectionOptions.automaticRecoveryEnabled", "Enable automatic recovery", "—"},
            {"RABBITMQ_{name}_RECONNECT_ATTEMPTS", "@RabbitConnectionOptions.reconnectAttempts", "Max reconnect attempts", "—"},
            {"RABBITMQ_{name}_RECONNECT_INTERVAL", "@RabbitConnectionOptions.reconnectInterval", "Reconnect interval (ms)", "—"},
            {"RABBITMQ_{name}_USE_NIO", "@RabbitConnectionOptions.useNio", "Use NIO transport", "—"},
            {"RABBITMQ_{name}_CONFIRM_PUBLISHES", "@RabbitConnectionOptions.confirmPublishes", "Enable publisher confirms", "—"},
        }));

        content.add(envTable("Exchange (@QueueExchange)", new String[][] {
            {"RABBITMQ_{name}_EXCHANGE_TYPE", "@QueueExchange.exchangeType", "Exchange type (Direct, Fanout, Topic, Headers)", "—"},
            {"RABBITMQ_{name}_EXCHANGE_DURABLE", "@QueueExchange.durable", "Exchange durability", "—"},
            {"RABBITMQ_{name}_EXCHANGE_AUTO_DELETE", "@QueueExchange.autoDelete", "Auto-delete exchange", "—"},
            {"RABBITMQ_{name}_EXCHANGE_CREATE_DEAD_LETTER", "@QueueExchange.createDeadLetter", "Create dead-letter exchange", "—"},
        }));

        content.add(envTable("Queue Options (@QueueOptions)", new String[][] {
            {"RABBITMQ_{name}_QUEUE_PRIORITY", "@QueueOptions.priority", "Queue priority", "—"},
            {"RABBITMQ_{name}_QUEUE_FETCH_COUNT", "@QueueOptions.fetchCount", "Prefetch count", "—"},
            {"RABBITMQ_{name}_QUEUE_DURABLE", "@QueueOptions.durable", "Queue durability", "—"},
            {"RABBITMQ_{name}_QUEUE_AUTO_ACK", "@QueueOptions.autoAck", "Auto-acknowledge messages", "—"},
            {"RABBITMQ_{name}_QUEUE_TTL", "@QueueOptions.ttl", "Message TTL (ms)", "—"},
            {"RABBITMQ_{name}_QUEUE_SINGLE_CONSUMER", "@QueueOptions.singleConsumer", "Single consumer mode", "—"},
            {"RABBITMQ_{name}_QUEUE_CONSUMER_EXCLUSIVE", "@QueueOptions.consumerExclusive", "Exclusive consumer", "—"},
            {"RABBITMQ_{name}_QUEUE_TRANSACTED", "@QueueOptions.transacted", "Transacted channel", "—"},
            {"RABBITMQ_{name}_QUEUE_CONSUMER_COUNT", "@QueueOptions.consumerCount", "Consumer count", "—"},
            {"RABBITMQ_{name}_QUEUE_DEDICATED_CHANNEL", "@QueueOptions.dedicatedChannel", "Dedicated channel per consumer", "—"},
            {"RABBITMQ_{name}_QUEUE_DEDICATED_CONNECTION", "@QueueOptions.dedicatedConnection", "Dedicated connection per consumer", "—"},
        }));

        content.add(envTable("Module-Level", new String[][] {
            {"RABBIT_MQ_PORT", "@RabbitConnectionOptions.port", "Global port override at module level", "5672"},
        }));

        return section(
                "RabbitMQ",
                "Guiced RabbitMQ",
                "Annotation-driven RabbitMQ messaging with scoped env var overrides.",
                content);
    }

    // ── GraphQL ─────────────────────────────────────────

    private WaStack<?> buildGraphQLSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("GraphQL Configuration", new String[][] {
            {"GRAPHQL_HTTP_PATH", NO_ANNOTATION, "HTTP endpoint path", "/graphql"},
            {"GRAPHQL_WS_ENABLED", NO_ANNOTATION, "Enable GraphQL over WebSocket", "true"},
            {"GRAPHQL_WS_PATH", NO_ANNOTATION, "WebSocket endpoint path", "/graphql"},
            {"GRAPHIQL_ENABLED", NO_ANNOTATION, "Enable GraphiQL IDE", "false"},
            {"GRAPHIQL_PATH", NO_ANNOTATION, "GraphiQL mount path", "/graphiql"},
            {"GRAPHQL_BATCHING_ENABLED", NO_ANNOTATION, "Enable query batching", "false"},
            {"GRAPHQL_UPLOADS_ENABLED", NO_ANNOTATION, "Enable multipart file uploads", "false"},
        }));

        content.add(envTable("GraphQL Gateway (Schema Stitching)", new String[][] {
            {"GRAPHQL_GATEWAY_ENABLED", NO_ANNOTATION, "Enable remote schema stitching from service registry", "false"},
            {
                "GRAPHQL_GATEWAY_ENVIRONMENT", NO_ANNOTATION,
                "Only merge services allowed in this environment (e.g. dev, int, prod)",
                "(empty = all)"
            },
            {"GRAPHQL_GATEWAY_TIMEOUT_MS", NO_ANNOTATION, "Introspection timeout per remote service in milliseconds", "10000"},
        }));

        return section("graphql", "GraphQL", "GraphQL integration with Vert.x Web GraphQL.", content);
    }

    // ── Kafka ───────────────────────────────────────────

    private WaStack<?> buildKafkaSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(bodyText(
                "Variables are scoped by name. Replace {name} with the connection or topic name "
                        + "(uppercased, hyphens/dots replaced with underscores). Falls back to global KAFKA_ prefix.",
                "s"));

        content.add(envTable("Connection (@KafkaConnectionOptions)", new String[][] {
            {"KAFKA_{name}_BOOTSTRAP_SERVERS / KAFKA_BOOTSTRAP_SERVERS", "@KafkaConnectionOptions.bootstrapServers", "Kafka bootstrap servers", "localhost:9092"},
            {"KAFKA_{name}_GROUP_ID / KAFKA_GROUP_ID", "@KafkaConnectionOptions.groupId", "Consumer group ID", "—"},
            {"KAFKA_{name}_CLIENT_ID / KAFKA_CLIENT_ID", "@KafkaConnectionOptions.clientId", "Client ID", "—"},
            {"KAFKA_{name}_KEY_DESERIALIZER / KAFKA_KEY_DESERIALIZER", "@KafkaConnectionOptions.keyDeserializer", "Key deserializer class", "StringDeserializer"},
            {
                "KAFKA_{name}_VALUE_DESERIALIZER / KAFKA_VALUE_DESERIALIZER", "@KafkaConnectionOptions.valueDeserializer",
                "Value deserializer class",
                "StringDeserializer"
            },
            {"KAFKA_{name}_KEY_SERIALIZER / KAFKA_KEY_SERIALIZER", "@KafkaConnectionOptions.keySerializer", "Key serializer class", "StringSerializer"},
            {"KAFKA_{name}_VALUE_SERIALIZER / KAFKA_VALUE_SERIALIZER", "@KafkaConnectionOptions.valueSerializer", "Value serializer class", "StringSerializer"},
            {"KAFKA_{name}_AUTO_OFFSET_RESET / KAFKA_AUTO_OFFSET_RESET", "@KafkaConnectionOptions.autoOffsetReset", "Auto offset reset policy", "latest"},
            {"KAFKA_{name}_ENABLE_AUTO_COMMIT / KAFKA_ENABLE_AUTO_COMMIT", "@KafkaConnectionOptions.enableAutoCommit", "Enable auto commit", "true"},
            {"KAFKA_{name}_AUTO_COMMIT_INTERVAL_MS / KAFKA_AUTO_COMMIT_INTERVAL_MS", "@KafkaConnectionOptions.autoCommitIntervalMs", "Auto commit interval (ms)", "5000"
            },
            {"KAFKA_{name}_ACKS / KAFKA_ACKS", "@KafkaConnectionOptions.acks", "Producer acknowledgment mode", "all"},
            {"KAFKA_{name}_RETRIES / KAFKA_RETRIES", "@KafkaConnectionOptions.retries", "Producer retry count", "0"},
            {"KAFKA_{name}_LINGER_MS / KAFKA_LINGER_MS", "@KafkaConnectionOptions.lingerMs", "Producer linger time (ms)", "0"},
            {"KAFKA_{name}_BATCH_SIZE / KAFKA_BATCH_SIZE", "@KafkaConnectionOptions.batchSize", "Producer batch size (bytes)", "16384"},
            {"KAFKA_{name}_BUFFER_MEMORY / KAFKA_BUFFER_MEMORY", "@KafkaConnectionOptions.bufferMemory", "Producer buffer memory (bytes)", "33554432"},
            {"KAFKA_{name}_REQUEST_TIMEOUT_MS / KAFKA_REQUEST_TIMEOUT_MS", "@KafkaConnectionOptions.requestTimeoutMs", "Request timeout (ms)", "30000"},
            {"KAFKA_{name}_SESSION_TIMEOUT_MS / KAFKA_SESSION_TIMEOUT_MS", "@KafkaConnectionOptions.sessionTimeoutMs", "Session timeout (ms)", "10000"},
            {"KAFKA_{name}_MAX_POLL_RECORDS / KAFKA_MAX_POLL_RECORDS", "@KafkaConnectionOptions.maxPollRecords", "Max poll records per fetch", "500"},
        }));

        content.add(envTable("Topic Options", new String[][] {
            {"KAFKA_{name}_TOPIC_NAME", "@KafkaTopicDefinition.value", "Override topic name", "—"},
            {"KAFKA_{name}_TOPIC_AUTO_COMMIT", "@KafkaTopicOptions.autoCommit", "Auto-commit for topic consumer", "—"},
            {"KAFKA_{name}_TOPIC_WORKER", "@KafkaTopicOptions.worker", "Use worker thread for consumer", "false"},
            {"KAFKA_{name}_TOPIC_CONSUMER_COUNT", "@KafkaTopicOptions.consumerCount", "Number of consumers for topic", "1"},
            {"KAFKA_{name}_TOPIC_PARTITION", "@KafkaTopicOptions.partition", "Partition assignment", "-1"},
            {"KAFKA_{name}_TOPIC_MAX_POLL_INTERVAL_MS", "@KafkaTopicOptions.maxPollIntervalMs", "Max poll interval (ms)", "—"},
            {"KAFKA_{name}_TOPIC_PAUSE_ON_START", "@KafkaTopicOptions.pauseOnStart", "Pause consumer on startup", "false"},
        }));

        content.add(envTable("Topic Creation (@KafkaTopicCreate)", new String[][] {
            {"KAFKA_{name}_TOPIC_CREATE_NAME", "@KafkaTopicCreate.value", "Override topic name for creation", "—"},
            {"KAFKA_{name}_TOPIC_CREATE_PARTITIONS", "@KafkaTopicCreate.partitions", "Number of partitions", "1"},
            {"KAFKA_{name}_TOPIC_CREATE_REPLICATION_FACTOR", "@KafkaTopicCreate.replicationFactor", "Replication factor", "1"},
            {"KAFKA_{name}_TOPIC_CREATE_IGNORE_IF_EXISTS", "@KafkaTopicCreate.ignoreIfExists", "Ignore errors if topic already exists", "true"},
        }));

        return section(
                "Kafka", "Guiced Kafka", "Annotation-driven Kafka messaging with scoped env var overrides.", content);
    }

    // ── IBM MQ ──────────────────────────────────────────

    private WaStack<?> buildIbmMqSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(bodyText(
                "Variables are scoped by name. Replace {name} with the connection or queue name "
                        + "(uppercased, hyphens/dots replaced with underscores). Falls back to global IBMMQ_ prefix.",
                "s"));

        content.add(envTable("Connection (@IBMMQConnectionOptions)", new String[][] {
            {"IBMMQ_{name}_HOST / IBMMQ_HOST", "@IBMMQConnectionOptions.host", "IBM MQ host", "localhost"},
            {"IBMMQ_{name}_PORT / IBMMQ_PORT", "@IBMMQConnectionOptions.port", "IBM MQ listener port", "1414"},
            {"IBMMQ_{name}_QUEUE_MANAGER / IBMMQ_QUEUE_MANAGER", "@IBMMQConnectionOptions.queueManager", "Queue manager name", "—"},
            {"IBMMQ_{name}_CHANNEL / IBMMQ_CHANNEL", "@IBMMQConnectionOptions.channel", "Server connection channel", "—"},
            {"IBMMQ_{name}_USER / IBMMQ_USER", "@IBMMQConnectionOptions.user", "Username", "—"},
            {"IBMMQ_{name}_PASSWORD / IBMMQ_PASSWORD", "@IBMMQConnectionOptions.password", "Password", "—"},
            {"IBMMQ_{name}_APPLICATION_NAME / IBMMQ_APPLICATION_NAME", "@IBMMQConnectionOptions.applicationName", "Application name", "—"},
            {"IBMMQ_{name}_TRANSPORT_TYPE / IBMMQ_TRANSPORT_TYPE", "@IBMMQConnectionOptions.transportType", "Transport type", "MQC.TRANSPORT_MQSERIES_CLIENT"},
            {"IBMMQ_{name}_SSL_ENABLED / IBMMQ_SSL_ENABLED", "@IBMMQConnectionOptions.sslEnabled", "Enable SSL", "false"},
            {"IBMMQ_{name}_SSL_CIPHER_SUITE / IBMMQ_SSL_CIPHER_SUITE", "@IBMMQConnectionOptions.sslCipherSuite", "SSL cipher suite", "—"},
            {"IBMMQ_{name}_SSL_PEER_NAME / IBMMQ_SSL_PEER_NAME", "@IBMMQConnectionOptions.sslPeerName", "SSL peer name", "—"},
            {"IBMMQ_{name}_CONNECTION_TIMEOUT / IBMMQ_CONNECTION_TIMEOUT", "@IBMMQConnectionOptions.connectionTimeout", "Connection timeout (ms)", "—"},
            {"IBMMQ_{name}_CCSID / IBMMQ_CCSID", "@IBMMQConnectionOptions.ccsid", "Coded character set ID", "—"},
            {"IBMMQ_{name}_RECONNECT_ATTEMPTS / IBMMQ_RECONNECT_ATTEMPTS", "@IBMMQConnectionOptions.reconnectAttempts", "Max reconnect attempts", "—"},
            {"IBMMQ_{name}_RECONNECT_INTERVAL_MS / IBMMQ_RECONNECT_INTERVAL_MS", "@IBMMQConnectionOptions.reconnectIntervalMs", "Reconnect interval (ms)", "—"},
            {"IBMMQ_{name}_CLIENT_ID / IBMMQ_CLIENT_ID", "@IBMMQConnectionOptions.clientId", "Client ID", "—"},
        }));

        content.add(envTable("Queue Options", new String[][] {
            {"IBMMQ_{name}_QUEUE_NAME", "@IBMMQQueueDefinition.value", "Override queue name", "—"},
            {"IBMMQ_{name}_QUEUE_CONNECTION", "@IBMMQQueueDefinition.connection", "Override queue connection name", "—"},
            {"IBMMQ_{name}_QUEUE_AUTO_ACK", "@IBMMQQueueOptions.autoAck", "Auto-acknowledge messages", "—"},
            {"IBMMQ_{name}_QUEUE_WORKER", "@IBMMQQueueOptions.worker", "Use worker thread for consumer", "false"},
            {"IBMMQ_{name}_QUEUE_CONSUMER_COUNT", "@IBMMQQueueOptions.consumerCount", "Number of consumers", "1"},
            {"IBMMQ_{name}_QUEUE_TRANSACTED", "@IBMMQQueueOptions.transacted", "Transacted session", "false"},
            {"IBMMQ_{name}_QUEUE_AUTOBIND", "@IBMMQQueueOptions.autobind", "Auto-bind queue", "—"},
            {"IBMMQ_{name}_QUEUE_RECEIVE_TIMEOUT_MS", "@IBMMQQueueOptions.receiveTimeoutMs", "Receive timeout (ms)", "—"},
            {"IBMMQ_{name}_QUEUE_TOPIC", "@IBMMQQueueOptions.topic", "Treat as topic subscription", "false"},
            {"IBMMQ_{name}_QUEUE_DURABLE_SUBSCRIPTION", "@IBMMQQueueOptions.durableSubscription", "Durable subscription name", "—"},
            {"IBMMQ_{name}_QUEUE_MESSAGE_SELECTOR", "@IBMMQQueueOptions.messageSelector", "JMS message selector", "—"},
            {"IBMMQ_{name}_QUEUE_PERSISTENCE", "@IBMMQQueueOptions.persistence", "Message persistence level", "—"},
            {"IBMMQ_{name}_QUEUE_PRIORITY", "@IBMMQQueueOptions.priority", "Message priority", "—"},
            {"IBMMQ_{name}_QUEUE_TIME_TO_LIVE", "@IBMMQQueueOptions.timeToLive", "Message time-to-live (ms)", "—"},
        }));

        return section(
                "IBM MQ",
                "Guiced IBM MQ",
                "Annotation-driven IBM MQ messaging with scoped env var overrides.",
                content);
    }

    // ── Persistence ─────────────────────────────────────

    private WaStack<?> buildPersistenceSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(bodyText(
                "Persistence uses ${VAR_NAME} or ${VAR_NAME:default} placeholders directly in persistence.xml properties. "
                        + "Any environment variable can be referenced. Common variables used in persistence.xml:",
                "s"));

        content.add(envTable("persistence.xml Placeholders", new String[][] {
            {"DB_URL", NO_ANNOTATION, "JDBC connection URL", "—"},
            {"DB_USER", NO_ANNOTATION, "Database username", "—"},
            {"DB_PASSWORD", NO_ANNOTATION, "Database password", "—"},
        }));

        return section(
                "Persistence",
                "Guiced Persistence",
                "Reactive JPA persistence with Hibernate Reactive. Uses ${VAR} placeholders in persistence.xml.",
                content);
    }

    // ── Web Services ────────────────────────────────────

    private WaStack<?> buildWebServicesSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(bodyText(
                "Web Services uses standard environment variables via System.getenv() following Apache CXF conventions.",
                "s"));

        content.add(envTable("SOAP / CXF Configuration", new String[][] {
            {"WS_BASE_ADDRESS", NO_ANNOTATION, "Base HTTP address for SOAP services", "http://0.0.0.0:8080"},
            {"WS_CONTEXT_PATH", NO_ANNOTATION, "Root path for SOAP services", "/services"},
            {"WS_SOAP_VERSION", NO_ANNOTATION, "SOAP version (1.1 or 1.2)", "1.1"},
            {"WS_LOGGING_ENABLED", NO_ANNOTATION, "Enable CXF logging interceptors", "true"},
            {"WS_MATOM_ENABLED", NO_ANNOTATION, "Enable MTOM attachments", "false"},
            {"WS_WSDL_LOCATION", NO_ANNOTATION, "WSDL file location (for WSDL-first)", "—"},
            {"WS_SECURITY_POLICY", NO_ANNOTATION, "WS-Security policy file path", "—"},
        }));

        return section(
                "Web Services",
                "Guiced Web Services",
                "SOAP web services configuration using Apache CXF conventions.",
                content);
    }

    // ── Service Discovery ─────────────────────────────────────────────

    private WaStack<?> buildServiceDiscoverySection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("Service Resolver", new String[][] {
            {"SERVICE_RESOLVER_TYPE", "@ServiceResolverOptions.type", "Resolver type: kubernetes, kube, srv, dns, or empty to disable", "(disabled)"},
            {"KUBERNETES_SERVICE_HOST", "@ServiceResolverOptions.kubeHost", "Kubernetes API host", "from pod env"},
            {"KUBERNETES_SERVICE_PORT", "@ServiceResolverOptions.kubePort", "Kubernetes API port", "443"},
            {"KUBERNETES_NAMESPACE", "@ServiceResolverOptions.kubeNamespace", "Kubernetes namespace", "from pod env"},
            {"SRV_DNS_SERVER", "@ServiceResolverOptions.srvHost", "DNS server for SRV resolution", "(system default)"},
            {"SRV_DNS_PORT", "@ServiceResolverOptions.srvPort", "DNS server port", "53"},
        }));

        return section(
                "Service Discovery",
                "Guiced Service Discovery",
                "Vert.x Service Resolver integration with Kubernetes and DNS SRV backends.",
                content);
    }

    // ── Service Registry ───────────────────────────────────

    private WaStack<?> buildServiceRegistrySection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("Service Registry", new String[][] {
            {
                "CONTAINER_APP_ENV_DNS_SUFFIX", NO_ANNOTATION,
                "Azure Container Apps DNS suffix for auto-URL construction",
                "(from Azure runtime)"
            },
            {"SERVICE_REGISTRY_DNS_SUFFIX", NO_ANNOTATION, "Fallback DNS suffix when no cloud provider is detected", "(empty)"},
            {
                "SERVICE_REGISTRY_HEALTH_PATH", "@ServiceRegistryOptions.healthPath",
                "Default service health path; overrides ServiceRegistryOptions.healthPath",
                "/health/ready"
            },
            {"HEALTH_DOWNSTREAM_ENABLED", NO_ANNOTATION, "Enable downstream service health aggregation in readiness checks", "true"},
        }));

        return section(
                "Service Registry",
                "Guiced Service Registry",
                "Named service registry with health-aware resolution, status change events, "
                        + "exponential backoff, and graceful shutdown.",
                content);
    }

    // ── Consul ─────────────────────────────────────────────

    private WaStack<?> buildConsulSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("Consul Connection", new String[][] {
            {"CONSUL_HOST", "@ConsulOptions.host", "Consul agent host (global fallback)", "localhost"},
            {"CONSUL_PORT", "@ConsulOptions.port", "Consul agent HTTP port (global fallback)", "8500"},
            {"CONSUL_SSL", "@ConsulOptions.ssl", "Use SSL for Consul connection (global fallback)", "false"},
            {"CONSUL_TOKEN", "@ConsulOptions.token", "Consul ACL token (global fallback)", "(empty)"},
            {"CONSUL_DATACENTER", "@ConsulOptions.datacenter", "Consul datacenter (global fallback)", "(empty)"},
            {"CONSUL_{NAME}_HOST", "@ConsulOptions.host", "Named Consul host (overrides global)", "localhost"},
            {"CONSUL_{NAME}_PORT", "@ConsulOptions.port", "Named Consul port (overrides global)", "8500"},
            {"CONSUL_{NAME}_SSL", "@ConsulOptions.ssl", "Named Consul SSL (overrides global)", "false"},
            {"CONSUL_{NAME}_TOKEN", "@ConsulOptions.token", "Named Consul ACL token (overrides global)", "(empty)"},
            {"CONSUL_{NAME}_DATACENTER", "@ConsulOptions.datacenter", "Named Consul datacenter (overrides global)", "(empty)"},
        }));

        content.add(envTable("Consul Service Resolver", new String[][] {
            {"CONSUL_RESOLVER_HOST", "@ServiceResolverOptions.consulHost", "Consul host for service resolver", "(from @ConsulOptions or localhost)"},
            {"CONSUL_RESOLVER_PORT", "@ServiceResolverOptions.consulPort", "Consul port for service resolver", "(from @ConsulOptions or 8500)"},
            {"CONSUL_RESOLVER_PASSING_ONLY", "@ServiceResolverOptions.consulPassingOnly", "Only resolve healthy/passing instances", "true"},
        }));

        return section(
                "Consul",
                "Guiced Consul",
                "HashiCorp Consul integration — service registration, health checks, "
                        + "KV config, and Consul-based address resolution.",
                content);
    }

    // ── MCP ─────────────────────────────────────────────

    private WaStack<?> buildMcpSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(envTable("MCP Server Configuration", new String[][] {
            {"MCP_PROTOCOL_REVISION", NO_ANNOTATION, "MCP protocol revision target", "2025-11-25"},
            {"MCP_TRANSPORT_MODE", NO_ANNOTATION, "Transport mode (http, stdio, dual)", "http"},
            {"MCP_STATEFUL_SESSIONS", NO_ANNOTATION, "Enable stateful sessions", "true"},
            {"MCP_HTTP_HOST", NO_ANNOTATION, "HTTP listen host", "0.0.0.0"},
            {"MCP_HTTP_PORT", NO_ANNOTATION, "HTTP listen port", "8080"},
            {"MCP_MAX_REQUEST_BYTES", NO_ANNOTATION, "Maximum request body size (bytes)", "1048576"},
            {"MCP_RATE_LIMIT_PER_MINUTE", NO_ANNOTATION, "Rate limit per minute per client", "120"},
            {"MCP_SESSION_TTL_SECONDS", NO_ANNOTATION, "Session time-to-live (seconds)", "900"},
            {"MCP_REQUEST_TIMEOUT_MS", NO_ANNOTATION, "Request timeout (ms)", "10000"},
            {"MCP_SSE_HEARTBEAT_SECONDS", NO_ANNOTATION, "SSE heartbeat interval (seconds)", "15"},
            {"MCP_HTTP_ALLOWED_HOSTS", NO_ANNOTATION, "Comma-separated allowed hosts", "localhost,127.0.0.1"},
            {"MCP_HTTP_ALLOWED_ORIGINS", NO_ANNOTATION, "Comma-separated allowed CORS origins", "—"},
            {"MCP_CURSOR_SECRET", NO_ANNOTATION, "Secret for cursor signing", "dev-cursor-secret-change-me"},
            {"MCP_MAX_LIST_LIMIT", NO_ANNOTATION, "Maximum items per list response", "50"},
        }));

        return section(
                "MCP",
                "Guiced MCP Server",
                "Model Context Protocol server configuration for AI tool integrations.",
                content);
    }

    // ── Table helper ────────────────────────────────────

    /**
     * Keeps reference content in semantic HTML, with compact rows and optional wrapping.
     */
    private DivSimple<?> envTable(String title, String[][] rows, String... headings) {
        var wrapper = new WaStack<>();
        wrapper.setGap(PageSize.Small);
        wrapper.addClass("environment-table");
        String tableId = "environment-table-" + ++tableSequence;
        String label = title == null || title.isBlank() ? "Configuration variables" : title;
        wrapper.addAttribute("[class.table-wrapped]", "wrappedTables['" + tableId + "']");
        var toolbar = new WaCluster<>();
        toolbar.addClass("environment-table-toolbar");
        if (title != null && !title.isBlank()) toolbar.add(headingText("h4", "s", title));
        var wrap = new WaSwitch<>();
        wrap.setSize(Size.Small);
        wrap.setText("Wrap text");
        wrap.addAttribute("aria-label", "Wrap text in " + label);
        wrap.addAttribute("aria-controls", tableId);
        wrap.addAttribute("title", "Show complete cell values on multiple lines");
        wrap.addAttribute("[checked]", "!!wrappedTables['" + tableId + "']");
        wrap.addAttribute("(wa-change)", "setTableWrap('" + tableId + "', $event)");
        toolbar.add(wrap);
        wrapper.add(toolbar);
        if (headings.length == 0) headings = new String[] {"Environment key", "Annotation equivalent", "Purpose", "Default"};
        var tableDiv = new DivSimple<>();
        tableDiv.addClass("environment-table-scroll");
        tableDiv.addAttribute("id", tableId);
        tableDiv.addAttribute("role", "region");
        tableDiv.addAttribute("aria-label", label);
        tableDiv.addAttribute("tabindex", "0");
        var html = new StringBuilder("<table aria-label=\"")
                .append(escapeAngular(label))
                .append("\"");
        if (headings.length == 6) html.append(" class=\"environment-contract-table\"");
        html.append(">");
        if (headings.length == 6) {
            html.append("<colgroup>");
            for (int width : new int[] {22, 25, 8, 11, 11, 23})
                html.append("<col style=\"width:").append(width).append("%\">");
            html.append("</colgroup>");
        }
        html.append("<thead><tr>");
        for (String heading : headings)
            html.append("<th scope=\"col\">").append(escapeAngular(heading)).append("</th>");
        html.append("</tr></thead><tbody>");
        for (String[] row : rows) {
            if (row.length != headings.length) throw new IllegalArgumentException("Incorrect column count in " + label);
            html.append("<tr>");
            for (String value : row)
                html.append("<td><span title=\"")
                        .append(escapeAngular(value))
                        .append("\">")
                        .append(escapeAngular(value))
                        .append("</span></td>");
            html.append("</tr>");
        }
        tableDiv.setText(html.append("</tbody></table>").toString());
        wrapper.add(tableDiv);
        return wrapper;
    }
}
