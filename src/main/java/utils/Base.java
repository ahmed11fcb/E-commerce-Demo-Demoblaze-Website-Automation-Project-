package utils;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Pattern;

/**
 * Parent of every test class. Thread-safe for TestNG parallel execution:
 * each test thread owns its own browser session, stored in a ThreadLocal.
 * Tests must use getPage() and must not keep page objects or other mutable state in instance fields.
 */
public class Base {

    private static final ThreadLocal<BrowserFactory> browserFactory = new ThreadLocal<>();

    static
    {
        // demoblaze is a slow public demo; give web-first assertions more time than the 5 s default, especially in parallel runs
        PlaywrightAssertions.setDefaultAssertionTimeout(10_000);
    }

    protected final Properties properties = ConfigReader.getInstance().intiProp();
    protected final String url = properties.getProperty("url");

    @BeforeMethod(alwaysRun = true)
    public void SetUp()
    {
        BrowserFactory factory = new BrowserFactory();
        browserFactory.set(factory);
        factory.openBrowser(properties);
        getPage().navigate(url);
        waitForGuestCartCookie();
    }

    /**
     * demoblaze identifies a guest's cart by the "user" cookie, which index.js creates only after an
     * extra config.json request, i.e. after the page has loaded. A guest add-to-cart made before the
     * cookie exists is sent with an empty cookie and lands in one anonymous cart shared by every
     * session, so parallel tests would see each other's products. Wait for it so each test has its own cart.
     */
    private void waitForGuestCartCookie()
    {
        getPage().waitForCondition(() -> getPage().context().cookies().stream()
                .anyMatch(cookie -> "user".equals(cookie.name)));
    }

    public Page getPage()
    {
        return browserFactory.get().getPage();
    }

    /**
     * Pattern for the URL of a page such as "cart.html", with the "#" that navbar links may add.
     * Not Pattern.quote: Playwright runs the regex in the browser, which has no \\Q..\\E.
     */
    protected Pattern urlOf(String pagePath)
    {
        return Pattern.compile("^" + (url + pagePath).replace(".", "\\.").replace("?", "\\?") + "#?$");
    }

    @AfterMethod(alwaysRun = true)
    public void close(ITestResult result)
    {
            BrowserFactory factory = browserFactory.get();
            if (factory != null)
            {
                Path evidence = null;
                Path video = null;
                try
                {
                    Page page = factory.getPage();
                    if (page != null)
                    {
                        if (result.getStatus() == ITestResult.FAILURE) evidence = FailureEvidence.saveScreenshot(result, page);
                        if (FailureEvidence.isVideoEnabled()) video = page.video().path();
                    }
                }
                finally
                {
                    browserFactory.remove();
                    factory.tearDown();
                    FailureEvidence.keepOrDeleteVideo(video, evidence);
                }
            }
    }
}
