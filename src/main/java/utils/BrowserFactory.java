package utils;

import com.microsoft.playwright.*;

import java.util.List;
import java.util.Properties;

/**
 * One BrowserFactory = one isolated browser session (Playwright, Browser, BrowserContext, Page).
 * Playwright objects are not thread-safe, so every test thread gets its own instance through Base.
 */
public class BrowserFactory {
    private Playwright playwright;
    private Browser browser;
    private BrowserContext browserContext;
    private Page page;

    public Page openBrowser(Properties pro) {
        String browserName = pro.getProperty("browser").trim();
        boolean Headless = Boolean.parseBoolean(pro.getProperty("headless"));
        playwright = Playwright.create();

        switch (browserName) {
            case "chromium":
                browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(Headless).setArgs(List.of("--start-maximized")));
                break;
            case "firefox":
                browser = playwright.firefox().launch(new BrowserType.LaunchOptions().setHeadless(Headless).setArgs(List.of("--start-maximized")));
                break;
            default:
                throw new IllegalArgumentException("This is not browser name");
        }
        Browser.NewContextOptions contextOptions = new Browser.NewContextOptions().setViewportSize(null);
        if (FailureEvidence.isVideoEnabled())
        {
            contextOptions.setRecordVideoDir(FailureEvidence.rawVideos()).setRecordVideoSize(1280, 720);
        }
        browserContext=browser.newContext(contextOptions);
        page=browserContext.newPage();
        return page;
    }

    public Page getPage() {
        return page;
    }

    public void tearDown()
    {
        if (browserContext != null) browserContext.close();
        if (browser != null) browser.close();
        if (playwright != null) playwright.close();
    }
}
