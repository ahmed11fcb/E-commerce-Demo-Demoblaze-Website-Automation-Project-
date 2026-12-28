package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;

import java.util.regex.Pattern;

public class ProductPage extends BasePage {

    private final Locator AddToCart = getPage().getByText("Add to cart");
    private final Locator Price = getPage().locator("//h3");
    private final Locator Name = getPage().locator(".name");
    private final Locator PriceContainer = getPage().locator(".price-container");
    private final Locator DescriptionHeader = getPage().locator("#more-information strong");
    private final Locator Description = getPage().locator("#more-information p");
    private final Locator Image = getPage().locator("#imgp .item.active img");
    private final Locator NotFoundMessage = getPage().getByText(Pattern.compile("not found", Pattern.CASE_INSENSITIVE));

    public ProductPage(Page page) {
        super(page);
    }

    /** Opens prod.html?idp_=<productId> directly and waits for the product request to finish. */
    public void openProduct(String baseUrl, String productId) {
        getPage().waitForResponse(
                response -> response.url().endsWith("/view"),
                () -> getPage().navigate(baseUrl + "prod.html?idp_=" + productId));
    }

    /** Waits until the product name and price have been rendered. */
    public void waitForProductDetails() {
        getPage().waitForCondition(() -> !Name.textContent().isBlank() && PriceContainer.textContent().contains("$"));
    }

    /**
     * Clicks Add to cart and waits until the server has saved the item.
     * Only if the server rejects the request (non-2xx, e.g. under parallel load) is the click retried,
     * so a saved item is never added twice.
     */
    public void clickOnAddToCart() {
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            Response response = getPage().waitForResponse(
                    r -> r.url().contains("addtocart") && r.request().method().equals("POST"),
                    () -> clickOnElement(AddToCart));
            if (response.ok()) {
                return;
            }
            if (attempt == maxAttempts) {
                throw new IllegalStateException("Add to cart was rejected by the server " + maxAttempts
                        + " times, last status " + response.status());
            }
        }
    }

    /** Clicks Add to cart and returns the native alert text ("Product added"). */
    public String addToCartAndGetAlertMessage() {
        return getAlertMessageAfter(() -> clickOnElement(AddToCart));
    }

    public String getProductPrice() {
        String priceText = Price.textContent();
        return priceText.substring(1, priceText.indexOf('*')).trim();
    }

    public String getProductNameText() {
        return Name.textContent().trim();
    }

    public Locator getName() {
        return Name;
    }

    public Locator getPriceContainer() {
        return PriceContainer;
    }

    public Locator getDescriptionHeader() {
        return DescriptionHeader;
    }

    public Locator getDescription() {
        return Description;
    }

    public Locator getImage() {
        return Image;
    }

    public Locator getAddToCartButton() {
        return AddToCart;
    }

    /** A "not found" message for an unknown product (the site doesn't show one yet: BUG_DEMOBLAZE_011/014). */
    public Locator getNotFoundMessage() {
        return NotFoundMessage;
    }
}
