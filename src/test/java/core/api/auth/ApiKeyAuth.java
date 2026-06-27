package core.api.auth;

import io.restassured.specification.RequestSpecification;

/**
 * API Key authentication strategy.
 */
public class ApiKeyAuth implements AuthStrategy {

    private final String headerName;
    private final String apiKey;

    public ApiKeyAuth(String headerName, String apiKey) {
        this.headerName = headerName;
        this.apiKey = apiKey;
    }

    @Override
    public void authenticate(RequestSpecification requestSpec) {
        requestSpec.header(headerName, apiKey);
    }
}

