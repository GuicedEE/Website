package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaGrid;
import com.jwebmp.webawesome.components.WaStack;

import java.util.List;

@NgComponent("guicedee-security")
@NgRoutable(path = "platform/security")
public class SecurityPage extends WebsitePage<SecurityPage> implements INgComponent<SecurityPage> {
    public SecurityPage() {
        add(buildSecuritySection());
    }

    private WaStack<?> buildSecuritySection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        content.add(richText("Annotate your REST resources with Jakarta security roles. Register your Vert.x authentication provider through SPI.", "m"));
        content.add(infoNote("The authentication provider identifies the caller. `@RolesAllowed` controls which roles can access a resource."));

        content.add(sourceExample("Securing REST endpoints with Jakarta annotations", """
                        @Path("/api/admin")
                        @RolesAllowed({"admin", "super-admin"})
                        public class AdminResource {

                            @GET @Path("/users")
                            @Produces(MediaType.APPLICATION_JSON)
                            public Uni<List<User>> listUsers() {
                                return userService.findAll();  // requires admin role
                            }

                            @DELETE @Path("/users/{id}")
                            @RolesAllowed("super-admin")  // method overrides class
                            public Uni<Void> deleteUser(@PathParam("id") String id) {
                                return userService.delete(id);
                            }

                            @GET @Path("/health")
                            @PermitAll  // no auth needed for this endpoint
                            public String health() { return "OK"; }
                        }""", """
                        @Path("/api/admin")
                        @RolesAllowed("admin", "super-admin")
                        class AdminResource {

                            @GET @Path("/users")
                            @Produces(MediaType.APPLICATION_JSON)
                            fun listUsers(): Uni<List<User>> {
                                return userService.findAll()  // requires admin role
                            }

                            @DELETE @Path("/users/{id}")
                            @RolesAllowed("super-admin")  // method overrides class
                            fun deleteUser(@PathParam("id") id: String): Uni<Void> {
                                return userService.delete(id)
                            }

                            @GET @Path("/health")
                            @PermitAll  // no auth needed for this endpoint
                            fun health(): String { return "OK" }
                        }"""));

        // Security features grid
        var features = new WaGrid<>();
        features.setMinColumnSize("14rem");
        features.setGap(PageSize.Small);

        features.add(usageCardHtml(
                "@RolesAllowed",
                "Standard Jakarta annotation. Apply at class or method level. " + "Guiced's "
                        + brandCode("SecurityHandler") + " checks roles against the authenticated "
                        + brandCode("Vert.x User") + ".",
                null,
                "Protect writes separately from reads. Test with an authenticated reader and then with a user who has the writer role.",
                sourceUsage("@POST @RolesAllowed(\"order:write\")\npublic Order create(Order order) { return orders.save(order); }",
                        "@POST @RolesAllowed(\"order:write\")\nfun create(order: Order): Order = orders.save(order)")));

        features.add(usageCard(
                "@PermitAll / @DenyAll",
                "Allow or deny all access at class or method level. "
                        + "Method-level annotations override class-level ones.",
                null,
                "Allow public status checks while denying access to a maintenance route.",
                sourceUsage("@GET @Path(\"/status\") @PermitAll\npublic String status() { return \"up\"; }\n\n@POST @Path(\"/reset\") @DenyAll\npublic void reset() { }",
                        "@GET @Path(\"/status\") @PermitAll\nfun status(): String = \"up\"\n\n@POST @Path(\"/reset\") @DenyAll\nfun reset() { }")));

        features.add(usageCardHtml(
                "Pluggable AuthenticationHandler",
                "Call " + brandCode("SecurityHandler.setDefaultAuthenticationHandler()") + " with any "
                        + brandCode("Vert.x AuthenticationHandler") + " — "
                        + "JWT, OAuth2, Basic, or your own custom handler.",
                null,
                "Supply a JWT provider configured for your issuer. Try a protected request with an expired token to verify rejection.",
                sourceUsage("SecurityHandler.setDefaultAuthenticationHandler(\n    JWTAuthHandler.create(jwtAuth));",
                        "SecurityHandler.setDefaultAuthenticationHandler(\n    JWTAuthHandler.create(jwtAuth)\n)")));

        features.add(usageCardHtml(
                "Pluggable AuthorizationProvider",
                "Plug in role/permission resolution via "
                        + brandCode("SecurityHandler.setDefaultAuthorizationProvider()") + ". " + "Works with "
                        + brandCode("Vert.x") + "'s built-in providers or your own.",
                null,
                "Supply your role provider during startup. Check that an authenticated user without the required role cannot write.",
                sourceUsage("SecurityHandler.setDefaultAuthorizationProvider(roleProvider);",
                        "SecurityHandler.setDefaultAuthorizationProvider(roleProvider)")));

        features.add(usageCardHtml(
                "REST Client @EndpointSecurity",
                "Bearer, JWT, Basic, and ApiKey authentication on outbound REST calls. " + "Credentials support "
                        + brandCode("${ENV_VAR}") + " placeholders — secrets never touch source code.",
                null,
                "Set security on the outbound endpoint. Supply API_TOKEN through your deployment’s secret store.",
                sourceUsage("security = @EndpointSecurity(value = SecurityType.Bearer,\n                             token = \"${API_TOKEN}\")",
                        "security = EndpointSecurity(value = SecurityType.Bearer,\n                            token = \"\\${API_TOKEN}\")")));

        features.add(usageCardHtml(
                "HTTPS / TLS",
                "JKS and PKCS#12 keystores auto-detected by file extension. " + "Set " + brandCode("HTTPS_ENABLED=true")
                        + ", " + brandCode("HTTPS_KEYSTORE") + ", and " + brandCode("HTTPS_KEYSTORE_PASSWORD") + ".",
                null,
                "Mount the keystore and supply HTTPS_KEYSTORE_PASSWORD through your secret store. Check the certificate using the service hostname.",
                fixedUsage("HTTPS_ENABLED=true\nHTTPS_KEYSTORE=/run/secrets/orders.p12", "properties")));

        features.add(usageCardHtml(
                "Call-scoped isolation",
                "Each HTTP request runs in a " + brandCode("Guice CallScope") + " with its own "
                        + brandCode("CallScopeProperties") + ". "
                        + "User context, request data, and scoped services are isolated per request.",
                null,
                "Inject the scoped properties into a request handler. Send concurrent requests as two users and check each sees only its own data.",
                sourceUsage("@Inject\nprivate CallScopeProperties requestProperties;",
                        "@field:Inject\nprivate lateinit var requestProperties: CallScopeProperties")));

        features.add(usageCardHtml(
                "CORS security",
                brandCode("@Cors")
                        + " annotation with env var overrides for origins, methods, headers, credentials, and max age. "
                        + "Applied per-class, per-method, or globally via environment variables.",
                null,
                "Limit browser access to the intended origin. Verify a preflight from a different origin receives no matching allow-origin header.",
                sourceUsage("@Cors(allowedOrigins = {\"https://shop.example.com\"},\n      allowedMethods = {\"GET\"})",
                        "@Cors(allowedOrigins = [\"https://shop.example.com\"],\n      allowedMethods = [\"GET\"])")));

        content.add(features);

        content.add(sourceExample("Plugging in JWT authentication", """
                        // In your IGuicePostStartup hook or module:
                        public class SecuritySetup implements IGuicePostStartup<SecuritySetup> {

                            @Override
                            public List<Uni<Boolean>> postLoad() {
                                // Vert.x 5 JWT auth
                                var jwtAuth = JWTAuth.create(vertx, new JWTAuthOptions()
                                    .addPubSecKey(new PubSecKeyOptions()
                                        .setAlgorithm("RS256")
                                        .setBuffer(publicKey)));

                                SecurityHandler.setDefaultAuthenticationHandler(
                                    JWTAuthHandler.create(jwtAuth));

                                return List.of(Uni.createFrom().item(true));
                            }
                        }""", """
                        // In your IGuicePostStartup hook or module:
                        class SecuritySetup : IGuicePostStartup<SecuritySetup> {

                            override fun postLoad(): List<Uni<Boolean>> {
                                // Vert.x 5 JWT auth
                                var jwtAuth = JWTAuth.create(vertx, JWTAuthOptions()
                                    .addPubSecKey(PubSecKeyOptions()
                                        .setAlgorithm("RS256")
                                        .setBuffer(publicKey)))

                                SecurityHandler.setDefaultAuthenticationHandler(
                                    JWTAuthHandler.create(jwtAuth))

                                return listOf(Uni.createFrom().item(true))
                            }
                        }"""));

        content.add(sourceExample("REST Client with secure outbound calls", """
                        // Bearer token from environment variable
                        @Endpoint(url = "https://api.example.com/v2/data",
                                  security = @EndpointSecurity(
                                      value = SecurityType.Bearer,
                                      token = "${API_TOKEN}"))
                        @Named("secure-api")
                        private RestClient<Request, Response> secureClient;

                        // Basic auth
                        @Endpoint(url = "https://legacy.example.com/soap",
                                  security = @EndpointSecurity(
                                      value = SecurityType.Basic,
                                      username = "${LEGACY_USER}",
                                      password = "${LEGACY_PASS}"))
                        @Named("legacy-api")
                        private RestClient<Request, Response> legacyClient;

                        // API Key in custom header
                        @Endpoint(url = "https://maps.googleapis.com/maps/api",
                                  security = @EndpointSecurity(
                                      value = SecurityType.ApiKey,
                                      apiKey = "${GOOGLE_API_KEY}",
                                      apiKeyHeader = "X-Goog-Api-Key"))
                        @Named("google-maps")
                        private RestClient<Request, Response> mapsClient;""", """
                        // Bearer token from environment variable
                        @Endpoint(url = "https://api.example.com/v2/data",
                                  security = EndpointSecurity(
                                      value = SecurityType.Bearer,
                                      token = "\\${API_TOKEN}"))
                        @Named("secure-api")
                        lateinit var secureClient: RestClient<Request, Response>

                        // Basic auth
                        @Endpoint(url = "https://legacy.example.com/soap",
                                  security = EndpointSecurity(
                                      value = SecurityType.Basic,
                                      username = "\\${LEGACY_USER}",
                                      password = "\\${LEGACY_PASS}"))
                        @Named("legacy-api")
                        lateinit var legacyClient: RestClient<Request, Response>

                        // API Key in custom header
                        @Endpoint(url = "https://maps.googleapis.com/maps/api",
                                  security = EndpointSecurity(
                                      value = SecurityType.ApiKey,
                                      apiKey = "\\${GOOGLE_API_KEY}",
                                      apiKeyHeader = "X-Goog-Api-Key"))
                        @Named("google-maps")
                        lateinit var mapsClient: RestClient<Request, Response>"""));

        content.add(codeBlockWithTitle("HTTPS / TLS configuration", """
                        # Enable HTTPS alongside HTTP
                        HTTPS_ENABLED=true
                        HTTPS_PORT=8443
                        HTTPS_KEYSTORE=/etc/ssl/keystore.p12
                        HTTPS_KEYSTORE_PASSWORD=${KEYSTORE_PASSWORD}

                        # Keystore format is auto-detected by extension:
                        #   .jks       → Java KeyStore
                        #   .p12 .pfx  → PKCS#12
                        #   .p8        → PKCS#8

                        # Generate a dev keystore:
                        # keytool -genkey -alias dev -keyalg RSA -keysize 2048 \\
                        #   -validity 365 -keystore keystore.jks -storepass changeit""", "properties"));

        return platformPage(PlatformTopic.SECURITY,
                "Standard annotations, pluggable authentication, secrets in env vars",
                "Jakarta @RolesAllowed, Vert.x auth handlers, @EndpointSecurity for outbound calls, and HTTPS — all without config files.",
                content);
    }
}
