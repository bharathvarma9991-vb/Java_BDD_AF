package core.ui.pages;

import core.ui.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Single Responsibility: Login page interactions only.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("username");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BTN = By.id("login-btn");
    private static final By ERROR_MSG = By.className("error-message");
    private static final By SUCCESS_MSG = By.className("success-message");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    @Step("Enter username: {username}")
    public LoginPage enterUsername(String username) {
        type(USERNAME, username);
        return this;
    }

    @Step("Enter password")
    public LoginPage enterPassword(String password) {
        type(PASSWORD, password);
        return this;
    }

    @Step("Click login button")
    public LoginPage clickLogin() {
        click(LOGIN_BTN);
        return this;
    }

    @Step("Login with credentials")
    public LoginPage login(String username, String password) {
        return enterUsername(username).enterPassword(password).clickLogin();
    }

    public String getErrorMessage() {
        return getText(ERROR_MSG);
    }

    public boolean isLoginSuccessful() {
        return isVisible(SUCCESS_MSG);
    }
}

