# Octet Test Automation

Java · Selenium · Cucumber · JUnit 4 · Bonigarcia WebDriverManager

---

## Proje Yapısı

```
octet-automation/
├── pom.xml
└── src/
    ├── main/java/com/octet/automation/
    │   ├── config/ConfigReader.java          → config.properties okuyucu (singleton)
    │   ├── driver/DriverManager.java         → Bonigarcia, thread-safe WebDriver
    │   └── utils/
    │       ├── ElementHelper.java            → Tüm Selenium aksiyonları
    │       ├── LocatorReader.java            → locators.json XPath çözümleyici
    │       ├── ScenarioContext.java          → Step'ler arası paylaşılan veri
    │       └── DateHelper.java
    └── test/
        ├── java/com/octet/automation/
        │   ├── runners/
        │   │   ├── SingleTestRunner.java     → -Dtag ile TEK senaryo koşar
        │   │   └── RegressionRunner.java     → TÜM senaryoları koşar
        │   └── steps/
        │       ├── Hooks.java
        │       ├── LoginSteps.java
        │       ├── BankDefinitionSteps.java
        │       ├── PosDefinitionSteps.java
        │       ├── CommissionSteps.java
        │       ├── TestTransactionSteps.java
        │       └── TransactionReportSteps.java
        └── resources/
            ├── config/config.properties
            ├── features/
            │   └── RegressionTestSuite.feature
            ├── locators/
            │   └── locators.json             ← XPath'leri siz doldurursunuz
            └── logback.xml
```

---

## Runner Kullanımı

### SingleTestRunner — Tek Senaryo

```bash
mvn test -Dtest=SingleTestRunner -Dtag=@TR-001
mvn test -Dtest=SingleTestRunner -Dtag=@TR-005
```

**IntelliJ IDEA:**
Run → Edit Configurations → + → JUnit
- Test class: `com.octet.automation.runners.SingleTestRunner`
- VM options: `-Dtag=@TR-001`

### RegressionRunner — Tüm Regresyon

```bash
mvn test -Dtest=RegressionRunner
```

**IntelliJ IDEA:**
Run → Edit Configurations → + → JUnit
- Test class: `com.octet.automation.runners.RegressionRunner`

---

## Senaryo Tag Kataloğu

| Tag       | Senaryo                                      |
|-----------|----------------------------------------------|
| `@TR-001` | Login ve SMS doğrulama                       |
| `@TR-002` | Banka entegrasyon parametresi ekleme         |
| `@TR-003` | POS tanımlama ve kart/taksit konfigürasyonu  |
| `@TR-004` | Komisyon tanımlama                           |
| `@TR-005` | 3D Secure test ödemesi                       |
| `@TR-006` | İşlem raporu filtreleme ve doğrulama         |
| `@TR-007` | Uçtan uca tam akış                           |

---

## Locator Sistemi

```java
ElementHelper.click("locators@login.loginButton");
ElementHelper.type("locators@posDefinition.bankSelectDropdown", "QNB Finansbank");
```

`locators/locators.json` içindeki boş değerleri uygulamanın gerçek XPath'leriyle doldurun.

---

## Config

`src/test/resources/config/config.properties`:

```properties
browser=chrome
headless=false
app.url=https://testotomasyon.octet.com.tr/giris
app.username=virkiyokku@gufum.com
app.password=Otomasyon123.
app.sms.code=123456
```

---

## Raporlar

| Dosya                                             | Runner           |
|---------------------------------------------------|------------------|
| `target/cucumber-reports/single-test-report.html` | SingleTestRunner |
| `target/cucumber-reports/regression-report.html`  | RegressionRunner |
