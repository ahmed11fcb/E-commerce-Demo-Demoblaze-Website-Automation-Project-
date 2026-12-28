import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.AboutUsPage;
import pages.HomePage;
import utils.Base;

import java.util.function.Consumer;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

/**
 * About us (test-cases/demoblaze/about-us.md).
 * TC_ABOUT_002 and TC_ABOUT_004 (video playback / audio) are manual only.
 */
public class AboutUsPageTests extends Base {

    @DataProvider(name = "CloseControls", parallel = true)
    public Object[][] getCloseControls() {
        return new Object[][]
                {
                        {"Close button", (Consumer<AboutUsPage>) AboutUsPage::clickOnClose},
                        {"x icon", (Consumer<AboutUsPage>) AboutUsPage::clickOnCloseIcon}
                };
    }

    /** TC_ABOUT_001 */
    @Test
    public void VerifyThatAboutUsOpensModalWithVideoPlayer() {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        AboutUsPage aboutUsPage = new AboutUsPage(getPage());

        // Act
        homePage.clickOnAboutUs();

        // Assert
        assertThat(aboutUsPage.getModalTitle()).hasText("About us");
        assertThat(aboutUsPage.getVideo()).isAttached();
        assertThat(aboutUsPage.getPlayButton()).isVisible();
        assertThat(aboutUsPage.getPlayButton()).hasAttribute("title", "Play Video");
        assertThat(aboutUsPage.getCloseButton()).isVisible();
    }

    /** TC_ABOUT_003 */
    @Test(dataProvider = "CloseControls")
    public void VerifyThatAboutUsModalClosesWithCloseControl(String closeControl, Consumer<AboutUsPage> clickOnCloseControl) {
        // Arrange
        HomePage homePage = new HomePage(getPage());
        AboutUsPage aboutUsPage = new AboutUsPage(getPage());
        homePage.clickOnAboutUs();
        aboutUsPage.getModalTitle().waitFor();

        // Act
        clickOnCloseControl.accept(aboutUsPage);

        // Assert
        assertThat(aboutUsPage.getModal()).isHidden();
        assertThat(homePage.getNavbarLink("Cart")).isVisible();
    }
}
