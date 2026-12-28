import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.HomePage;
import pages.LoginPage;
import pages.PlaceOrderPage;
import pages.ProductPage;
import pages.SignupPage;
import utils.Base;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Place order (test-cases/demoblaze/place-order.md). Demo store: fake data and the 4111 test card only.
 * Every test fills its own fresh guest cart (or a cart of a user it creates).
 */
public class PlaceOrderPageTests extends Base {
    private final String TestCard = "4111 1111 1111 1111";
    private final String FillOutFieldsAlert = "Please fill out Name and Creditcard.";
    private final int PhoneWidth = 390;
    private final int PhoneHeight = 844;
    private final String ThankYouTitle = "Thank you for your purchase!";

    @DataProvider(name = "MissingRequiredFields", parallel = true)
    public Object[][] getMissingRequiredFields() {
        return new Object[][]
                {
                        {"", ""},
                        {"QA Explore", ""},
                        {"", "4111 1111 1111 1111"}
                };
    }

    @DataProvider(name = "InvalidCardNumbers", parallel = true)
    public Object[][] getInvalidCardNumbers() {
        return new Object[][]
                {
                        {"4111"},
                        {"abcd efgh ijkl mnop"}
                };
    }

    @DataProvider(name = "InvalidExpiryDates", parallel = true)
    public Object[][] getInvalidExpiryDates() {
        return new Object[][]
                {
                        {"13", "2027"},
                        {"0", "2027"},
                        {"12", "abcd"},
                        {"01", "2000"}
                };
    }

    @DataProvider(name = "CloseControls", parallel = true)
    public Object[][] getCloseControls() {
        return new Object[][]
                {
                        {"Close button", (Consumer<PlaceOrderPage>) PlaceOrderPage::clickOnClose},
                        {"x icon", (Consumer<PlaceOrderPage>) PlaceOrderPage::clickOnCloseIcon}
                };
    }

    /** TC_ORDER_001 */
    @Test
    public void VerifyThatGuestCanPlaceOrderWithAllFieldsFilled() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "9");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillOrderForm("QA Explore " + System.nanoTime(), "Testland", "Testcity", TestCard, "12", "2027");

        // Act
        placeOrderPage.clickOnPurchase();

        // Assert
        assertThat(placeOrderPage.getConfirmationTitle()).hasText(ThankYouTitle);
        assertThat(placeOrderPage.getOkButton()).isVisible();
    }

    /** TC_ORDER_002 */
    @Test
    public void VerifyThatConfirmationShowsOrderAmountCardNumberAndName() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        String name = "QA Explore " + System.nanoTime();
        productPage.openProduct(url, "9");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName(name);
        placeOrderPage.fillCreditCard(TestCard);

        // Act
        placeOrderPage.clickOnPurchase();
        String confirmationDetails = placeOrderPage.getConfirmationDetailsText();

        // Assert
        assertTrue(Pattern.compile("Id: \\d+").matcher(confirmationDetails).find(), confirmationDetails);
        assertTrue(confirmationDetails.contains("Amount: 790 USD"), confirmationDetails);
        assertTrue(confirmationDetails.contains("Card Number: " + TestCard), confirmationDetails);
        assertTrue(confirmationDetails.contains("Name: " + name), confirmationDetails);
    }

    /** TC_ORDER_003 */
    @Test
    public void VerifyThatCartIsEmptiedAndUserIsRedirectedHomeAfterOk() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "9");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA Explore " + System.nanoTime());
        placeOrderPage.fillCreditCard(TestCard);
        placeOrderPage.purchaseAndWaitForCartRequest();

        // Act
        placeOrderPage.confirmOrderAndReturnHome();
        String urlAfterOk = getPage().url();
        int savedItems = cartPage.openCartAndGetSavedItemCount(url);

        // Assert
        assertEquals(urlAfterOk, url + "index.html");
        assertEquals(savedItems, 0);
    }

    /** TC_ORDER_004 */
    @Test
    public void VerifyThatOrderModalTotalEqualsCartTotal() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "2");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "1");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(2);

        // Act
        cartPage.clickOnPlaceOrder();

        // Assert
        assertThat(placeOrderPage.getTotal()).hasText("Total: 1180");
        assertThat(cartPage.getTotal()).hasText("1180");
    }

    /** TC_ORDER_005 */
    @Test(dataProvider = "MissingRequiredFields")
    public void VerifyThatPurchaseIsRejectedWhenRequiredFieldIsEmpty(String name, String creditCard) {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName(name);
        placeOrderPage.fillCreditCard(creditCard);

        // Act
        String actualAlert = placeOrderPage.purchaseAndGetAlertMessage();

        // Assert
        assertEquals(actualAlert, FillOutFieldsAlert);
        assertThat(placeOrderPage.getModal()).isVisible();
        assertThat(placeOrderPage.getConfirmationTitle()).isHidden();
        assertThat(cartPage.getProductName("Nexus 6")).isVisible();
    }

    /** TC_ORDER_006 */
    @Test
    public void VerifyThatOrderIsPlacedWithOnlyNameAndCreditCardFilled() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA Explore " + System.nanoTime());
        placeOrderPage.fillCreditCard(TestCard);

        // Act
        placeOrderPage.clickOnPurchase();
        String confirmationDetails = placeOrderPage.getConfirmationDetailsText();

        // Assert
        assertThat(placeOrderPage.getConfirmationTitle()).hasText(ThankYouTitle);
        assertTrue(confirmationDetails.contains("Amount: 650 USD"), confirmationDetails);
    }

    /** TC_ORDER_007 - known defect BUG_DEMOBLAZE_002 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_002: whitespace-only Name and Credit card are accepted")
    public void VerifyThatPurchaseIsRejectedWhenNameAndCreditCardContainOnlySpaces() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "2");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("   ");
        placeOrderPage.fillCreditCard("   ");

        // Act
        String actualAlert = placeOrderPage.purchaseAndGetAlertMessageOrNull();

        // Assert
        assertEquals(actualAlert, FillOutFieldsAlert);
        assertThat(placeOrderPage.getConfirmationTitle()).isHidden();
    }

    /** TC_ORDER_008 - known defect BUG_DEMOBLAZE_003 (validation message text is not defined yet) */
    @Test(dataProvider = "InvalidCardNumbers", groups = "knownBug",
            description = "BUG_DEMOBLAZE_003: card number is not validated")
    public void VerifyThatPurchaseIsRejectedForInvalidCardNumber(String creditCard) {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA Explore");
        placeOrderPage.fillCreditCard(creditCard);

        // Act
        String validationAlert = placeOrderPage.purchaseAndGetAlertMessageOrNull();

        // Assert
        assertThat(placeOrderPage.getConfirmationTitle()).isHidden();
        assertNotNull(validationAlert, "The order was confirmed instead of rejected");
    }

    /** TC_ORDER_009 - known defect BUG_DEMOBLAZE_003 (validation message text is not defined yet) */
    @Test(dataProvider = "InvalidExpiryDates", groups = "knownBug",
            description = "BUG_DEMOBLAZE_003: expiry month and year are not validated")
    public void VerifyThatPurchaseIsRejectedForInvalidExpiryMonthOrYear(String month, String year) {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillOrderForm("QA Explore", "", "", TestCard, month, year);

        // Act
        String validationAlert = placeOrderPage.purchaseAndGetAlertMessageOrNull();

        // Assert
        assertThat(placeOrderPage.getConfirmationTitle()).isHidden();
        assertNotNull(validationAlert, "The order was confirmed instead of rejected");
    }

    /** TC_ORDER_010 - known defect BUG_DEMOBLAZE_001 (expected message text is not defined yet) */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_001: order can be placed with an empty cart")
    public void VerifyThatOrderCannotBePlacedWithEmptyCart() {
        // Arrange
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        cartPage.openCart(url);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA Explore");
        placeOrderPage.fillCreditCard(TestCard);

        // Act
        String emptyCartAlert = placeOrderPage.purchaseAndGetAlertMessageOrNull();

        // Assert
        assertThat(placeOrderPage.getConfirmationTitle()).isHidden();
        assertNotNull(emptyCartAlert, "The order was confirmed with an empty cart");
    }

    /** TC_ORDER_011 - known defect BUG_DEMOBLAZE_004 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_004: confirmation date is one month behind")
    public void VerifyThatConfirmationDateEqualsTodaysDate() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        LocalDate today = LocalDate.now();
        String expectedDate = "Date: " + today.getDayOfMonth() + "/" + today.getMonthValue() + "/" + today.getYear();
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA Explore");
        placeOrderPage.fillCreditCard(TestCard);

        // Act
        placeOrderPage.clickOnPurchase();
        String confirmationDetails = placeOrderPage.getConfirmationDetailsText();

        // Assert
        assertTrue(confirmationDetails.contains(expectedDate), "Expected '" + expectedDate + "' in: " + confirmationDetails);
    }

    /** TC_ORDER_012 */
    @Test(dataProvider = "CloseControls")
    public void VerifyThatClosingOrderModalKeepsCartUnchanged(String closeControl, Consumer<PlaceOrderPage> clickOnCloseControl) {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA X");

        // Act
        clickOnCloseControl.accept(placeOrderPage);

        // Assert
        assertThat(placeOrderPage.getModal()).isHidden();
        assertThat(placeOrderPage.getConfirmationTitle()).isHidden();
        assertThat(cartPage.getProductName("Nexus 6")).containsText("650");
        assertThat(cartPage.getTotal()).hasText("650");
    }

    /** TC_ORDER_013 */
    @Test
    public void VerifyThatLoggedInUserCanPlaceOrder() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        String username = "qa_order_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, "Qa12345");
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, "Qa12345");
        productPage.openProduct(url, "11");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        homePage.getWelcomeMessage().waitFor();  // the site needs the username to empty the right cart
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA Order " + username);
        placeOrderPage.fillCreditCard(TestCard);

        // Act
        placeOrderPage.purchaseAndWaitForCartRequest();
        String confirmationDetails = placeOrderPage.getConfirmationDetailsText();
        placeOrderPage.confirmOrderAndReturnHome();
        int savedItems = cartPage.openCartAndGetSavedItemCount(url);

        // Assert
        assertTrue(confirmationDetails.contains("Amount: 700 USD"), confirmationDetails);
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + username);
        assertEquals(savedItems, 0);
    }

    /** TC_ORDER_014 */
    @Test
    public void VerifyThatSpecialCharactersInNameAreDisplayedLiterallyInConfirmation() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        String name = "QA <b>Explore</b> é漢";
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName(name);
        placeOrderPage.fillCreditCard(TestCard);

        // Act
        placeOrderPage.clickOnPurchase();
        String confirmationDetails = placeOrderPage.getConfirmationDetailsText();

        // Assert
        assertTrue(confirmationDetails.contains("Name: " + name), confirmationDetails);
        assertThat(placeOrderPage.getConfirmationDetailsBoldText()).hasCount(0);
    }

    /** TC_ORDER_015 */
    @Test
    public void VerifyThatPlaceOrderModalShowsExpectedFields() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);

        // Act
        cartPage.clickOnPlaceOrder();

        // Assert
        assertThat(placeOrderPage.getModalTitle()).hasText("Place order");
        assertThat(placeOrderPage.getTotal()).hasText("Total: 650");
        assertThat(placeOrderPage.getFieldLabels()).hasText(new String[]{"Name:", "Country:", "City:", "Credit card:", "Month:", "Year:"});
        assertThat(placeOrderPage.getName()).hasValue("");
        assertThat(placeOrderPage.getCountry()).hasValue("");
        assertThat(placeOrderPage.getCity()).hasValue("");
        assertThat(placeOrderPage.getCreditCard()).hasValue("");
        assertThat(placeOrderPage.getMonth()).hasValue("");
        assertThat(placeOrderPage.getYear()).hasValue("");
        assertThat(placeOrderPage.getCloseButton()).isVisible();
        assertThat(placeOrderPage.getPurchaseButton()).isVisible();
    }

    /** TC_ORDER_016 - known defect BUG_DEMOBLAZE_018 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_018: clicking OK quickly leaves the user on the cart page")
    public void VerifyThatClickingOkImmediatelyAfterPurchaseReturnsToHomePage() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "1");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA Explore");
        placeOrderPage.fillCreditCard(TestCard);

        // Act
        placeOrderPage.clickOnPurchase();
        placeOrderPage.clickOnOkBeforeAnimationEnds();

        // Assert
        assertThat(getPage()).hasURL(url + "index.html");
    }

    /** TC_ORDER_017 - known defect BUG_DEMOBLAZE_012 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_012: the Total text is bound to the Name field as a second label")
    public void VerifyThatOrderNameFieldIsLabelledOnlyName() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);

        // Act
        cartPage.clickOnPlaceOrder();

        // Assert
        assertThat(placeOrderPage.getNameLabels()).hasText(new String[]{"Name:"});
    }

    /** TC_ORDER_018 - known defect BUG_DEMOBLAZE_024 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_024: order form fields run off the right edge of a phone screen")
    public void VerifyThatOrderFormFitsOnPhoneSizeScreen() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        getPage().setViewportSize(PhoneWidth, PhoneHeight);
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);

        // Act
        cartPage.clickOnPlaceOrder();
        List<String> controlsCutOff = placeOrderPage.getControlsCutOffIn(placeOrderPage.getModal());

        // Assert
        assertTrue(controlsCutOff.isEmpty(), "Cut off in the order form: " + controlsCutOff);
    }

    /** TC_ORDER_019 - known defect BUG_DEMOBLAZE_028 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_028: the order form keeps its values after it is closed")
    public void VerifyThatOrderFormIsEmptyWhenReopened() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillOrderForm("QA Explore", "Egypt", "Cairo", TestCard, "12", "2027");

        // Act
        placeOrderPage.closeModal();
        cartPage.clickOnPlaceOrder();

        // Assert
        assertThat(placeOrderPage.getModalTitle()).isVisible();
        assertThat(placeOrderPage.getName()).hasValue("");
        assertThat(placeOrderPage.getCountry()).hasValue("");
        assertThat(placeOrderPage.getCity()).hasValue("");
        assertThat(placeOrderPage.getCreditCard()).hasValue("");
        assertThat(placeOrderPage.getMonth()).hasValue("");
        assertThat(placeOrderPage.getYear()).hasValue("");
    }

    /** TC_ORDER_020 - known defect BUG_DEMOBLAZE_029 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_029: bought products stay in the cart if OK is clicked before the site has emptied it")
    public void VerifyThatCartIsEmptiedWhenOkIsClickedBeforeTheCartRequestIsSent() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        productPage.openProduct(url, "9");
        productPage.clickOnAddToCart();
        placeOrderPage.delayCartEmptyingRequest(3_000);
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        cartPage.clickOnPlaceOrder();
        placeOrderPage.fillName("QA Explore");
        placeOrderPage.fillCreditCard(TestCard);

        // Act
        placeOrderPage.clickOnPurchase();
        placeOrderPage.confirmOrderAndReturnHome();
        int savedItems = cartPage.openCartAndGetSavedItemCount(url);

        // Assert
        assertEquals(savedItems, 0);
    }
}
