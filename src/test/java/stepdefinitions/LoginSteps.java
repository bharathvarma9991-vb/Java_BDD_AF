package stepdefinitions;

import config.Configuration;
import core.context.ScenarioContext;
import core.ui.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Single Responsibility: UI login step definitions only.
 */
public class LoginSteps {

    private final ScenarioContext context;
    private LoginPage loginPage;

    public LoginSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("I am on the login page")
    public void iAmOnTheLoginPage() {
        loginPage = new LoginPage(context.getDriver());
        loginPage.navigateTo(Configuration.getInstance().get("ui.base-url"));
    }

    @When("I enter username {string} and password {string}")
    public void iEnterCredentials(String username, String password) {
        loginPage.enterUsername(username).enterPassword(password);
    }

    @When("I click the login button")
    public void iClickLogin() {
        loginPage.clickLogin();
    }

    @Then("I should see an error message {string}")
    public void iShouldSeeError(String expected) {
        assertEquals(expected, loginPage.getErrorMessage());
    }

    @Then("I should be logged in successfully")
    public void iShouldBeLoggedIn() {
        assertTrue(loginPage.isLoginSuccessful(), "Login was not successful");
    }
}

