package utilTest;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;

@Listeners(ExtentListener.class)   // ★ KEY LOGIC – connects the listener to every child class
public class BaseTest {
    protected WebDriver d;

    @BeforeClass
    public void openBrowser() {
        d=new ChromeDriver();
    }

    @AfterClass (alwaysRun = true)
    public void closeBrowser() {
        if(d!=null) {
            d.quit();
        }
    }

    /** The listener uses this to take the screenshot. */
    public WebDriver getDriver() {
        return d;
    }
}
