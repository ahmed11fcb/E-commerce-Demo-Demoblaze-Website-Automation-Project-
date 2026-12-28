package utils;

import com.microsoft.playwright.Page;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Evidence of failed tests, used by the write-bug-report skill: target/evidence/&lt;test&gt;-&lt;id&gt;/ holds
 * screenshot.png, video.webm (only with -Dvideo=true) and test.txt (test name, end time, one parameter per line).
 * The folder is emptied at the start of each run. A problem while saving evidence never changes a test's result.
 */
public final class FailureEvidence {

    private static final Path Root = Paths.get("target", "evidence");
    private static final Path RawVideos = Root.resolve("raw-videos");

    static
    {
        deleteFolder(Root);
    }

    private FailureEvidence()
    {
    }

    public static boolean isVideoEnabled()
    {
        return Boolean.getBoolean("video");
    }

    /** Folder where Playwright records; a video is complete only after its browser context is closed. */
    public static Path rawVideos()
    {
        return RawVideos;
    }

    /** Saves the screenshot of a failed test. Call it while the page is still open. Returns its folder, or null. */
    public static Path saveScreenshot(ITestResult result, Page page)
    {
        try
        {
            String testName = result.getTestClass().getName() + "." + result.getMethod().getMethodName();
            Path folder = Files.createDirectories(Root.resolve(testName + "-" + UUID.randomUUID().toString().substring(0, 8)));
            List<String> details = new ArrayList<>();
            details.add(testName);
            details.add(String.valueOf(System.currentTimeMillis()));
            for (Object parameter : result.getParameters())
            {
                details.add(String.valueOf(parameter).replaceAll("[\\r\\n]+", " "));
            }
            Files.write(folder.resolve("test.txt"), details);
            page.screenshot(new Page.ScreenshotOptions().setPath(folder.resolve("screenshot.png")).setTimeout(10_000));
            return folder;
        }
        catch (IOException | RuntimeException e)
        {
            System.out.println("Could not save the failure screenshot: " + e.getMessage());
            return null;
        }
    }

    /** Keeps the video of a failed test in its evidence folder, or deletes it when folder is null. Call it after tearDown. */
    public static void keepOrDeleteVideo(Path video, Path folder)
    {
        if (video == null) return;
        try
        {
            if (folder == null) Files.deleteIfExists(video);
            else Files.move(video, folder.resolve("video.webm"), StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException e)
        {
            System.out.println("Could not store the test video: " + e.getMessage());
        }
    }

    private static void deleteFolder(Path folder)
    {
        if (!Files.exists(folder)) return;
        try (Stream<Path> files = Files.walk(folder))
        {
            for (Path file : files.sorted(Comparator.reverseOrder()).toList())
            {
                Files.delete(file);
            }
        }
        catch (IOException e)
        {
            System.out.println("Could not empty " + folder + ": " + e.getMessage());
        }
    }
}
