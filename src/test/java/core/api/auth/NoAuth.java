package core.api.auth;

import io.restassured.specification.RequestSpecification;

/**
 * No authentication - null object pattern.
 */
public class NoAuth implements AuthStrategy {

    @Override
    public void authenticate(RequestSpecification requestSpec) {
        // No-op
    }
}

