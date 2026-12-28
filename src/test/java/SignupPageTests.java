import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.LoginPage;
import pages.SignupPage;
import utils.Base;

import java.util.List;
import java.util.function.Consumer;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

/** Sign up (test-cases/demoblaze/sign-up.md). Every created username is unique per test. */
public class SignupPageTests extends Base {
    private final String ExistingUsername = "fady123";
    private final String ExistingPassword = "123";
    private final String UserDoesNotExistAlert = "User does not exist.";
    private final String TestPassword = "Qa12345";
    private final String SignupSuccessfulAlert = "Sign up successful.";
    private final String UserAlreadyExistsAlert = "This user already exist.";
    private final String FillOutFieldsAlert = "Please fill out Username and Password.";

    @DataProvider(name = "EmptyFieldsData", parallel = true)
    public Object[][] getEmptyFieldsData() {
        return new Object[][]
                {
                        {"", ""},
                        {"qa_su_" + System.nanoTime(), ""},
                        {"", TestPassword}
                };
    }

    @DataProvider(name = "CloseControls", parallel = true)
    public Object[][] getCloseControls() {
        return new Object[][]
                {
                        {"Close button", (Consumer<SignupPage>) SignupPage::clickOnClose},
                        {"x icon", (Consumer<SignupPage>) SignupPage::clickOnCloseIcon}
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

    /** TC_SIGNUP_001 */
    @Test
    public void VerifyThatGuestCanSignUpWithNewUniqueUsernameAndPassword() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(username, TestPassword);

        // Assert
        assertEquals(actualAlert, SignupSuccessfulAlert);
        assertThat(signupPage.getModal()).isHidden();
    }

    /** TC_SIGNUP_002 */
    @Test
    public void VerifyThatNewlySignedUpUserCanLogInWithSameCredentials() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnLogin();

        // Act
        loginPage.login(username, TestPassword);

        // Assert
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + username);
        assertThat(homePage.getLogoutLink()).isVisible();
        assertThat(homePage.getLoginLink()).isHidden();
        assertThat(homePage.getSignupLink()).isHidden();
    }

    /** TC_SIGNUP_003 */
    @Test
    public void VerifyThatSignUpIsRejectedWhenUsernameAlreadyExists() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(ExistingUsername, "AnyPass1");

        // Assert
        assertEquals(actualAlert, UserAlreadyExistsAlert);
        assertThat(signupPage.getModal()).isVisible();
    }

    /** TC_SIGNUP_003 (second expected result): the rejected sign-up leaves the existing account's password unchanged. */
    @Test
    public void VerifyThatRejectedSignUpDoesNotChangeExistingUserPassword() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        homePage.clickOnSignup();
        signupPage.signupAndGetAlertMessage(ExistingUsername, "AnyPass1");
        signupPage.closeModal();
        homePage.clickOnLogin();

        // Act
        loginPage.login(ExistingUsername, ExistingPassword);

        // Assert
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + ExistingUsername);
    }

    /** TC_SIGNUP_004 */
    @Test(dataProvider = "EmptyFieldsData")
    public void VerifyThatSignUpIsRejectedWhenRequiredFieldIsEmpty(String username, String password) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(username, password);

        // Assert
        assertEquals(actualAlert, FillOutFieldsAlert);
        assertThat(signupPage.getModal()).isVisible();
    }

    /** TC_SIGNUP_004 (row 2, second expected result): a sign-up rejected for an empty password creates no account. */
    @Test
    public void VerifyThatSignUpRejectedForEmptyPasswordCreatesNoAccount() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupAndGetAlertMessage(username, "");
        signupPage.closeModal();
        homePage.clickOnLogin();

        // Act
        String loginAlert = loginPage.loginAndGetAlertMessage(username, TestPassword);

        // Assert
        assertEquals(loginAlert, UserDoesNotExistAlert);
    }

    /** TC_SIGNUP_005 - known defect BUG_DEMOBLAZE_007 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_007: whitespace-only username and password are accepted")
    public void VerifyThatSignUpIsRejectedWhenUsernameAndPasswordContainOnlySpaces() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage("   ", "   ");

        // Assert
        assertEquals(actualAlert, FillOutFieldsAlert);
        assertThat(signupPage.getModal()).isVisible();
    }

    /** TC_SIGNUP_006 - known defect BUG_DEMOBLAZE_007 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_007: whitespace-only password is accepted")
    public void VerifyThatSignUpIsRejectedWhenPasswordContainsOnlySpaces() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(username, "   ");

        // Assert
        assertEquals(actualAlert, FillOutFieldsAlert);
    }

    /** TC_SIGNUP_007 - known defect BUG_DEMOBLAZE_008 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_008: username is not trimmed")
    public void VerifyThatLeadingAndTrailingSpacesInUsernameAreTrimmedOnSignUp() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(" " + username + " ", "Other123");

        // Assert
        assertEquals(actualAlert, UserAlreadyExistsAlert);
    }

    /** TC_SIGNUP_008 */
    @Test
    public void VerifyThatUsernameWithSpecialCharactersAndUnicodeIsDisplayedLiterally() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        LoginPage loginPage = new LoginPage(getPage());
        String username = "qa_<b>x</b>'\"é漢_" + System.nanoTime();
        homePage.clickOnSignup();
        String signupAlert = signupPage.signupNewUser(username, "p");
        homePage.clickOnLogin();

        // Act
        loginPage.login(username, "p");

        // Assert
        assertEquals(signupAlert, SignupSuccessfulAlert);
        assertThat(homePage.getWelcomeMessage()).hasText("Welcome " + username);
        assertThat(homePage.getWelcomeMessageBoldText()).hasCount(0);
    }

    /** TC_SIGNUP_009 */
    @Test
    public void VerifyThatOneCharacterPasswordIsAccepted() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(username, "p");

        // Assert
        assertEquals(actualAlert, SignupSuccessfulAlert);
    }

    /** TC_SIGNUP_010 */
    @Test
    public void VerifyThatVeryLongUsernameIsHandled() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        String username = "qa_su_" + System.nanoTime() + "_" + "a".repeat(300);
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(username, "p");

        // Assert
        assertEquals(actualAlert, SignupSuccessfulAlert);
    }

    /** TC_SIGNUP_011 */
    @Test
    public void VerifyThatSignUpDoesNotLogTheUserInAutomatically() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        homePage.clickOnSignup();

        // Act
        signupPage.signupNewUser(username, TestPassword);

        // Assert
        assertThat(homePage.getLoginLink()).isVisible();
        assertThat(homePage.getSignupLink()).isVisible();
        assertThat(homePage.getLogoutLink()).isHidden();
        assertThat(homePage.getWelcomeMessage()).isHidden();
    }

    /** TC_SIGNUP_012 */
    @Test
    public void VerifyThatSignUpModalShowsExpectedFieldsAndButtons() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());

        // Act
        homePage.clickOnSignup();

        // Assert
        assertThat(signupPage.getModalTitle()).hasText("Sign up");
        assertThat(signupPage.getFieldLabels()).hasText(new String[]{"Username:", "Password:"});
        assertThat(signupPage.getUsername()).hasValue("");
        assertThat(signupPage.getUsername()).isEnabled();
        assertThat(signupPage.getPassword()).hasValue("");
        assertThat(signupPage.getPassword()).isEnabled();
        assertThat(signupPage.getCloseButton()).isVisible();
        assertThat(signupPage.getSignupButton()).isVisible();
    }

    /** TC_SIGNUP_013 */
    @Test
    public void VerifyThatSignUpPasswordFieldIsMasked() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        homePage.clickOnSignup();

        // Act
        signupPage.fillPassword("Secret123");

        // Assert
        assertThat(signupPage.getPassword()).hasAttribute("type", "password");
    }

    /** TC_SIGNUP_014 */
    @Test(dataProvider = "CloseControls")
    public void VerifyThatSignUpModalClosesWithCloseControl(String closeControl, Consumer<SignupPage> clickOnCloseControl) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        List<String> dialogs = signupPage.recordDialogs();
        homePage.clickOnSignup();
        signupPage.getModalTitle().waitFor();

        // Act
        clickOnCloseControl.accept(signupPage);

        // Assert
        assertThat(signupPage.getModal()).isHidden();
        assertThat(homePage.getProductCards().first()).isVisible();
        assertTrue(dialogs.isEmpty(), "Unexpected alert: " + dialogs);
    }

    /** TC_SIGNUP_015 */
    @Test
    public void VerifyThatUsernameDifferingOnlyByCaseIsHandled() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        homePage.clickOnSignup();
        signupPage.signupNewUser(username, TestPassword);
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(username.toUpperCase(), TestPassword);

        // Assert
        assertEquals(actualAlert, SignupSuccessfulAlert);
    }

    /** TC_SIGNUP_016 */
    @Test(dataProvider = "StartPages")
    public void VerifyThatGuestCanSignUpFromProductAndCartPages(String startPage) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        String username = "qa_su_" + System.nanoTime();
        getPage().navigate(url + startPage);
        homePage.clickOnSignup();

        // Act
        String actualAlert = signupPage.signupAndGetAlertMessage(username, TestPassword);

        // Assert
        assertEquals(actualAlert, SignupSuccessfulAlert);
        assertThat(signupPage.getModal()).isHidden();
        assertThat(getPage()).hasURL(urlOf(startPage));
    }

    /** TC_SIGNUP_017 - known defect BUG_DEMOBLAZE_028 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_028: the Sign up form keeps the username and password after it is closed")
    public void VerifyThatSignUpModalIsEmptyWhenReopened() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        SignupPage signupPage = new SignupPage(getPage());
        homePage.clickOnSignup();
        signupPage.fillCredentials("qa_x", "Secret123");

        // Act
        signupPage.closeModal();
        homePage.clickOnSignup();

        // Assert
        assertThat(signupPage.getModalTitle()).isVisible();
        assertThat(signupPage.getUsername()).hasValue("");
        assertThat(signupPage.getPassword()).hasValue("");
    }
}
