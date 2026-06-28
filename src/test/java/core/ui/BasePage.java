package core.ui;

import org.openqa.selenium.WebDriver;

/**
 * Base class for all Page Objects.
 * Inherits all Selenium methods from SeleniumActions.
 * Page classes only need to define locators and page-specific logic.
 */
public abstract class BasePage extends SeleniumActions {

    protected BasePage(WebDriver driver) {
        super(driver);
    }
}
