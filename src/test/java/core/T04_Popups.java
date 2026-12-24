package core;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

/**
 * Selenium practice: JavaScript popups (alert and confirm).
 *
 * <p>{@link #setup()} opens a new browser before the test and
 * {@link #teardown()} closes it after the test.</p>
 */
public class T04_Popups {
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

    /**
     * This test is for handling Alert and Confirm popups.
     *
     * <p>Steps:</p>
     * <ol>
     *   <li>Enter a name and click the Alert button.</li>
     *   <li>Verify the alert message has the name, and accept the alert.</li>
     *   <li>Enter the name again and click the Confirm button.</li>
     *   <li>Verify the confirm message has the name, and dismiss the popup.</li>
     * </ol>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>A JavaScript popup is not part of the DOM, so it cannot be found with
     *       {@code findElement()}. {@code switchTo().alert()} is needed.</li>
     *   <li>{@code accept()} clicks OK, {@code dismiss()} clicks Cancel, {@code getText()} reads
     *       the message, and {@code sendKeys()} types into a prompt popup.</li>
     *   <li>An alert has only OK. A confirm has OK and Cancel. A prompt also has a text box.</li>
     *   <li>If no popup is open, {@code switchTo().alert()} throws NoAlertPresentException.
     *       So wait for the popup first.</li>
     *   <li>The page clears the name box after the Alert button is clicked, so the name
     *       is entered again before Confirm.</li>
     *   <li>No switch back to the page is needed after the popup is closed.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test
    public void alertTest() throws InterruptedException {
        String name="Akaay";
        d.get("https://rahulshettyacademy.com/AutomationPractice/");
        //Enter text on alert box
        waitForVisible(By.cssSelector("#name"), 5).sendKeys(name);
        Thread.sleep(1000);

        //click on alert button
        waitForClickable(By.cssSelector("[id='alertbtn']"),10).click();

        //Wait for the alert, then print and verify its message
        Alert alert=waitForAlert(5);
        String alertText=alert.getText();
        System.out.println("Alert Text Box: "+alertText);

        //Accept the alert popup message
        alert.accept();
        Assert.assertTrue(alertText.contains(name), "Name is missing in the alert message: "+alertText);

        //Enter the name again, as the page clears it after the alert
        waitForVisible(By.cssSelector("#name"), 5).sendKeys(name);

        //Click on the confirm button
        waitForClickable(By.cssSelector("[value='Confirm']"),10).click();

        //Wait for the confirm popup, then print and verify its message
        Alert confirm=waitForAlert(5);
        String confirmText=confirm.getText();
        System.out.println("Confirm Text Box: "+confirmText);

        //Dismiss the confirm popup message
        confirm.dismiss();
        Assert.assertTrue(confirmText.contains(name), "Name is missing in the confirm message: "+confirmText);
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
     * Waits until a popup (alert, confirm or prompt) is open and switches to it.
     *
     * @param seconds maximum time to wait, in seconds
     * @return the open popup
     * @throws org.openqa.selenium.TimeoutException if no popup opens within the given time
     */
    private Alert waitForAlert(int seconds) {
        return new WebDriverWait(d, Duration.ofSeconds(seconds))
                .withMessage("Popup not present after " + seconds + "s")
                .until(ExpectedConditions.alertIsPresent());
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