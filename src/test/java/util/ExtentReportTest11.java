package util;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;

/**
 * Creates an Extent HTML report for three tests: one pass, one fail, one skip.
 *
 * <p>Main objects:
 * <ul>
 *   <li>ExtentReports       - the whole report (the book)</li>
 *   <li>ExtentTest          - one test entry in the report (one page)</li>
 *   <li>ExtentSparkReporter - creates the HTML file (the printer)</li>
 * </ul>
 *
 * <p>Order in which TestNG runs the methods:
 * <pre>
 * startReport()                  once, before all tests
 *    startTest()                 before every test
 *       the test method
 *    logResult()                 after every test
 * endReport()                    once, after all tests
 * </pre>
 *
 * <p>Output: reports/extent-report.html, inside the project folder.
 *
 * <p>Trick to remember: Attach, Create, Log, Flush.
 */
public class ExtentReportTest11 {

    private WebDriver d;            // the browser, shared by all tests in this class
    private ExtentReports extent;   // the whole report
    private ExtentTest test;        // the entry of the test that is running now

    /**
     * Creates the report and opens the browser. Runs once, before all tests.
     *
     * <p>Steps:
     * <ol>
     *   <li>Create the "reports" folder. No error if it already exists.</li>
     *   <li>Create the HTML reporter and set its title, name and theme.</li>
     *   <li>Create the report and attach the HTML reporter to it.</li>
     *   <li>Open the browser.</li>
     * </ol>
     *
     * @throws IOException if the "reports" folder cannot be created
     */
    @BeforeClass
    public void startReport() throws IOException {
        // Paths.get() builds the address, createDirectories() creates the folder
        Files.createDirectories(Paths.get("reports"));

        ExtentSparkReporter spark = new ExtentSparkReporter("reports/extent-report.html");
        spark.config().setDocumentTitle("Practice Report");   // text on the browser tab
        spark.config().setReportName("Extent Learning");      // heading inside the report
        spark.config().setTheme(Theme.STANDARD);              // light theme

        extent = new ExtentReports();
        extent.attachReporter(spark);   // ★ KEY LOGIC - connect report and HTML file
        extent.setSystemInfo("Environment", "QA");

        d = new ChromeDriver();
    }

    /**
     * Creates one entry in the report. Runs before every test.
     *
     * @param method the test about to run; TestNG passes it in, we use only its name
     */
    @BeforeMethod
    public void startTest(Method method) {
        test = extent.createTest(method.getName());
    }

    /**
     * PASS example: opens Google and checks the page title.
     */
    @Test
    public void correctTitle() {
        d.get("https://www.google.com");
        test.info("Comparing the titles");
        Assert.assertEquals(d.getTitle(), "Google");
    }

    /**
     * FAIL example: opens Amazon but expects the title "Google".
     * It fails on purpose, to show the error and the screenshot in the report.
     */
    @Test
    public void wrongTitle() {
        d.get("https://www.amazon.com");   // https:// is required by Selenium
        WebDriverWait wait = new WebDriverWait(d, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("img")));
        Assert.assertEquals(d.getTitle(), "Google");
    }

    /**
     * SKIP example: SkipException tells TestNG to mark the test as skipped.
     */
    @Test
    public void notReady() {
        throw new SkipException("Feature is not ready");
    }

    /**
     * Writes the result into the test's entry. Runs after every test.
     *
     * <ul>
     *   <li>FAILURE - logs the error with a screenshot</li>
     *   <li>SKIP    - logs the reason</li>
     *   <li>SUCCESS - logs a pass message</li>
     * </ul>
     *
     * <p>The browser must still be open here, because the screenshot needs it.
     *
     * @param result the outcome of the test that just ran; TestNG passes it in
     */
    @AfterMethod
    public void logResult(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            // BASE64 gives the image as text, so it is saved inside the HTML file
            String image = ((TakesScreenshot) d).getScreenshotAs(OutputType.BASE64);
            test.fail(result.getThrowable(),
                    MediaEntityBuilder.createScreenCaptureFromBase64String(image).build());
        } else if (result.getStatus() == ITestResult.SKIP) {
            test.skip(result.getThrowable());
        } else {
            test.pass("Test Passed");
        }
    }

    /**
     * Writes the HTML file and closes the browser. Runs once, after all tests.
     *
     * <p>alwaysRun = true runs this method even if startReport() fails.
     * The report is written first, so a browser problem cannot lose it.
     */
    @AfterClass(alwaysRun = true)
    public void endReport() {
        extent.flush();   // ★ KEY LOGIC - no flush, no report
        if (d != null) {
            d.quit();
        }
    }
}