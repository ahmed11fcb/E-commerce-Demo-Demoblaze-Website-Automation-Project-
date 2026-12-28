package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.regex.Pattern;

public class SignupPage extends BasePage {

    private final Locator Modal = getPage().locator("#signInModal");
    private final Locator ModalTitle = getPage().locator("#signInModalLabel");
    private final Locator Username = getPage().locator("#sign-username");
    private final Locator Password = getPage().locator("#sign-password");
    private final Locator SignupButton = getPage().locator("#signInModal .modal-footer button", new Page.LocatorOptions().setHasText("Sign up"));
    private final Locator CloseButton = getPage().locator("#signInModal .modal-footer button", new Page.LocatorOptions().setHasText("Close"));
    private final Locator FieldLabels = getPage().locator("#signInModal label").filter(new Locator.FilterOptions().setHasText(Pattern.compile("\\S")));
    private final Locator ModalBackdrop = getPage().locator(".modal-backdrop");
    private final Locator CloseIcon = getPage().locator("#signInModal .close");

    public SignupPage(Page page) {
        super(page);
    }

    public void signup(String username, String password) {
        fillCredentials(username, password);
        clickOnElement(SignupButton);
    }

    /** Fills the credentials without submitting them. */
    public void fillCredentials(String username, String password) {
        fillTextInElement(Username, username);
        fillTextInElement(Password, password);
    }

    /**
     * Signs up and returns the native alert text
     * ("Sign up successful.", "This user already exist.", "Please fill out Username and Password.").
     */
    public String signupAndGetAlertMessage(String username, String password) {
        return getAlertMessageAfter(() -> signup(username, password));
    }

    /** Signs up, waits until the modal is closed again and returns the alert text (used to create a user). */
    public String signupNewUser(String username, String password) {
        String alertMessage = signupAndGetAlertMessage(username, password);
        Modal.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        // Bootstrap ignores a new modal click until the closing backdrop is removed
        ModalBackdrop.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
        return alertMessage;
    }

    /** Closes the modal with the Close button and waits until it and its backdrop are gone. */
    public void closeModal() {
        clickOnElement(CloseButton);
        Modal.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        ModalBackdrop.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    public void fillPassword(String password) {
        fillTextInElement(Password, password);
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

    public Locator getFieldLabels() {
        return FieldLabels;
    }

    public Locator getModalTitle() {
        return ModalTitle;
    }

    public Locator getUsername() {
        return Username;
    }

    public Locator getPassword() {
        return Password;
    }

    public Locator getSignupButton() {
        return SignupButton;
    }

    public Locator getCloseButton() {
        return CloseButton;
    }
}
