package core.driver;

import config.Configuration;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

/**
 * Single Responsibility: Manage WebDriver lifecycle (create, store, quit).
 * Open/Closed: New browsers registered via register() without modifying this class.
 * Dependency Inversion: Depends on BrowserFactory interface, not concrete implementations.
 * DRY: Single place for timeout configuration, ThreadLocal management.
 */
public final class DriverManager {

    private static final Logger log = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER_HOLDER = new ThreadLocal<>();
    private static final Map<String, BrowserFactory> REGISTRY = new HashMap<>();

    static {
        register(new ChromeBrowserFactory());
        register(new FirefoxBrowserFactory());
        register(new EdgeBrowserFactory());
    }

    private DriverManager() {
    }

    public static void register(BrowserFactory factory) {
        REGISTRY.put(factory.browserName().toLowerCase(), factory);
    }

    public static WebDriver createDriver() {
        Configuration config = Configuration.getInstance();
        String browser = config.get("browser.name", "chrome").toLowerCase();
        boolean headless = config.getBoolean("browser.headless", false);

        BrowserFactory factory = REGISTRY.get(browser);
        if (factory == null) {
            throw new IllegalArgumentException("No browser factory registered for: " + browser
                    + ". Available: " + REGISTRY.keySet());
        }

        WebDriver driver = factory.createDriver(headless);
        configureTimeouts(driver, config);
        driver.manage().window().maximize();
        DRIVER_HOLDER.set(driver);

        log.info("Driver created: {} (headless={})", browser, headless);
        return driver;
    }

    public static WebDriver getDriver() {
        return DRIVER_HOLDER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_HOLDER.get();
        if (driver != null) {
            driver.quit();
            DRIVER_HOLDER.remove();
            log.info("Driver quit and removed from thread");
        }
    }

    private static void configureTimeouts(WebDriver driver, Configuration config) {
        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(config.getLong("timeouts.implicit", 10)));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(config.getLong("timeouts.page-load", 30)));
    }
}
