package core.api.auth;

import io.restassured.specification.RequestSpecification;

/**
 * Interface Segregation + Open/Closed Principle:
 * Each auth strategy implements this single-method interface.
 * Adding new auth types = new class, no modification to existing code.
 */
public interface AuthStrategy {

    /**
     * Apply authentication to the request specification.
     */
    void authenticate(RequestSpecification requestSpec);
}

