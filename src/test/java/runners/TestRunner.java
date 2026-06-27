package runners;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.junit.platform.engine.Constants.*;

/**
 * Single test runner — tag filtering done via Maven profiles/system properties.
 * DRY: ONE runner class replaces 4 duplicate runners.
 *
 * Usage:
 *   mvn test                                              → all (not @ignore)
 *   mvn test -Psmoke                                     → @smoke
 *   mvn test -Pregression                                → @regression
 *   mvn test -Papi                                       → @api
 *   mvn test -Dcucumber.filter.tags="@smoke and @api"    → custom
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm,pretty,"
                + "json:target/cucumber-reports/cucumber.json")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "stepdefinitions,hooks")
public class TestRunner {
}

