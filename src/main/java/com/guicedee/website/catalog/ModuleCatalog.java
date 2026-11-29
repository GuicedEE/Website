package com.guicedee.website.catalog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class ModuleCatalog
{
    private static final List<ModuleEntry> MODULES = Collections.unmodifiableList(buildStaticModules());
    private static final List<ServiceDefinition> SERVICES = Collections.unmodifiableList(buildStaticServices());

    private ModuleCatalog()
    {
    }

    public static List<ModuleEntry> getModules()
    {
        return MODULES;
    }

    public static List<ServiceDefinition> getServices()
    {
        return SERVICES;
    }

    // Static list of GuicedEE modules; avoids IO-based discovery as per requirements
    private static List<ModuleEntry> buildStaticModules()
    {
        List<ModuleEntry> modules = new ArrayList<>();
        // Known module identifiers under GuicedEE directory
        String[] ids = new String[]{
                "cdi",
                "cerial",
                "client",
                "config",
                "fault-tolerance",
                "graphql",
                "hazelcast",
                "health",
                "ibmmq",
                "inject",
                "jwt",
                "kafka",
                "mailclient",
                "metrics",
                "openapi",
                "persistence",
                "rabbitmq",
                "excel-representation",
                "json-representation",
                "xml-representation",
                "rest",
                "rest-client",
                "runtime-autoconfigure",
                "service-discovery",
                "service-registry",
                "swagger-ui",
                "telemetry",
                "vertx",
                "web",
                "webservices",
                "websockets"
        };

        for (String id : ids)
        {
            String name = displayName(id);
            String description = switch (id)
            {
                case "cerial" -> "Modular serial port communications in Java. @Named port injection, auto-reconnect, idle monitoring, and health reporting.";
                case "fault-tolerance" -> "MicroProfile Fault Tolerance for GuicedEE. @Retry, @Timeout, @CircuitBreaker, @Fallback, and @Bulkhead annotations with Guice AOP interceptors.";
            case "graphql" -> "SPI-driven GraphQL integration for GuicedEE with Vert.x Web GraphQL. HTTP + WebSocket endpoints, GraphiQL IDE, DataLoader support, VertxFutureAdapter and JsonObjectAdapter auto-configured. Optional GraphQL Gateway stitches remote schemas from services in the service registry.";
            case "hazelcast" -> "Intentional Hazelcast clustering and distributed caching. Explicit activation, lifecycle-owned members/clients, JCache and distributed data structures; an incidental dependency starts no cluster.";
                case "health" -> "MicroProfile Health integration for GuicedEE with Vert.x 5. @Liveness, @Readiness, @Startup health checks with automatic discovery and JSON endpoints.";
                case "ibmmq" -> "Annotation-driven IBM MQ integration for GuicedEE. @IBMMQConnectionOptions, @IBMMQQueueDefinition, IBMMQConsumer/Publisher with IBM MQ JMS client.";
                case "jwt" -> "MicroProfile JWT Auth bridge for Vert.x 5. Maps Vert.x User to JsonWebToken, @Claim injection without @Inject, CallScope-aware context, Keycloak/OIDC support.";
                case "kafka" -> "Annotation-driven Kafka consumer and producer integration for GuicedEE. @KafkaConnectionOptions, @KafkaTopicDefinition, KafkaTopicConsumer/Publisher with Vert.x Kafka client.";
                case "mailclient" -> "Email client integration for GuicedEE with Vert.x 5. SMTP mail sending with Guice-managed configuration and templates.";
                case "metrics" -> "MicroProfile Metrics for GuicedEE with Vert.x 5 Dropwizard Metrics. @Counted, @Timed annotations, Prometheus scrape endpoint, and Graphite reporting.";
                case "rest-client" -> "Annotation-driven REST client for GuicedEE using Vert.x 5 WebClient. @Endpoint declarations, RestClient injection, and authentication strategies.";
                case "runtime-autoconfigure" -> "Cloud runtime detection SPI for GuicedEE. Auto-detects Azure Container Apps, AWS ECS/Lambda, GCP Cloud Run, DigitalOcean App Platform, and Kubernetes — provides environment defaults for service discovery, health, and config.";
            case "service-discovery" -> "Vert.x Service Resolver integration for GuicedEE. Client-side service discovery via Kubernetes endpoints or DNS SRV records with built-in load balancing and pluggable IServiceResolverProvider SPI.";
            case "service-registry" -> "Named service registry with health-aware resolution for GuicedEE. Declarative @RegisteredService annotations, auto-constructed URLs from cloud DNS, periodic health monitoring, OpenAPI spec merge, GraphQL schema stitching gateway, and environment-filtered service discovery.";
            case "persistence" -> "Reactive JPA persistence with Hibernate Reactive 4.5 and ORM 7.4 and Vert.x 5 SQL clients, plus MongoDB document storage, Cassandra wide-column storage, and Redis caching via Vert.x clients. Supports PostgreSQL, MySQL, SQL Server, Oracle, DB2, MongoDB, Cassandra, and Redis.";
                default -> String.format("GuicedEE module %s exposed on the public site.", name);
            };
            String bootClass = String.format("com.guicedee.%s.Boot", toPascalCase(id));
            boolean representation = id.endsWith("-representation");
            String groupId = representation ? "guiced.net.representations" : "guiced.net";
            String artifactId = switch (id)
            {
                case "mailclient" -> "mail-client";
                case "webservices" -> "web-services";
                default -> id;
            };
            String version = "2.7.0-SNAPSHOT";
            String modulePath = representation ? "representations/" + id.replace("-representation", "") : id;
            String readmePath = "GuicedEE/" + modulePath + "/README.md";
            String rulesPath = "GuicedEE/" + modulePath + "/rules";
            modules.add(new ModuleEntry(id, name, description, bootClass, groupId, artifactId, version, readmePath, rulesPath));
        }

        return modules.stream()
                .sorted((a, b) -> a.getId().compareToIgnoreCase(b.getId()))
                .collect(Collectors.toList());
    }

    // Static list of GuicedEE services; avoids IO-based discovery as per requirements
    private static List<ServiceDefinition> buildStaticServices()
    {
        String version = "2.7.0-SNAPSHOT";
        String groupId = "guiced.net.services";

        List<ServiceDefinition> services = new ArrayList<>();

        services.add(new ServiceDefinition("firebase-admin", groupId, "firebase-admin", version,
                "Cloud SDKs integration service: Firebase Admin with Auth, Messaging and Firestore in a grouped JPMS module.",
                "firebase.admin", "Libraries/firebase-admin"));
        services.add(new ServiceDefinition("commercetools", groupId, "commercetools", version,
                "Cloud SDKs integration service: Commercetools commerce API, GraphQL client models, RMF and HTTP integration, using Jackson 3 core/databind.",
                "commercetools.sdk.java.api", "Libraries/commercetools"));
        services.add(new ServiceDefinition("zstd-jni", groupId, "zstd-jni", version,
                "Library integration service: Zstd JNI with a corrected JPMS descriptor, multi-release classes and native resources.",
                "com.github.luben.zstd_jni", "Libraries/zstd-jni"));
        services.add(new ServiceDefinition("okio", groupId, "okio", version,
                "Library integration service: Modular Okio for the Moneta, OkHttp and Kotlin dependency chain.",
                "okio", "Libraries/okio"));

        services.add(new ServiceDefinition("keycloak-api", groupId, "keycloak-api", version,
                "Compile-only Keycloak provider API bundle with an explicit JPMS descriptor and Jackson 3 relocation. " +
                        "Use it to compile modular Keycloak extensions; never deploy the bundle into Keycloak.",
                "org.keycloak.api", "Libraries/keycloak"));

        services.add(new ServiceDefinition("oauth2-oidc-sdk", groupId, "oauth2-oidc-sdk", version,
                "Security integration service: Nimbus OAuth2/OIDC and DPoP, bundling content-type, lang-tag, " +
                        "JSON Smart and Accessors Smart. Uses the native Nimbus JOSE/JWT module.",
                "oauth2.oidc.sdk", "Libraries/oauth2-oidc-sdk"));

        addServices(services, groupId, version, "Apache/Commons", "Apache Commons", new String[]{
                "commons-beanutils",
                "commons-collections",
                "commons-csv",
                "commons-fileupload",
                "commons-math"
        });
        addServices(services, groupId, version, "Apache/CXF", "Apache CXF (Web Services)", new String[]{
                "apache-cxf",
                "apache-cxf-rest",
                "apache-cxf-rest-openapi",
                "apache-cxf-rt-security",
                "apache-cxf-rt-transports-http"
        });
        addServices(services, groupId, version, "Apache/POI", "Apache POI", new String[]{
                "apache-poi",
                "apache-poi-ooxml"
        });
        addServices(services, groupId, version, "Database", "Database Driver", new String[]{
                "msal4j",
                "mssql-jdbc",
                "postgresql"
        });
        addServices(services, groupId, version, "Google", "Google", new String[]{
                "aop",
                "guice-core",
                "guice-assistedinject",
                "guice-grapher",
                "guice-jmx",
                "guice-jndi"
        });
        addServices(services, groupId, version, "Hibernate", "Hibernate", new String[]{
                "hibernate-core",
                "hibernate-jcache",
                "hibernate-reactive",
                "hibernate-validator"
        });

        addServices(services, groupId, version, "JCache", "JCache", new String[]{
                "cache-annotations-ri-common",
                "cache-annotations-ri-guice",
                "cache-api",
                "ehcache",
                "hazelcast",
                "hazelcast-hibernate"
        });
        addServices(services, groupId, version, "JNI", "JNI", new String[]{
                "jna-platform",
                "jna-platform-bridge",
                "nrjavaserial"
        });
        addServices(services, groupId, version, "Jakarta", "Jakarta", new String[]{
                "jakarta-security-jacc"
        });
        addServices(services, groupId, version, "Libraries", "Library", new String[]{
                "bson",
                "bson-record-codec",
                "cloudevents",
                "graphql-java",
                "ibm-mq",
                "java-dataloader",
                "jandex",
                "javassist",
                "json",
                "kafka-client",
                "mapstruct",
                "mongodb-driver-core",
                "mongodb-driver-reactivestreams",
                "openpdf",
                "rabbitmq-client",
                "reactive-streams",
                "reactor-core",
                "swagger",
                "testcontainers",
                "uadetector-core",
                "uadetector-resources"
        });
        addServices(services, groupId, version, "MicroProfile", "MicroProfile", new String[]{
                "config-core",
                "jwt-auth-api",
                "metrics-core",
                "fault-tolerance-core",
                "health-core",
                "telemetry-core"
        });
        addServices(services, groupId, version, "Vert.x", "Vert.x", new String[]{
                "vertx-cassandra",
                "vertx-mutiny",
                "vertx-hazelcast",
                "vertx-kafka",
                "vertx-rabbitmq"
        });

        services.sort((a, b) -> a.getId().compareToIgnoreCase(b.getId()));
        return services;
    }

    private static void addServices(List<ServiceDefinition> target,
                                    String groupId,
                                    String version,
                                    String modulePath,
                                    String family,
                                    String[] directories)
    {
        for (String directory : directories)
        {
            String artifactId = switch (directory)
            {
                case "aop" -> "aopalliance-core";
                case "apache-cxf" -> "org.apache.cxf";
                case "apache-cxf-rest" -> "cxf-rt-frontend-jaxrs";
                case "apache-cxf-rest-openapi" -> "cxf-rt-rs-service-description-openapi-v3";
                case "commons-collections" -> "commons-collections4";
                case "commons-math" -> "commons-math3";
                case "guice-core" -> "guice";
                case "hazelcast" -> "hazelcast-all";
                case "ibm-mq" -> "com.ibm.mq.jakarta.client";
                case "jakarta-security-jacc" -> "javax.security.jacc";
                case "jwt-auth-api" -> "microprofile-jwt-auth-api";
                case "msal4j" -> "azure-identity";
                case "rabbitmq-client" -> "amqp-client";
                default -> directory;
            };
            target.add(new ServiceDefinition(
                    artifactId,
                    groupId,
                    artifactId,
                    version,
                    family + " integration service: " + artifactId,
                    modulePath,
                    modulePath + "/" + directory
            ));
        }
    }

    private static String displayName(String id)
    {
        return switch (id)
        {
            case "cdi" -> "CDI Bridge";
            case "cerial" -> "Cerial (Serial Ports)";
            case "client" -> "Client API";
            case "config" -> "MicroProfile Config";
            case "fault-tolerance" -> "Fault Tolerance";
            case "graphql" -> "GraphQL";
            case "hazelcast" -> "Hazelcast";
            case "health" -> "MicroProfile Health";
            case "ibmmq" -> "IBM MQ";
            case "inject" -> "Inject (Core Engine)";
            case "jwt" -> "JWT Authentication";
            case "kafka" -> "Apache Kafka";
            case "mailclient" -> "Mail Client";
            case "metrics" -> "MicroProfile Metrics";
            case "openapi" -> "OpenAPI";
            case "persistence" -> "Persistence (SQL + MongoDB + Cassandra)";
            case "rabbitmq" -> "RabbitMQ";
            case "rest" -> "REST Services";
            case "rest-client" -> "REST Client";
            case "runtime-autoconfigure" -> "Runtime Autoconfigure";
            case "service-discovery" -> "Service Discovery";
            case "service-registry" -> "Service Registry";
            case "swagger-ui" -> "Swagger UI";
            case "telemetry" -> "Telemetry";
            case "vertx" -> "Vert.x Core + HTTP Proxy";
            case "web" -> "Web Server";
            case "webservices" -> "Web Services (SOAP)";
            case "websockets" -> "WebSockets";
            default -> toTitleCase(id);
        };
    }

    private static String toTitleCase(String value)
    {
        return splitOnDelimiters(value)
                .stream()
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                .collect(Collectors.joining(" "));
    }

    private static String toPascalCase(String value)
    {
        return splitOnDelimiters(value)
                .stream()
                .map(word -> word.substring(0, 1).toUpperCase() + word.substring(1).toLowerCase())
                .collect(Collectors.joining(""));
    }

    private static List<String> splitOnDelimiters(String value)
    {
        return List.of(value.split("[-_\\s]+"));
    }
}
