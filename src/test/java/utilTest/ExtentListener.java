package utilTest;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;
import utilTest.BaseTest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/** TestNG calls these methods by itself. They write each result into the Extent report. */
public class ExtentListener implements ITestListener {

    // The whole report. Created once
    private static final ExtentReports extent = createReport();

    // The entry of the running test. Each thread has its own
    private static final ThreadLocal<ExtentTest> current = new ThreadLocal<>();

    /** Creates the folder and the report, and connects the HTML file. */
    private static ExtentReports createReport() {
        try {
            Files.createDirectories(Paths.get("reports"));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create the reports folder", e);
        }

        ExtentSparkReporter spark = new ExtentSparkReporter("reports/extent-report.html");
        spark.config().setDocumentTitle("Practice Report");
        spark.config().setReportName("Extent Learning");
        spark.config().setTheme(Theme.STANDARD);

        ExtentReports report = new ExtentReports();
        report.attachReporter(spark);
        report.setSystemInfo("Environment", "QA");
        return report;
    }

    /** Lets a test add its own log line: ExtentListener.getTest().info("..."). */
    public static ExtentTest getTest() {
        return current.get();
    }

    /** Before every test: create its entry. */
    @Override
    public void onTestStart(ITestResult result) {
        current.set(extent.createTest(result.getName()));   // ★ KEY LOGIC
    }

    /** The test passed. */
    @Override
    public void onTestSuccess(ITestResult result) {
        current.get().pass("Test Passed");
    }

    /** The test failed: log the error, with a screenshot if the test has a browser. */
    @Override
    public void onTestFailure(ITestResult result) {
        Object testClass = result.getInstance();   // the test class object that failed

        if (testClass instanceof BaseTest) {
            WebDriver d = ((BaseTest) testClass).getDriver();
            String image = ((TakesScreenshot) d).getScreenshotAs(OutputType.BASE64);
            current.get().fail(result.getThrowable(),
                    MediaEntityBuilder.createScreenCaptureFromBase64String(image).build());
        } else {
            current.get().fail(result.getThrowable());
        }
    }

    /** The test was skipped. */
    @Override
    public void onTestSkipped(ITestResult result) {
        current.get().skip(result.getThrowable());
    }

    /** After all tests: write the HTML file. */
    @Override
    public void onFinish(ITestContext context) {
        extent.flush();   // ★ KEY LOGIC – no flush, no report
    }
}