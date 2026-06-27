package core.api.auth;

import config.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * Factory for creating auth strategies based on configuration.
 * Open/Closed: Register new strategies without modifying this class.
 * Dependency Inversion: Returns AuthStrategy interface, not concrete types.
 */
public final class AuthStrategyFactory {

    private static final Map<String, AuthStrategySupplier> STRATEGIES = new HashMap<>();

    static {
        register("NONE", NoAuth::new);
        register("BEARER_TOKEN", () -> {
            String token = Configuration.getInstance().get("auth.bearer-token");
            return new BearerTokenAuth(token);
        });
        register("BASIC_AUTH", () -> {
            Configuration c = Configuration.getInstance();
            return new BasicAuth(c.get("auth.username"), c.get("auth.password"));
        });
        register("API_KEY", () -> {
            Configuration c = Configuration.getInstance();
            return new ApiKeyAuth(c.get("auth.api-key-header", "X-API-Key"), c.get("auth.api-key"));
        });
        register("OAUTH2_CLIENT_CREDENTIALS", OAuth2ClientCredentialsAuth::new);
    }

    private AuthStrategyFactory() {
    }

    public static void register(String type, AuthStrategySupplier supplier) {
        STRATEGIES.put(type.toUpperCase(), supplier);
    }

    public static AuthStrategy create() {
        String type = Configuration.getInstance().get("auth.type", "NONE").toUpperCase();
        return create(type);
    }

    public static AuthStrategy create(String type) {
        AuthStrategySupplier supplier = STRATEGIES.get(type.toUpperCase());
        if (supplier == null) {
            throw new IllegalArgumentException("Unknown auth type: " + type
                    + ". Available: " + STRATEGIES.keySet());
        }
        return supplier.get();
    }

    @FunctionalInterface
    public interface AuthStrategySupplier {
        AuthStrategy get();
    }
}
