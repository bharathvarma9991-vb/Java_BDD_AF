package core.api.auth;

import io.restassured.specification.RequestSpecification;

/**
 * Basic authentication strategy.
 */
public class BasicAuth implements AuthStrategy {

    private final String username;
    private final String password;

    public BasicAuth(String username, String password) {
        this.username = username;
        this.password = password;
    }

    @Override
    public void authenticate(RequestSpecification requestSpec) {
        requestSpec.auth().preemptive().basic(username, password);
    }
}

