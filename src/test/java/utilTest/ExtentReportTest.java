package utilTest;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import utilTest.ExtentListener;

/** Only tests here. The browser is in BaseTest, the report is in ExtentListener. */
public class ExtentReportTest extends BaseTest {

    @Test
    public void correctTitle() {
        d.get("https://www.google.com");
        ExtentListener.getTest().info("Comparing the titles");
        Assert.assertEquals(d.getTitle(), "Google");
    }

    @Test
    public void wrongTitle() {
        d.get("https://www.amazon.com");
        Assert.assertEquals(d.getTitle(), "Google");   // fails on purpose
    }

    @Test
    public void notReady() {
        throw new SkipException("Feature is not ready");
    }
}