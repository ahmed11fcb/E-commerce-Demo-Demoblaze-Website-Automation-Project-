import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;
import pages.SignupPage;
import utils.Base;

import java.util.List;
import java.util.function.Consumer;
import java.util.regex.Pattern;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Log in / Log out (test-cases/demoblaze/login-logout.md). fady123 is used read-only. */
public class LoginPageTests extends Base {
    private final String ValidUsername = "fady123";
    private final String ValidPassword = "123";
    private final String TestPassword = "Qa12345";

    @DataProvider(name = "InvalidLoginData", parallel = true)
    public Object[][] getInvalidLoginData() {
        return new Object[][]
                {
                        {"fady123", "afaf", "Wrong password."},
                        {"fady123", "wrong", "Wrong password."},
                        {"ahmed123", "123", "Wrong password."},
                        {"ahmed123", "afaf", "Wrong password."},
                        {"qa_no_such_user_01", "123", "User does not exist."},
                        {"qa_nouser_" + System.nanoTime(), "123", "User does not exist."}
                };
    }

    @DataProvider(name = "EmptyFieldsData", parallel = true)
    public Object[][] getEmptyFieldsData() {
        return new Object[][]
                {
                        {"", ""},
                        {"fady123", ""},
                        {"", "123"}
                };
    }

    @DataProvider(name = "PaddedPasswordData", parallel = true)
    public Object[][] getPaddedPasswordData() {
        return new Object[][]
                {
                        {" 123"},
                        {"123 "}
                };
    }

    @DataProvider(name = "CloseControls", parallel = true)
    public Object[][] getCloseControls() {
        return new Object[][]
                {
                        {"Close button", (Consumer<LoginPage>) LoginPage::clickOnClose},
                        {"x icon", (Consumer<LoginPage>) LoginPage::clickOnCloseIcon}
                };
    }

    @DataProvider(name = "StartPages", parallel = true)
    public Object[][] getStartPages() {
        return new Object[][]
                {
                        {"prod.html?idp_=5"},
                        {"cart.html"}
                };
    }

    @DataProvider(name = "PasswordsWithWrongLetterCase", parallel = true)
    public Object[][] getPasswordsWithWrongLetterCase() {
        return new Object[][]
                {
                        {"qa12345"},
                        {"QA12345"}
                };
    }

    /** TC_LOGIN_001 */
    @Test
    public void VerifyThatUserCanLoginWithValidCredentials() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        String expectedWelcomeMessage = "Welcome " + ValidUsername;
        homePage.clickOnLogin();

        // Act
        loginPage.login(ValidUsername, ValidPassword);

        // Assert
        assertThat(homePage.getWelcomeMessage()).isVisible();
        assertThat(homePage.getWelcomeMessage()).hasText(expectedWelcomeMessage);
        assertThat(loginPage.getModal()).isHidden();
        assertThat(homePage.getLogoutLink()).isVisible();
        assertThat(homePage.getLoginLink()).isHidden();
        assertThat(homePage.getSignupLink()).isHidden();
    }

    /** TC_LOGIN_002 */
    @Test(dataProvider = "InvalidLoginData")
    public void VerifyThatUserCannotLoginWithInvalidCredentials(String username, String password, String expectedAlert) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();

        // Act
        String actualAlert = loginPage.loginAndGetAlertMessage(username, password);

        // Assert
        assertEquals(actualAlert, expectedAlert);
        assertThat(homePage.getWelcomeMessage()).isHidden();
        assertThat(loginPage.getModal()).isVisible();
    }

    /** TC_LOGIN_003 */
    @Test(dataProvider = "EmptyFieldsData")
    public void VerifyThatLoginIsRejectedWhenRequiredFieldIsEmpty(String username, String password) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();

        // Act
        String actualAlert = loginPage.loginAndGetAlertMessage(username, password);

        // Assert
        assertEquals(actualAlert, "Please fill out Username and Password.");
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }

    /** TC_LOGIN_004 */
    @Test(dataProvider = "PaddedPasswordData")
    public void VerifyThatPasswordIsWhitespaceSensitive(String password) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();

        // Act
        String actualAlert = loginPage.loginAndGetAlertMessage(ValidUsername, password);

        // Assert
        assertEquals(actualAlert, "Wrong password.");
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }

    /** TC_LOGIN_005 (observed behaviour; trimming is an open question, see BUG_DEMOBLAZE_008) */
    @Test
    public void VerifyThatUsernameWithLeadingAndTrailingSpacesIsNotFound() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();

        // Act
        String actualAlert = loginPage.loginAndGetAlertMessage(" " + ValidUsername + " ", ValidPassword);

        // Assert
        assertEquals(actualAlert, "User does not exist.");
    }

    /** TC_LOGIN_006 */
    @Test
    public void VerifyThatInjectionLikeInputIsTreatedAsPlainText() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();

        // Act
        String actualAlert = loginPage.loginAndGetAlertMessage(ValidUsername, "' OR '1'='1");

        // Assert
        assertEquals(actualAlert, "Wrong password.");
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }

    /** TC_LOGIN_007 */
    @Test
    public void VerifyThatLoginSessionPersistsAfterPageReload() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(ValidUsername, ValidPassword);

        // Act
        getPage().reload();

        // Assert
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + ValidUsername);
        assertThat(homePage.getLogoutLink()).isVisible();
    }

    /** TC_LOGIN_008 */
    @Test
    public void VerifyThatLoginSessionPersistsWhenNavigatingToCartPage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(ValidUsername, ValidPassword);

        // Act
        homePage.clickOnCart();

        // Assert
        assertThat(getPage()).hasURL(url + "cart.html");
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + ValidUsername);
    }

    /** TC_LOGIN_009 */
    @Test
    public void VerifyThatLoginPasswordFieldIsMasked() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();

        // Act
        loginPage.fillPassword(ValidPassword);

        // Assert
        assertThat(loginPage.getPassword()).hasAttribute("type", "password");
    }

    /** TC_LOGIN_010 - known defect BUG_DEMOBLAZE_013 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_013: Enter does not submit the Log in form")
    public void VerifyThatPressingEnterInPasswordFieldSubmitsTheLogin() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();

        // Act
        loginPage.loginWithEnterKey(ValidUsername, ValidPassword);

        // Assert
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + ValidUsername);
    }

    /** TC_LOGIN_011 */
    @Test(dataProvider = "CloseControls")
    public void VerifyThatLoginModalClosesWithCloseControl(String closeControl, Consumer<LoginPage> clickOnCloseControl) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        List<String> dialogs = loginPage.recordDialogs();
        homePage.clickOnLogin();
        loginPage.getModalTitle().waitFor();

        // Act
        clickOnCloseControl.accept(loginPage);

        // Assert
        assertThat(loginPage.getModal()).isHidden();
        assertThat(homePage.getLoginLink()).isVisible();
        assertThat(homePage.getWelcomeMessage()).isHidden();
        assertTrue(dialogs.isEmpty(), "Unexpected alert: " + dialogs);
    }

    /** TC_LOGIN_012 */
    @Test
    public void VerifyThatLoginModalShowsExpectedFieldsAndButtons() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());

        // Act
        homePage.clickOnLogin();

        // Assert
        assertThat(loginPage.getModalTitle()).hasText("Log in");
        assertThat(loginPage.getFieldLabels()).hasText(new String[]{"Username:", "Password:"});
        assertThat(loginPage.getUsername()).hasValue("");
        assertThat(loginPage.getPassword()).hasValue("");
        assertThat(loginPage.getCloseButton()).isVisible();
        assertThat(loginPage.getLoginButton()).isVisible();
    }

    /** TC_LOGOUT_001 */
    @Test
    public void VerifyThatLoggedInUserCanLogOut() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(ValidUsername, ValidPassword);

        // Act
        homePage.clickOnLogout();

        // Assert
        assertThat(getPage()).hasURL(url + "index.html");
        assertThat(homePage.getLoginLink()).isVisible();
        assertThat(homePage.getSignupLink()).isVisible();
        assertThat(homePage.getLogoutLink()).isHidden();
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }

    /** TC_LOGOUT_002 */
    @Test
    public void VerifyThatUserStaysLoggedOutAfterBrowserBackAndReload() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();
        loginPage.loginSuccessfully(ValidUsername, ValidPassword);
        homePage.clickOnCart();
        getPage().waitForURL(url + "cart.html");
        homePage.logout();

        // Act
        getPage().goBack();
        getPage().reload();

        // Assert
        assertThat(getPage()).hasURL(Pattern.compile("cart\\.html"));
        assertThat(homePage.getLoginLink()).isVisible();
        assertThat(homePage.getSignupLink()).isVisible();
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }

    /** TC_LOGIN_013 */
    @Test(dataProvider = "StartPages")
    public void VerifyThatUserCanLogInFromProductAndCartPages(String startPage) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        getPage().navigate(url + startPage);
        homePage.clickOnLogin();

        // Act
        loginPage.login(ValidUsername, ValidPassword);

        // Assert
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + ValidUsername);
        assertThat(homePage.getLogoutLink()).isVisible();
        assertThat(homePage.getLoginLink()).isHidden();
        assertThat(getPage()).hasURL(urlOf(startPage));
    }

    /** TC_LOGIN_014 */
    @Test(dataProvider = "PasswordsWithWrongLetterCase")
    public void VerifyThatLoginIsRejectedWhenPasswordDiffersOnlyByLetterCase(String password) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        String username = "qa_login_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnLogin();

        // Act
        String actualAlert = loginPage.loginAndGetAlertMessage(username, password);

        // Assert
        assertEquals(actualAlert, "Wrong password.");
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }

    /** TC_LOGIN_015 - known defect BUG_DEMOBLAZE_020 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_020: the Log in form keeps the username and password after it is closed")
    public void VerifyThatLoginModalIsEmptyWhenReopened() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnLogin();
        loginPage.fillCredentials("qa_x", "Secret123");

        // Act
        loginPage.closeModal();
        homePage.clickOnLogin();

        // Assert
        assertThat(loginPage.getModalTitle()).isVisible();
        assertThat(loginPage.getUsername()).hasValue("");
        assertThat(loginPage.getPassword()).hasValue("");
    }

    /** TC_LOGIN_016 */
    @Test
    public void VerifyThatUserWithInvalidSavedLoginCanLogInAgain() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        loginPage.saveInvalidLogin(url);
        loginPage.getAlertMessageAfter(() -> getPage().navigate(url));  // the alert shows that the site rejected the saved login

        // Act
        homePage.clickOnLogin();
        loginPage.login(ValidUsername, ValidPassword);

        // Assert
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + ValidUsername);
        assertThat(homePage.getLogoutLink()).isVisible();
    }

    /** TC_LOGIN_017 (the server's "expired" reply is simulated) */
    @Test
    public void VerifyThatUserWithExpiredLoginIsAskedToLogInAgain() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        loginPage.simulateExpiredLogin(url);

        // Act
        String actualAlert = loginPage.getAlertMessageAfter(() -> getPage().navigate(url));

        // Assert
        assertEquals(actualAlert, "Your token has expired, please login again.");
        assertThat(homePage.getLoginLink()).isVisible();
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }
}
