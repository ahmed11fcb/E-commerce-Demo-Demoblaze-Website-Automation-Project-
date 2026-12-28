import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.ContactPage;
import pages.HomePage;
import utils.Base;

import java.util.List;
import java.util.function.Consumer;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

/** Contact (test-cases/demoblaze/contact.md). */
public class ContactPageTests extends Base {
    private final String ThanksAlert = "Thanks for the message!!";

    @DataProvider(name = "InvalidEmails", parallel = true)
    public Object[][] getInvalidEmails() {
        return new Object[][]
                {
                        {"not-an-email"},
                        {"qa@"}
                };
    }

    @DataProvider(name = "CloseControls", parallel = true)
    public Object[][] getCloseControls() {
        return new Object[][]
                {
                        {"Close button", (Consumer<ContactPage>) ContactPage::clickOnClose},
                        {"x icon", (Consumer<ContactPage>) ContactPage::clickOnCloseIcon}
                };
    }

    /** TC_CONTACT_001 */
    @Test
    public void VerifyThatMessageWithAllFieldsFilledIsSent() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        long suffix = System.nanoTime();
        homePage.clickOnContact();
        contactPage.fillContactForm("qa.explore+" + suffix + "@example.com", "QA Explore", "qa_explore test message " + suffix);

        // Act
        String actualAlert = contactPage.sendMessageAndGetAlertMessage();

        // Assert
        assertEquals(actualAlert, ThanksAlert);
        assertThat(contactPage.getModal()).isHidden();
    }

    /** TC_CONTACT_002 */
    @Test
    public void VerifyThatContactFormIsClearedAfterSending() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        long suffix = System.nanoTime();
        homePage.clickOnContact();
        contactPage.fillContactForm("qa.explore+" + suffix + "@example.com", "QA Explore", "qa_explore test message " + suffix);
        contactPage.sendMessageAndGetAlertMessage();
        contactPage.waitForModalToClose();

        // Act
        homePage.clickOnContact();

        // Assert
        assertThat(contactPage.getContactEmail()).hasValue("");
        assertThat(contactPage.getContactName()).hasValue("");
        assertThat(contactPage.getMessage()).hasValue("");
    }

    /** TC_CONTACT_003 - known defect BUG_DEMOBLAZE_009 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_009: contact form sends with all fields empty")
    public void VerifyThatSendingWithAllFieldsEmptyIsRejected() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        homePage.clickOnContact();

        // Act
        String actualAlert = contactPage.sendMessageAndGetAlertMessage();

        // Assert
        assertNotEquals(actualAlert, ThanksAlert);
        assertThat(contactPage.getModal()).isVisible();
    }

    /** TC_CONTACT_004 - known defect BUG_DEMOBLAZE_009 */
    @Test(dataProvider = "InvalidEmails", groups = "knownBug",
            description = "BUG_DEMOBLAZE_009: invalid email format is accepted")
    public void VerifyThatInvalidEmailFormatIsRejected(String email) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        homePage.clickOnContact();
        contactPage.fillContactForm(email, "QA Explore", "hello");

        // Act
        String actualAlert = contactPage.sendMessageAndGetAlertMessage();

        // Assert
        assertNotEquals(actualAlert, ThanksAlert);
        assertThat(contactPage.getModal()).isVisible();
    }

    /** TC_CONTACT_005 */
    @Test
    public void VerifyThatSpecialCharactersAndUnicodeAreAcceptedInNameAndMessage() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        List<String> consoleErrors = contactPage.recordConsoleErrors();
        homePage.clickOnContact();
        contactPage.fillContactForm("qa.explore+" + System.nanoTime() + "@example.com", "QA <b>Explore</b> é漢", "Ünïcødé ' \" <i>test</i>");

        // Act
        String actualAlert = contactPage.sendMessageAndGetAlertMessage();

        // Assert
        assertEquals(actualAlert, ThanksAlert);
        assertTrue(consoleErrors.isEmpty(), "Console errors: " + consoleErrors);
    }

    /** TC_CONTACT_006 */
    @Test(dataProvider = "CloseControls")
    public void VerifyThatContactModalClosesWithoutSending(String closeControl, Consumer<ContactPage> clickOnCloseControl) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        List<String> dialogs = contactPage.recordDialogs();
        homePage.clickOnContact();
        contactPage.fillMessage("draft");

        // Act
        clickOnCloseControl.accept(contactPage);

        // Assert
        assertThat(contactPage.getModal()).isHidden();
        assertTrue(dialogs.isEmpty(), "Unexpected alert: " + dialogs);
    }

    /** TC_CONTACT_007 - known defect BUG_DEMOBLAZE_012 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_012: Contact Email label is bound to the name input")
    public void VerifyThatContactModalShowsExpectedLabelledFields() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());

        // Act
        homePage.clickOnContact();

        // Assert
        assertThat(contactPage.getModalTitle()).hasText("New message");
        assertThat(contactPage.getLabels()).hasText(new String[]{"Contact Email:", "Contact Name:", "Message:"});
        assertThat(contactPage.getContactEmailLabel()).hasAttribute("for", "recipient-email");
    }

    /** TC_CONTACT_008 - known defect BUG_DEMOBLAZE_021 */
    @Test(groups = "knownBug", description = "BUG_DEMOBLAZE_021: the contact form thanks the visitor but sends nothing")
    public void VerifyThatContactMessageIsSentToTheServer() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        ContactPage contactPage = new ContactPage(getPage());
        String suffix = String.valueOf(System.nanoTime());
        String message = "qa_explore_" + suffix;
        homePage.clickOnContact();
        contactPage.fillContactForm("qa.explore+" + suffix + "@example.com", "QA Explore", message);

        // Act
        boolean messageSent = contactPage.sendMessageAndCheckItWasSent(message);

        // Assert
        assertTrue(messageSent, "No request with the message reached the server");
    }
}
