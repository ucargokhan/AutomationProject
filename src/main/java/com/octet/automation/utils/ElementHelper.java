package com.octet.automation.utils;

import com.octet.automation.config.ConfigReader;
import com.octet.automation.driver.DriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Central helper for all WebElement interactions.
 *
 * <p>All methods accept a locator reference string in the form
 * {@code jsonFile@section.key} and resolve it via {@link LocatorReader}.
 */
public class ElementHelper {

    private static final Logger log = LoggerFactory.getLogger(ElementHelper.class);
    private static final int WAIT_SEC = ConfigReader.getInstance().getExplicitWait();

    private ElementHelper() {}

    // =========================================================================
    // Locator resolution
    // =========================================================================

    /**
     * Resolves the XPath from a reference string and returns a By locator.
     * If the reference does not contain '@', it is treated as a raw XPath.
     */
    public static By byOf(String locatorRef) {
        if (locatorRef.contains("@")) {
            return By.xpath(LocatorReader.resolve(locatorRef));
        }
        return By.xpath(locatorRef);
    }

    // =========================================================================
    // Wait helpers
    // =========================================================================

    public static WebDriverWait getWait() {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(WAIT_SEC));
    }

    public static WebElement waitVisible(String locatorRef) {
        log.debug("waitVisible: {}", locatorRef);
        return getWait().until(ExpectedConditions.visibilityOfElementLocated(byOf(locatorRef)));
    }

    public static WebElement waitClickable(String locatorRef) {
        log.debug("waitClickable: {}", locatorRef);
        return getWait().until(ExpectedConditions.elementToBeClickable(byOf(locatorRef)));
    }

    public static List<WebElement> waitAllVisible(String locatorRef) {
        return getWait().until(ExpectedConditions.visibilityOfAllElementsLocatedBy(byOf(locatorRef)));
    }

    public static boolean waitInvisible(String locatorRef) {
        try {
            return getWait().until(ExpectedConditions.invisibilityOfElementLocated(byOf(locatorRef)));
        } catch (TimeoutException e) {
            return false;
        }
    }

    // =========================================================================
    // Interaction methods
    // =========================================================================

    public static void click(String locatorRef) {
        log.info("click: {}", locatorRef);
        waitClickable(locatorRef).click();
    }



    public static void type(String locatorRef, String text) {
        log.info("type into [{}]: '{}'", locatorRef, text);
        WebElement el = waitVisible(locatorRef);
        el.clear();
        el.sendKeys(text);
    }

    public static void typeWithoutClear(String locatorRef, String text) {
        waitVisible(locatorRef).sendKeys(text);
    }

    public static String getText(String locatorRef) {
        return waitVisible(locatorRef).getText().trim();
    }

    public static String getValue(String locatorRef) {
        return waitVisible(locatorRef).getDomAttribute("value");
    }

    public static boolean isDisplayed(String locatorRef) {
        try {
            return DriverManager.getDriver()
                    .findElement(byOf(locatorRef))
                    .isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    public static boolean isPresent(String locatorRef) {
        return !DriverManager.getDriver().findElements(byOf(locatorRef)).isEmpty();
    }

    // =========================================================================
    // Select (dropdown)
    // =========================================================================

    public static void selectByVisibleText(String locatorRef, String text) {
        log.info("selectByVisibleText [{}]: '{}'", locatorRef, text);
        new Select(waitVisible(locatorRef)).selectByVisibleText(text);
    }

    public static void selectByValue(String locatorRef, String value) {
        log.info("selectByValue [{}]: '{}'", locatorRef, value);
        new Select(waitVisible(locatorRef)).selectByValue(value);
    }

    public static void selectByIndex(String locatorRef, int index) {
        new Select(waitVisible(locatorRef)).selectByIndex(index);
    }

    // =========================================================================
    // Checkbox
    // =========================================================================

    public static void check(String locatorRef) {
        WebElement el = waitClickable(locatorRef);
        if (!el.isSelected()) {
            el.click();
            log.info("Checked: {}", locatorRef);
        }
    }

    public static void uncheck(String locatorRef) {
        WebElement el = waitClickable(locatorRef);
        if (el.isSelected()) {
            el.click();
            log.info("Unchecked: {}", locatorRef);
        }
    }

    // =========================================================================
    // JavaScript helpers
    // =========================================================================

    public static void jsClick(String locatorRef) {
        WebElement el = waitVisible(locatorRef);
        ((JavascriptExecutor) DriverManager.getDriver()).executeScript("arguments[0].click();", el);
        log.info("jsClick: {}", locatorRef);
    }

    public static void jsSetValue(String locatorRef, String value) {
        WebElement el = waitVisible(locatorRef);
        ((JavascriptExecutor) DriverManager.getDriver())
                .executeScript("arguments[0].value=arguments[1];", el, value);
    }

    public static void scrollIntoView(String locatorRef) {
        WebElement el = waitVisible(locatorRef);
        ((JavascriptExecutor) DriverManager.getDriver())
                .executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    public static void scrollIntoView(WebElement el) {
        ((JavascriptExecutor) DriverManager.getDriver())
                .executeScript("arguments[0].scrollIntoView({block:'center'});", el);
    }

    public static void setReactInputValue(String locatorRef, String value) {
        WebElement el = waitVisible(locatorRef);
        JavascriptExecutor js = (JavascriptExecutor) DriverManager.getDriver();

        // Önce field'ı temizle
        js.executeScript(
                "var nativeInputValueSetter = Object.getOwnPropertyDescriptor(" +
                        "window.HTMLInputElement.prototype, 'value').set;" +
                        "nativeInputValueSetter.call(arguments[0], arguments[1]);" +
                        "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                        "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                el, value
        );
    }

    // =========================================================================
    // Frame helpers
    // =========================================================================

    public static void switchToFrame(String locatorRef) {
        WebElement frame = getWait().until(
                ExpectedConditions.presenceOfElementLocated(byOf(locatorRef)));
        DriverManager.getDriver().switchTo().frame(frame);
    }

    public static void switchToDefaultContent() {
        DriverManager.getDriver().switchTo().defaultContent();
    }

    // =========================================================================
    // List helpers
    // =========================================================================

    public static List<WebElement> findAll(String locatorRef) {
        return DriverManager.getDriver().findElements(byOf(locatorRef));
    }

    public static int countElements(String locatorRef) {
        return findAll(locatorRef).size();
    }

    // =========================================================================
    // Wait for page load
    // =========================================================================

    public static void waitForPageLoad() {
        getWait().until(driver ->
                ((JavascriptExecutor) driver)
                        .executeScript("return document.readyState").equals("complete"));
    }

    public static void waitForLoaderToDisappear(String loaderRef) {
        try {
            waitInvisible(loaderRef);
        } catch (Exception ignored) {
            // loader may not be present
        }
    }

    // =========================================================================
    // Screenshot
    // =========================================================================

    public static byte[] takeScreenshot() {
        return ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
    }

    // =========================================================================
    // Utility
    // =========================================================================

    /** Sleeps for the given milliseconds (use sparingly). */
    public static void sleep(long millis) {
        try { Thread.sleep(millis); } catch (InterruptedException ignored) {}
    }

    /** Formats an XPath template with arguments (replaces %s placeholders). */
    public static String format(String xpathTemplate, Object... args) {
        return String.format(xpathTemplate, args);
    }
}
