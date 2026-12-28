package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.LoadState;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.regex.Pattern;

public class PlaceOrderPage extends BasePage{

    private final Locator Modal = getPage().locator("#orderModal");
    private final Locator ModalTitle = getPage().locator("#orderModalLabel");
    private final Locator Total = getPage().locator("#totalm");
    private final Locator Name = getPage().locator("#name");
    private final Locator Country = getPage().locator("#country");
    private final Locator City = getPage().locator("#city");
    private final Locator CreditCard = getPage().locator("#card");
    private final Locator Month = getPage().locator("#month");
    private final Locator Year = getPage().locator("#year");
    private final Locator FieldLabels = getPage().locator("#orderModal .form-group label").filter(new Locator.FilterOptions().setHasText(Pattern.compile("\\S")));
    private final Locator PurchaseButton = getPage().locator("#orderModal .modal-footer button", new Page.LocatorOptions().setHasText("Purchase"));
    private final Locator CloseButton = getPage().locator("#orderModal .modal-footer button", new Page.LocatorOptions().setHasText("Close"));
    private final Locator CloseIcon = getPage().locator("#orderModal .close");
    private final Locator ModalBackdrop = getPage().locator(".modal-backdrop");
    private final Locator NameLabels = getPage().locator("#orderModal label[for='name']");
    private final Locator OkButtonDuringAnimation = getPage().locator(".sweet-alert button.confirm");
    private final Locator Confirmation = getPage().locator(".sweet-alert");
    private final Locator ConfirmationTitle = getPage().locator(".sweet-alert h2");
    private final Locator ConfirmationDetails = getPage().locator(".sweet-alert p.lead");
    private final Locator OkButton = getPage().locator(".sweet-alert.visible button.confirm");  // clicks before the show animation ends are ignored by the site

    public PlaceOrderPage(Page page) {
        super(page);
    }

    public void fillOrderForm(String name, String country, String city, String creditCard, String month, String year) {
        fillTextInElement(Name, name);
        fillTextInElement(Country, country);
        fillTextInElement(City, city);
        fillTextInElement(CreditCard, creditCard);
        fillTextInElement(Month, month);
        fillTextInElement(Year, year);
    }

    public void fillName(String name) {
        fillTextInElement(Name, name);
    }

    public void fillCreditCard(String creditCard) {
        fillTextInElement(CreditCard, creditCard);
    }

    public void clickOnPurchase() {
        clickOnElement(PurchaseButton);
    }

    /**
     * Clicks Purchase and waits until the server has answered the request that empties the cart. The site
     * doesn't wait for it, so use this before reading the cart after an order. It doesn't check the result.
     */
    public void purchaseAndWaitForCartRequest() {
        getPage().waitForResponse(
                response -> response.url().contains("deletecart"),
                () -> clickOnElement(PurchaseButton));
    }

    /** Clicks Purchase and returns the native alert text ("Please fill out Name and Creditcard."). */
    public String purchaseAndGetAlertMessage() {
        return getAlertMessageAfter(() -> clickOnElement(PurchaseButton));
    }

    /**
     * Clicks Purchase and returns the native alert text if the site rejects the order, or null if it
     * confirms the order instead. Waits for whichever comes first, so a test of a missing validation
     * fails on its assertion right away instead of timing out.
     */
    public String purchaseAndGetAlertMessageOrNull() {
        String[] alertMessage = new String[1];
        getPage().onceDialog(dialog -> {
            alertMessage[0] = dialog.message();
            dialog.accept();
        });
        clickOnElement(PurchaseButton);
        getPage().waitForCondition(() -> alertMessage[0] != null || ConfirmationTitle.isVisible());
        return alertMessage[0];
    }

    public void clickOnClose() {
        clickOnElement(CloseButton);
    }

    public void clickOnOk() {
        clickOnElement(OkButton);
    }

    /**
     * Clicks OK on the purchase confirmation and waits for the page navigation that follows.
     * It doesn't check where the site goes: tests read getPage().url() and assert it.
     */
    public void confirmOrderAndReturnHome() {
        OkButton.waitFor();
        getPage().waitForRequest(request -> request.isNavigationRequest(), () -> clickOnElement(OkButton));
        getPage().waitForLoadState(LoadState.DOMCONTENTLOADED);
    }

    public String getConfirmationTitleText() {
        ConfirmationTitle.waitFor();
        return ConfirmationTitle.innerText();
    }

    /** Waits until the order modal is shown and returns its total line ("Total: 1550"). */
    public String getTotalText() {
        Total.waitFor();
        return Total.innerText();
    }

    public String getConfirmationDetailsText() {
        ConfirmationDetails.waitFor();
        return ConfirmationDetails.innerText();
    }

    public Locator getModal() {
        return Modal;
    }

    public Locator getModalTitle() {
        return ModalTitle;
    }

    public Locator getTotal() {
        return Total;
    }

    public Locator getFieldLabels() {
        return FieldLabels;
    }

    public Locator getName() {
        return Name;
    }

    public Locator getCountry() {
        return Country;
    }

    public Locator getCity() {
        return City;
    }

    public Locator getCreditCard() {
        return CreditCard;
    }

    public Locator getMonth() {
        return Month;
    }

    public Locator getYear() {
        return Year;
    }

    public Locator getPurchaseButton() {
        return PurchaseButton;
    }

    public Locator getCloseButton() {
        return CloseButton;
    }

    public Locator getConfirmation() {
        return Confirmation;
    }

    public Locator getConfirmationTitle() {
        return ConfirmationTitle;
    }

    public Locator getConfirmationDetails() {
        return ConfirmationDetails;
    }

    /** Text the browser rendered as bold inside the confirmation details (should be none). */
    public Locator getConfirmationDetailsBoldText() {
        return ConfirmationDetails.locator("b");
    }

    public Locator getOkButton() {
        return OkButton;
    }

    public void clickOnCloseIcon() {
        clickOnElement(CloseIcon);
    }

    /**
     * Clicks OK as soon as it appears, like a fast user. The click is forced because a normal Playwright
     * click waits for the show animation to end, which would hide BUG_DEMOBLAZE_018.
     */
    public void clickOnOkBeforeAnimationEnds() {
        OkButtonDuringAnimation.click(new Locator.ClickOptions().setForce(true));
    }

    /** Every label bound to the Name field. */
    public Locator getNameLabels() {
        return NameLabels;
    }

    /** Closes the modal with the Close button and waits until it and its backdrop are gone. */
    public void closeModal() {
        clickOnElement(CloseButton);
        Modal.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        ModalBackdrop.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    /**
     * Simulates a slow connection for the request that empties the cart after an order: it leaves the browser
     * the given time late. Call it before opening the cart page. Leaving the page earlier cancels the request.
     */
    public void delayCartEmptyingRequest(int milliseconds) {
        getPage().addInitScript("(() => {"
                + "const open = XMLHttpRequest.prototype.open, send = XMLHttpRequest.prototype.send;"
                + "XMLHttpRequest.prototype.open = function (method, url, ...rest) { this.requestUrl = String(url); return open.call(this, method, url, ...rest); };"
                + "XMLHttpRequest.prototype.send = function (body) {"
                + "  if (this.requestUrl.includes('deletecart')) { setTimeout(() => send.call(this, body), " + milliseconds + "); }"
                + "  else { send.call(this, body); }"
                + "};"
                + "})()");
    }
}
