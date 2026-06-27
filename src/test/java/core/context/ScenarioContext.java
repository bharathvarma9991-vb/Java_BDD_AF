package core.context;

import io.cucumber.java.Scenario;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;

/**
 * Single Responsibility: Hold scenario-scoped shared state.
 * Used as Cucumber's DI container for sharing data between step classes.
 */
public class ScenarioContext {

    private WebDriver driver;
    private Scenario scenario;
    private final Map<String, Object> data = new HashMap<>();

    public WebDriver getDriver() {
        return driver;
    }

    public void setDriver(WebDriver driver) {
        this.driver = driver;
    }

    public Scenario getScenario() {
        return scenario;
    }

    public void setScenario(Scenario scenario) {
        this.scenario = scenario;
    }

    public <T> void store(String key, T value) {
        data.put(key, value);
    }

    @SuppressWarnings("unchecked")
    public <T> T retrieve(String key) {
        return (T) data.get(key);
    }

    public boolean hasDriver() {
        return driver != null;
    }

    public void clear() {
        data.clear();
    }
}

