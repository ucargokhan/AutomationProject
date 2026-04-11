package com.octet.automation.steps;

import com.octet.automation.driver.DriverManager;
import com.octet.automation.utils.ElementHelper;
import com.octet.automation.utils.ScenarioContext;
import io.cucumber.java.en.And;
import org.assertj.core.api.Assertions;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Genel amaçlı, tüm senaryolarda ortak kullanılacak step tanımları.
 *
 * Locator referans formatı : locators@bolum.elementAdi
 * Context kayıt/okuma      : context kaydet / context oku sözdizimi ile
 *
 * Tüm step'ler And keywordü ile çağrılır.
 */
public class CommonSteps {

    private static final Logger log = LoggerFactory.getLogger(CommonSteps.class);
    private final ScenarioContext ctx;

    public CommonSteps(ScenarioContext ctx) {
        this.ctx = ctx;
    }

    // =========================================================================
    // Navigasyon
    // =========================================================================

    @And("{string} adresine gidilir")
    public void adreseGidilir(String url) {
        log.info("Navigate to: {}", url);
        DriverManager.getDriver().get(url);
        ElementHelper.waitForPageLoad();
    }

    // =========================================================================
    // Tıklama
    // =========================================================================

    @And("{string} elementine tıklanır")
    public void elementeTiklanir(String locatorRef) {
        log.info("Click: {}", locatorRef);
        ElementHelper.click(locatorRef);
    }

    @And("{string} listesindeki {string} indeksli elementlere tıklanır")
    public void tekCiftIndeksliElementlereTiklanir(String locatorRef, String parity) {
        log.info("Clicking '{}' indexed elements of: {}", parity, locatorRef);

        List<WebElement> elements = ElementHelper.findAll(locatorRef);
        log.info("Total elements found: {}", elements.size());

        Assertions.assertThat(parity)
                .as("Geçerli değerler: 'tek' veya 'cift'")
                .isIn("tek", "cift");

        int startIndex = parity.equals("tek") ? 0 : 1;

        for (int i = startIndex; i < elements.size(); i += 2) {
            WebElement element = elements.get(i);
            log.info("Clicking element at index {} ({}. eleman)", i, i + 1);
            try {
                ElementHelper.scrollIntoView(element);
                element.click();
            } catch (Exception e) {
                log.warn("Normal click failed at index {}, trying JS click: {}", i, e.getMessage());
                ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                        .executeScript("arguments[0].click();", element);
            }
        }

        log.info("Finished clicking '{}' indexed elements", parity);
    }

    @And("{string} elementlerine {int} den başlayarak artan değerler yazılır")
    public void artanDegerlerYazilir(String locatorRef, int startValue) {
        List<WebElement> inputs = ElementHelper.findAll(locatorRef);
        log.info("Found {} inputs, writing incremental values starting from {}", inputs.size(), startValue);

        for (int i = 0; i < inputs.size(); i++) {
            String value = String.valueOf(startValue + i);
            try {
                WebElement input = inputs.get(i);
                ElementHelper.scrollIntoView(input);
                input.click();
                input.clear();
                input.sendKeys(value);
                log.debug("Input[{}] → '{}'", i, value);
            } catch (Exception e) {
                log.warn("Failed at input[{}], trying JS: {}", i, e.getMessage());
                ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                        .executeScript("arguments[0].value=arguments[1];",
                                inputs.get(i), value);
            }
        }

        log.info("Done. Filled {} inputs starting from {}", inputs.size(), startValue);
    }

    @And("{string} hücrelerinde context'teki {string} değerini içeren satırda {string} butonuna tıklanır")
    public void contextDegeriIleEslenenSatirdaTikla(String cellLocatorRef, String contextKey, String buttonLocatorRef) {
        String searchValue = ctx.getString(contextKey);
        log.info("Searching for '{}' in cells: {}", searchValue, cellLocatorRef);

        List<WebElement> cells = ElementHelper.findAll(cellLocatorRef);

        WebElement matchedRow = cells.stream()
                .filter(cell -> cell.getText().trim().equals(searchValue))
                .findFirst()
                .orElseThrow(() -> new RuntimeException(
                        "'" + searchValue + "' değerine sahip satır bulunamadı. " +
                                "Aranan locator: " + cellLocatorRef));

        log.info("Row found with text: '{}'", matchedRow.getText());

        // Eşleşen cell'in parent tr'sini al
        WebElement row = matchedRow.findElement(org.openqa.selenium.By.xpath("./ancestor::tr[1]"));

        // Row içindeki butonu bul ve tıkla
        String buttonXpath = ElementHelper.byOf(buttonLocatorRef).toString()
                .replace("By.xpath: ", "");
        WebElement button = row.findElement(org.openqa.selenium.By.xpath(buttonXpath));

        ElementHelper.scrollIntoView(button);
        button.click();
        log.info("Clicked action button in matched row");
    }

    @And("{string} elementine {string} prefix ile timestamp'li değer yazılır")
    public void timestampliDegerYazilir(String locatorRef, String prefix) {
        String value = prefix + System.currentTimeMillis();
        log.info("Type timestamped value '{}' into: {}", value, locatorRef);
        ElementHelper.type(locatorRef, value);
        ctx.set(prefix + "_last", value);
    }

    @And("{string} elementine JavaScript ile tıklanır")
    public void elementeJsTiklanir(String locatorRef) {
        log.info("JS click: {}", locatorRef);
        ElementHelper.jsClick(locatorRef);
    }

    @And("{string} elementinin üzerine gelinir")
    public void elementinUzerineGelinir(String locatorRef) {
        log.info("Hover on: {}", locatorRef);
        new org.openqa.selenium.interactions.Actions(DriverManager.getDriver())
                .moveToElement(ElementHelper.waitVisible(locatorRef))
                .perform();
    }

    // =========================================================================
    // Metin girişi
    // =========================================================================

    @And("{string} elementine {string} yazılır")
    public void elementeYazilir(String locatorRef, String text) {
        log.info("Type '{}' into: {}", text, locatorRef);
        ElementHelper.type(locatorRef, text);
    }

    @And("{string} elementine context'teki {string} değeri yazılır")
    public void elementeContextDegeriYazilir(String locatorRef, String contextKey) {
        String value = ctx.getString(contextKey);
        log.info("Type context['{}']='{}' into: {}", contextKey, value, locatorRef);
        ElementHelper.type(locatorRef, value);
    }

    @And("{string} elementinin değeri temizlenir gelismis")
    public void elementDegeriTemizlenirGelismis(String locatorRef) {
        log.info("Smart clear: {}", locatorRef);

        WebElement element = ElementHelper.waitVisible(locatorRef);

        try {
            element.clear();
            log.debug("Cleared using .clear()");
        } catch (Exception e) {
            log.warn("Clear failed, fallback to select-all + delete: {}", e.getMessage());
        }

        // Her durumda garanti temizlik (React vs. için)
        String os = System.getProperty("os.name").toLowerCase();
        org.openqa.selenium.Keys modifier =
                os.contains("mac") ? org.openqa.selenium.Keys.COMMAND : org.openqa.selenium.Keys.CONTROL;

        try {
            element.click();
            element.sendKeys(org.openqa.selenium.Keys.chord(modifier, "a"));
            element.sendKeys(org.openqa.selenium.Keys.DELETE);
            log.debug("Cleared using select-all + delete");
        } catch (Exception e) {
            log.warn("Keyboard clear failed, fallback to JS: {}", e.getMessage());

            ((org.openqa.selenium.JavascriptExecutor) DriverManager.getDriver())
                    .executeScript("arguments[0].value='';", element);
        }
    }

    @And("{string} elementinin değeri temizlenir")
    public void elementDegeriTemizlenir(String locatorRef) {
        log.info("Clear: {}", locatorRef);
        ElementHelper.waitVisible(locatorRef).clear();
    }

    // =========================================================================
    // Dropdown / Select
    // =========================================================================

    @And("{string} dropdownından {string} seçilir")
    public void dropdowndanSecilir(String locatorRef, String visibleText) {
        log.info("Select '{}' from: {}", visibleText, locatorRef);
        ElementHelper.selectByVisibleText(locatorRef, visibleText);
    }

    @And("{string} dropdownından {int}. index seçilir")
    public void dropdowndanIndexSecilir(String locatorRef, int index) {
        log.info("Select index {} from: {}", index, locatorRef);
        ElementHelper.selectByIndex(locatorRef, index);
    }

    @And("{string} dropdownından context'teki {string} değeri seçilir")
    public void dropdowndanContextDegeriSecilir(String locatorRef, String contextKey) {
        String value = ctx.getString(contextKey);
        log.info("Select context['{}']='{}' from: {}", contextKey, value, locatorRef);
        ElementHelper.selectByVisibleText(locatorRef, value);
    }

    // =========================================================================
    // Checkbox
    // =========================================================================

    @And("{string} checkbox işaretlenir")
    public void checkboxIsaretlenir(String locatorRef) {
        log.info("Check: {}", locatorRef);
        ElementHelper.check(locatorRef);
    }

    @And("{string} checkbox işareti kaldırılır")
    public void checkboxIsaretiKaldirilir(String locatorRef) {
        log.info("Uncheck: {}", locatorRef);
        ElementHelper.uncheck(locatorRef);
    }

    // =========================================================================
    // Bekleme
    // =========================================================================

    @And("{string} elementi görünür olana kadar beklenir")
    public void elementGorunurOlanaKadarBeklenir(String locatorRef) {
        log.info("Wait visible: {}", locatorRef);
        ElementHelper.waitVisible(locatorRef);
    }

    @And("{string} elementi kaybolana kadar beklenir")
    public void elementKaybolanaKadarBeklenir(String locatorRef) {
        log.info("Wait invisible: {}", locatorRef);
        ElementHelper.waitInvisible(locatorRef);
    }

    @And("{string} elementi tıklanabilir olana kadar beklenir")
    public void elementTiklanabilirOlanaKadarBeklenir(String locatorRef) {
        log.info("Wait clickable: {}", locatorRef);
        ElementHelper.waitClickable(locatorRef);
    }

    @And("sayfa yüklenmesi beklenir")
    public void sayfaYuklenmesiBeklenir() {
        ElementHelper.waitForPageLoad();
    }

    @And("{int} milisaniye beklenir")
    public void milisaniyeBeklenir(int ms) {
        log.info("Sleep {}ms", ms);
        ElementHelper.sleep(ms);
    }

    // =========================================================================
    // Doğrulama
    // =========================================================================

    @And("{string} elementinin sayfada görünür olduğu doğrulanır")
    public void elementGorunurOlduguDogrulanir(String locatorRef) {
        log.info("Assert visible: {}", locatorRef);
        Assertions.assertThat(ElementHelper.isDisplayed(locatorRef))
                .as("Element görünür olmalı: " + locatorRef)
                .isTrue();
    }

    @And("{string} elementinin sayfada görünür olmadığı doğrulanır")
    public void elementGorunurOlmadigiDogrulanir(String locatorRef) {
        log.info("Assert not visible: {}", locatorRef);
        Assertions.assertThat(ElementHelper.isDisplayed(locatorRef))
                .as("Element görünür olmamalı: " + locatorRef)
                .isFalse();
    }

    @And("{string} elementinin metni {string} olduğu doğrulanır")
    public void elementMetniDogrulanir(String locatorRef, String expectedText) {
        String actual = ElementHelper.getText(locatorRef);
        log.info("Assert text - expected: '{}' actual: '{}'", expectedText, actual);
        Assertions.assertThat(actual)
                .as("Element metni doğrulanır: " + locatorRef)
                .isEqualTo(expectedText);
    }

    @And("{string} elementinin metni {string} içerdiği doğrulanır")
    public void elementMetniIcerdigiDogrulanir(String locatorRef, String expectedText) {
        String actual = ElementHelper.getText(locatorRef);
        log.info("Assert contains - expected: '{}' actual: '{}'", expectedText, actual);
        Assertions.assertThat(actual)
                .as("Element metni içermeli: " + locatorRef)
                .contains(expectedText);
    }

    @And("{string} elementinin değeri {string} olduğu doğrulanır")
    public void elementDegeriDogrulanir(String locatorRef, String expectedValue) {
        String actual = ElementHelper.getValue(locatorRef);
        log.info("Assert value - expected: '{}' actual: '{}'", expectedValue, actual);
        Assertions.assertThat(actual)
                .as("Element değeri doğrulanır: " + locatorRef)
                .isEqualTo(expectedValue);
    }

    @And("{string} elementinin context'teki {string} değerini içerdiği doğrulanır")
    public void elementContextDegeriniIcerdigiDogrulanir(String locatorRef, String contextKey) {
        String expected = ctx.getString(contextKey);
        String actual   = ElementHelper.getText(locatorRef);
        log.info("Assert element contains context['{}']='{}' | actual: '{}'", contextKey, expected, actual);
        Assertions.assertThat(actual)
                .as("Element context değerini içermeli: " + locatorRef)
                .contains(expected);
    }

    @And("sayfa URL'i {string} içerdiği doğrulanır")
    public void sayfaUrlDogrulanir(String expectedUrlPart) {
        String currentUrl = DriverManager.getDriver().getCurrentUrl();
        log.info("Assert URL contains '{}' | current: '{}'", expectedUrlPart, currentUrl);
        Assertions.assertThat(currentUrl)
                .as("URL içermeli: " + expectedUrlPart)
                .contains(expectedUrlPart);
    }

    // =========================================================================
    // Context (senaryo içi veri paylaşımı)
    // =========================================================================

    @And("{string} elementinin metni {string} olarak context'e kaydedilir")
    public void elementMetniContexteKaydedilir(String locatorRef, String contextKey) {
        String text = ElementHelper.getText(locatorRef);
        ctx.set(contextKey, text);
        log.info("Saved to context['{}'] = '{}'", contextKey, text);
    }

    @And("{string} elementinin değeri {string} olarak context'e kaydedilir")
    public void elementDegeriContexteKaydedilir(String locatorRef, String contextKey) {
        String value = ElementHelper.getValue(locatorRef);
        ctx.set(contextKey, value);
        log.info("Saved to context['{}'] = '{}'", contextKey, value);
    }

    @And("{string} elementine config'deki {string} değeri yazılır")
    public void elementeConfigDegeriYazilir(String locatorRef, String configKey) {
        String value = com.octet.automation.config.ConfigReader.getInstance().get(configKey);
        log.info("Type config['{}']='{}' into: {}", configKey, value, locatorRef);
        ElementHelper.type(locatorRef, value);
    }

    @And("{string} elementlerine config'deki {string} kodu karakter karakter yazılır")
    public void configKoduKarakterKarakterYazilir(String locatorRef, String configKey) {
        String code = com.octet.automation.config.ConfigReader.getInstance().get(configKey);
        log.info("Typing OTP from config['{}']='{}' char by char into: {}", configKey, code, locatorRef);
        karakterKarakterYazilir(locatorRef, code);
    }

    @And("{string} değeri {string} olarak context'e kaydedilir")
    public void sabitDegerContexteKaydedilir(String value, String contextKey) {
        ctx.set(contextKey, value);
        log.info("Saved to context['{}'] = '{}'", contextKey, value);
    }

    // =========================================================================
    // Scroll
    // =========================================================================

    @And("{string} elementine scroll edilir")
    public void elementeScrollEdilir(String locatorRef) {
        log.info("Scroll into view: {}", locatorRef);
        ElementHelper.scrollIntoView(locatorRef);
    }

    @And("{string} elementine yarının tarihi yazılır")
    public void yarinininTarihiYazilir(String locatorRef) {
        String tomorrow = java.time.LocalDate.now()
                .plusDays(1)
                .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        String value = tomorrow + " - 00:00";
        log.info("Type tomorrow date '{}' into: {}", value, locatorRef);
        ElementHelper.setReactInputValue(locatorRef, value);
    }

    // =========================================================================
    // Frame
    // =========================================================================

    @And("{string} frame'ine geçilir")
    public void framineGecilir(String locatorRef) {
        log.info("Switch to frame: {}", locatorRef);
        ElementHelper.switchToFrame(locatorRef);
    }

    @And("ana sayfaya geri dönülür")
    public void anaSayfayaGeriDonulur() {
        log.info("Switch to default content");
        ElementHelper.switchToDefaultContent();
    }

    // =========================================================================
    // Çoklu element
    // =========================================================================

    @And("{string} elementlerinin sayısının {int} olduğu doğrulanır")
    public void elementSayisiDogrulanir(String locatorRef, int expectedCount) {
        int actual = ElementHelper.countElements(locatorRef);
        log.info("Assert count - expected: {} actual: {}", expectedCount, actual);
        Assertions.assertThat(actual)
                .as("Element sayısı doğrulanır: " + locatorRef)
                .isEqualTo(expectedCount);
    }

    @And("{string} elementlerinden {int}. elementine tıklanır")
    public void listedekiNinciElementeTiklanir(String locatorRef, int index) {
        log.info("Click {}. element of: {}", index, locatorRef);
        List<WebElement> elements = ElementHelper.findAll(locatorRef);
        Assertions.assertThat(elements.size())
                .as("En az " + index + " element olmalı: " + locatorRef)
                .isGreaterThanOrEqualTo(index);
        elements.get(index - 1).click();
    }

    // =========================================================================
    // OTP / Çok haneli kod girişi
    // =========================================================================

    /**
     * Her karakteri ayrı bir input'a yazar.
     * Kullanım senaryosu: her biri maxlength="1" olan 6 ayrı input alanı.
     *
     * locatorRef: tüm input'ları döndüren XPath (data-index sırasına göre sıralı gelmelidir)
     * code      : yazılacak tam kod string'i, ör. "123456"
     *
     * Örnek:
     *   And "locators@login.smsCodeInputs" elementlerine "123456" kodu karakter karakter yazılır
     */
    @And("{string} elementlerine {string} kodu karakter karakter yazılır")
    public void karakterKarakterYazilir(String locatorRef, String code) {
        log.info("Typing OTP '{}' char by char into: {}", code, locatorRef);

        List<WebElement> inputs = ElementHelper.findAll(locatorRef);

        Assertions.assertThat(inputs.size())
                .as("OTP input sayısı kod uzunluğuna eşit olmalı. Beklenen: "
                        + code.length() + " Bulunan: " + inputs.size())
                .isGreaterThanOrEqualTo(code.length());

        for (int i = 0; i < code.length(); i++) {
            WebElement input = inputs.get(i);
            input.click();
            input.clear();
            input.sendKeys(String.valueOf(code.charAt(i)));
            log.debug("Typed '{}' into input[{}]", code.charAt(i), i);
        }
    }

    @And("{string} olarak 8 haneli sayısal değer üretilip context'e kaydedilir")
    public void sekizHaneliSayisalDegerUretilir(String contextKey) {
        String value = String.valueOf(
                java.util.concurrent.ThreadLocalRandom.current()
                        .nextInt(10000000, 100000000) // 8 haneli garanti
        );

        ctx.set(contextKey, value);
        log.info("Generated 8-digit value '{}' and saved to context['{}']", value, contextKey);
    }
}
