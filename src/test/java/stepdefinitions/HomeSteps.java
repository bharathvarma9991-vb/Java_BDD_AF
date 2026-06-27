package stepdefinitions;

import core.context.ScenarioContext;
import core.ui.pages.HomePage;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Single Responsibility: Home page step definitions only.
 */
public class HomeSteps {

    private final ScenarioContext context;
    private HomePage homePage;

    public HomeSteps(ScenarioContext context) {
        this.context = context;
        this.homePage = new HomePage(context.getDriver());
    }

    @Then("I should see the welcome message displayed")
    public void welcomeMessageDisplayed() {
        assertTrue(homePage.isWelcomeVisible(), "Welcome message not visible");
    }

    @Then("I should see the welcome message {string}")
    public void welcomeMessageEquals(String expected) {
        assertEquals(expected, homePage.getWelcomeMessage());
    }

    @When("I click the logout button")
    public void clickLogout() {
        homePage.logout();
    }
}

