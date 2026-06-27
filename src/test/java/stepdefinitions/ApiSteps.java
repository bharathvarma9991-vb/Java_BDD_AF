package stepdefinitions;

import core.api.ApiClient;
import core.api.ResponseSpec;
import core.api.models.UserPayload;
import core.context.ScenarioContext;
import core.reporting.AllureReport;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.http.Method;
import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

/**
 * Single Responsibility: API test step definitions.
 * DRY: Uses unified ApiClient.execute() — no repeated request logic.
 * DRY: Uses ResponseSpec fluent chain — no repeated assertion patterns.
 */
public class ApiSteps {

    private final ScenarioContext context;
    private ApiClient client;
    private Response response;
    private ResponseSpec spec;
    private Object payload;

    public ApiSteps(ScenarioContext context) {
        this.context = context;
    }

    // ─── GIVEN ───

    @Given("the API client is initialized")
    public void initClient() {
        client = ApiClient.createDefault();
    }

    @Given("I have a user payload with name {string} and job {string}")
    public void createPayload(String name, String job) {
        payload = UserPayload.create().name(name).job(job);
    }

    @Given("I authenticate with valid credentials")
    public void authenticateClient() {
        client.withDefaultAuth();
    }

    // ─── WHEN (DRY: single send method for each HTTP verb) ───

    @When("I send a GET request to {string}")
    public void sendGet(String endpoint) {
        sendRequest(Method.GET, endpoint, null, null);
    }

    @When("I send a GET request to {string} with query params:")
    public void sendGetWithParams(String endpoint, DataTable table) {
        Map<String, String> params = new HashMap<>();
        table.asLists().forEach(row -> params.put(row.get(0), row.get(1)));
        sendRequest(Method.GET, endpoint, null, params);
    }

    @When("I send a GET request to {string} without auth")
    public void sendGetNoAuth(String endpoint) {
        client.withoutAuth();
        sendRequest(Method.GET, endpoint, null, null);
    }

    @When("I send a POST request to {string}")
    public void sendPost(String endpoint) {
        sendRequest(Method.POST, endpoint, payload, null);
    }

    @When("I send a PUT request to {string}")
    public void sendPut(String endpoint) {
        sendRequest(Method.PUT, endpoint, payload, null);
    }

    @When("I send a PATCH request to {string}")
    public void sendPatch(String endpoint) {
        sendRequest(Method.PATCH, endpoint, payload, null);
    }

    @When("I send a DELETE request to {string}")
    public void sendDelete(String endpoint) {
        sendRequest(Method.DELETE, endpoint, null, null);
    }

    // ─── THEN (DRY: all delegate to ResponseSpec) ───

    @Then("the response status code should be {int}")
    public void assertStatus(int expected) {
        spec = ResponseSpec.from(response);
        spec.statusCode(expected);
    }

    @Then("the response should contain {string} as {string}")
    public void assertBodyEquals(String path, String expected) {
        spec.body(path, expected);
    }

    @Then("the response should contain {string} is not null")
    public void assertBodyNotNull(String path) {
        spec.bodyNotNull(path);
    }

    @Then("the response should match JSON schema {string}")
    public void assertSchema(String schemaFile) {
        spec.matchesSchema(schemaFile);
    }

    @Then("the response time should be less than {long} milliseconds")
    public void assertResponseTime(long maxMs) {
        spec.responseTimeLessThan(maxMs);
    }

    @And("the response list {string} should not be empty")
    public void assertListNotEmpty(String path) {
        spec.bodyListNotEmpty(path);
    }

    @And("the response header {string} should be {string}")
    public void assertHeader(String name, String value) {
        spec.header(name, value);
    }

    // ─── DRY: Single method to execute any request ───

    private void sendRequest(Method method, String endpoint, Object body, Map<String, ?> params) {
        response = client.execute(method, endpoint, body, params);
        AllureReport.param("method", method.name());
        AllureReport.param("endpoint", endpoint);
    }
}

