package pages;

import com.microsoft.playwright.ElementHandle;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.BoundingBox;
import com.microsoft.playwright.options.AriaRole;
import com.microsoft.playwright.options.ElementState;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.List;

public class HomePage extends BasePage {

    private final Locator HomeButton =getPage().locator("//a[text()='Home ']");
    private final Locator ContactButton = getPage().locator("//a[text()='Contact']");
    private final Locator AboutUs = getPage().locator("//a[text()='About us']");
    private final Locator Cart = getPage().locator("//a[text()='Cart']");
    private final Locator Login= getPage().locator("//a[text()='Log in']");
    private final Locator Signup = getPage().locator("//a[text()='Sign up']");
    private final Locator Logout = getPage().locator("#logout2");
    private final Locator WelcomeMessage = getPage().locator("#nameofuser");
    private final Locator Logo = getPage().locator("#nava");
    private final Locator AllProducts = getPage().locator("[class *= 'card h-']");
    private final Locator ProductTitles = getPage().locator("#tbodyid .card-title a");
    private final Locator NextButton = getPage().locator("#next2");
    private final Locator PreviousButton = getPage().locator("#prev2");
    private final Locator CategoriesHeader = getPage().locator("#cat");
    private final Locator CategoryLinks = getPage().locator(".list-group a#itemc");
    private final Locator Footer = getPage().locator("#footc");
    private final Locator Copyright = getPage().locator("footer p");
    private final Locator CarouselIndicators = getPage().locator("#carouselExampleIndicators .carousel-indicators li");
    private final Locator Navbar = getPage().locator("nav:has(#navbarExample)");  // its id differs between pages
    private final Locator NavbarLinks = getPage().locator("#navbarExample a.nav-link").filter(new Locator.FilterOptions().setVisible(true));
    private final Locator MenuButton = getPage().locator(".navbar-toggler");
    private final Locator MenuAnimation = getPage().locator("#navbarExample.collapsing");
    private final Locator CarouselSlides = getPage().locator("#carouselExampleIndicators .carousel-item");
    private final Locator ActiveSlideImage = getPage().locator("#carouselExampleIndicators .carousel-item.active img");

    public HomePage(Page page) {
        super(page);
    }
    public void clickOnHome()
    {
        clickOnElement(HomeButton);
    }
    public void clickOnContact()
    {
        clickOnElement(ContactButton);
    }
    public void clickOnAboutUs()
    {
        clickOnElement(AboutUs);
    }
    public void clickOnCart()
    {
        clickOnElement(Cart);
    }
    public void clickOnLogin()
    {
        clickOnElement(Login);
    }
    public void clickOnSignup()
    {
        clickOnElement(Signup);
    }

    public void clickOnLogout()
    {
        clickOnElement(Logout);
    }

    /**
     * Logs out and waits until the site has navigated to index.html and shows "Log in" again
     * (used to reach the "logged out" precondition). Waits for DOMContentLoaded, not the full
     * "load" event: under parallel load the product images can keep "load" pending past 30 s.
     */
    public void logout()
    {
        getPage().waitForRequest(
                request -> request.isNavigationRequest() && request.url().endsWith("index.html"),
                () -> clickOnElement(Logout));
        getPage().waitForLoadState(LoadState.DOMCONTENTLOADED);
        Login.waitFor();
    }

    /** Clicks Home and waits until the new page has loaded its product list (/entries) and drawn the grid. */
    public void goToHomePage()
    {
        getPage().waitForResponse(
                response -> response.url().endsWith("/entries"),
                () -> clickOnElement(HomeButton));
        ProductTitles.first().waitFor();
    }

    /** Opens the home page, filters by the category, opens the product and adds it to the cart (waits until saved). */
    public void addProductFromCategory(String category, String productName)
    {
        goToHomePage();
        selectCategory(category);
        addProductToTheCart(productName);
    }

    /** Clicks a navbar link by its visible text (Home, Contact, About us, Cart, Log in, Sign up). */
    public void clickOnNavbarLink(String linkText)
    {
        clickOnElement(getNavbarLink(linkText));
    }

    public void scrollToFooter()
    {
        Footer.scrollIntoViewIfNeeded();
    }

    public void scrollToCategories()
    {
        CategoriesHeader.scrollIntoViewIfNeeded();
    }

    public void clickOnLogo()
    {
        clickOnElement(Logo);
    }

    /** Clicks Next and waits until the product list has been redrawn. */
    public void clickOnNext()
    {
        changePage(NextButton);
    }

    /** Clicks Previous and waits until the product list has been redrawn. */
    public void clickOnPrevious()
    {
        changePage(PreviousButton);
    }

    /**
     * Clicks a pagination button and waits for its request and for the redraw that follows it.
     * The site removes every old card when it draws the new list, so an old card that is gone proves the
     * redraw. Without this wait a test could compare the old list and pass by mistake.
     */
    private void changePage(Locator paginationButton)
    {
        ElementHandle oldCard = AllProducts.first().elementHandle();
        getPage().waitForResponse(
                response -> response.url().contains("pagination"),
                () -> clickOnElement(paginationButton));
        oldCard.waitForElementState(ElementState.HIDDEN);
    }

    /** Clicks a category link (Phones, Laptops, Monitors) and waits for the filtered list request. */
    public void selectCategory(String category)
    {
        getPage().waitForResponse(
                response -> response.url().contains("bycat"),
                () -> clickOnElement(getPage().getByRole(AriaRole.LINK,new Page.GetByRoleOptions().setName(category))));
    }

    public void addProductToTheCart(String nameOfProduct)
    {
       clickOnProduct(nameOfProduct);
       ProductPage productPage=new ProductPage(getPage());
       productPage.clickOnAddToCart();
    }

    public void clickOnProduct(String nameOfProduct)
    {
        clickOnElement(AllProducts.locator(".card-title a", new Locator.LocatorOptions().setHasText(nameOfProduct)));
    }

    public String getProductPrice(String productName)
    {
       Locator product =  AllProducts.filter(new Locator.FilterOptions()
               .setHas(getPage().locator(".card-title",new Page.LocatorOptions()
                       .setHasText(productName))));
       Locator productPrice =product.locator(".card-block h5");

       return productPrice.textContent();
    }

    /** Waits until the product grid has rendered and returns all visible product titles in order. */
    public List<String> getProductTitlesText()
    {
        ProductTitles.first().waitFor();
        return ProductTitles.allTextContents();
    }

    /** Waits until the product grid shows exactly the given number of cards. */
    public void waitForNumberOfProducts(int numberOfProducts)
    {
        getPage().waitForCondition(() -> ProductTitles.count() == numberOfProducts);
    }

    public Locator getProductCards()
    {
        return AllProducts;
    }

    public Locator getProductTitles()
    {
        return ProductTitles;
    }

    public Locator getNextButton()
    {
        return NextButton;
    }

    public Locator getPreviousButton()
    {
        return PreviousButton;
    }

    public Locator getCategoriesHeader()
    {
        return CategoriesHeader;
    }

    public Locator getCategoryLinks()
    {
        return CategoryLinks;
    }

    public Locator getFooter()
    {
        return Footer;
    }

    public Locator getCopyright()
    {
        return Copyright;
    }

    public Locator getLoginLink()
    {
        return Login;
    }

    public Locator getSignupLink()
    {
        return Signup;
    }

    public Locator getLogoutLink()
    {
        return Logout;
    }

    public String getWelcomeMessageText()
    {
        WelcomeMessage.waitFor();
        return WelcomeMessage.innerText();
    }

    /** Text the browser rendered as bold inside the welcome message (should be none). */
    public Locator getWelcomeMessageBoldText()
    {
        return WelcomeMessage.locator("b");
    }

    /** The price line ("$360") of every product card. */
    public Locator getProductPrices()
    {
        return AllProducts.locator(".card-block h5");
    }

    /** The image of every product card. */
    public Locator getProductImages()
    {
        return AllProducts.locator("img");
    }

    /** The description of every product card. */
    public Locator getProductDescriptions()
    {
        return AllProducts.locator(".card-text");
    }

    /** The title link of the product card with the given name. */
    public Locator getProductTitle(String productName)
    {
        return ProductTitles.filter(new Locator.FilterOptions().setHasText(productName));
    }

    public Locator getWelcomeMessage()
    {
        return WelcomeMessage;
    }

    public Locator getNavbarLink(String linkText)
    {
        return getPage().locator("#navbarExample a.nav-link", new Page.LocatorOptions().setHasText(linkText));
    }

    /** Clicks the image (not the title) of the product card with the given name. */
    public void clickOnProductImage(String productName)
    {
        clickOnElement(AllProducts.filter(new Locator.FilterOptions().setHas(getPage().locator(".card-title", new Page.LocatorOptions().setHasText(productName)))).locator("img"));
    }

    /** Clicks a carousel indicator; slides are numbered from 1. */
    public void clickOnCarouselIndicator(int slideNumber)
    {
        clickOnElement(CarouselIndicators.nth(slideNumber - 1));
    }

    /** Shows the given carousel slide and waits until it is active (used to reach the start state). */
    public void showCarouselSlide(int slideNumber)
    {
        clickOnCarouselIndicator(slideNumber);
        getPage().waitForCondition(() -> CarouselSlides.nth(slideNumber - 1).getAttribute("class").contains("active"));
    }

    /** Moves the mouse to the page corner: the carousel does not rotate while the mouse is over it. */
    public void moveMouseAwayFromCarousel()
    {
        getPage().mouse().move(0, 0);
    }

    /** A carousel slide; slides are numbered from 1. The visible one has the class "active". */
    public Locator getCarouselSlide(int slideNumber)
    {
        return CarouselSlides.nth(slideNumber - 1);
    }

    public Locator getActiveSlideImage()
    {
        return ActiveSlideImage;
    }

    /** Clicks the CATEGORIES header and waits until the full product list has been requested again. */
    public void clickOnCategoriesHeader()
    {
        getPage().waitForResponse(
                response -> response.url().endsWith("/entries"),
                () -> clickOnElement(CategoriesHeader));
    }

    /** Clicks the menu button that the navbar shows on small screens. */
    public void clickOnMenuButton()
    {
        clickOnElement(MenuButton);
    }

    /** Texts of the visible navbar links that extend below the navbar, where they are cut off. */
    public List<String> getNavbarLinksCutOff()
    {
        NavbarLinks.first().waitFor();
        BoundingBox navbar = Navbar.boundingBox();
        return NavbarLinks.all().stream()
                .filter(link -> {
                    BoundingBox box = link.boundingBox();
                    return box.y + box.height > navbar.y + navbar.height + 1;  // 1 px for rounding
                })
                .map(link -> link.innerText().replaceAll("\\s+", " "))
                .toList();
    }

    /** Opens the small-screen menu if its links are hidden, and waits for the animation to end. */
    public void openMenuIfCollapsed()
    {
        if (!getNavbarLink("Cart").isVisible()) {
            clickOnMenuButton();
            getNavbarLink("Cart").waitFor();
            MenuAnimation.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
        }
    }
}
