package hooks;

import core.context.ScenarioContext;
import core.driver.DriverManager;
import core.reporting.AllureEnvironmentWriter;
import core.reporting.AllureReport;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Single Responsibility: Scenario lifecycle management.
 * DRY: All hooks in ONE class. Screenshot taken once, reused for both reports.
 */
public class ScenarioHooks {

    private static final Logger log = LoggerFactory.getLogger(ScenarioHooks.class);
    private final ScenarioContext context;

    public ScenarioHooks(ScenarioContext context) {
        this.context = context;
    }

    @Before(order = 0)
    public void initReporting() {
        AllureEnvironmentWriter.initialize();
    }

    @Before(order = 1)
    public void applyAllureMetadata(Scenario scenario) {
        AllureReport.applyTagMetadata(scenario.getSourceTagNames());
        AllureReport.param("Scenario", scenario.getName());
    }

    @Before(order = 2, value = "@ui")
    public void initBrowser(Scenario scenario) {
        context.setDriver(DriverManager.createDriver());
        context.setScenario(scenario);
        log.info("▶ [UI] {}", scenario.getName());
    }

    @Before(order = 2, value = "@api")
    public void initApiScenario(Scenario scenario) {
        context.setScenario(scenario);
        log.info("▶ [API] {}", scenario.getName());
    }

    @After(order = 1)
    public void captureFailure(Scenario scenario) {
        if (scenario.isFailed() && context.hasDriver()) {
            // DRY: single screenshot, reused for Allure + Cucumber report
            byte[] screenshot = AllureReport.attachScreenshot(context.getDriver(), "Failure Screenshot");
            scenario.attach(screenshot, "image/png", "Failure");
        }
    }

    @After(order = 0, value = "@ui")
    public void teardownBrowser(Scenario scenario) {
        DriverManager.quitDriver();
        log.info("■ [UI] {} → {}", scenario.getName(), scenario.getStatus());
    }

    @After(order = 0, value = "@api")
    public void teardownApi(Scenario scenario) {
        log.info("■ [API] {} → {}", scenario.getName(), scenario.getStatus());
        context.clear();
    }
}
