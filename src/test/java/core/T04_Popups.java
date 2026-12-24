package core;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class T04_Popups {
    WebDriver d;
    @BeforeMethod
    public void setup() {
        d=new ChromeDriver();
        d.manage().window().maximize();
    }

    //Alert and Confirm Popups
    @Test
    public void alertTest() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/AutomationPractice/");
        //Enter text on alert box
        waitForVisible(By.cssSelector("#name"), 5).sendKeys("Akaay");
        Thread.sleep(1000);

        //click on alert button
        waitForClickable(By.cssSelector("[id='alertbtn']"),10).click();
        Thread.sleep(1000);

        //Print the alert popup message
        System.out.println("Alert Text Box: "+d.switchTo().alert().getText());

        //Accept the alert popup message
        d.switchTo().alert().accept();

        //Click on the confirm button
        waitForClickable(By.cssSelector("[value='Confirm']"),10).click();
        Thread.sleep(1000);

        //Print the Confirm Popup message
        System.out.println("Confirm Text Box: "+d.switchTo().alert().getText());

        //Dismiss the confirm popup message
        d.switchTo().alert().dismiss();
        Thread.sleep(1000);

    }


    @AfterMethod(alwaysRun = true)
    public void teardown() {
        if(d!=null) {
            d.quit();
        }
    }

    private WebElement waitForVisible(By locator, int seconds) {
        return new WebDriverWait(d, Duration.ofSeconds(seconds))
                .withMessage("Element not visible after " + seconds + "s → " + locator)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    private WebElement waitForClickable(By locator, int seconds) {
        return new WebDriverWait(d, Duration.ofSeconds(seconds))
                .withMessage("Element not clickable after "+seconds+"s -> "+locator)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }
}
