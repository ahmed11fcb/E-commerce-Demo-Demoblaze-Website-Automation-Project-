import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.CartPage;
import pages.HomePage;
import pages.LoginPage;
import pages.ProductPage;
import pages.SignupPage;
import utils.Base;

import java.util.List;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNull;
import static org.testng.Assert.assertTrue;

/**
 * Add to cart (test-cases/demoblaze/add-to-cart.md) and Cart (cart.md).
 * Guest carts live in the fresh browser context of each test; logged-in carts use a user created by the test.
 */
public class CartPageTests extends Base {
    private final String TestCard = "4111 1111 1111 1111";
    private final String TestProduct = "Nokia lumia 1520";
    private final String TestProduct2 = "Samsung galaxy s6";
    private final String TestPassword = "Qa12345";

    @DataProvider(name = "CartTotalData", parallel = true)
    public Object[][] getCartTotalData() {
        return new Object[][]
                {
                        {new String[]{"14"}, "230"},
                        {new String[]{"1", "2", "1"}, "1540"},
                        {new String[]{"15", "10"}, "1500"}
                };
    }

    @DataProvider(name = "ProductDetailsData", parallel = true)
    public Object[][] getProductDetailsData() {
        return new Object[][]
                {
                        {"9", "Sony vaio i7", "790"},
                        {"15", "MacBook Pro", "1100"}
                };
    }

    @DataProvider(name = "DirectEntryPages", parallel = true)
    public Object[][] getDirectEntryPages() {
        return new Object[][]
                {
                        {"prod.html?idp_=13"},
                        {"cart.html"}
                };
    }

    /** Original framework test, overlaps TC_ADD_001: the added product's name is shown in the cart. */
    @Test
    public void VerifyThatSameProductsNameIsAdded() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        CartPage cartPage = new CartPage(getPage());
        homePage.addProductToTheCart(TestProduct);

        // Act
        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(1);

        // Assert
        assertThat(cartPage.getProductName(TestProduct)).isVisible();
    }

    /** Original framework test, overlaps TC_ADD_006: the cart price equals the home page price. */
    @Test
    public void VerifyThatSameProductsPriceIsAdded() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        CartPage cartPage = new CartPage(getPage());
        String priceFromHome = homePage.getProductPrice(TestProduct).substring(1);
        homePage.addProductToTheCart(TestProduct);

        // Act
        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(1);
        String priceFromCart = cartPage.getSpecificProductPrice(TestProduct);

        // Assert
        assertEquals(priceFromCart, priceFromHome);
    }

    /** Original framework test, overlaps TC_CART_002: the cart rows add up to the home page prices. */
    @Test
    public void VerifyThatTotalCartIsCalculatedSuccessfully() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        CartPage cartPage = new CartPage(getPage());
        String price1 = homePage.getProductPrice(TestProduct).substring(1);
        String price2 = homePage.getProductPrice(TestProduct2).substring(1);
        int sumFromHome = Integer.parseInt(price1) + Integer.parseInt(price2);
        homePage.addProductToTheCart(TestProduct);
        homePage.clickOnHome();
        homePage.addProductToTheCart(TestProduct2);

        // Act
        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(2);
        int totalFromCart = cartPage.totalCartCalculation();

        // Assert
        assertEquals(totalFromCart, sumFromHome);
    }

    // ---------- Add to cart ----------

    /** TC_ADD_001 */
    @Test
    public void VerifyThatGuestCanAddProductToTheCart() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "3");

        // Act
        productPage.clickOnAddToCart();
        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(1);
        String priceInCart = cartPage.getSpecificProductPrice("Nexus 6");

        // Assert
        assertThat(cartPage.getAllProducts()).hasCount(1);
        assertThat(cartPage.getProductName("Nexus 6")).isVisible();
        assertEquals(priceInCart, "650");
        assertThat(cartPage.getTotal()).hasText("650");
    }

    /** TC_ADD_002 */
    @Test
    public void VerifyThatAddingProductShowsProductAddedAlert() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        productPage.openProduct(url, "1");

        // Act
        String actualAlert = productPage.addToCartAndGetAlertMessage();

        // Assert
        assertEquals(actualAlert, "Product added");
        assertThat(getPage()).hasURL(Pattern.compile("prod\\.html\\?idp_=1#?$"));
    }

    /** TC_ADD_003 */
    @Test
    public void VerifyThatAddingSameProductTwiceCreatesTwoCartRows() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "1");
        productPage.clickOnAddToCart();

        // Act
        productPage.clickOnAddToCart();
        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(2);

        // Assert
        assertThat(cartPage.getProductName("Samsung galaxy s6")).hasCount(2);
        assertThat(cartPage.getTotal()).hasText("720");
    }

    /** TC_ADD_004 */
    @Test
    public void VerifyThatProductsFromDifferentCategoriesCanBeAddedTogether() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "1");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "11");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "14");

        // Act
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(3);
        List<String> titlesInCart = cartPage.getProductTitlesText();

        // Assert
        assertEquals(titlesInCart.size(), 3);
        assertEquals(titlesInCart.stream().sorted().toList(), List.of("ASUS Full HD", "MacBook air", "Samsung galaxy s6"));
        assertThat(cartPage.getTotal()).hasText("1290");
    }

    /** TC_ADD_005 */
    @Test
    public void VerifyThatLoggedInUserCanAddProductToTheirCart() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        String username = "qa_cart_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, TestPassword);
        productPage.openProduct(url, "2");

        // Act
        productPage.clickOnAddToCart();
        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(1);

        // Assert
        assertThat(cartPage.getProductName("Nokia lumia 1520")).isVisible();
        assertThat(cartPage.getTotal()).hasText("820");
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + username);
    }

    /** TC_ADD_006 */
    @Test(dataProvider = "ProductDetailsData")
    public void VerifyThatCartRowShowsSameNameAndPriceAsProductPage(String productId, String expectedName, String expectedPrice) {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, productId);
        productPage.waitForProductDetails();
        String nameFromDetails = productPage.getProductNameText();
        String priceFromDetails = productPage.getProductPrice();

        // Act
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        String priceFromCart = cartPage.getSpecificProductPrice(nameFromDetails);

        // Assert
        assertEquals(nameFromDetails, expectedName);
        assertEquals(priceFromDetails, expectedPrice);
        assertThat(cartPage.getProductName(nameFromDetails)).isVisible();
        assertEquals(priceFromCart, priceFromDetails);
    }

    /** TC_ADD_007 */
    @Test
    public void VerifyThatGuestCartIsKeptSeparateFromUserCart() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        String username = "qa_cart_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();

        // Act
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, TestPassword);
        int userCartItems = cartPage.openCartAndGetSavedItemCount(url);
        homePage.logout();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        List<String> guestCartTitles = cartPage.getProductTitlesText();

        // Assert
        assertEquals(userCartItems, 0);
        assertEquals(guestCartTitles, List.of("Nexus 6"));
    }

    /** TC_ADD_008 - known defect BUG_DEMOBLAZE_016. Read-only on purpose: the shared cart belongs to real visitors. */
    @Test(dataProvider = "DirectEntryPages", groups = "knownBug",
            description = "BUG_DEMOBLAZE_016: guests who enter on a product or cart link share one cart")
    public void VerifyThatGuestEnteringOnProductOrCartLinkGetsTheirOwnCart(String entryPage) {
        // Arrange
        CartPage cartPage = new CartPage(getPage());
        getPage().context().clearCookies();  // Base opened the home page; without its cookies this is a new visitor

        // Act
        getPage().navigate(url + entryPage);
        boolean hasOwnCart = cartPage.hasOwnGuestCartId();

        // Assert
        assertTrue(hasOwnCart, "No guest cart id after opening " + entryPage + " directly: the cart is shared with other visitors");
    }

    /** TC_ADD_009 - known defect BUG_DEMOBLAZE_019 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_019: the add-to-cart alert differs for logged-in users")
    public void VerifyThatLoggedInUserSeesTheSameProductAddedAlertAsGuests() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        String username = "qa_cart_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, TestPassword);
        productPage.openProduct(url, "2");

        // Act
        String actualAlert = productPage.addToCartAndGetAlertMessage();

        // Assert
        assertEquals(actualAlert, "Product added");
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + username);
    }

    /** TC_ADD_010 - known defect BUG_DEMOBLAZE_016. Read-only on purpose: the shared cart belongs to real visitors. */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_016: a guest who opens the cart link directly loads the shared cart")
    public void VerifyThatGuestOpeningCartLinkDirectlyLoadsTheirOwnCart() {
        // Arrange
        CartPage cartPage = new CartPage(getPage());
        getPage().context().clearCookies();  // Base opened the home page; without its cookies this is a new visitor

        // Act
        String cartRequest = cartPage.openCartAndGetCartRequest(url);

        // Assert
        assertTrue(Pattern.compile("user=[^\";]+").matcher(cartRequest).find(), "The cart was requested without a guest id: " + cartRequest);
    }

    // ---------- Cart ----------

    /** TC_CART_001 */
    @Test
    public void VerifyThatCartListsAddedProductsWithTitleAndPrice() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "1");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "2");
        productPage.clickOnAddToCart();

        // Act
        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(2);
        String samsungPrice = cartPage.getSpecificProductPrice("Samsung galaxy s6");
        String nokiaPrice = cartPage.getSpecificProductPrice("Nokia lumia 1520");

        // Assert
        assertThat(cartPage.getAllProducts()).hasCount(2);
        assertEquals(samsungPrice, "360");
        assertEquals(nokiaPrice, "820");
        assertThat(cartPage.getRowImages()).hasCount(2);
        assertThat(cartPage.getRowDeleteLinks()).hasCount(2);
    }

    /** TC_CART_002 */
    @Test(dataProvider = "CartTotalData")
    public void VerifyThatCartTotalEqualsSumOfRowPrices(String[] productIds, String expectedTotal) {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        for (String productId : productIds) {
            productPage.openProduct(url, productId);
            productPage.clickOnAddToCart();
        }

        // Act
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(productIds.length);
        int sumOfRows = cartPage.totalCartCalculation();

        // Assert
        assertThat(cartPage.getTotal()).hasText(expectedTotal);
        assertEquals(String.valueOf(sumOfRows), expectedTotal);
    }

    /** TC_CART_003 */
    @Test
    public void VerifyThatDeletingProductRemovesItsRowAndUpdatesTotal() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "2");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(2);

        // Act
        cartPage.deleteProduct("Nokia lumia 1520");
        cartPage.waitForNumberOfProducts(1);

        // Assert
        assertThat(cartPage.getProductName("Nokia lumia 1520")).hasCount(0);
        assertThat(cartPage.getProductName("Nexus 6")).isVisible();
        assertThat(cartPage.getTotal()).hasText("650");
    }

    /** TC_CART_004 */
    @Test
    public void VerifyThatDeletingOneOfTwoIdenticalProductsRemovesOnlyOneRow() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "1");
        productPage.clickOnAddToCart();
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "2");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(3);

        // Act
        cartPage.deleteProduct("Samsung galaxy s6");
        cartPage.waitForNumberOfProducts(2);

        // Assert
        assertThat(cartPage.getProductName("Samsung galaxy s6")).hasCount(1);
        assertThat(cartPage.getProductName("Nokia lumia 1520")).hasCount(1);
        assertThat(cartPage.getTotal()).hasText("1180");
    }

    /** TC_CART_005 */
    @Test
    public void VerifyThatDeletingTheLastProductEmptiesTheCart() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "14");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);

        // Act
        cartPage.deleteProduct("ASUS Full HD");
        int savedItems = cartPage.openCartAndGetSavedItemCount(url);

        // Assert
        assertEquals(savedItems, 0);
        assertThat(cartPage.getAllProducts()).hasCount(0);
        assertThat(cartPage.getTotal()).isEmpty();
    }

    /** TC_CART_006 */
    @Test
    public void VerifyThatCartContentsPersistAfterReload() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "2");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "1");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(2);

        // Act
        cartPage.reloadCart();
        cartPage.waitForNumberOfProducts(2);

        // Assert
        assertThat(cartPage.getProductName("Nokia lumia 1520")).isVisible();
        assertThat(cartPage.getProductName("Samsung galaxy s6")).isVisible();
        assertThat(cartPage.getTotal()).hasText("1180");
    }

    /** TC_CART_007 - known defect BUG_DEMOBLAZE_015 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_015: empty cart shows a blank Total")
    public void VerifyThatEmptyCartShowsNoRowsAndTotalZero() {
        // Arrange
        CartPage cartPage = new CartPage(getPage());

        // Act
        cartPage.openCart(url);

        // Assert
        assertThat(cartPage.getAllProducts()).hasCount(0);
        assertThat(cartPage.getTotal()).hasText("0");
    }

    /** TC_CART_008 */
    @Test
    public void VerifyThatLoggedInUserCartPersistsAfterLoggingOutAndInAgain() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        String username = "qa_cart_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, TestPassword);
        productPage.openProduct(url, "6");
        productPage.clickOnAddToCart();

        // Act
        homePage.logout();
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, TestPassword);
        homePage.clickOnCart();
        cartPage.waitForNumberOfProducts(1);

        // Assert
        assertThat(cartPage.getProductName("Sony xperia z5")).isVisible();
        assertThat(cartPage.getTotal()).hasText("320");
    }

    /** TC_CART_009 */
    @Test
    public void VerifyThatCartPageShowsExpectedHeadingsAndColumns() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        CartPage cartPage = new CartPage(getPage());

        // Act
        homePage.clickOnCart();

        // Assert
        assertThat(cartPage.getHeadings()).hasText(new String[]{"Products", "Total"});
        assertThat(cartPage.getTableHeaders()).hasText(new String[]{"Pic", "Title", "Price", "x"});
        assertThat(cartPage.getPlaceOrderButton()).isVisible();
    }

    /** TC_CART_010 */
    @Test
    public void VerifyThatLoggedInUserCanDeleteProductFromTheirCart() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        String username = "qa_cart_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, TestPassword);
        productPage.openProduct(url, "5");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "6");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(2);

        // Act
        cartPage.deleteProduct("Iphone 6 32gb");
        cartPage.waitForNumberOfProducts(1);
        List<String> titlesAfterDelete = cartPage.getProductTitlesText();
        String totalAfterDelete = cartPage.getTotalText();
        homePage.logout();
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, TestPassword);
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);
        List<String> titlesAfterNewLogin = cartPage.getProductTitlesText();

        // Assert
        assertEquals(titlesAfterDelete, List.of("Sony xperia z5"));
        assertEquals(totalAfterDelete, "320");
        assertEquals(titlesAfterNewLogin, List.of("Sony xperia z5"));
        assertThat(cartPage.getTotal()).hasText("320");
    }

    /** TC_CART_011 */
    @Test
    public void VerifyThatLoggingInOnCartPageReplacesGuestCartWithUserCart() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        String username = "qa_cart_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(username, TestPassword);
        productPage.openProduct(url, "6");
        productPage.clickOnAddToCart();
        homePage.logout();
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        cartPage.openCart(url);
        cartPage.waitForNumberOfProducts(1);

        // Act
        homePage.clickOnLogin();
        int savedItems = cartPage.getSavedItemCountAfter(() -> loginPage.loginSuccessfully(username, TestPassword));
        cartPage.waitForNumberOfProducts(1);

        // Assert
        assertEquals(savedItems, 1);
        assertThat(getPage()).hasURL(urlOf("cart.html"));
        assertThat(cartPage.getProductName("Sony xperia z5")).isVisible();
        assertThat(cartPage.getProductName("Nexus 6")).hasCount(0);
        assertThat(cartPage.getTotal()).hasText("320");
    }

    /** TC_CART_012 - known defect BUG_DEMOBLAZE_025 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_025: the cart hides a product that fails to load without an error")
    public void VerifyThatCartShowsErrorWhenProductCannotBeLoaded() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "15");
        productPage.clickOnAddToCart();
        cartPage.simulateProductLoadFailure("15");
        List<String> dialogs = cartPage.recordDialogs();

        // Act
        cartPage.openCartAndWaitForProductRequests(url, 2);
        boolean errorShown = cartPage.isLoadErrorShown(dialogs);

        // Assert
        assertTrue(errorShown, "MacBook Pro could not be loaded, but the cart shows no error");
    }

    /** TC_CART_013 - known defect BUG_DEMOBLAZE_025 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_025: an order is confirmed without the product that failed to load")
    public void VerifyThatOrderIsBlockedWhenCartProductCannotBeLoaded() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        CartPage cartPage = new CartPage(getPage());
        productPage.openProduct(url, "3");
        productPage.clickOnAddToCart();
        productPage.openProduct(url, "15");
        productPage.clickOnAddToCart();
        cartPage.simulateProductLoadFailure("15");
        cartPage.openCartAndWaitForProductRequests(url, 2);

        // Act
        String confirmation = cartPage.tryToOrderAndGetConfirmationOrNull("QA Explore", TestCard);

        // Assert
        assertNull(confirmation, "The order was confirmed although MacBook Pro could not be loaded");
    }
}
