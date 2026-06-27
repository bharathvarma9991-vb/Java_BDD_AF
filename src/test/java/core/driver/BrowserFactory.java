package core.driver;

import org.openqa.selenium.WebDriver;

/**
 * Interface Segregation: Only exposes browser creation contract.
 * Open/Closed: New browsers are added by implementing this interface,
 * not by modifying existing code.
 */
public interface BrowserFactory {

    WebDriver createDriver(boolean headless);

    String browserName();
}

