package core.ui;

import config.Configuration;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Comprehensive Selenium utility class.
 * Contains all reusable browser interaction methods.
 * Usage: Extend in Page Objects or instantiate directly.
 */
public class SeleniumActions {

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Actions actions;
    protected final JavascriptExecutor js;
    protected final Logger log = LoggerFactory.getLogger(getClass());

    public SeleniumActions(WebDriver driver) {
        this.driver = driver;
        int timeout = Configuration.getInstance().getInt("timeouts.explicit", 15);
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(timeout));
        this.actions = new Actions(driver);
        this.js = (JavascriptExecutor) driver;
    }

    // ════════════════════════════════════════════════════════════════
    // BASIC ELEMENT INTERACTIONS
    // ════════════════════════════════════════════════════════════════

    /**
     * Click on an element after waiting for it to be clickable.
     */
    public void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
        log.debug("Clicked: {}", locator);
    }

    /**
     * Click using JavaScript — useful when element is overlapped or hidden.
     */
    public void jsClick(By locator) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        js.executeScript("arguments[0].click();", element);
        log.debug("JS Clicked: {}", locator);
    }

    /**
     * Clear field and type text.
     */
    public void type(By locator, String text) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.clear();
        element.sendKeys(text);
        log.debug("Typed '{}' into: {}", text, locator);
    }

    /**
     * Type text without clearing the field first.
     */
    public void typeWithoutClear(By locator, String text) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).sendKeys(text);
    }

    /**
     * Clear a text field using keyboard shortcuts (handles React/Angular inputs).
     */
    public void clearField(By locator) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        element.sendKeys(Keys.CONTROL + "a");
        element.sendKeys(Keys.DELETE);
    }

    /**
     * Get visible text of an element.
     */
    public String getText(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText();
    }

    /**
     * Get attribute value of an element.
     */
    public String getAttribute(By locator, String attribute) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator)).getAttribute(attribute);
    }

    /**
     * Get CSS property value of an element.
     */
    public String getCssValue(By locator, String property) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator)).getCssValue(property);
    }

    /**
     * Check if element is visible on the page.
     */
    public boolean isDisplayed(By locator) {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Check if element is enabled.
     */
    public boolean isEnabled(By locator) {
        try {
            return wait.until(ExpectedConditions.presenceOfElementLocated(locator)).isEnabled();
        } catch (TimeoutException e) {
            return false;
        }
    }

    /**
     * Check if element is selected (checkbox/radio).
     */
    public boolean isSelected(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator)).isSelected();
    }

    /**
     * Check if element exists in DOM (may or may not be visible).
     */
    public boolean isPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Get count of matching elements.
     */
    public int getElementCount(By locator) {
        return driver.findElements(locator).size();
    }

    /**
     * Get all matching elements.
     */
    public List<WebElement> getElements(By locator) {
        wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(locator));
        return driver.findElements(locator);
    }

    /**
     * Upload a file using file input element.
     */
    public void uploadFile(By locator, String absoluteFilePath) {
        WebElement fileInput = driver.findElement(locator);
        fileInput.sendKeys(absoluteFilePath);
        log.info("File uploaded: {}", absoluteFilePath);
    }

    // ════════════════════════════════════════════════════════════════
    // DROPDOWNS (Select & Non-Select)
    // ════════════════════════════════════════════════════════════════

    /**
     * Select dropdown option by visible text.
     */
    public void selectByText(By locator, String text) {
        Select select = new Select(wait.until(ExpectedConditions.elementToBeClickable(locator)));
        select.selectByVisibleText(text);
        log.debug("Selected by text '{}': {}", text, locator);
    }

    /**
     * Select dropdown option by value attribute.
     */
    public void selectByValue(By locator, String value) {
        Select select = new Select(wait.until(ExpectedConditions.elementToBeClickable(locator)));
        select.selectByValue(value);
        log.debug("Selected by value '{}': {}", value, locator);
    }

    /**
     * Select dropdown option by index (0-based).
     */
    public void selectByIndex(By locator, int index) {
        Select select = new Select(wait.until(ExpectedConditions.elementToBeClickable(locator)));
        select.selectByIndex(index);
        log.debug("Selected by index {}: {}", index, locator);
    }

    /**
     * Get currently selected option text from dropdown.
     */
    public String getSelectedText(By locator) {
        Select select = new Select(wait.until(ExpectedConditions.presenceOfElementLocated(locator)));
        return select.getFirstSelectedOption().getText();
    }

    /**
     * Get all options from a dropdown as text list.
     */
    public List<String> getAllDropdownOptions(By locator) {
        Select select = new Select(wait.until(ExpectedConditions.presenceOfElementLocated(locator)));
        return select.getOptions().stream().map(WebElement::getText).toList();
    }

    /**
     * Deselect all options (for multi-select dropdowns).
     */
    public void deselectAll(By locator) {
        Select select = new Select(wait.until(ExpectedConditions.presenceOfElementLocated(locator)));
        select.deselectAll();
    }

    /**
     * Handle custom/non-select dropdown: click to open, then click option.
     */
    public void selectCustomDropdown(By dropdownToggle, By optionLocator) {
        click(dropdownToggle);
        click(optionLocator);
    }

    /**
     * Handle custom dropdown: click to open, then select by text from list.
     */
    public void selectCustomDropdownByText(By dropdownToggle, By optionsList, String text) {
        click(dropdownToggle);
        List<WebElement> options = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(optionsList));
        options.stream()
                .filter(opt -> opt.getText().trim().equals(text))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Option not found: " + text))
                .click();
    }

    // ════════════════════════════════════════════════════════════════
    // ACTIONS (Mouse & Keyboard)
    // ════════════════════════════════════════════════════════════════

    /**
     * Hover over an element.
     */
    public void hover(By locator) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        actions.moveToElement(element).perform();
        log.debug("Hovered: {}", locator);
    }

    /**
     * Double-click on an element.
     */
    public void doubleClick(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        actions.doubleClick(element).perform();
        log.debug("Double-clicked: {}", locator);
    }

    /**
     * Right-click (context click) on an element.
     */
    public void rightClick(By locator) {
        WebElement element = wait.until(ExpectedConditions.elementToBeClickable(locator));
        actions.contextClick(element).perform();
        log.debug("Right-clicked: {}", locator);
    }

    /**
     * Drag element from source to target.
     */
    public void dragAndDrop(By source, By target) {
        WebElement src = wait.until(ExpectedConditions.visibilityOfElementLocated(source));
        WebElement tgt = wait.until(ExpectedConditions.visibilityOfElementLocated(target));
        actions.dragAndDrop(src, tgt).perform();
        log.debug("Dragged {} to {}", source, target);
    }

    /**
     * Drag element by offset pixels.
     */
    public void dragAndDropByOffset(By locator, int xOffset, int yOffset) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        actions.dragAndDropBy(element, xOffset, yOffset).perform();
    }

    /**
     * Click and hold element, move to target, release.
     */
    public void clickHoldAndMove(By source, By target) {
        WebElement src = wait.until(ExpectedConditions.visibilityOfElementLocated(source));
        WebElement tgt = wait.until(ExpectedConditions.visibilityOfElementLocated(target));
        actions.clickAndHold(src).moveToElement(tgt).release().perform();
    }

    /**
     * Scroll down by pixels.
     */
    public void scrollDown(int pixels) {
        js.executeScript("window.scrollBy(0, " + pixels + ");");
    }

    /**
     * Scroll up by pixels.
     */
    public void scrollUp(int pixels) {
        js.executeScript("window.scrollBy(0, -" + pixels + ");");
    }

    /**
     * Scroll to top of page.
     */
    public void scrollToTop() {
        js.executeScript("window.scrollTo(0, 0);");
    }

    /**
     * Scroll to bottom of page.
     */
    public void scrollToBottom() {
        js.executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    /**
     * Scroll element into view.
     */
    public void scrollToElement(By locator) {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
    }

    /**
     * Horizontal scroll to element.
     */
    public void scrollHorizontally(int pixels) {
        js.executeScript("window.scrollBy(" + pixels + ", 0);");
    }

    /**
     * Press a keyboard key (e.g., Keys.ENTER, Keys.TAB).
     */
    public void pressKey(By locator, Keys key) {
        wait.until(ExpectedConditions.presenceOfElementLocated(locator)).sendKeys(key);
    }

    /**
     * Press keyboard key globally (not on a specific element).
     */
    public void pressKeyGlobal(Keys key) {
        actions.sendKeys(key).perform();
    }

    /**
     * Press key combination (e.g., CTRL+A, CTRL+C).
     */
    public void pressKeyCombination(Keys modifier, String key) {
        actions.keyDown(modifier).sendKeys(key).keyUp(modifier).perform();
    }

    /**
     * Slider: move by offset.
     */
    public void moveSlider(By sliderLocator, int xOffset) {
        WebElement slider = wait.until(ExpectedConditions.elementToBeClickable(sliderLocator));
        actions.clickAndHold(slider).moveByOffset(xOffset, 0).release().perform();
    }

    // ════════════════════════════════════════════════════════════════
    // WINDOWS & TABS
    // ════════════════════════════════════════════════════════════════

    /**
     * Switch to a new window/tab (the one that just opened).
     */
    public void switchToNewWindow() {
        String currentHandle = driver.getWindowHandle();
        Set<String> allHandles = driver.getWindowHandles();
        for (String handle : allHandles) {
            if (!handle.equals(currentHandle)) {
                driver.switchTo().window(handle);
                log.debug("Switched to new window: {}", handle);
                return;
            }
        }
    }

    /**
     * Switch to window by index (0-based).
     */
    public void switchToWindowByIndex(int index) {
        List<String> handles = new ArrayList<>(driver.getWindowHandles());
        if (index < handles.size()) {
            driver.switchTo().window(handles.get(index));
            log.debug("Switched to window index: {}", index);
        } else {
            throw new IndexOutOfBoundsException("Window index " + index + " not found. Total: " + handles.size());
        }
    }

    /**
     * Switch to window by title.
     */
    public void switchToWindowByTitle(String title) {
        String currentHandle = driver.getWindowHandle();
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
            if (driver.getTitle().equals(title)) {
                log.debug("Switched to window with title: {}", title);
                return;
            }
        }
        driver.switchTo().window(currentHandle);
        throw new NoSuchWindowException("No window found with title: " + title);
    }

    /**
     * Switch to window by partial URL.
     */
    public void switchToWindowByUrl(String partialUrl) {
        String currentHandle = driver.getWindowHandle();
        for (String handle : driver.getWindowHandles()) {
            driver.switchTo().window(handle);
            if (driver.getCurrentUrl().contains(partialUrl)) {
                log.debug("Switched to window with URL containing: {}", partialUrl);
                return;
            }
        }
        driver.switchTo().window(currentHandle);
        throw new NoSuchWindowException("No window found with URL containing: " + partialUrl);
    }

    /**
     * Close current window and switch back to the first window.
     */
    public void closeCurrentWindowAndSwitch() {
        driver.close();
        List<String> handles = new ArrayList<>(driver.getWindowHandles());
        driver.switchTo().window(handles.get(0));
    }

    /**
     * Open a new tab and switch to it.
     */
    public void openNewTab() {
        driver.switchTo().newWindow(WindowType.TAB);
    }

    /**
     * Open a new window and switch to it.
     */
    public void openNewWindow() {
        driver.switchTo().newWindow(WindowType.WINDOW);
    }

    /**
     * Get total number of open windows/tabs.
     */
    public int getWindowCount() {
        return driver.getWindowHandles().size();
    }

    // ════════════════════════════════════════════════════════════════
    // IFRAMES
    // ════════════════════════════════════════════════════════════════

    /**
     * Switch to iframe by locator.
     */
    public void switchToFrame(By locator) {
        WebElement frame = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        driver.switchTo().frame(frame);
        log.debug("Switched to frame: {}", locator);
    }

    /**
     * Switch to iframe by index.
     */
    public void switchToFrameByIndex(int index) {
        driver.switchTo().frame(index);
        log.debug("Switched to frame index: {}", index);
    }

    /**
     * Switch to iframe by name or ID.
     */
    public void switchToFrameByNameOrId(String nameOrId) {
        driver.switchTo().frame(nameOrId);
        log.debug("Switched to frame: {}", nameOrId);
    }

    /**
     * Switch back to parent frame (one level up).
     */
    public void switchToParentFrame() {
        driver.switchTo().parentFrame();
    }

    /**
     * Switch back to main/default content (out of all frames).
     */
    public void switchToDefaultContent() {
        driver.switchTo().defaultContent();
    }

    /**
     * Perform action inside iframe, then auto-switch back.
     */
    public void doInsideFrame(By frameLocator, Runnable action) {
        switchToFrame(frameLocator);
        try {
            action.run();
        } finally {
            switchToDefaultContent();
        }
    }

    // ════════════════════════════════════════════════════════════════
    // ALERTS
    // ════════════════════════════════════════════════════════════════

    /**
     * Accept (click OK) on an alert.
     */
    public void acceptAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).accept();
        log.debug("Alert accepted");
    }

    /**
     * Dismiss (click Cancel) on an alert.
     */
    public void dismissAlert() {
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();
        log.debug("Alert dismissed");
    }

    /**
     * Get alert text.
     */
    public String getAlertText() {
        return wait.until(ExpectedConditions.alertIsPresent()).getText();
    }

    /**
     * Type text into a prompt alert and accept.
     */
    public void typeInAlert(String text) {
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        alert.sendKeys(text);
        alert.accept();
        log.debug("Typed '{}' in alert and accepted", text);
    }

    /**
     * Check if alert is present.
     */
    public boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (NoAlertPresentException e) {
            return false;
        }
    }

    // ════════════════════════════════════════════════════════════════
    // WAITS
    // ════════════════════════════════════════════════════════════════

    /**
     * Wait until element is visible.
     */
    public WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Wait until element is clickable.
     */
    public WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Wait until element disappears.
     */
    public boolean waitForInvisible(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Wait until element contains specific text.
     */
    public void waitForTextPresent(By locator, String text) {
        wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    /**
     * Wait until URL contains specific text.
     */
    public void waitForUrlContains(String urlPart) {
        wait.until(ExpectedConditions.urlContains(urlPart));
    }

    /**
     * Wait until page title contains text.
     */
    public void waitForTitleContains(String titlePart) {
        wait.until(ExpectedConditions.titleContains(titlePart));
    }

    /**
     * Wait with custom timeout (overrides default).
     */
    public WebElement waitForVisible(By locator, int timeoutSeconds) {
        WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return customWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Wait for a specific number of elements to be present.
     */
    public void waitForElementCount(By locator, int count) {
        wait.until(ExpectedConditions.numberOfElementsToBe(locator, count));
    }

    /**
     * Wait for page to fully load (document.readyState = complete).
     */
    public void waitForPageLoad() {
        wait.until(d -> js.executeScript("return document.readyState").equals("complete"));
    }

    /**
     * Wait for AJAX calls to complete (jQuery).
     */
    public void waitForAjax() {
        wait.until(d -> (Boolean) js.executeScript("return jQuery.active == 0"));
    }

    // ════════════════════════════════════════════════════════════════
    // JAVASCRIPT EXECUTOR
    // ════════════════════════════════════════════════════════════════

    /**
     * Execute JavaScript and return result.
     */
    public Object executeJs(String script, Object... args) {
        return js.executeScript(script, args);
    }

    /**
     * Highlight an element (for debugging/demo).
     */
    public void highlightElement(By locator) {
        WebElement element = driver.findElement(locator);
        js.executeScript("arguments[0].style.border='3px solid red'", element);
    }

    /**
     * Remove element's readonly attribute.
     */
    public void removeReadonly(By locator) {
        WebElement element = driver.findElement(locator);
        js.executeScript("arguments[0].removeAttribute('readonly')", element);
    }

    /**
     * Set value directly via JS (bypasses sendKeys issues).
     */
    public void setValueByJs(By locator, String value) {
        WebElement element = driver.findElement(locator);
        js.executeScript("arguments[0].value='" + value + "'", element);
    }

    /**
     * Trigger a change event on an element (after JS value set).
     */
    public void triggerChange(By locator) {
        WebElement element = driver.findElement(locator);
        js.executeScript("arguments[0].dispatchEvent(new Event('change', {bubbles: true}));", element);
    }

    /**
     * Get page's inner height.
     */
    public long getPageHeight() {
        return (long) js.executeScript("return document.body.scrollHeight");
    }

    // ════════════════════════════════════════════════════════════════
    // NAVIGATION
    // ════════════════════════════════════════════════════════════════

    /**
     * Navigate to URL.
     */
    public void navigateTo(String url) {
        driver.get(url);
        log.info("Navigated to: {}", url);
    }

    /**
     * Navigate back.
     */
    public void navigateBack() {
        driver.navigate().back();
    }

    /**
     * Navigate forward.
     */
    public void navigateForward() {
        driver.navigate().forward();
    }

    /**
     * Refresh page.
     */
    public void refresh() {
        driver.navigate().refresh();
    }

    /**
     * Get current page title.
     */
    public String getTitle() {
        return driver.getTitle();
    }

    /**
     * Get current URL.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ════════════════════════════════════════════════════════════════
    // COOKIES
    // ════════════════════════════════════════════════════════════════

    /**
     * Get a cookie by name.
     */
    public Cookie getCookie(String name) {
        return driver.manage().getCookieNamed(name);
    }

    /**
     * Add a cookie.
     */
    public void addCookie(String name, String value) {
        driver.manage().addCookie(new Cookie(name, value));
    }

    /**
     * Delete a specific cookie.
     */
    public void deleteCookie(String name) {
        driver.manage().deleteCookieNamed(name);
    }

    /**
     * Delete all cookies.
     */
    public void deleteAllCookies() {
        driver.manage().deleteAllCookies();
    }

    // ════════════════════════════════════════════════════════════════
    // TABLES
    // ════════════════════════════════════════════════════════════════

    /**
     * Get table cell text by row and column index (1-based).
     */
    public String getTableCellText(By tableLocator, int row, int col) {
        String xpath = String.format(".//tr[%d]/td[%d]", row, col);
        WebElement table = wait.until(ExpectedConditions.presenceOfElementLocated(tableLocator));
        return table.findElement(By.xpath(xpath)).getText();
    }

    /**
     * Get all rows from a table body.
     */
    public List<WebElement> getTableRows(By tableLocator) {
        WebElement table = wait.until(ExpectedConditions.presenceOfElementLocated(tableLocator));
        return table.findElements(By.xpath(".//tbody/tr"));
    }

    /**
     * Get row count of a table.
     */
    public int getTableRowCount(By tableLocator) {
        return getTableRows(tableLocator).size();
    }

    // ════════════════════════════════════════════════════════════════
    // SCREENSHOTS
    // ════════════════════════════════════════════════════════════════

    /**
     * Take screenshot as bytes (for attaching to reports).
     */
    public byte[] takeScreenshot() {
        return ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
    }

    /**
     * Take screenshot of specific element.
     */
    public byte[] takeElementScreenshot(By locator) {
        WebElement element = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        return element.getScreenshotAs(OutputType.BYTES);
    }
}

