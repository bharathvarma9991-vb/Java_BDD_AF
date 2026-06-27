package core.api.auth;

import io.restassured.specification.RequestSpecification;

/**
 * Bearer token authentication strategy.
 */
public class BearerTokenAuth implements AuthStrategy {

    private final String token;

    public BearerTokenAuth(String token) {
        this.token = token;
    }

    @Override
    public void authenticate(RequestSpecification requestSpec) {
        requestSpec.header("Authorization", "Bearer " + token);
    }
}

