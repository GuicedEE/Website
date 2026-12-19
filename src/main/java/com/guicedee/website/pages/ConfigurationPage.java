package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;

@NgComponent("guicedee-configuration")
@NgRoutable(path = "platform/configuration")
public class ConfigurationPage extends WebsitePage<ConfigurationPage> implements INgComponent<ConfigurationPage> {
    public ConfigurationPage() {
        add(buildConfigurationSection());
    }

    private WaStack<?> buildConfigurationSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Medium);

        content.add(headingText("h2", "l", "Change one setting. Keep the other defaults."));
        content.add(richText("GuicedEE Web listens on port **8080** out of the box. If that suits your service, you’re done. Want port **9000** for the orders service? Declare it once on a discovered class or package. Every other server option keeps its default.", "m"));
        content.add(sourceExample("OrdersApi.java · Set the service’s default port", """
                import com.guicedee.vertx.web.spi.HttpServerOptions;

                @HttpServerOptions(port = 9000)
                public final class OrdersApi {
                }""", """
                import com.guicedee.vertx.web.spi.HttpServerOptions

                @HttpServerOptions(port = 9000)
                class OrdersApi {
                }"""));

        var grid = new WaGrid<>();
        grid.setMinColumnSize("16rem");
        grid.setGap(PageSize.Medium);
        grid.add(usageCardHtml("In your project",
                "With " + brandCode("@HttpServerOptions(port = 9000)") + " in place, every developer gets the same port on checkout.",
                "No setup file to copy.",
                "Set the shared development port on the application class and start without a port override. The server should listen on 9000.",
                sourceUsage("@HttpServerOptions(port = 9000)\npublic class Main { /* application entry point */ }",
                        "@HttpServerOptions(port = 9000)\nclass Main { /* application entry point */ }")));
        grid.add(usageCardHtml("In a deployment",
                "Set " + brandCode("HTTP_PORT=8081") + " when the host needs a different port. Deploy the same build.",
                "The environment overrides the annotation.",
                "Set the variable for the service process. Configure the deployment’s health probe to use port 8081 as well.",
                fixedUsage("HTTP_PORT=8081 java -jar orders.jar", "bash")));
        grid.add(usageCardHtml("For one run",
                "Pass " + brandCode("-DHTTP_PORT=9090") + " to the JVM to run a second instance alongside the first.",
                "The JVM property wins over the environment.",
                "Place the JVM option before -jar. This instance listens on 9090 even when HTTP_PORT is set to 8081 in the shell.",
                fixedUsage("java -DHTTP_PORT=9090 -jar orders.jar", "bash")));
        content.add(grid);

        content.add(headingText("h2", "l", "Strings, placeholders and defaults"));
        content.add(richText("Use `@HttpServerOptions(host = \"${APP_BIND_HOST:127.0.0.1}\")` to read `APP_BIND_HOST` or fall back to loopback.", "m"));
        content.add(infoNote("An explicit `HTTP_HOST` overrides the annotation."));
        content.add(richText("""
                - **Plain string** · `"127.0.0.1"` stays as written unless a setting with that exact name exists.
                - **Bare name** · `"APP_BIND_HOST"` looks up the whole string. If the key is absent, the result is the text `APP_BIND_HOST`.
                - **Placeholder** · `"${APP_BIND_HOST}"` looks up the key. If it’s missing or empty, the placeholder stays visible as `${APP_BIND_HOST}`. The `${env.APP_BIND_HOST}` form uses the same lookup order.
                - **Default value** · `${APP_BIND_HOST:127.0.0.1}` and `${APP_BIND_HOST:-127.0.0.1}` both use `127.0.0.1` when the key is missing or empty.
                """, "m"));
        content.add(sourceExample("Combine strings or try a second key", """
                // Try APP_BIND_HOST, then LOCAL_HOST, then the loopback address.
                String host = Environment.resolveAnnotationValue(
                        "${APP_BIND_HOST:${LOCAL_HOST:127.0.0.1}}");

                // With neither key set, the result is https://localhost:8443.
                String url = Environment.resolveAnnotationValue(
                        "https://${API_HOST:localhost}:${API_PORT:8443}");""", """
                // Try APP_BIND_HOST, then LOCAL_HOST, then the loopback address.
                val host = Environment.resolveAnnotationValue(
                        "\\${APP_BIND_HOST:\\${LOCAL_HOST:127.0.0.1}}")

                // With neither key set, the result is https://localhost:8443.
                val url = Environment.resolveAnnotationValue(
                        "https://\\${API_HOST:localhost}:\\${API_PORT:8443}")"""));
        content.add(richText("The [configuration reference](/environment-variables) covers scoped settings and string arrays.", "m"));

        content.add(headingText("h2", "l", "Keep your own defaults beside the code"));
        content.add(richText("How many orders can a client request at once? Open `OrderPage`. You can see the limit, the override name and the validation together. GuicedEE’s built-in `Environment` helper reads the setting directly.", "m"));
        content.add(sourceExample("OrderPage.java · Limit each query to 50 orders by default", """
                import com.guicedee.client.Environment;

                public final class OrderPage {
                    private final int maxSize;

                    public OrderPage() {
                        this(Integer.parseInt(Environment.getSystemPropertyOrEnvironment(
                                "ORDERS_PAGE_LIMIT", "50")));
                    }

                    public OrderPage(int maxSize) {
                        if (maxSize < 1) {
                            throw new IllegalArgumentException("ORDERS_PAGE_LIMIT must be positive");
                        }
                        this.maxSize = maxSize;
                    }

                    public int limit(int requested) {
                        return Math.clamp(requested, 1, maxSize);
                    }
                }""", """
                import com.guicedee.client.Environment

                class OrderPage(
                    private val maxSize: Int = Environment.getSystemPropertyOrEnvironment(
                        "ORDERS_PAGE_LIMIT", "50").toInt()
                ) {
                    init {
                        require(maxSize > 0) { "ORDERS_PAGE_LIMIT must be positive" }
                    }

                    fun limit(requested: Int) = requested.coerceIn(1, maxSize)
                }"""));
        content.add(richText("Set `ORDERS_PAGE_LIMIT=100` before startup to raise the limit. To test the rule in isolation, `new OrderPage(10).limit(25)` returns **10** without changing your environment.", "m"));

        content.add(headingText("h2", "l", "Set defaults for the whole application"));
        content.add(richText("`@GuiceOptions` sets the discovery mode and log level at startup. A repeatable `@EnvironmentProperty` supplies defaults for your own settings. For example, the orders app can raise the page limit to **75** while other apps using `OrderPage` keep its fallback of **50**.", "m"));
        content.add(sourceExample("OrdersApp.java · Register defaults at startup", """
                import com.guicedee.client.annotations.EnvironmentProperty;
                import com.guicedee.client.annotations.GuiceOptions;
                import com.guicedee.guicedinjection.GuiceApplication;

                @GuiceOptions(discoveryMode = GuiceOptions.DiscoveryMode.SCAN,
                              logLevel = "INFO")
                @EnvironmentProperty(name = "ORDERS_PAGE_LIMIT", value = "75")
                @EnvironmentProperty(name = "APP_BIND_HOST", value = "${LOCAL_HOST:127.0.0.1}")
                public class OrdersApp {
                    public static void main(String[] args) {
                        GuiceApplication.run(OrdersApp.class);
                    }
                }""", """
                import com.guicedee.client.annotations.EnvironmentProperty
                import com.guicedee.client.annotations.GuiceOptions
                import com.guicedee.guicedinjection.GuiceApplication

                @GuiceOptions(discoveryMode = GuiceOptions.DiscoveryMode.SCAN,
                              logLevel = "INFO")
                @EnvironmentProperty(name = "ORDERS_PAGE_LIMIT", value = "75")
                @EnvironmentProperty(name = "APP_BIND_HOST", value = "\\${LOCAL_HOST:127.0.0.1}")
                object OrdersApp {
                    @JvmStatic
                    fun main(args: Array<String>) {
                        GuiceApplication.run(OrdersApp::class.java)
                    }
                }"""));
        content.add(richText("`GuiceApplication.run` reads both annotations before creating the Guice context. You can share defaults in `package-info.java` and override them on the application class. The two startup settings map to `GUICEDEE_DISCOVERY_MODE` and `GUICEDEE_LOG_LEVEL`.", "m"));

        content.add(headingText("h2", "l", "Share team settings and keep local overrides"));
        content.add(richText("Suppose your team wants to see **100** orders per page in development, and you’re testing pagination with just **5**. Both files are optional. You can share non-sensitive settings in `.env` and keep `.env.local` in your Git ignore list.", "m"));
        content.add(codeBlockWithTitle("Example files · Shared and personal settings", """
                # .env
                ORDERS_PAGE_LIMIT=100
                GUICEDEE_LOG_LEVEL=INFO

                # .env.local
                ORDERS_PAGE_LIMIT=5
                GUICEDEE_LOG_LEVEL=DEBUG""", "properties"));
        content.add(richText("**Which value wins?** Guiced checks each key independently and uses the first match.", "m"));
        content.add(richText("""
                1. JVM property · `-DORDERS_PAGE_LIMIT=10`
                2. Operating system environment · `ORDERS_PAGE_LIMIT=25`
                3. Personal `.env.local` · **5**
                4. Shared `.env` · **100**
                5. Application `@EnvironmentProperty` · **75**
                6. Fallback in `OrderPage` · **50**
                """, "m"));
        content.add(richText("For each filename, Guiced looks in the working directory and up to five parent directories, using the nearest match. If none exists, it checks for a file at the classpath root. Guiced reads the files once per run, so changes take effect on restart.", "m"));

        content.add(headingText("h2", "l", "Keep secrets secure"));
        content.add(bodyText("A page limit can have a safe default. A password or API token should never have one. Keep secret values out of source code, properties files, environment variables and JVM arguments. Give the application an identity and grant it access only to the secrets it needs.", "m"));
        addGuideSubheading(content, "Azure Key Vault");
        content.add(richText("GuicedEE detects App Service and Container Apps through its runtime module. To read a secret, add an application provider using [Azure Identity](https://learn.microsoft.com/en-us/azure/developer/java/sdk/authentication/azure-hosted-apps) and the [Key Vault Secrets client](https://learn.microsoft.com/en-us/azure/key-vault/secrets/quick-create-java). Cloud detection alone does not fetch secrets.", "m"));
        content.add(sourceExample("Azure SDK · Read a secret with the app’s managed identity", """
                import com.azure.identity.ManagedIdentityCredentialBuilder;
                import com.azure.security.keyvault.secrets.SecretClientBuilder;
                import reactor.core.publisher.Mono;

                final class PaymentSecrets {
                    Mono<String> readToken(String vaultUrl) {
                        var client = new SecretClientBuilder()
                                .vaultUrl(vaultUrl)
                                .credential(new ManagedIdentityCredentialBuilder().build())
                                .buildAsyncClient();
                        return client.getSecret("payments-token")
                                .map(secret -> secret.getValue());
                    }
                }""", """
                import com.azure.identity.ManagedIdentityCredentialBuilder
                import com.azure.security.keyvault.secrets.SecretClientBuilder
                import reactor.core.publisher.Mono

                class PaymentSecrets {
                    fun readToken(vaultUrl: String): Mono<String> {
                        var client = SecretClientBuilder()
                                .vaultUrl(vaultUrl)
                                .credential(ManagedIdentityCredentialBuilder().build())
                                .buildAsyncClient()
                        return client.getSecret("payments-token")
                                .map { it.value }
                    }
                }"""));
        content.add(richText("Use `com.azure:azure-identity` and `com.azure:azure-security-keyvault-secrets`. Enable the app’s system-assigned managed identity and grant it read access to `payments-token`. Supply the trusted vault URL through deployment configuration. Inject the provider into your payments client and handle a failed lookup without logging the token or falling back to a shared password.", "m"));

        addGuideSubheading(content, "Google Cloud Secret Manager");
        content.add(richText("Add `com.google.cloud:google-cloud-secretmanager`. The [Secret Manager client](https://cloud.google.com/secret-manager/docs/access-secret-version) uses Application Default Credentials. Grant the workload’s service account `roles/secretmanager.secretAccessor` on `payments-token`. Pass the project ID and a version number from deployment settings so you can roll out a new token one deployment at a time.", "m"));
        content.add(sourceExample("Google Cloud Secret Manager · Read a specific token version", """
                import com.google.cloud.secretmanager.v1.SecretManagerServiceClient;
                import com.google.cloud.secretmanager.v1.SecretVersionName;
                import java.io.IOException;

                final class PaymentSecrets {
                    String readToken(String projectId, String version) throws IOException {
                        var name = SecretVersionName.of(projectId, "payments-token", version);
                        try (var client = SecretManagerServiceClient.create()) {
                            return client.accessSecretVersion(name).getPayload().getData().toStringUtf8();
                        }
                    }
                }""", """
                import com.google.cloud.secretmanager.v1.SecretManagerServiceClient
                import com.google.cloud.secretmanager.v1.SecretVersionName

                class PaymentSecrets {
                    fun readToken(projectId: String, version: String): String {
                        val name = SecretVersionName.of(projectId, "payments-token", version)
                        return SecretManagerServiceClient.create().use { client ->
                            client.accessSecretVersion(name).payload.data.toStringUtf8()
                        }
                    }
                }"""));

        addGuideSubheading(content, "AWS Secrets Manager");
        content.add(richText("Add `software.amazon.awssdk:secretsmanager` and configure the deployment region. Grant the workload’s IAM role `secretsmanager:GetSecretValue` on `payments-token`. Store the token as a plain string. The [Secrets Manager client](https://docs.aws.amazon.com/secretsmanager/latest/userguide/retrieving-secrets-java-sdk.html) returns the current version by default.", "m"));
        content.add(sourceExample("AWS Secrets Manager · Read the current token", """
                import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
                import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest;
                import java.util.Objects;

                final class PaymentSecrets {
                    String readToken() {
                        var request = GetSecretValueRequest.builder().secretId("payments-token").build();
                        try (var client = SecretsManagerClient.create()) {
                            return Objects.requireNonNull(client.getSecretValue(request).secretString());
                        }
                    }
                }""", """
                import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient
                import software.amazon.awssdk.services.secretsmanager.model.GetSecretValueRequest

                class PaymentSecrets {
                    fun readToken(): String {
                        val request = GetSecretValueRequest.builder().secretId("payments-token").build()
                        return SecretsManagerClient.create().use { client ->
                            checkNotNull(client.getSecretValue(request).secretString())
                        }
                    }
                }"""));

        addGuideSubheading(content, "HashiCorp Vault Agent");
        content.add(richText("Configure a [Vault Agent template](https://developer.hashicorp.com/vault/docs/agent-and-proxy/agent/template) to write only the token to `/run/secrets/payments-token`. Share the directory with the payments container and use the file reader below.", "m"));

        addGuideSubheading(content, "Kubernetes Secrets");
        content.add(richText("Mount a [Kubernetes Secret](https://kubernetes.io/docs/concepts/configuration/secret/) as a read-only volume at `/run/secrets` in the payments container. Use `payments-token` as the key so the file has the same path as the Vault Agent example.", "m"));
        content.add(bodyText("Both options use the same file reader. It preserves whitespace and needs no cloud SDK.", "m"));
        content.add(sourceExample("Mounted secret · Read the token from a file", """
                import java.io.IOException;
                import java.nio.file.Files;
                import java.nio.file.Path;

                final class PaymentSecrets {
                    String readToken() throws IOException {
                        return Files.readString(Path.of("/run/secrets/payments-token"));
                    }
                }""", """
                import java.nio.file.Files
                import java.nio.file.Path

                class PaymentSecrets {
                    fun readToken(): String =
                        Files.readString(Path.of("/run/secrets/payments-token"))
                }"""));
        content.add(bodyText("The Google Cloud, AWS and file examples perform blocking reads. Run them once during startup on a worker thread, away from the Vert.x event loop. Reject an empty token and stop startup if the lookup fails. Restart after rotation to pick up the new value.", "m"));
        content.add(richText("Already using a shared MicroProfile configuration source? You can add [MicroProfile Config](/platform/micro-profile) for that integration. The port and page limit examples work without it.", "m"));

        return platformPage(PlatformTopic.CONFIGURATION,
                "Configuration lives where you use it.",
                "GuicedEE modules come with working defaults. Set only what your service needs in Java or Kotlin, right where it’s used. You can get started without a configuration file or an extra configuration module.",
                content);
    }
}
