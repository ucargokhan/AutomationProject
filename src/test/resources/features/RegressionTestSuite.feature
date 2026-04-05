# =============================================================================
# REGRESSION TEST SUITE
# =============================================================================
Feature: Regression Test Suite - Octet Otomasyon

  @TR-001
  Scenario: TR-001 Uctan uca POS tanimlama komisyon odeme ve rapor akisi

    And sayfa yüklenmesi beklenir

    And "locators@login.usernameInput" elementine config'deki "app.username" değeri yazılır
    And "locators@login.passwordInput" elementine config'deki "app.password" değeri yazılır
    And "locators@login.loginButton" elementine tıklanır
    And "locators@login.smsCodeInputs" elementlerine config'deki "app.sms.code" kodu karakter karakter yazılır
    And "locators@login.smsVerifyButton" elementine tıklanır

    And "locators@posDefinition.menuPosManagement" elementine tıklanır
    And "locators@posDefinition.addPosButton" elementine tıklanır
    And "locators@posDefinition.addPosButtonInside" elementine tıklanır
    And "locators@posDefinition.bankSelectDropdown" elementine tıklanır
    And "locators@posDefinition.bankIngDropdown" elementine tıklanır
    And "locators@posDefinition.posNameInput" elementine "POSDENEME" prefix ile timestamp'li değer yazılır
    And "locators@posDefinition.posStatusInput" elementine tıklanır
    And "locators@posDefinition.posStatusActive" elementine tıklanır
    And "locators@posDefinition.posModeDropdown" elementine tıklanır
    And "locators@posDefinition.posModeTestEnv" elementine tıklanır
    And "locators@posDefinition.inputMember1" elementine "1" yazılır
    And "locators@posDefinition.inputMember2" elementine "r" yazılır
    And "locators@posDefinition.inputMember3" elementine "x" yazılır
    And "locators@posDefinition.posTypeDropdown" elementine tıklanır
    And "locators@posDefinition.posTypeStandard" elementine tıklanır
    And "locators@posDefinition.cardTypesDropdown" elementine tıklanır
    And "locators@posDefinition.cardTypesAll" elementine tıklanır
    And "locators@posDefinition.3DTypeDropdown" elementine tıklanır
    And "locators@posDefinition.3DTypeAlwaysNone" elementine tıklanır
    And "locators@posDefinition.scrollToBottomLocator" elementine scroll edilir
    And "locators@posDefinition.instalmentPersonalButtons" listesindeki "tek" indeksli elementlere tıklanır
    And "locators@posDefinition.instalmentCommercialButtons" listesindeki "cift" indeksli elementlere tıklanır
    And "locators@posDefinition.savePosSubmitButton" elementine tıklanır
    And 2000 milisaniye beklenir

    And "locators@commission.posNameCells" hücrelerinde context'teki "POSDENEME_last" değerini içeren satırda "locators@commission.detailButton" butonuna tıklanır
    And "locators@commission.commissionsButton" elementine tıklanır
    And "locators@commission.addCommissionsButton" elementine tıklanır
    And "locators@commission.commissionNameInput" elementine "KOMISYON" prefix ile timestamp'li değer yazılır
    And "locators@commission.commissionDateInput" elementine yarının tarihi yazılır
    And "locators@commission.commissionsToggle" elementine tıklanır
    And 1000 milisaniye beklenir
    And "locators@commission.allRateInputs" elementlerine 0 den başlayarak artan değerler yazılır
    And "locators@commission.saveCommissionsButton" elementine scroll edilir
    And "locators@commission.saveCommissionsButton" elementine tıklanır
    And "locators@commission.isSuccessPopUp" elementinin sayfada görünür olduğu doğrulanır
    And "locators@commission.closeCommissionsScreenIcon" elementine JavaScript ile tıklanır

    And "locators@home.islemlerButton" elementinin üzerine gelinir
    And "locators@home.testIslemleriButton" elementine JavaScript ile tıklanır

    And "locators@testTransaction.addTransactionButton" elementine tıklanır
    And "locators@testTransaction.transactionAmount" elementine "20" yazılır
    And "locators@testTransaction.orderId" elementine "0" prefix ile timestamp'li değer yazılır
    And "locators@testTransaction.orderId" elementinin değeri "orderNumber" olarak context'e kaydedilir
    And "locators@testTransaction.phoneNumber" elementine "5555555555" yazılır
    And "locators@testTransaction.bankaInput" elementine tıklanır
    And "locators@testTransaction.iNGLabel" elementine tıklanır
    And "locators@testTransaction.posSelectInput" elementine tıklanır
    And "locators@testTransaction.examplePosSelect" elementine tıklanır
    And "locators@testTransaction.cardNumberInput" elementine config'deki "app.cardNumber" değeri yazılır
    And "locators@testTransaction.cardHolderInput" elementine "Deneme Test" yazılır
    And "locators@testTransaction.expireDateInput" elementine config'deki "app.expirationDate" değeri yazılır
    And "locators@testTransaction.cvvNumberInput" elementine config'deki "app.cvcNumber" değeri yazılır
    And "locators@testTransaction.placeOrder3DButton" elementine tıklanır
    And "locators@testTransaction.referenceNumberInput" elementine "12" yazılır