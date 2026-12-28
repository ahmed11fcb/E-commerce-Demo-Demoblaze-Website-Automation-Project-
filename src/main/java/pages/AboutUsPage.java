package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class AboutUsPage extends BasePage {

    private final Locator Modal = getPage().locator("#videoModal");
    private final Locator ModalTitle = getPage().locator("#videoModal .modal-title");  // not #videoModalLabel: the product and cart pages use another id
    private final Locator PlayButton = getPage().locator("#videoModal .vjs-big-play-button");
    private final Locator Video = getPage().locator("#videoModal video");
    private final Locator CloseButton = getPage().locator("#videoModal .modal-footer button", new Page.LocatorOptions().setHasText("Close"));
    private final Locator CloseIcon = getPage().locator("#videoModal .close");

    public AboutUsPage(Page page) {
        super(page);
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

    public Locator getPlayButton() {
        return PlayButton;
    }

    public Locator getVideo() {
        return Video;
    }

    public Locator getCloseButton() {
        return CloseButton;
    }

    /** Waits until the modal is shown and returns its title. */
    public String getModalTitleText() {
        ModalTitle.waitFor();
        return ModalTitle.innerText();
    }
}
