package com.octet.automation.steps;

import com.octet.automation.config.ConfigReader;
import com.octet.automation.driver.DriverManager;
import com.octet.automation.utils.ElementHelper;
import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Cucumber lifecycle hooks.
 * Before each scenario: creates WebDriver and navigates to app URL.
 * After each scenario: captures screenshot on failure, quits driver.
 */
public class Hooks {

    private static final Logger log = LoggerFactory.getLogger(Hooks.class);

    @Before(order = 0)
    public void setUp(Scenario scenario) {
        log.info("=== STARTING SCENARIO: {} ===", scenario.getName());
        DriverManager.createDriver();
        DriverManager.getDriver().get(ConfigReader.getInstance().getAppUrl());
        log.info("Navigated to: {}", ConfigReader.getInstance().getAppUrl());
    }

    @After(order = 0)
    public void tearDown(Scenario scenario) {
        log.info("=== FINISHED SCENARIO: {} | Status: {} ===",
                scenario.getName(), scenario.getStatus());

        if (scenario.isFailed()) {
            try {
                byte[] screenshot = ElementHelper.takeScreenshot();
                scenario.attach(screenshot, "image/png",
                        "Screenshot - " + scenario.getName());
                log.warn("Screenshot captured for failed scenario: {}", scenario.getName());
            } catch (Exception e) {
                log.warn("Could not capture screenshot: {}", e.getMessage());
            }
        }

        //DriverManager.quitDriver();
    }
}
