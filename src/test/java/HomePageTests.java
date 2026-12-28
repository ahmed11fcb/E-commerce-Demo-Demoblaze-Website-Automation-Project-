import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitUntilState;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.AboutUsPage;
import pages.CartPage;
import pages.ContactPage;
import pages.HomePage;
import pages.LoginPage;
import pages.ProductPage;
import pages.SignupPage;
import utils.Base;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

/**
 * Home page: navigation (test-cases/demoblaze/navigation.md), categories (categories.md)
 * and product listing / pagination (product-listing-pagination.md).
 */
public class HomePageTests extends Base {
    private final String ValidUsername = "fady123";
    private final String ValidPassword = "123";
    private final int PhoneWidth = 390;
    private final int PhoneHeight = 844;
    private final String[] FirstPageProducts = {"Samsung galaxy s6", "Nokia lumia 1520", "Nexus 6", "Samsung galaxy s7",
            "Iphone 6 32gb", "Sony xperia z5", "HTC One M9", "Sony vaio i5", "Sony vaio i7"};
    private final String[] SecondPageProducts = {"Apple monitor 24", "MacBook air", "Dell i7 8gb", "2017 Dell 15.6 Inch",
            "ASUS Full HD", "MacBook Pro"};
    private final String[] PhoneProducts = {"Samsung galaxy s6", "Nokia lumia 1520", "Nexus 6", "Samsung galaxy s7",
            "Iphone 6 32gb", "Sony xperia z5", "HTC One M9"};

    @DataProvider(name = "NavbarPageLinks", parallel = true)
    public Object[][] getNavbarPageLinks() {
        return new Object[][]
                {
                        {"Home", (Consumer<HomePage>) HomePage::clickOnHome},
                        {"Logo PRODUCT STORE", (Consumer<HomePage>) HomePage::clickOnLogo}
                };
    }

    @DataProvider(name = "NavbarModalLinks", parallel = true)
    public Object[][] getNavbarModalLinks() {
        return new Object[][]
                {
                        {"Contact", (Function<Page, Locator>) page -> new ContactPage(page).getModalTitle(), "New message"},
                        {"About us", (Function<Page, Locator>) page -> new AboutUsPage(page).getModalTitle(), "About us"},
                        {"Log in", (Function<Page, Locator>) page -> new LoginPage(page).getModalTitle(), "Log in"},
                        {"Sign up", (Function<Page, Locator>) page -> new SignupPage(page).getModalTitle(), "Sign up"}
                };
    }

    @DataProvider(name = "NavbarForms", parallel = true)
    public Object[][] getNavbarForms() {
        return new Object[][]
                {
                        {"Contact", (Function<Page, Locator>) page -> new ContactPage(page).getModal()},
                        {"Log in", (Function<Page, Locator>) page -> new LoginPage(page).getModal()},
                        {"Sign up", (Function<Page, Locator>) page -> new SignupPage(page).getModal()}
                };
    }

    @DataProvider(name = "CategoryProducts", parallel = true)
    public Object[][] getCategoryProducts() {
        return new Object[][]
                {
                        {"Phones", PhoneProducts},
                        {"Laptops", new String[]{"Sony vaio i5", "Sony vaio i7", "MacBook air", "Dell i7 8gb", "2017 Dell 15.6 Inch", "MacBook Pro"}},
                        {"Monitors", new String[]{"Apple monitor 24", "ASUS Full HD"}}
                };
    }

    @DataProvider(name = "CategoryPrices", parallel = true)
    public Object[][] getCategoryPrices() {
        return new Object[][]
                {
                        {"Monitors", "Apple monitor 24", "$400"},
                        {"Monitors", "ASUS Full HD", "$230"},
                        {"Laptops", "MacBook Pro", "$1100"},
                        {"Phones", "Sony xperia z5", "$320"}
                };
    }

    @DataProvider(name = "StartPages", parallel = true)
    public Object[][] getStartPages() {
        return new Object[][]
                {
                        {"prod.html?idp_=1"},
                        {"cart.html"}
                };
    }

    @DataProvider(name = "CarouselSlides", parallel = true)
    public Object[][] getCarouselSlides() {
        return new Object[][]
                {
                        {1, 2},
                        {2, 3},
                        {3, 1}
                };
    }

    // ---------- Navigation ----------

    /** Original framework test, overlaps TC_NAV_003 (Home row): Home opens index.html. */
    @Test
    public void VerifyThatHomeButtonNavigatesUserToHomePage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        String expectedHomeUrl = url + "index.html";

        // Act
        homePage.clickOnHome();

        // Assert
        assertThat(homePage.getPage()).hasURL(expectedHomeUrl);
    }

    /** TC_NAV_001 */
    @Test
    public void VerifyThatNavbarShowsGuestLinksWhenLoggedOut() {
        // Arrange
        HomePage homePage = new HomePage(getPage());

        // Act
        getPage().navigate(url);

        // Assert
        assertThat(getPage()).hasTitle("STORE");
        assertThat(homePage.getNavbarLink("Home")).isVisible();
        assertThat(homePage.getNavbarLink("Contact")).isVisible();
        assertThat(homePage.getNavbarLink("About us")).isVisible();
        assertThat(homePage.getNavbarLink("Cart")).isVisible();
        assertThat(homePage.getLoginLink()).isVisible();
        assertThat(homePage.getSignupLink()).isVisible();
        assertThat(homePage.getLogoutLink()).isHidden();
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }

    /** TC_NAV_002 */
    @Test
    public void VerifyThatNavbarShowsLogoutAndWelcomeTextWhenLoggedIn() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(ValidUsername, ValidPassword);

        // Act
        getPage().navigate(url, new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));  // not "load": a slow image can keep that pending past 30 s

        // Assert
        assertThat(homePage.getLogoutLink()).isVisible();
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + ValidUsername);
        assertThat(homePage.getLoginLink()).isHidden();
        assertThat(homePage.getSignupLink()).isHidden();
    }

    /** TC_NAV_003 */
    @Test(dataProvider = "NavbarPageLinks")
    public void VerifyThatNavbarPageLinkOpensHomePage(String linkName, Consumer<HomePage> clickOnLink) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        String expectedUrl = url + "index.html";
        getPage().navigate(url + "cart.html");

        // Act
        clickOnLink.accept(homePage);

        // Assert
        assertThat(getPage()).hasURL(expectedUrl);
        assertThat(homePage.getCategoryLinks()).hasText(new String[]{"Phones", "Laptops", "Monitors"});
    }

    /** TC_NAV_004 */
    @Test
    public void VerifyThatCartLinkOpensCartPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        CartPage cartPage = new CartPage(getPage());
        String expectedUrl = url + "cart.html";

        // Act
        homePage.clickOnCart();

        // Assert
        assertThat(getPage()).hasURL(expectedUrl);
        assertThat(cartPage.getHeadings()).hasText(new String[]{"Products", "Total"});
        assertThat(cartPage.getTableHeaders()).hasText(new String[]{"Pic", "Title", "Price", "x"});
        assertThat(cartPage.getPlaceOrderButton()).isVisible();
    }

    /** TC_NAV_005 */
    @Test(dataProvider = "NavbarModalLinks")
    public void VerifyThatNavbarModalLinkOpensTheCorrectModal(String linkText, Function<Page, Locator> modalTitleOf, String expectedTitle) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        Locator modalTitle = modalTitleOf.apply(getPage());

        // Act
        homePage.clickOnNavbarLink(linkText);

        // Assert
        assertThat(modalTitle).isVisible();
        assertThat(modalTitle).hasText(expectedTitle);
        assertThat(getPage()).hasURL(Pattern.compile("^" + url.replace(".", "\\.") + "#?$"));  // not Pattern.quote: Playwright runs the regex in the browser, which has no \Q..\E
    }

    /** TC_NAV_006 */
    @Test
    public void VerifyThatHomePageListsProductsWithNamePriceAndDescription() {
        // Arrange
        HomePage homePage = new HomePage(getPage());

        // Act
        getPage().navigate(url);
        homePage.waitForNumberOfProducts(9);

        // Assert
        assertThat(homePage.getProductCards()).hasCount(9);
        assertThat(homePage.getProductTitles().first()).hasText("Samsung galaxy s6");
        assertThat(homePage.getProductPrices().first()).hasText("$360");
        assertThat(homePage.getProductImages()).hasCount(9);
        assertThat(homePage.getProductPrices()).hasText(
                new Pattern[]{Pattern.compile("^\\$\\d+$"), Pattern.compile("^\\$\\d+$"), Pattern.compile("^\\$\\d+$"),
                        Pattern.compile("^\\$\\d+$"), Pattern.compile("^\\$\\d+$"), Pattern.compile("^\\$\\d+$"),
                        Pattern.compile("^\\$\\d+$"), Pattern.compile("^\\$\\d+$"), Pattern.compile("^\\$\\d+$")});
        assertThat(homePage.getProductDescriptions()).hasCount(9);
        assertThat(homePage.getProductTitles().first()).hasAttribute("href", "prod.html?idp_=1");
    }

    /** TC_NAV_007 */
    @Test
    public void VerifyThatFooterShowsContactDetailsAndCopyright() {
        // Arrange
        HomePage homePage = new HomePage(getPage());

        // Act
        homePage.scrollToFooter();

        // Assert
        assertThat(homePage.getFooter()).containsText("About Us");
        assertThat(homePage.getFooter()).containsText("Get in Touch");
        assertThat(homePage.getFooter()).containsText("Address: 2390 El Camino Real");
        assertThat(homePage.getFooter()).containsText("Phone: +440 123456");
        assertThat(homePage.getFooter()).containsText("Email: demo@blazemeter.com");
        assertThat(homePage.getCopyright()).hasText("Copyright © Product Store");
    }

    /** TC_NAV_008 */
    @Test
    public void VerifyThatHomePageLoadsWithoutConsoleErrorsOrFailedRequests() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        List<String> consoleErrors = new ArrayList<>();
        List<String> failedResponses = new ArrayList<>();
        getPage().onConsoleMessage(message -> {
            if (message.type().equals("error") && !message.text().contains("VIDEOJS")) consoleErrors.add(message.text());
        });
        getPage().onResponse(response -> {
            if (response.status() >= 400 && !response.url().contains("hls.demoblaze.com")) failedResponses.add(response.status() + " " + response.url());
        });

        // Act
        getPage().navigate(url);
        homePage.waitForNumberOfProducts(9);
        getPage().waitForLoadState(LoadState.LOAD);

        // Assert
        assertTrue(consoleErrors.isEmpty(), "Console errors: " + consoleErrors);
        assertTrue(failedResponses.isEmpty(), "Failed responses: " + failedResponses);
    }

    /** TC_NAV_009 */
    @Test(dataProvider = "StartPages")
    public void VerifyThatContactMessageCanBeSentFromProductAndCartPages(String startPage) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        getPage().navigate(url + startPage);
        homePage.clickOnContact();
        contactPage.fillContactForm("qa.explore+" + System.nanoTime() + "@example.com", "QA Explore", "hello");

        // Act
        String actualAlert = contactPage.sendMessageAndGetAlertMessage();

        // Assert
        assertEquals(actualAlert, "Thanks for the message!!");
        assertThat(getPage()).hasURL(urlOf(startPage));
    }

    /** TC_NAV_010 */
    @Test(dataProvider = "StartPages")
    public void VerifyThatAboutUsOpensAndClosesOnProductAndCartPages(String startPage) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        AboutUsPage aboutUsPage = new AboutUsPage(getPage());
        getPage().navigate(url + startPage);

        // Act
        homePage.clickOnAboutUs();
        String openedTitle = aboutUsPage.getModalTitleText();
        boolean videoShown = aboutUsPage.getPlayButton().isVisible();
        aboutUsPage.clickOnClose();

        // Assert
        assertEquals(openedTitle, "About us");
        assertTrue(videoShown, "The About us modal opened without a video player");
        assertThat(aboutUsPage.getModal()).isHidden();
        assertThat(getPage()).hasURL(urlOf(startPage));
    }

    /** TC_NAV_011 */
    @Test
    public void VerifyThatGuestCanReachTheCartOnPhoneSizeScreen() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        CartPage cartPage = new CartPage(getPage());
        getPage().setViewportSize(PhoneWidth, PhoneHeight);
        homePage.waitForNumberOfProducts(9);

        // Act
        boolean homePageScrollsSideways = homePage.hasHorizontalScroll();
        homePage.openMenuIfCollapsed();
        homePage.clickOnCart();
        getPage().waitForURL(url + "cart.html");
        homePage.openMenuIfCollapsed();
        boolean cartPageScrollsSideways = homePage.hasHorizontalScroll();

        // Assert
        assertFalse(homePageScrollsSideways, "The home page scrolls sideways");
        assertFalse(cartPageScrollsSideways, "The cart page scrolls sideways");
        assertThat(homePage.getNavbarLink("Home")).isVisible();
        assertThat(homePage.getNavbarLink("Contact")).isVisible();
        assertThat(homePage.getNavbarLink("About us")).isVisible();
        assertThat(homePage.getNavbarLink("Cart")).isVisible();
        assertThat(homePage.getNavbarLink("Log in")).isVisible();
        assertThat(homePage.getNavbarLink("Sign up")).isVisible();
        assertThat(cartPage.getPlaceOrderButton()).isVisible();
    }

    /** TC_NAV_012 - known defect BUG_DEMOBLAZE_022 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_022: the phone menu is open before the menu button is used")
    public void VerifyThatMenuButtonShowsTheMenuLinksOnPhoneSizeScreen() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        getPage().setViewportSize(PhoneWidth, PhoneHeight);
        getPage().navigate(url);
        boolean linksShownBeforeClick = homePage.getNavbarLink("Cart").isVisible();

        // Act
        homePage.clickOnMenuButton();

        // Assert
        assertFalse(linksShownBeforeClick, "The menu links are shown before the menu button is clicked");
        assertThat(homePage.getNavbarLink("Cart")).isVisible();
    }

    /** TC_NAV_013 - known defect BUG_DEMOBLAZE_023 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_023: menu links are cut off on the cart page of a phone")
    public void VerifyThatMenuLinksFitInsideTheNavbarOfTheCartPageOnPhoneSizeScreen() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        getPage().setViewportSize(PhoneWidth, PhoneHeight);

        // Act
        getPage().navigate(url + "cart.html");
        homePage.openMenuIfCollapsed();
        List<String> linksCutOff = homePage.getNavbarLinksCutOff();

        // Assert
        assertTrue(linksCutOff.isEmpty(), "Links that extend below the navbar: " + linksCutOff);
    }

    /** TC_NAV_014 - known defect BUG_DEMOBLAZE_024 */
    @Test(dataProvider = "NavbarForms", groups = "knownBug",
            description = "BUG_DEMOBLAZE_024: form fields run off the right edge of a phone screen")
    public void VerifyThatNavbarFormsFitOnPhoneSizeScreen(String linkText, Function<Page, Locator> modalOf) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        getPage().setViewportSize(PhoneWidth, PhoneHeight);
        getPage().navigate(url);
        homePage.openMenuIfCollapsed();

        // Act
        homePage.clickOnNavbarLink(linkText);
        List<String> controlsCutOff = homePage.getControlsCutOffIn(modalOf.apply(getPage()));

        // Assert
        assertTrue(controlsCutOff.isEmpty(), "Cut off in the " + linkText + " form: " + controlsCutOff);
    }

    // ---------- Categories ----------

    /** TC_CAT_001 */
    @Test(dataProvider = "CategoryProducts")
    public void VerifyThatSelectingCategoryShowsOnlyThatCategoryProducts(String category, String[] expectedProducts) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);

        // Act
        homePage.selectCategory(category);

        // Assert
        assertThat(homePage.getProductTitles()).hasText(expectedProducts);
    }

    /** TC_CAT_002 */
    @Test
    public void VerifyThatSwitchingCategoriesReplacesTheProductList() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);
        homePage.selectCategory("Laptops");
        homePage.waitForNumberOfProducts(6);

        // Act
        homePage.selectCategory("Monitors");

        // Assert
        assertThat(homePage.getProductTitles()).hasText(new String[]{"Apple monitor 24", "ASUS Full HD"});
    }

    /** TC_CAT_003 */
    @Test(dataProvider = "CategoryPrices")
    public void VerifyThatProductPriceInCategoryMatchesCatalogue(String category, String productName, String expectedPrice) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);

        // Act
        homePage.selectCategory(category);
        String actualPrice = homePage.getProductPrice(productName);

        // Assert
        assertEquals(actualPrice, expectedPrice);
    }

    /** TC_CAT_004 - known defect BUG_DEMOBLAZE_006 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_006: Next ignores the selected category")
    public void VerifyThatNextDoesNotShowOtherCategoriesWhileCategoryIsSelected() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);
        homePage.selectCategory("Phones");
        homePage.waitForNumberOfProducts(7);

        // Act
        homePage.clickOnNext();

        // Assert
        assertThat(homePage.getProductTitles()).hasText(PhoneProducts);
    }

    /** TC_CAT_005 */
    @Test
    public void VerifyThatReloadAfterSelectingCategoryShowsAllProducts() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);
        homePage.selectCategory("Laptops");
        homePage.waitForNumberOfProducts(6);

        // Act
        getPage().reload(new Page.ReloadOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));  // not "load": a slow image can keep that pending past 30 s

        // Assert
        assertThat(getPage()).hasURL(url + "#");
        assertThat(homePage.getProductTitles()).hasText(FirstPageProducts);
    }

    /** TC_CAT_006 */
    @Test
    public void VerifyThatCategoriesListShowsThreeCategories() {
        // Arrange
        HomePage homePage = new HomePage(getPage());

        // Act
        homePage.scrollToCategories();

        // Assert
        assertThat(homePage.getCategoriesHeader()).hasText("CATEGORIES");
        assertThat(homePage.getCategoryLinks()).hasText(new String[]{"Phones", "Laptops", "Monitors"});
    }

    /** TC_CAT_007 */
    @Test
    public void VerifyThatClickingCategoriesHeaderShowsAllProductsAgain() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);
        homePage.selectCategory("Monitors");
        homePage.waitForNumberOfProducts(2);

        // Act
        homePage.clickOnCategoriesHeader();

        // Assert
        assertThat(homePage.getProductTitles()).hasText(FirstPageProducts);
    }

    // ---------- Product listing and pagination ----------

    /** TC_LIST_001 */
    @Test
    public void VerifyThatFirstPageShowsFirstNineProducts() {
        // Arrange
        HomePage homePage = new HomePage(getPage());

        // Act
        getPage().navigate(url);

        // Assert
        assertThat(homePage.getProductTitles()).hasText(FirstPageProducts);
    }

    /** TC_LIST_002 */
    @Test
    public void VerifyThatNextShowsTheRemainingSixProducts() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);

        // Act
        homePage.clickOnNext();

        // Assert
        assertThat(homePage.getProductTitles()).hasText(SecondPageProducts);
    }

    /** TC_LIST_003 - known defect BUG_DEMOBLAZE_005 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_005: Previous after Next does not restore the first page")
    public void VerifyThatPreviousFromSecondPageReturnsTheOriginalFirstPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);
        homePage.clickOnNext();
        homePage.waitForNumberOfProducts(6);

        // Act
        homePage.clickOnPrevious();

        // Assert
        assertThat(homePage.getProductTitles()).hasText(FirstPageProducts);
    }

    /** TC_LIST_004 */
    @Test
    public void VerifyThatNextIsHiddenOnTheLastPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);

        // Act
        homePage.clickOnNext();

        // Assert
        assertThat(homePage.getNextButton()).isHidden();
        assertThat(homePage.getPreviousButton()).isVisible();
    }

    /** TC_LIST_005 */
    @Test
    public void VerifyThatEveryProductAppearsExactlyOnceAcrossBothPages() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);
        List<String> firstPage = homePage.getProductTitlesText();

        // Act
        homePage.clickOnNext();
        homePage.waitForNumberOfProducts(6);
        List<String> secondPage = homePage.getProductTitlesText();
        Set<String> allProducts = new HashSet<>(firstPage);
        allProducts.addAll(secondPage);

        // Assert
        assertEquals(allProducts.size(), 15);
        assertTrue(secondPage.stream().noneMatch(firstPage::contains), "Products on both pages: " + secondPage);
    }

    /** TC_LIST_006 - known defect BUG_DEMOBLAZE_005 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_005: Previous on the first page shifts the list by one product")
    public void VerifyThatPreviousOnTheFirstPageKeepsTheFirstPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.waitForNumberOfProducts(9);

        // Act
        homePage.clickOnPrevious();

        // Assert
        assertThat(homePage.getProductTitles()).hasText(FirstPageProducts);
    }

    /** TC_LIST_007 */
    @Test
    public void VerifyThatProductTitleLinkOpensItsDetailsPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        String expectedUrl = url + "prod.html?idp_=2";

        // Act
        homePage.clickOnProduct("Nokia lumia 1520");

        // Assert
        assertThat(getPage()).hasURL(expectedUrl);
        assertThat(productPage.getName()).hasText("Nokia lumia 1520");
        assertThat(productPage.getPriceContainer()).hasText("$820 *includes tax");
    }

    /** TC_LIST_009 */
    @Test
    public void VerifyThatProductImageOpensItsDetailsPageOnTheFirstPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        homePage.waitForNumberOfProducts(9);

        // Act
        homePage.clickOnProductImage("Samsung galaxy s6");

        // Assert
        assertThat(getPage()).hasURL(url + "prod.html?idp_=1");
        assertThat(productPage.getName()).hasText("Samsung galaxy s6");
    }

    /** TC_LIST_010 - known defect BUG_DEMOBLAZE_017 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_017: product images do nothing after Next")
    public void VerifyThatProductImageOpensItsDetailsPageOnTheSecondPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        homePage.waitForNumberOfProducts(9);
        homePage.clickOnNext();
        homePage.waitForNumberOfProducts(6);

        // Act
        homePage.clickOnProductImage("Apple monitor 24");

        // Assert
        assertThat(getPage()).hasURL(url + "prod.html?idp_=10");
        assertThat(productPage.getName()).hasText("Apple monitor 24");
    }

    /** TC_LIST_013 - known defect BUG_DEMOBLAZE_017 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_017: product images do nothing after Previous")
    public void VerifyThatProductImageOpensItsDetailsPageAfterGoingBackToTheFirstPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ProductPage productPage = new ProductPage(getPage());
        homePage.waitForNumberOfProducts(9);
        homePage.clickOnNext();
        homePage.clickOnPrevious();

        // Act
        homePage.clickOnProductImage("Nexus 6");

        // Assert
        assertThat(getPage()).hasURL(url + "prod.html?idp_=3");
        assertThat(productPage.getName()).hasText("Nexus 6");
    }

    /** TC_LIST_011 */
    @Test(dataProvider = "CarouselSlides")
    public void VerifyThatCarouselIndicatorShowsItsSlide(int startSlide, int slideToShow) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        homePage.showCarouselSlide(startSlide);

        // Act
        homePage.clickOnCarouselIndicator(slideToShow);

        // Assert
        assertThat(homePage.getCarouselSlide(slideToShow)).hasClass(Pattern.compile("\\bactive\\b"),
                new LocatorAssertions.HasClassOptions().setTimeout(3_000));  // below the 5 s auto-rotation, which could also show this slide
    }

    /** TC_LIST_012 */
    @Test
    public void VerifyThatCarouselChangesSlidesByItself() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        String startImage = homePage.getActiveSlideImage().getAttribute("src");

        // Act
        homePage.moveMouseAwayFromCarousel();

        // Assert
        assertThat(homePage.getActiveSlideImage()).not().hasAttribute("src", startImage);
    }
}
