package core.ui.pages;

import core.ui.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Single Responsibility: Home page interactions only.
 */
public class HomePage extends BasePage {

    private static final By WELCOME_MSG = By.id("welcome-message");
    private static final By LOGOUT_BTN = By.id("logout-btn");
    private static final By SEARCH = By.id("search");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    @Step("Get welcome message")
    public String getWelcomeMessage() {
        return getText(WELCOME_MSG);
    }

    public boolean isWelcomeVisible() {
        return isVisible(WELCOME_MSG);
    }

    @Step("Click logout")
    public void logout() {
        click(LOGOUT_BTN);
    }

    @Step("Search for: {query}")
    public void search(String query) {
        type(SEARCH, query);
    }
}

