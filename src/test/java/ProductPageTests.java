import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.ProductPage;
import utils.Base;

import java.util.List;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Product details (test-cases/demoblaze/product-details.md). */
public class ProductPageTests extends Base {

    @DataProvider(name = "ListingAndDetailsPrices", parallel = true)
    public Object[][] getListingAndDetailsPrices() {
        return new Object[][]
                {
                        {"Phones", "Samsung galaxy s6", "1", "$360"},
                        {"Phones", "Nokia lumia 1520", "2", "$820"},
                        {"Laptops", "Sony vaio i7", "9", "$790"},
                        {"Monitors", "Apple monitor 24", "10", "$400"},
                        {"Monitors", "ASUS Full HD", "14", "$230"},
                        {"Laptops", "MacBook Pro", "15", "$1100"}
                };
    }

    @DataProvider(name = "FirstAndLastProductIds", parallel = true)
    public Object[][] getFirstAndLastProductIds() {
        return new Object[][]
                {
                        {"1", "Samsung galaxy s6", "$360"},
                        {"15", "MacBook Pro", "$1100"}
                };
    }

    @DataProvider(name = "OutOfRangeProductIds", parallel = true)
    public Object[][] getOutOfRangeProductIds() {
        return new Object[][]
                {
                        {"16"},
                        {"999"}
                };
    }

    /** TC_PROD_001 */
    @Test
    public void VerifyThatProductPageShowsNamePriceDescriptionAndAddToCart() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());

        // Act
        productPage.openProduct(url, "1");

        // Assert
        assertThat(productPage.getName()).hasText("Samsung galaxy s6");
        assertThat(productPage.getPriceContainer()).hasText("$360 *includes tax");
        assertThat(productPage.getDescriptionHeader()).hasText("Product description");
        assertThat(productPage.getDescription()).containsText("The Samsung Galaxy S6 is powered by 1.5GHz octa-core");
        assertThat(productPage.getImage()).isVisible();
        assertThat(productPage.getAddToCartButton()).isVisible();
        assertThat(productPage.getAddToCartButton()).isEnabled();
    }

    /** TC_PROD_002 */
    @Test(dataProvider = "ListingAndDetailsPrices")
    public void VerifyThatDetailsPriceMatchesListingPrice(String category, String productName, String productId, String expectedPrice) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        homePage.waitForNumberOfProducts(9);
        homePage.selectCategory(category);
        String priceFromListing = homePage.getProductPrice(productName);

        // Act
        homePage.clickOnProduct(productName);

        // Assert
        assertEquals(priceFromListing, expectedPrice);
        assertThat(getPage()).hasURL(url + "prod.html?idp_=" + productId);
        assertThat(productPage.getPriceContainer()).hasText(expectedPrice + " *includes tax");
    }

    /** TC_PROD_003 */
    @Test(dataProvider = "FirstAndLastProductIds")
    public void VerifyThatFirstAndLastProductIdsOpenValidProductPages(String productId, String expectedName, String expectedPrice) {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());
        List<String> consoleErrors = productPage.recordConsoleErrors();

        // Act
        productPage.openProduct(url, productId);
        productPage.waitForProductDetails();

        // Assert
        assertThat(productPage.getName()).hasText(expectedName);
        assertThat(productPage.getPriceContainer()).hasText(expectedPrice + " *includes tax");
        assertTrue(consoleErrors.isEmpty(), "Console errors: " + consoleErrors);
    }

    /** TC_PROD_004 - known defect BUG_DEMOBLAZE_011 */
    @Test(dataProvider = "OutOfRangeProductIds", groups = "knownBug",
            description = "BUG_DEMOBLAZE_011: unknown product id shows undefined")
    public void VerifyThatOutOfRangeProductIdShowsNotFoundState(String productId) {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());

        // Act
        productPage.openProduct(url, productId);

        // Assert
        assertThat(productPage.getName()).not().hasText("undefined");
        assertThat(productPage.getPriceContainer()).not().containsText("undefined");
        assertThat(productPage.getNotFoundMessage()).isVisible();
    }

    /** TC_PROD_005 - known defect BUG_DEMOBLAZE_014 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_014: non-numeric product id shows a blank page")
    public void VerifyThatNonNumericProductIdShowsNotFoundState() {
        // Arrange
        ProductPage productPage = new ProductPage(getPage());

        // Act
        productPage.openProduct(url, "abc");

        // Assert
        assertThat(productPage.getNotFoundMessage()).isVisible();
    }

    /** TC_PROD_006 */
    @Test
    public void VerifyThatBrowserBackFromProductPageReturnsToListing() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        homePage.clickOnProduct("Nexus 6");
        productPage.waitForProductDetails();

        // Act
        getPage().goBack();

        // Assert
        assertThat(getPage()).hasURL(url);
        assertThat(homePage.getProductTitles()).hasCount(9);
        assertThat(homePage.getProductTitle("Nexus 6")).isVisible();
    }
}
