package core;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.remote.tracing.opentelemetry.SeleniumSpanExporter;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import static org.openqa.selenium.support.locators.RelativeLocator.with;

import java.time.Duration;

public class T15_RelativeLocators {
    /**
     * Browser instance for the current test. Created in setup(), closed in teardown().
     */
    WebDriver d;

    /**
     * Opens a new Chrome browser and maximises it before each test method.
     */
    @BeforeMethod
    public void setup() {
        d = new ChromeDriver();
        d.manage().window().maximize();

    }

    @Test
    public void relativeLocators() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/angularpractice/");
        String text=d.findElement(with(By.tagName("label")).above(By.name("name"))).getText();
        System.out.println("text = " + text);

        //click on the submit button
        WebElement dateLabel=d.findElement(By.cssSelector("[for='dateofBirth']"));
        d.findElement(with(By.tagName("input")).below(dateLabel)).click();
        Thread.sleep(2000);

        //Click on the ice-cream check box - using toLeftOf
        WebElement icecream=d.findElement(By.xpath("//label[text()='Check me out if you Love IceCreams!']"));
        d.findElement(with(By.tagName("input")).toLeftOf(icecream)).click();
        Thread.sleep(2000);

        //Get the label of right of Student checkbox
        WebElement checkbox=d.findElement(By.id("inlineRadio1"));
        String checkBoxLabel=d.findElement(with(By.tagName("label")).toRightOf(checkbox)).getText();
        System.out.println("checkBoxLabel = " + checkBoxLabel);
        Thread.sleep(1000);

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
