package com.guicedee.website.pages;

import com.jwebmp.core.base.angular.client.annotations.angular.NgComponent;
import com.jwebmp.core.base.angular.client.annotations.routing.NgRoutable;
import com.jwebmp.core.base.angular.client.services.interfaces.INgComponent;
import com.jwebmp.webawesome.components.PageSize;
import com.jwebmp.webawesome.components.WaStack;


@NgComponent("guicedee-rest-cors")
@NgRoutable(path = "platform/rest-cors")
public class RestCorsPage extends WebsitePage<RestCorsPage> implements INgComponent<RestCorsPage> {
    public RestCorsPage() {
        add(buildRestCorsSection());
    }

    private WaStack<?> buildRestCorsSection() {
        var content = new WaStack<>();
        content.setGap(PageSize.Large);

        content.add(headingText("h2", "l", "Allow browser requests"));
        content.add(richText("Set `@Cors` on the orders resource to allow the checkout and admin sites to call it. Include `Idempotency-Key` so the browser can send the retry key. The checkout origin stays fixed. Guiced reads the second origin from `ADMIN_ORIGIN` at startup and falls back to `https://admin.example.com` if the value is missing or empty. Setting `REST_CORS_ALLOWED_ORIGINS` replaces the entire list.", "m"));
        addGuideSubheading(content, "Declare the resource policy");
        content.add(sourceExample("CORS annotation", """
                import com.guicedee.rest.services.Cors;
                import jakarta.ws.rs.Path;

                @Path("/api/orders")
                @Cors(
                    enabled = true,
                    allowedOrigins = {"https://app.example.com",
                                      "${ADMIN_ORIGIN:-https://admin.example.com}"},
                    allowedMethods = {"GET", "POST", "OPTIONS"},
                    allowedHeaders = {"Content-Type", "Authorization",
                                      "X-Request-Id", "Idempotency-Key"},
                    allowCredentials = true,
                    maxAgeSeconds = 3600
                )
                public class OrderResource {
                    // Order methods go here
                }""", """
                import com.guicedee.rest.services.Cors
                import jakarta.ws.rs.Path

                @Path("/api/orders")
                @Cors(
                    enabled = true,
                    allowedOrigins = ["https://app.example.com",
                                      "\\${ADMIN_ORIGIN:-https://admin.example.com}"],
                    allowedMethods = ["GET", "POST", "OPTIONS"],
                    allowedHeaders = ["Content-Type", "Authorization",
                                      "X-Request-Id", "Idempotency-Key"],
                    allowCredentials = true,
                    maxAgeSeconds = 3600
                )
                class OrderResource {
                    // Order methods go here
                }"""));
        content.add(headingText("h2", "l", "Override origins at startup"));
        content.add(richText("Restart with the settings below. The checkout site remains allowed and the staging site replaces the fallback admin site. Use the full origins override when both sites change.", "m"));
        content.add(codeBlockWithTitle("CORS environment variables", """
                REST_CORS_ENABLED=true
                ADMIN_ORIGIN=https://admin.staging.example.com

                # Uncomment to replace both origins
                # REST_CORS_ALLOWED_ORIGINS=https://app.example.com,https://admin.example.com
                REST_CORS_ALLOWED_METHODS=GET,POST,OPTIONS
                REST_CORS_ALLOWED_HEADERS=Content-Type,Authorization,X-Request-Id,Idempotency-Key
                REST_CORS_ALLOW_CREDENTIALS=true
                REST_CORS_MAX_AGE=3600""", "properties"));

        content.add(richText("For a specific subpath, add `@Cors` to a method with its own `@Path` and keep `@Cors` on the resource or Jakarta REST application class. The browser can cache a successful preflight for up to one hour with `maxAgeSeconds = 3600`.", "m"));

        content.add(headingText("h2", "l", "Test the browser preflight"));
        content.add(codeBlockWithTitle("Check the preflight response", """
                curl -i -X OPTIONS http://localhost:8080/api/orders -H 'Origin: https://app.example.com' -H 'Access-Control-Request-Method: POST' -H 'Access-Control-Request-Headers: content-type,idempotency-key'""", "bash"));

        content.add(richText("Check that `Access-Control-Allow-Origin` matches the checkout origin and the allowed headers include `Idempotency-Key`. With the settings above, repeat with `Origin: https://admin.staging.example.com` and check that it is allowed. The fallback `https://admin.example.com` should receive no matching allow-origin header.", "m"));
        return platformPage(PlatformTopic.REST_CORS,
                "Configure CORS for orders",
                "Allow browser clients to send checkout requests and check the preflight response for each origin.",
                content);
    }
}
