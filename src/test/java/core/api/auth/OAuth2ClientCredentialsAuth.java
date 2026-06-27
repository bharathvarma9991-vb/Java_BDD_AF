package core.api.auth;

import config.Configuration;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.Map;

/**
 * OAuth2 Client Credentials strategy.
 * Single Responsibility: Only handles OAuth2 client_credentials grant.
 * DRY: Token caching logic extracted into reusable pattern.
 */
public class OAuth2ClientCredentialsAuth implements AuthStrategy {

    private static final Logger log = LoggerFactory.getLogger(OAuth2ClientCredentialsAuth.class);
    private String cachedToken;
    private Instant expiry;

    @Override
    public void authenticate(RequestSpecification requestSpec) {
        requestSpec.header("Authorization", "Bearer " + getToken());
    }

    private synchronized String getToken() {
        if (cachedToken != null && Instant.now().isBefore(expiry)) {
            return cachedToken;
        }

        Configuration config = Configuration.getInstance();
        Response response = RestAssured.given()
                .contentType("application/x-www-form-urlencoded")
                .formParams(Map.of(
                        "grant_type", "client_credentials",
                        "client_id", config.get("auth.client-id"),
                        "client_secret", config.get("auth.client-secret"),
                        "scope", config.get("auth.scope", "")
                ))
                .post(config.get("auth.token-url"));

        if (response.getStatusCode() != 200) {
            throw new IllegalStateException("OAuth2 token request failed: " + response.getStatusCode());
        }

        cachedToken = response.jsonPath().getString("access_token");
        int expiresIn = response.jsonPath().getInt("expires_in");
        expiry = Instant.now().plusSeconds(expiresIn - 60);
        log.info("OAuth2 token obtained, expires in {}s", expiresIn);
        return cachedToken;
    }
}

