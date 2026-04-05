package com.octet.automation.driver;

import com.octet.automation.config.ConfigReader;
import io.github.bonigarcia.wdm.WebDriverManager;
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
 * Thread-safe WebDriver manager using Bonigarcia WebDriverManager.
 * Default browser: Google Chrome.
 */
public class DriverManager {

    private static final Logger log = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> driverHolder = new ThreadLocal<>();
    private static final ConfigReader config = ConfigReader.getInstance();

    private DriverManager() {}

    /**
     * Creates and stores a WebDriver instance for the current thread.
     * Browser type is read from config.properties (default: chrome).
     */
    public static WebDriver createDriver() {
        String browser = config.getBrowser().trim().toLowerCase();
        boolean headless = config.isHeadless();
        WebDriver driver;

        log.info("Initializing browser: '{}' | headless: {}", browser, headless);

        switch (browser) {
            case "firefox" -> {
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions ffOpts = new FirefoxOptions();
                if (headless) ffOpts.addArguments("--headless");
                driver = new FirefoxDriver(ffOpts);
            }
            case "edge" -> {
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOpts = new EdgeOptions();
                if (headless) edgeOpts.addArguments("--headless");
                driver = new EdgeDriver(edgeOpts);
            }
            // Default: Chrome
            default -> {
                WebDriverManager.chromedriver().setup();
                ChromeOptions chromeOpts = new ChromeOptions();
                if (headless) {
                    chromeOpts.addArguments("--headless=new");
                }
                // Mac M4 / ARM optimizations
                chromeOpts.addArguments(
                        "--no-sandbox",
                        "--disable-dev-shm-usage",
                        "--disable-gpu",
                        "--window-size=1920,1080",
                        "--remote-allow-origins=*"
                );
                driver = new ChromeDriver(chromeOpts);
            }
        }

        if (config.getBoolean("browser.maximize", true)) {
            driver.manage().window().maximize();
        }

        driver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(config.getImplicitWait()));
        driver.manage().timeouts().pageLoadTimeout(
                Duration.ofSeconds(config.getInt("page.load.timeout", 30)));

        driverHolder.set(driver);
        log.info("WebDriver created and stored for thread: {}", Thread.currentThread().getName());
        return driver;
    }

    /**
     * Returns the WebDriver for the current thread.
     * Throws if driver has not been created yet.
     */
    public static WebDriver getDriver() {
        WebDriver driver = driverHolder.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver not initialized for thread: " + Thread.currentThread().getName()
                            + ". Call DriverManager.createDriver() first.");
        }
        return driver;
    }

    /**
     * Quits and removes the WebDriver for the current thread.
     */
    public static void quitDriver() {
        WebDriver driver = driverHolder.get();
        if (driver != null) {
            try {
                driver.quit();
                log.info("WebDriver quit for thread: {}", Thread.currentThread().getName());
            } catch (Exception e) {
                log.warn("Error quitting WebDriver: {}", e.getMessage());
            } finally {
                driverHolder.remove();
            }
        }
    }
}
