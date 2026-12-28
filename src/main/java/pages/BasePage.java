package pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.TimeoutError;
import com.microsoft.playwright.options.BoundingBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BasePage {
    private Page page;

    public BasePage(Page page) {
        this.page = page;
    }

    public Page getPage() {
        return page;
    }

    public void setPage(Page page) {
        this.page = page;
    }

    public void clickOnElement(Locator locator) {
        locator.click();
    }

    public void fillTextInElement(Locator locator, String text) {
        locator.fill(text);
    }

    public Locator getElement(String locator)
    {
      return  page.locator(locator);
    }

    /**
     * Runs an action that triggers a native alert (demoblaze uses window.alert for most messages),
     * accepts the alert and returns its text.
     */
    public String getAlertMessageAfter(Runnable action) {
        String[] alertMessage = new String[1];
        getPage().onceDialog(dialog -> {
            alertMessage[0] = dialog.message();
            dialog.accept();
        });
        action.run();
        getPage().waitForCondition(() -> alertMessage[0] != null);
        return alertMessage[0];
    }

    /**
     * Starts recording native alerts (dismissing each one) and returns the live list of their texts.
     * Use it to check that an action shows no alert. Don't combine it with getAlertMessageAfter in the same test.
     */
    public List<String> recordDialogs() {
        List<String> dialogs = Collections.synchronizedList(new ArrayList<>());
        getPage().onDialog(dialog -> {
            dialogs.add(dialog.message());
            dialog.dismiss();
        });
        return dialogs;
    }

    /**
     * Starts recording console errors and returns the live list of their texts.
     * Errors of the About-us video player (VIDEOJS) are ignored: they come from the third-party player.
     */
    public List<String> recordConsoleErrors() {
        List<String> consoleErrors = Collections.synchronizedList(new ArrayList<>());
        getPage().onConsoleMessage(message -> {
            if (message.type().equals("error") && !message.text().contains("VIDEOJS")) {
                consoleErrors.add(message.text());
            }
        });
        return consoleErrors;
    }

    /**
     * Waits up to 5 s for the site to create the "user" cookie, the id of the guest's own cart,
     * and returns whether it exists. Without it the guest uses a cart shared with other visitors (BUG_DEMOBLAZE_016).
     */
    public boolean hasOwnGuestCartId() {
        try {
            getPage().waitForCondition(() -> getPage().context().cookies().stream()
                            .anyMatch(cookie -> "user".equals(cookie.name) && !cookie.value.isBlank()),
                    new Page.WaitForConditionOptions().setTimeout(5_000));
            return true;
        } catch (TimeoutError e) {
            return false;
        }
    }

    /** Whether the page can be scrolled sideways (content wider than the screen). */
    public boolean hasHorizontalScroll() {
        return (Boolean) getPage().evaluate("document.documentElement.scrollWidth > document.documentElement.clientWidth");
    }

    /**
     * Waits for the given modal and returns its visible fields and buttons (id or text) that are cut off sideways:
     * they start or end outside the form or outside the screen.
     */
    public List<String> getControlsCutOffIn(Locator modal) {
        Locator controls = modal.locator("input:visible, textarea:visible, button:visible");
        controls.first().waitFor();
        BoundingBox form = modal.locator(".modal-content").boundingBox();
        int screenWidth = ((Number) getPage().evaluate("window.innerWidth")).intValue();
        double left = Math.max(form.x, 0) - 1;  // 1 px for rounding
        double right = Math.min(form.x + form.width, screenWidth) + 1;
        return controls.all().stream()
                .filter(control -> {
                    BoundingBox box = control.boundingBox();
                    return box.x < left || box.x + box.width > right;
                })
                .map(control -> control.getAttribute("id") != null ? control.getAttribute("id") : control.innerText())
                .toList();
    }
}
