package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.TimeoutError;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.regex.Pattern;

public class CartPage extends BasePage {

    private final Locator AllProducts = getPage().locator(".success");
    private final Locator PlaceOrder =getPage().locator("//button[text()='Place Order']");
    private final Locator Total = getPage().locator("#totalp");
    private final Locator TableHeaders = getPage().locator("thead th");
    private final Locator Headings = getPage().locator("h2");
    private final Pattern LoadErrorText = Pattern.compile("error|fail|unable|could ?n.t|could not|cannot|can.t|try again|wrong|problem|unavailable|not available|incomplete|missing", Pattern.CASE_INSENSITIVE);
    private final Locator LoadError = getPage().getByText(LoadErrorText).locator("visible=true");

    public CartPage(Page page) {
        super(page);
    }

    /** Opens cart.html directly and waits until the cart request has returned. */
    public void openCart(String baseUrl) {
        getPage().waitForResponse(
                response -> response.url().contains("viewcart"),
                () -> getPage().navigate(baseUrl + "cart.html"));
    }

    /**
     * Opens cart.html and returns how many items the server has saved in this cart, read from the
     * viewcart response ({"Items":[{..."prod_id":N}, ...]}). Unlike counting table rows, this can't
     * return 0 just because the rows haven't been drawn yet.
     */
    public int openCartAndGetSavedItemCount(String baseUrl) {
        return getSavedItemCountAfter(() -> getPage().navigate(baseUrl + "cart.html"));
    }

    public Locator getProductName(String productName) {
        return AllProducts.filter(
                new Locator.FilterOptions().setHasText(productName)
        );
    }

    public String getSpecificProductPrice(String productName) {
        return getProductName(productName).first().locator("xpath=(.//td)[3]").textContent();
    }

    /**
     * Clicks Delete on the first row of the given product and waits for the delete request and the cart
     * refresh that follows it. Fails if the server rejects the delete.
     */
    public void deleteProduct(String productName) {
        Response[] deleteResponse = new Response[1];
        getPage().waitForResponse(
                response -> response.url().contains("viewcart"),
                () -> deleteResponse[0] = getPage().waitForResponse(
                        response -> response.url().contains("deleteitem"),
                        () -> clickOnElement(getProductName(productName).first().locator("text=Delete"))));
        if (!deleteResponse[0].ok()) {
            throw new IllegalStateException("Delete of " + productName + " was rejected by the server, status "
                    + deleteResponse[0].status());
        }
    }

    public void clickOnPlaceOrder()
    {
        clickOnElement(PlaceOrder);
    }

    /**
     * Waits until the cart shows exactly the given number of rows.
     * demoblaze draws each row from a separate /view request and silently drops the row if that
     * request fails, which happens under parallel load even though the item is saved. So when the
     * rows don't all appear, the cart is reloaded (it re-reads the saved items; nothing is re-added).
     * If the count is still wrong after the retries, the test fails with the counts in the message.
     */
    public void waitForNumberOfProducts(int numberOfProducts)
    {
        int maxAttempts = 3;
        for (int attempt = 1; attempt <= maxAttempts; attempt++)
        {
            try
            {
                getPage().waitForCondition(() -> AllProducts.count() == numberOfProducts,
                        new Page.WaitForConditionOptions().setTimeout(8_000));
                return;
            }
            catch (TimeoutError e)
            {
                if (attempt == maxAttempts)
                {
                    throw new IllegalStateException("Cart shows " + AllProducts.count() + " row(s) instead of "
                            + numberOfProducts + " after " + maxAttempts + " loads of the cart", e);
                }
                reloadCart();
            }
        }
    }

    /** Reloads cart.html and waits for the saved cart items to be read again. */
    public void reloadCart()
    {
        if (!getPage().url().contains("cart.html"))
        {
            throw new IllegalStateException("reloadCart() needs the cart page open, current URL: " + getPage().url());
        }
        getPage().waitForResponse(
                response -> response.url().contains("viewcart"),
                () -> getPage().reload());
    }

    public int totalCartCalculation()
    {
        AllProducts.first().waitFor();
        List<Locator> allProducts = AllProducts.all();
        int sum = 0 ;
        for (Locator loc : allProducts) {
            String priceString = loc.locator("xpath=(.//td)[3]").textContent();
            sum = sum + Integer.parseInt(priceString);
        }

        return sum;
    }

    /** Titles of all rows currently in the cart, in table order. */
    public List<String> getProductTitlesText()
    {
        return AllProducts.locator("xpath=./td[2]").allTextContents();
    }

    public Locator getAllProducts()
    {
        return AllProducts;
    }

    /** The product image of every cart row. */
    public Locator getRowImages()
    {
        return AllProducts.locator("img");
    }

    /** The Delete link of every cart row. */
    public Locator getRowDeleteLinks()
    {
        return AllProducts.locator("text=Delete");
    }

    /** The Total shown under the cart. Read it after waitForNumberOfProducts: the site updates both together. */
    public String getTotalText()
    {
        return Total.innerText().trim();
    }

    public Locator getTotal()
    {
        return Total;
    }

    public Locator getTableHeaders()
    {
        return TableHeaders;
    }

    public Locator getHeadings()
    {
        return Headings;
    }

    public Locator getPlaceOrderButton()
    {
        return PlaceOrder;
    }

    /** Opens cart.html directly and returns the body of the request that asks the server for the cart. */
    public String openCartAndGetCartRequest(String baseUrl) {
        return getPage().waitForRequest(
                request -> request.url().contains("viewcart") && request.method().equals("POST"),
                () -> getPage().navigate(baseUrl + "cart.html")).postData();
    }

    /**
     * Runs an action that loads the cart and returns how many items the server has saved in it.
     * Fails on an error reply, which would otherwise look like an empty cart.
     */
    public int getSavedItemCountAfter(Runnable action) {
        Response response = getPage().waitForResponse(r -> r.url().contains("viewcart"), action);
        String body = response.text();
        if (!response.ok() || !body.contains("\"Items\"")) {
            throw new IllegalStateException("The server did not return the cart, status " + response.status() + ": " + body);
        }
        return body.split("\"prod_id\"", -1).length - 1;
    }

    /** Makes every request for the details of the given product fail with status 500; other products load normally. */
    public void simulateProductLoadFailure(String productId) {
        Pattern requestedProduct = Pattern.compile("\"id\"\\s*:\\s*\"?" + productId + "\\b");
        getPage().route("**/view", route -> {
            String body = route.request().postData();
            if (body != null && requestedProduct.matcher(body).find()) {
                route.fulfill(new Route.FulfillOptions()
                        .setStatus(500)
                        .setHeaders(Map.of("Access-Control-Allow-Origin", "*")));
            } else {
                route.resume();
            }
        });
    }

    /**
     * Opens cart.html and waits until the site has asked for the details of the given number of products and every
     * request has ended, successfully or not. Use it when a product is expected to fail, so counting rows can't work.
     */
    public void openCartAndWaitForProductRequests(String baseUrl, int numberOfProducts) {
        AtomicInteger endedRequests = new AtomicInteger();
        Consumer<Request> countProductRequest = request -> {
            if (request.url().endsWith("/view") && request.method().equals("POST")) {
                endedRequests.incrementAndGet();
            }
        };
        getPage().onRequestFinished(countProductRequest);
        getPage().onRequestFailed(countProductRequest);
        getPage().navigate(baseUrl + "cart.html");
        getPage().waitForCondition(() -> endedRequests.get() >= numberOfProducts);
        getPage().offRequestFinished(countProductRequest);
        getPage().offRequestFailed(countProductRequest);
    }

    /**
     * Returns whether the user is told about a problem within 5 s: an error alert in the given list (from
     * recordDialogs()) or a visible error text on the page. The exact wording is not decided, so common error words
     * are accepted. Other alerts don't count: a late "Product added" could still arrive.
     */
    public boolean isLoadErrorShown(List<String> dialogs) {
        try {
            getPage().waitForCondition(() -> dialogs.stream().anyMatch(text -> LoadErrorText.matcher(text).find()) || LoadError.count() > 0,
                    new Page.WaitForConditionOptions().setTimeout(5_000));
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    /**
     * Tries to order the cart and returns the confirmation details, or null if the site blocks the order: the
     * Place Order or Purchase button is hidden or disabled, an alert rejects the order, or an error text is shown and
     * no confirmation follows. A step that can't be done without such a sign still fails, so a broken locator can't pass.
     */
    public String tryToOrderAndGetConfirmationOrNull(String name, String creditCard) {
        PlaceOrderPage placeOrderPage = new PlaceOrderPage(getPage());
        Locator orderConfirmed = placeOrderPage.getConfirmationTitle()
                .filter(new Locator.FilterOptions().setHasText("Thank you for your purchase"));  // the site could show errors in the same dialog
        List<String> dialogs = recordDialogs();
        try {
            if (isOrderButtonBlocked()) {
                return null;
            }
            PlaceOrder.click(new Locator.ClickOptions().setTimeout(10_000));
            getPage().waitForCondition(() -> !dialogs.isEmpty() || placeOrderPage.getName().isVisible(),
                    new Page.WaitForConditionOptions().setTimeout(10_000));
            if (!dialogs.isEmpty()) {
                return null;
            }
            placeOrderPage.fillName(name);
            placeOrderPage.fillCreditCard(creditCard);
            if (!placeOrderPage.getPurchaseButton().isVisible() || !placeOrderPage.getPurchaseButton().isEnabled()) {
                return null;
            }
            placeOrderPage.clickOnPurchase();
            getPage().waitForCondition(() -> !dialogs.isEmpty() || orderConfirmed.isVisible(),
                    new Page.WaitForConditionOptions().setTimeout(10_000));
            return orderConfirmed.isVisible() ? placeOrderPage.getConfirmationDetailsText() : null;
        } catch (TimeoutError e) {
            if (LoadError.count() > 0 || isOrderButtonBlocked()) {
                return null;
            }
            throw e;
        }
    }

    private boolean isOrderButtonBlocked() {
        return !PlaceOrder.isVisible() || !PlaceOrder.isEnabled();
    }
}
