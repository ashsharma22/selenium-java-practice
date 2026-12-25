package core;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.devtools.idealized.Javascript;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.util.List;

public class T09_WindowScrolling {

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
    public void windowScrolling() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/AutomationPractice/");

        JavascriptExecutor js=(JavascriptExecutor) d;
        //Scroll down nearby table "Web Table Fixed header"
        js.executeScript("window.scrollBy(0,500)"); //Execute window.scrollBy(0,500) command on the dev console to test it - window.scrollBy(0,500)
        Thread.sleep(3000);

        //Select the table and scroll down in it
        js.executeScript("document.querySelector('.tableFixHead').scrollTop=5000");

        //Sum of all values in teh table - "Web Table Fixed Header"
        List<WebElement> values=d.findElements((By.cssSelector(".tableFixHead td:nth-of-type(4)")));
        int sum=0;
        for (int i=0; i<values.size(); i++) {
            sum=sum+Integer.parseInt(values.get(i).getText());
        }
        System.out.println("sum = " + sum);

        //Validate total sum done through automation is equal to total specified in the ui
        String expectedAmount=d.findElement(By.xpath("//div[@class='totalAmount']")).getText().split(": ")[1];
        System.out.println("Expected Amount: "+expectedAmount);
        if(sum==Integer.parseInt(expectedAmount)) {
            System.out.println("Values are matching");
        } else
            System.out.println("Values are not matching");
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
