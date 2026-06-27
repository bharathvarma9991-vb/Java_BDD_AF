package core.api;

import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;

import java.io.InputStream;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Single Responsibility: Validate API responses with fluent API.
 * DRY: One assertion method per concern, all return `this` for chaining.
 * No duplicate validation logic — this is the ONLY place assertions live.
 */
public class ResponseSpec {

    private final Response response;

    private ResponseSpec(Response response) {
        this.response = response;
        attachToReport();
    }

    public static ResponseSpec from(Response response) {
        return new ResponseSpec(response);
    }

    // ─── Status ───

    @Step("Assert status code = {expected}")
    public ResponseSpec statusCode(int expected) {
        assertEquals(expected, response.getStatusCode(),
                () -> "Expected status " + expected + " but got " + response.getStatusCode()
                        + "\nBody: " + response.getBody().asString());
        return this;
    }

    @Step("Assert status code in range [{min}, {max}]")
    public ResponseSpec statusCodeBetween(int min, int max) {
        int actual = response.getStatusCode();
        assertTrue(actual >= min && actual <= max,
                () -> "Status " + actual + " not in range [" + min + ", " + max + "]");
        return this;
    }

    // ─── Body assertions (DRY: single pattern for all JSON path checks) ───

    @Step("Assert body: {jsonPath} = {expected}")
    public ResponseSpec body(String jsonPath, Object expected) {
        Object actual = response.jsonPath().get(jsonPath);
        assertEquals(expected, actual,
                () -> "At '" + jsonPath + "': expected '" + expected + "' but got '" + actual + "'");
        return this;
    }

    @Step("Assert body: {jsonPath} contains '{substring}'")
    public ResponseSpec bodyContains(String jsonPath, String substring) {
        String actual = response.jsonPath().getString(jsonPath);
        assertNotNull(actual, () -> "At '" + jsonPath + "': value is null");
        assertTrue(actual.contains(substring),
                () -> "At '" + jsonPath + "': '" + actual + "' does not contain '" + substring + "'");
        return this;
    }

    @Step("Assert body: {jsonPath} is not null")
    public ResponseSpec bodyNotNull(String jsonPath) {
        assertNotNull(response.jsonPath().get(jsonPath),
                () -> "At '" + jsonPath + "': value is null");
        return this;
    }

    @Step("Assert body list: {jsonPath} not empty")
    public ResponseSpec bodyListNotEmpty(String jsonPath) {
        List<?> list = response.jsonPath().getList(jsonPath);
        assertNotNull(list, () -> "At '" + jsonPath + "': list is null");
        assertFalse(list.isEmpty(), () -> "At '" + jsonPath + "': list is empty");
        return this;
    }

    @Step("Assert body list: {jsonPath} has size {expectedSize}")
    public ResponseSpec bodyListSize(String jsonPath, int expectedSize) {
        List<?> list = response.jsonPath().getList(jsonPath);
        assertNotNull(list, () -> "At '" + jsonPath + "': list is null");
        assertEquals(expectedSize, list.size(),
                () -> "At '" + jsonPath + "': expected size " + expectedSize + " but got " + list.size());
        return this;
    }

    // ─── Schema Validation ───

    @Step("Assert response matches schema: {schemaFile}")
    public ResponseSpec matchesSchema(String schemaFile) {
        InputStream schema = getClass().getClassLoader().getResourceAsStream("schemas/" + schemaFile);
        assertNotNull(schema, "Schema not found: schemas/" + schemaFile);
        response.then().assertThat().body(JsonSchemaValidator.matchesJsonSchema(schema));
        Allure.step("Schema validated: " + schemaFile);
        return this;
    }

    // ─── Headers ───

    @Step("Assert header: {name} = {expected}")
    public ResponseSpec header(String name, String expected) {
        assertEquals(expected, response.getHeader(name),
                () -> "Header '" + name + "': expected '" + expected + "' got '" + response.getHeader(name) + "'");
        return this;
    }

    @Step("Assert header exists: {name}")
    public ResponseSpec headerExists(String name) {
        assertNotNull(response.getHeader(name), () -> "Header '" + name + "' is missing");
        return this;
    }

    // ─── Performance ───

    @Step("Assert response time < {maxMs}ms")
    public ResponseSpec responseTimeLessThan(long maxMs) {
        long actual = response.getTimeIn(TimeUnit.MILLISECONDS);
        Allure.step("Response time: " + actual + "ms (threshold: " + maxMs + "ms)");
        assertTrue(actual < maxMs,
                () -> "Response time " + actual + "ms exceeded threshold " + maxMs + "ms");
        return this;
    }

    // ─── Extraction (for passing data between steps) ───

    public <T> T extractAs(Class<T> clazz) {
        return response.as(clazz);
    }

    public <T> T extract(String jsonPath, Class<T> type) {
        return response.jsonPath().getObject(jsonPath, type);
    }

    public String extractString(String jsonPath) {
        return response.jsonPath().getString(jsonPath);
    }

    public <T> List<T> extractList(String jsonPath, Class<T> type) {
        return response.jsonPath().getList(jsonPath, type);
    }

    public Response raw() {
        return response;
    }

    // ─── Private ───

    private void attachToReport() {
        Allure.addAttachment("Status", String.valueOf(response.getStatusCode()));
        String body = response.getBody().asString();
        if (!body.isEmpty()) {
            Allure.addAttachment("Response Body", "application/json", body);
        }
    }
}

