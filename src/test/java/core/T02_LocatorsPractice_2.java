package core;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class T02_LocatorsPractice_2 {
        WebDriver d;
        String password="";

        @BeforeMethod
        public void setUp() {
            d=new ChromeDriver();
            d.manage().window().maximize();
            //d.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        }

        @Test (dependsOnMethods = "login")
        public void getPassword() throws InterruptedException {
            d.get("https://rahulshettyacademy.com/locatorspractice/");
            waitForClickable(By.xpath("//a[normalize-space()='Forgot your password?']"), 10).click();
            waitForClickable(By.cssSelector(".forgot-pwd-btn-conainer .reset-pwd-btn"),10).click();
            String resetMsg=waitForVisible(By.className("infoMsg"),10).getText();
            password=stringTruncate(resetMsg);
        }


        @Test
        public void login()  {
            d.get("https://rahulshettyacademy.com/locatorspractice/"); //URL
            d.findElement(By.cssSelector("[id^='input']")).sendKeys("ashsharma22@gmail.com"); //Enter user Name
            d.findElement(By.xpath("//input[starts-with(@name, 'inputPassword')]")).sendKeys(password);// Enter Password
            d.findElement(By.xpath("//input[contains(@name, 'Two')]")).click(); //Click on 2nd Agree checkbox
            d.findElement(By.xpath("//button[normalize-space()='Sign In']")).click(); //Click on the submit button

            String msg= waitForVisible(By.tagName("p"), 10).getText();


            //Get successful login message and put in assert
            Assert.assertEquals(msg, "You are successfully logged in.");
            waitForClickable(By.xpath("//button[contains(@class, \"btn\")]"), 10).click();

        }

    @Test
    public void navigation() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/AutomationPractice/");
        Thread.sleep(2000);
        d.navigate().to("https://google.com");
        d.navigate().back();
        Thread.sleep(2000);
        d.navigate().forward();
        Thread.sleep(2000);
    }

        @AfterMethod(alwaysRun = true)             // ★ KEY LOGIC – runs even if the test fails
        public void tearDown() {
            if (d != null) d.quit();
        }

        private String stringTruncate(String msg) {
            String[] msgArray=msg.split("'");
            return msgArray[1];
        }

        private WebElement waitForVisible(By locator, int seconds) {
            return new WebDriverWait(d, Duration.ofSeconds(seconds))
                    .withMessage("Element not visible after " + seconds + "s → " + locator)
                    .until(ExpectedConditions.visibilityOfElementLocated(locator));
        }

        private WebElement waitForClickable(By locator, int seconds) {
            return new WebDriverWait(d, Duration.ofSeconds(seconds))
                    .withMessage("Element not clickable after " + seconds + "s → " + locator)
                    .until(ExpectedConditions.elementToBeClickable(locator));
        }
}
