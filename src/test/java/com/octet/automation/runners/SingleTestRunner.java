package com.octet.automation.runners;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

/**
 * SingleTestRunner
 *
 * RegressionTestSuite.feature içindeki TEK bir senaryoyu koşar.
 * Hangi tag'in çalışacağı -Dtag JVM parametresiyle belirlenir.
 *
 * Kullanım (terminal):
 *   mvn test -Dtest=SingleTestRunner -Dtag=@TR-001
 *   mvn test -Dtest=SingleTestRunner -Dtag=@TR-005
 *
 * Kullanım (IntelliJ IDEA):
 *   Run Configuration → JUnit → Test class: SingleTestRunner
 *   VM options: -Dtag=@TR-001
 *
 * -Dtag verilmezse varsayılan olarak @TR-001 koşar.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/RegressionTestSuite.feature",
        glue     = "com.octet.automation.steps",
        tags     = "@TR-001",   // pom.xml Surefire'dan cucumber.filter.tags ile override edilir
        plugin   = {
                "pretty",
                "html:target/cucumber-reports/single-test-report.html",
                "json:target/cucumber-reports/single-test-report.json"
        },
        monochrome = true
)
public class SingleTestRunner {
}
