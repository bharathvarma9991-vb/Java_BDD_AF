package core.driver;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class ChromeBrowserFactory implements BrowserFactory {

    @Override
    public WebDriver createDriver(boolean headless) {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        if (headless) options.addArguments("--headless=new");
        options.addArguments("--disable-gpu", "--no-sandbox",
                "--disable-dev-shm-usage", "--window-size=1920,1080");
        return new ChromeDriver(options);
    }

    @Override
    public String browserName() {
        return "chrome";
    }
}

