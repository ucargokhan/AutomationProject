package com.octet.automation.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * RegressionRunner
 *
 * RegressionTestSuite.feature içindeki TÜM senaryoları koşar.
 * Ekstra tag filtresi yoktur — feature'a eklenen her senaryo otomatik dahil olur.
 *
 * Kullanım (terminal):
 *   mvn test -Dtest=RegressionRunner
 *
 * Kullanım (IntelliJ IDEA):
 *   Run Configuration → JUnit → Test class: RegressionRunner
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/RegressionTestSuite.feature",
        glue     = "com.octet.automation.steps",
        plugin   = {
                "pretty",
                "html:target/cucumber-reports/regression-report.html",
                "json:target/cucumber-reports/regression-report.json"
        },
        monochrome = true
)
public class RegressionRunner {
}
