package core;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

import static org.openqa.selenium.support.locators.RelativeLocator.with;

public class T01_LocatorsPractice {
    @Test
    public void locatorPractice1() throws InterruptedException {
        //System.setProperty("webdriver.chrome.driver", "C:/tools/webdrivers/chromedriver.exe");

        WebDriver driver=new ChromeDriver(); //Setting up the driver
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.get("https://rahulshettyacademy.com/locatorspractice/"); //url
        System.out.println("Page Title: "+driver.getTitle());

        //Enter User Name
        //driver.findElement(By.id("inputUsername")).sendKeys("ashsharma22@gmail.com"); //Enter User Name
        driver.findElement(with(By.tagName("input")).above(By.name("inputPassword"))).sendKeys("ashsharma22@gmail.com");  //User Name - Selenium 4 Relative Locators
        Thread.sleep(1000);

        //Password wrong password intentionally
        // driver.findElement(By.name("inputPassword")).sendKeys("rahulshettyacademy1");
        driver.findElement(with(By.tagName("input")).below(By.id("inputUsername"))).sendKeys("rahulshettyacademy1");  //Enter wrong Password - Selenium 4 Relative Locators
        Thread.sleep(1000);

        driver.findElement(By.className("signInBtn")).click(); //click on the sign in button

        //Validate error message for the incorrect login password
        WebElement errorText=driver.findElement(By.xpath("//p[text()='* Incorrect username or password']"));
        Assert.assertEquals(errorText.getText(), "* Incorrect username or password");

        driver.findElement(By.linkText("Forgot your password?")).click(); //Click on the forgot password

        //Forgot password screen
        driver.findElement(By.xpath("//input[@placeholder='Email']/preceding-sibling::input")).sendKeys("Ashwani"); //Enter Name
        driver.findElement(By.xpath(("//input[@placeholder='Name']/following-sibling::input"))).sendKeys("ashsharma22@gmail.com"); //Enter Email
        driver.findElement(By.xpath("//input[@placeholder='Name']/following-sibling::input[2]")).sendKeys("7848932310"); //Enter Phone
        Thread.sleep(1000);


        // driver.findElement(By.cssSelector("form div button:nth-of-type(2)")).click(); //Click on the reset button
        driver.findElement(By.xpath("//div[contains(@class, 'pw')]/button[2]")).click(); //Another way of xpath - Click on the reset button
        Thread.sleep(2000);
        System.out.println("Test case over");
        driver.quit();
    }
}
