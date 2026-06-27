package core.api;

import config.Configuration;
import core.api.auth.AuthStrategy;
import core.api.auth.AuthStrategyFactory;
import core.api.auth.NoAuth;
import io.qameta.allure.Step;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

/**
 * Single Responsibility: Execute HTTP requests.
 * Open/Closed: Auth strategy injected, not hardcoded.
 * Dependency Inversion: Depends on AuthStrategy interface.
 * DRY: Single execute() method handles all HTTP methods — no code duplication.
 */
public class ApiClient {

    private static final Logger log = LoggerFactory.getLogger(ApiClient.class);
    private final RequestSpecification baseSpec;
    private AuthStrategy authStrategy;

    private ApiClient(Builder builder) {
        this.authStrategy = builder.authStrategy;
        this.baseSpec = new RequestSpecBuilder()
                .setBaseUri(builder.baseUri)
                .setContentType(builder.contentType)
                .setAccept(builder.contentType)
                .setConfig(RestAssuredConfig.config()
                        .objectMapperConfig(ObjectMapperConfig.objectMapperConfig()
                                .defaultObjectMapperType(ObjectMapperConfig.ObjectMapperType.JACKSON_2)))
                .addFilter(new AllureRestAssured())
                .build();
    }

    // ─── Unified request execution (DRY) ───

    @Step("{method} {endpoint}")
    public Response execute(Method method, String endpoint) {
        return execute(method, endpoint, null, null);
    }

    @Step("{method} {endpoint}")
    public Response execute(Method method, String endpoint, Object body) {
        return execute(method, endpoint, body, null);
    }

    @Step("{method} {endpoint}")
    public Response execute(Method method, String endpoint, Object body, Map<String, ?> params) {
        RequestSpecification spec = buildRequest();
        if (body != null) spec.body(body);
        if (params != null) spec.queryParams(params);

        log.info("{} {}", method, endpoint);
        return spec.request(method, endpoint);
    }

    // ─── Convenience methods (delegate to execute — DRY) ───

    public Response get(String endpoint) {
        return execute(Method.GET, endpoint);
    }

    public Response get(String endpoint, Map<String, ?> queryParams) {
        return execute(Method.GET, endpoint, null, queryParams);
    }

    public Response post(String endpoint, Object body) {
        return execute(Method.POST, endpoint, body);
    }

    public Response put(String endpoint, Object body) {
        return execute(Method.PUT, endpoint, body);
    }

    public Response patch(String endpoint, Object body) {
        return execute(Method.PATCH, endpoint, body);
    }

    public Response delete(String endpoint) {
        return execute(Method.DELETE, endpoint);
    }

    // ─── Auth management ───

    public ApiClient withAuth(AuthStrategy strategy) {
        this.authStrategy = strategy;
        return this;
    }

    public ApiClient withDefaultAuth() {
        this.authStrategy = AuthStrategyFactory.create();
        return this;
    }

    public ApiClient withoutAuth() {
        this.authStrategy = new NoAuth();
        return this;
    }

    // ─── Private ───

    private RequestSpecification buildRequest() {
        RequestSpecification spec = RestAssured.given().spec(baseSpec);
        authStrategy.authenticate(spec);
        return spec;
    }

    // ─── Builder Pattern (SRP: construction logic separate) ───

    public static Builder builder() {
        return new Builder();
    }

    public static ApiClient createDefault() {
        return builder().build();
    }

    public static class Builder {
        private String baseUri;
        private ContentType contentType = ContentType.JSON;
        private AuthStrategy authStrategy = new NoAuth();

        public Builder baseUri(String baseUri) {
            this.baseUri = baseUri;
            return this;
        }

        public Builder contentType(ContentType contentType) {
            this.contentType = contentType;
            return this;
        }

        public Builder auth(AuthStrategy strategy) {
            this.authStrategy = strategy;
            return this;
        }

        public Builder authFromConfig() {
            this.authStrategy = AuthStrategyFactory.create();
            return this;
        }

        public ApiClient build() {
            if (baseUri == null) {
                baseUri = Configuration.getInstance().get("api.base-url", "https://reqres.in");
            }
            return new ApiClient(this);
        }
    }
}

