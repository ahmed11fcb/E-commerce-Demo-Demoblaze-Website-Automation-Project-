import org.testng.annotations.Test;
import pages.CartPage;
import pages.HomePage;
import pages.LoginPage;
import pages.PlaceOrderPage;
import pages.SignupPage;
import utils.Base;

import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertEqualsNoOrder;
import static org.testng.Assert.assertTrue;

/**
 * End-to-end journeys across several pages (test-cases/demoblaze/e2e.md).
 * In an E2E test the whole journey is the Act: it records a checkpoint value after each stage,
 * and Assert compares them all. Demo store: fake data and the 4111 test card only.
 */
public class EndToEndTests extends Base {
    private final String Password = "Qa_E2e_Pass_1";
    private final String TestCard = "4111 1111 1111 1111";
    private final String SignupSuccessAlert = "Sign up successful.";
    private final String ThankYouTitle = "Thank you for your purchase!";

    /** TC_E2E_001 */
    @Test(description = "TC_E2E_001: new user signs up, logs in, buys one product from each category and logs out")
    public void VerifyThatNewUserCanSignUpBuyProductsFromEveryCategoryAndLogOut() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        String username = "qa_e2e_" + System.nanoTime();
        String customerName = "QA E2E " + System.nanoTime();
        List<String> expectedProducts = List.of("Samsung galaxy s6", "Sony vaio i5", "Apple monitor 24");
        int expectedTotal = 360 + 790 + 400;

        // Act
        homePage.clickOnSignup();
        String signupAlert = signupPage.signupNewUser(username, Password);

        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, Password);
        String welcomeText = homePage.getWelcomeMessageText();

        homePage.addProductFromCategory("Phones", "Samsung galaxy s6");
        homePage.addProductFromCategory("Laptops", "Sony vaio i5");
        homePage.addProductFromCategory("Monitors", "Apple monitor 24");

        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(expectedProducts.size());
        List<String> cartProducts = cartPage.getProductTitlesText();
        int cartTotal = cartPage.totalCartCalculation();

        cartPage.clickOnPlaceOrder();
        String orderModalTotal = placeOrderPage.getTotalText();
        placeOrderPage.fillOrderForm(customerName, "Testland", "Testcity", TestCard, "12", "2027");
        placeOrderPage.clickOnPurchase();
        String confirmationTitle = placeOrderPage.getConfirmationTitleText();
        String confirmationDetails = placeOrderPage.getConfirmationDetailsText();
        placeOrderPage.confirmOrderAndReturnHome();

        homePage.logout();

        // Assert
        assertEquals(signupAlert, SignupSuccessAlert);
        assertEquals(welcomeText, "Welcome " + username);
        assertEqualsNoOrder(cartProducts.toArray(), expectedProducts.toArray());
        assertEquals(cartTotal, expectedTotal);
        assertEquals(orderModalTotal, "Total: " + expectedTotal);
        assertEquals(confirmationTitle, ThankYouTitle);
        assertTrue(confirmationDetails.contains("Amount: " + expectedTotal + " USD"), confirmationDetails);
        assertTrue(confirmationDetails.contains("Card Number: " + TestCard), confirmationDetails);
        assertTrue(confirmationDetails.contains("Name: " + customerName), confirmationDetails);
        assertThat(getPage()).hasURL(url + "index.html");
        assertThat(homePage.getLoginLink()).isVisible();
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }
}
