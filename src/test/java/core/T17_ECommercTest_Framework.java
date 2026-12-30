package core;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

/**
 * E-commerce test on https://rahulshettyacademy.com/client
 *
 * <p>Flow: login → add a product to the cart → open the cart → check the product is there.</p>
 *
 * <p>Only explicit waits are used. Implicit wait is not set, because mixing both
 * makes the wait time hard to predict.</p>
 */
public class T17_ECommercTest_Framework {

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

    /**
     * Adds a product to the cart and checks that the cart shows it.
     *
     * <p>Steps:</p>
     * <ol>
     *   <li>Login. The password comes from the environment variable APP_PASSWORD.</li>
     *   <li>Find the product card by its name and click Add To Cart.</li>
     *   <li>Wait for the toast message, then wait for the spinner to go.</li>
     *   <li>Open the cart and assert that the product name is in the list.</li>
     * </ol>
     *
     * <p>Key point: the spinner covers the full page, so a click before it goes
     * gives ElementClickInterceptedException.</p>
     */
    @Test
    public void standaloneTest() {
        String productName = "ZARA COAT 3";
        String password = System.getenv("APP_PASSWORD");
        Assert.assertNotNull(password, "Set the environment variable APP_PASSWORD");

        d.get("https://rahulshettyacademy.com/client");
        waitForVisible(By.cssSelector("#userEmail"), 10).sendKeys("ashsharma22@gmail.com");
        d.findElement(By.cssSelector("#userPassword")).sendKeys(password);
        d.findElement(By.id("login")).click();

        //Get all the product names
        waitForVisible(By.cssSelector(".mb-3"), 10);

        List<WebElement> products = d.findElements(By.cssSelector(".mb-3"));
        WebElement prod = products.stream()
                .filter(product -> product.findElement(By.cssSelector("b")).getText()
                        .contains(productName))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Product not found: " + productName));

        waitForSpinnerToGo(10);
        prod.findElement(By.cssSelector("button:last-of-type")).click();

        new WebDriverWait(d, Duration.ofSeconds(10))
                .withMessage("Add to cart toast not shown")
                .until(ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector("#toast-container"), "Added To Cart"));   // ★ KEY LOGIC – right toast, not any toast
        waitForSpinnerToGo(10);
        new WebDriverWait(d, Duration.ofSeconds(10))
                .ignoring(ElementClickInterceptedException.class)                // ★ KEY LOGIC – retry if covered
                .until(driver -> {
                    driver.findElement(By.cssSelector("[routerLink*='cart']")).click();
                    return true;
                });

        //Check the product in the cart
        waitForVisible(By.cssSelector(".cartSection h3"), 10);
        List<WebElement> cartProducts = d.findElements(By.cssSelector(".cartSection h3"));
        boolean found = cartProducts.stream()
                .anyMatch(cartProduct -> cartProduct.getText().contains(productName));
        Assert.assertTrue(found, productName + " is not in the cart");

        //Click on the checkout button
        d.findElement(By.xpath("//button[text()='Checkout']")).click();

        //Payment page
        waitForVisible(By.xpath("//*[contains(@placeholder,'Select Country')]"), 10);
        Actions act=new Actions(d); //Using this just for practice, without Action approach also, this code with work.
        WebElement country=d.findElement(By.xpath("//*[contains(@placeholder,'Select Country')]"));
        act.sendKeys(country, "ind").build().perform();
        waitForVisible(By.cssSelector(".ta-results"),10);

        //Select the country
        d.findElement(By.cssSelector(".ta-item:nth-child(3)")).click();
        //Click on Place Order
        d.findElement(By.cssSelector(".action__submit.ng-star-inserted")).click();

        //Get confirmation message on the next page in String
        waitForVisible(By.cssSelector(".hero-primary"),10);
        String actualMsg=d.findElement(By.cssSelector(".hero-primary")).getText();
        String expectedMsg="Thankyou for the order.";
        Assert.assertTrue(actualMsg.equalsIgnoreCase(expectedMsg), "Welcome message is incorrect");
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
     * Waits until the loading spinner is hidden or removed from the page.
     * Returns at once if there is no spinner.
     *
     * @param seconds maximum time to wait, in seconds
     * @throws org.openqa.selenium.TimeoutException if the spinner is still visible after the given time
     */
    private void waitForSpinnerToGo(int seconds) {
        new WebDriverWait(d, Duration.ofSeconds(seconds))
                .withMessage("Spinner still visible after " + seconds + "s")
                .until(ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector(".ngx-spinner-overlay")));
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
     * It does not check if another element is covering it.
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
