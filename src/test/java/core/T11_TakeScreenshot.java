package core;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class T11_TakeScreenshot {
    /** Browser instance for the current test. Created in setup(), closed in teardown(). */
    WebDriver d;
    /**
     * Opens a new Chrome browser and maximises it before each test method.
     */
    @BeforeMethod
    public void setup() {
        d=new ChromeDriver();
        d.manage().window().maximize();
    }

    @Test
    public void captureGoogleScreenshot() throws IOException {
        // 1. Open Google
        d.get("https://google.com");

        // 2. Capture the screenshot as a temporary File object
        TakesScreenshot ts = (TakesScreenshot) d;
        File tempScreenshot = ts.getScreenshotAs(OutputType.FILE);

        // 3. Create the destination folder if it does not already exist
        Path screenshotDir = Paths.get(System.getProperty("user.dir"), "screenshots");
        Files.createDirectories(screenshotDir);

        // 4. Copy the temporary screenshot file to the local destination
        Path destinationPath = screenshotDir.resolve("google_home.png");
        Files.copy(tempScreenshot.toPath(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Screenshot saved at: " + destinationPath.toAbsolutePath());
    }

    /**
     * Closes all browser windows and ends the session after each test.
     *
     * <p>{@code alwaysRun = true} runs this even if the setup or the test fails.
     * The null check avoids a NullPointerException if the browser never started.</p>
     */
    @AfterMethod(alwaysRun = true)
    public void teardown() {
        if(d!=null) {
            d.quit();
        }
    }
}
