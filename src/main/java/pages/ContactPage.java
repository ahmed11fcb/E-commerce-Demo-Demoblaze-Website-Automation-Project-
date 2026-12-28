package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.WaitForSelectorState;

public class ContactPage extends BasePage {

    private final Locator Modal = getPage().locator("#exampleModal");
    private final Locator ModalTitle = getPage().locator("#exampleModalLabel");
    private final Locator ContactEmail = getPage().locator("#recipient-email");
    private final Locator ContactName = getPage().locator("#recipient-name");
    private final Locator Message = getPage().locator("#message-text");
    private final Locator Labels = getPage().locator("#exampleModal label");
    private final Locator ContactEmailLabel = getPage().locator("#exampleModal label", new Page.LocatorOptions().setHasText("Contact Email:"));
    private final Locator SendMessageButton = getPage().locator("#exampleModal .modal-footer button", new Page.LocatorOptions().setHasText("Send message"));
    private final Locator CloseButton = getPage().locator("#exampleModal .modal-footer button", new Page.LocatorOptions().setHasText("Close"));
    private final Locator CloseIcon = getPage().locator("#exampleModal .close");
    private final Locator ModalBackdrop = getPage().locator(".modal-backdrop");

    public ContactPage(Page page) {
        super(page);
    }

    public void fillContactForm(String email, String name, String message) {
        fillTextInElement(ContactEmail, email);
        fillTextInElement(ContactName, name);
        fillTextInElement(Message, message);
    }

    public void fillMessage(String message) {
        fillTextInElement(Message, message);
    }

    /** Clicks Send message and returns the native alert text ("Thanks for the message!!"). */
    public String sendMessageAndGetAlertMessage() {
        return getAlertMessageAfter(() -> clickOnElement(SendMessageButton));
    }

    public void waitForModalToClose() {
        Modal.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        ModalBackdrop.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    public void clickOnClose() {
        clickOnElement(CloseButton);
    }

    public void clickOnCloseIcon() {
        clickOnElement(CloseIcon);
    }

    public Locator getModal() {
        return Modal;
    }

    public Locator getModalTitle() {
        return ModalTitle;
    }

    public Locator getContactEmail() {
        return ContactEmail;
    }

    public Locator getContactName() {
        return ContactName;
    }

    public Locator getMessage() {
        return Message;
    }

    public Locator getLabels() {
        return Labels;
    }

    public Locator getContactEmailLabel() {
        return ContactEmailLabel;
    }

    /**
     * Clicks Send message and returns whether, within 10 s, the server accepted a request that contains the
     * given text. Use a unique text without spaces, so it is found however the request is encoded.
     */
    public boolean sendMessageAndCheckItWasSent(String uniqueText) {
        try {
            getPage().waitForResponse(
                    response -> response.ok() && (response.url().contains(uniqueText)
                            || (response.request().postData() != null && response.request().postData().contains(uniqueText))),
                    new Page.WaitForResponseOptions().setTimeout(10_000),
                    () -> clickOnElement(SendMessageButton));
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }
}
