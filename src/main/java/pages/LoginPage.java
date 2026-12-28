package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.options.Cookie;
import com.microsoft.playwright.options.WaitForSelectorState;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class LoginPage extends BasePage {

    private final Locator Modal = getPage().locator("#logInModal");
    private final Locator ModalTitle = getPage().locator("#logInModalLabel");
    private final Locator Username = getPage().locator("#loginusername");
    private final Locator Password = getPage().locator("#loginpassword");
    private final Locator LoginButton = getPage().locator("//button[text()='Log in']");
    private final Locator CloseButton = getPage().locator("#logInModal .modal-footer button", new Page.LocatorOptions().setHasText("Close"));
    private final Locator FieldLabels = getPage().locator("#logInModal label").filter(new Locator.FilterOptions().setHasText(Pattern.compile("\\S")));
    private final Locator CloseIcon = getPage().locator("#logInModal .close");
    private final Locator ModalBackdrop = getPage().locator(".modal-backdrop");


    public LoginPage(Page page) {
        super(page);
    }

    public void login(String username, String password) {
        fillCredentials(username, password);
        clickOnElement(LoginButton);
    }

    /** Logs in and waits until the navbar shows the welcome message (used to reach the "logged in" precondition). */
    public void loginSuccessfully(String username, String password) {
        login(username, password);
        new HomePage(getPage()).getWelcomeMessage().waitFor();
    }

    /** Fills the credentials and submits with the Enter key instead of the Log in button. */
    public void loginWithEnterKey(String username, String password) {
        fillCredentials(username, password);
        Password.press("Enter");
    }

    /**
     * Logs in and returns the text of the native alert demoblaze shows for a rejected login
     * (e.g. "Wrong password." or "User does not exist.").
     */
    public String loginAndGetAlertMessage(String username, String password) {
        return getAlertMessageAfter(() -> login(username, password));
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

    public Locator getLoginButton() {
        return LoginButton;
    }

    public Locator getCloseButton() {
        return CloseButton;
    }

    /** Fills the credentials without submitting them. */
    public void fillCredentials(String username, String password) {
        fillTextInElement(Username, username);
        fillTextInElement(Password, password);
    }

    /** Closes the modal with the Close button and waits until it and its backdrop are gone. */
    public void closeModal() {
        clickOnElement(CloseButton);
        Modal.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.HIDDEN));
        ModalBackdrop.waitFor(new Locator.WaitForOptions().setState(WaitForSelectorState.DETACHED));
    }

    /** Stores a login cookie that the server does not accept. It takes effect when a page is opened. */
    public void saveInvalidLogin(String baseUrl) {
        getPage().context().addCookies(List.of(new Cookie("tokenp_", "cWFfY292X2ludmFsaWQ").setUrl(baseUrl)));
    }

    /** Stores a login cookie and makes the server's login check answer that it has expired. */
    public void simulateExpiredLogin(String baseUrl) {
        saveInvalidLogin(baseUrl);
        getPage().route("**/check", route -> route.fulfill(new Route.FulfillOptions()
                .setContentType("application/json")
                .setHeaders(Map.of("Access-Control-Allow-Origin", "*"))
                .setBody("{\"errorMessage\":\"Token has expired\"}")));
    }
}
