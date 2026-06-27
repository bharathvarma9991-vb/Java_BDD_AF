package core.reporting;

import config.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;

/**
 * Single Responsibility: Initialize Allure environment/category/executor files.
 * Called once per test run — no repetition.
 */
public final class AllureEnvironmentWriter {

    private static final Logger log = LoggerFactory.getLogger(AllureEnvironmentWriter.class);
    private static final String RESULTS_DIR = "target/allure-results";
    private static boolean initialized = false;

    private AllureEnvironmentWriter() {
    }

    public static synchronized void initialize() {
        if (initialized) return;
        initialized = true;

        createDir();
        writeEnvironment();
        copyResource("allure/categories.json", "categories.json");
        copyResource("allure/executor.json", "executor.json");
        log.info("Allure environment initialized");
    }

    private static void writeEnvironment() {
        Configuration config = Configuration.getInstance();
        Properties env = new Properties();
        env.setProperty("Environment", config.get("environment", "qa"));
        env.setProperty("Browser", config.get("browser.name", "chrome"));
        env.setProperty("UI.Base.URL", config.get("ui.base-url", "N/A"));
        env.setProperty("API.Base.URL", config.get("api.base-url", "N/A"));
        env.setProperty("Platform", System.getProperty("os.name"));
        env.setProperty("Java.Version", System.getProperty("java.version"));

        try (FileOutputStream fos = new FileOutputStream(RESULTS_DIR + "/environment.properties")) {
            env.store(fos, null);
        } catch (IOException e) {
            log.warn("Failed to write environment.properties: {}", e.getMessage());
        }
    }

    private static void copyResource(String resourcePath, String targetName) {
        try (InputStream is = AllureEnvironmentWriter.class.getClassLoader().getResourceAsStream(resourcePath)) {
            if (is != null) {
                Files.copy(is, Paths.get(RESULTS_DIR, targetName), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            log.warn("Failed to copy {}: {}", resourcePath, e.getMessage());
        }
    }

    private static void createDir() {
        try {
            Files.createDirectories(Paths.get(RESULTS_DIR));
        } catch (IOException e) {
            log.error("Cannot create allure-results dir", e);
        }
    }
}

