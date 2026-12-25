package core;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

public class T08_CalendarTest {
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

    @Test (priority = 1)
    public void calendarTest() throws InterruptedException {
        String month="3";
        String date="22";
        String year="2027";

        //Convert to String Array for comparison later on
        String[] expectedList={month,date,year};

        d.get("https://rahulshettyacademy.com/seleniumPractise/#/offers");
        d.findElement(By.xpath("//input[contains(@class,'react-date-picker__inputGroup__day')]")).click();
        Thread.sleep(1000);

        //Click will open Months
        d.findElement(By.xpath("//span[contains(@class,'react-calendar__navigation__label__labelText react-calendar__navigation__label__labelText--from')]")).click();
        Thread.sleep(1000);
        //Same code as above now, will open year
        d.findElement(By.xpath("//span[contains(@class,'react-calendar__navigation__label__labelText react-calendar__navigation__label__labelText--from')]")).click();
        Thread.sleep(1000);

        //Select year by dynamically adding the year in the xpath
        d.findElement(By.xpath("//button[text()='"+year+"']")).click();
        Thread.sleep(1000);

        //Select month
        d.findElements(By.xpath("//button[contains(@class,'react-calendar__year-view__months__month')]")).get(Integer.parseInt(month)-1).click();
        Thread.sleep(2000);

        //Select Date
        d.findElement(By.xpath("//abbr[text()='"+date+"']")).click();
        Thread.sleep(2000);

        //Get the select date using findElements as no other way to retrieve the date as it is
        List<WebElement> actualList=d.findElements(By.xpath("//input[contains(@class, 'react-date-picker__inputGroup__input')]"));
        String actualValue="";
        String expectedValue="";
        for(int i=0; i<actualList.size(); i++) {
            actualValue=actualList.get(i).getDomProperty("value");
            expectedValue=expectedList[i];
            System.out.print("Actual Value = " + actualValue);
            System.out.print(" -> ");
            System.out.print("Expected Value = " + expectedValue);
            Assert.assertEquals(actualValue, expectedValue );
            System.out.println("--------------------------");
        }
        Thread.sleep(2000);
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

    /**
     * Waits until the element is present in the DOM and visible on the page.
     *
     * @param locator locator of the element
     * @param seconds maximum time to wait, in seconds
     * @return the visible element
     * @throws org.openqa.selenium.TimeoutException if it is not visible within the given time
     */
    private WebElement waitForVisible(By locator, int seconds) {
        return new WebDriverWait(d, Duration.ofSeconds(seconds))
                .withMessage("Element not visible after " + seconds + "s → " + locator)
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits until the element is visible and enabled.
     * Not used by any test in this class at present.
     *
     * @param locator locator of the element
     * @param seconds maximum time to wait, in seconds
     * @return the clickable element
     * @throws org.openqa.selenium.TimeoutException if it is not clickable within the given time
     */
    private WebElement waitForClickable(By locator, int seconds) {
        return new WebDriverWait(d, Duration.ofSeconds(seconds))
                .withMessage("Element not clickable after "+seconds+"s -> "+locator)
                .until(ExpectedConditions.elementToBeClickable(locator));
    }
}
