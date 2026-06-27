package core.reporting;

import io.qameta.allure.Allure;
import io.qameta.allure.SeverityLevel;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.ByteArrayInputStream;
import java.util.Collection;

/**
 * Single Responsibility: All Allure reporting operations in ONE place.
 * DRY: Every other class delegates to this — no duplicate Allure calls anywhere.
 */
public final class AllureReport {

    private AllureReport() {
    }

    // ─── Attachments ───

    /**
     * Takes screenshot once and returns the bytes (DRY: avoids double-capture).
     */
    public static byte[] attachScreenshot(WebDriver driver, String name) {
        byte[] bytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
        Allure.addAttachment(name, "image/png", new ByteArrayInputStream(bytes), "png");
        return bytes;
    }

    public static void attachText(String name, String content) {
        Allure.addAttachment(name, "text/plain", content);
    }

    public static void attachJson(String name, String json) {
        Allure.addAttachment(name, "application/json", json);
    }

    // ─── Labels ───

    public static void setLayer(String layer) {
        Allure.label("layer", layer);
    }

    public static void setSeverity(SeverityLevel level) {
        Allure.label("severity", level.value());
    }

    public static void setOwner(String owner) {
        Allure.label("owner", owner);
    }

    // ─── Traceability Links ───

    public static void linkIssue(String id) {
        Allure.link(id, "issue", "https://jira.example.com/browse/" + id);
    }

    public static void linkTestCase(String id) {
        Allure.link(id, "tms", "https://testmanagement.example.com/testcase/" + id);
    }

    public static void linkRequirement(String id) {
        Allure.link(id, "requirement", "https://jira.example.com/browse/" + id);
    }

    // ─── Auto-metadata from Cucumber tags ───

    public static void applyTagMetadata(Collection<String> tags) {
        if (tags.contains("@api")) setLayer("API");
        else if (tags.contains("@ui")) setLayer("UI");
        else setLayer("Integration");

        if (tags.contains("@smoke") || tags.contains("@sanity"))
            setSeverity(SeverityLevel.CRITICAL);
        else if (tags.contains("@regression"))
            setSeverity(SeverityLevel.NORMAL);
        else if (tags.contains("@negative"))
            setSeverity(SeverityLevel.MINOR);

        tags.forEach(tag -> {
            if (tag.startsWith("@TC-")) linkTestCase(tag.substring(1));
            else if (tag.startsWith("@BUG-")) linkIssue(tag.substring(1));
            else if (tag.startsWith("@REQ-")) linkRequirement(tag.substring(1));
        });
    }

    // ─── Parameters ───

    public static void param(String name, String value) {
        Allure.parameter(name, value);
    }
}
