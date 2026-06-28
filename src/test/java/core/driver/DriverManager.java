package core.driver;

import config.Configuration;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Simplified WebDriver lifecycle manager.
 * Single createDriver() method handles all browsers.
 */
public final class DriverManager {

    private static final Logger log = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER_HOLDER = new ThreadLocal<>();

    private DriverManager() {}

    public static WebDriver createDriver() {
        Configuration config = Configuration.getInstance();
        String browser = config.get("browser.name", "chrome");
        boolean headless = config.getBoolean("browser.headless", false);

        WebDriver driver = initBrowser(browser, headless);

        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(config.getLong("timeouts.implicit", 10)));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(config.getLong("timeouts.page-load", 30)));
        driver.manage().window().maximize();

        DRIVER_HOLDER.set(driver);
        log.info("Driver created: {} (headless={})", browser, headless);
        return driver;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER_HOLDER.get();
        if (driver != null) {
            driver.quit();
            DRIVER_HOLDER.remove();
            log.info("Driver quit");
        }
    }

    private static WebDriver initBrowser(String browser, boolean headless) {
        return switch (browser.toLowerCase()) {
            case "firefox" -> {
                FirefoxOptions opts = new FirefoxOptions();
                if (headless) opts.addArguments("--headless");
                yield new FirefoxDriver(opts);
            }
            case "edge" -> {
                EdgeOptions opts = new EdgeOptions();
                if (headless) opts.addArguments("--headless=new");
                opts.addArguments("--disable-gpu", "--no-sandbox", "--window-size=1920,1080");
                yield new EdgeDriver(opts);
            }
            default -> {
                ChromeOptions opts = new ChromeOptions();
                if (headless) opts.addArguments("--headless=new");
                opts.addArguments("--disable-gpu", "--no-sandbox", "--window-size=1920,1080");
                yield new ChromeDriver(opts);
            }
        };
    }
}
