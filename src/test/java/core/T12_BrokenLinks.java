package core;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

public class T12_BrokenLinks {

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
    public void brokenLinks() throws URISyntaxException, IOException {
        d.get("https://rahulshettyacademy.com/AutomationPractice/");

        SoftAssert sa=new SoftAssert();
        List<WebElement> links=d.findElements(By.cssSelector("li[class='gf-li'] a"));

        for(WebElement link: links) {
            String url=link.getDomProperty("href");
            HttpURLConnection conn= (HttpURLConnection) new URI(url).toURL().openConnection();
            conn.setRequestMethod("HEAD");
            conn.connect();
            int respCode=conn.getResponseCode();
            sa.assertTrue(respCode < 400, "The Link with test "+link.getText()+" faied with code "+respCode);
        }
        sa.assertAll();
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
