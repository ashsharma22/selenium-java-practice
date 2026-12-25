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

/**
 * Selenium practice: add selected products to the cart from a product list.
 *
 * <p>{@link #setup()} opens a new browser before the test and
 * {@link #teardown()} closes it after the test.</p>
 */
public class T05_AddToCart {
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
     * This test adds every item in the needed list to the cart.
     *
     * <p>Steps:</p>
     * <ol>
     *   <li>Open the site and wait for the products to load.</li>
     *   <li>Read all the product headings.</li>
     *   <li>Take the product name from each heading and check if it is in the needed list.</li>
     *   <li>If it matches, click the ADD TO CART button at the same index.</li>
     *   <li>Stop when all the needed items are added, and verify the count.</li>
     * </ol>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>{@code findElements()} returns an empty list when nothing matches; it does not
     *       throw an exception. So wait for the products first, otherwise the loop may never run.</li>
     *   <li>A heading looks like "Cucumber - 1 Kg". {@code split("-")[0].trim()} gives "Cucumber".</li>
     *   <li>{@code List.contains()} needs an exact match and is case sensitive.</li>
     *   <li>Headings and buttons are in the same order, so index {@code i} points to the
     *       same product in both lists.</li>
     *   <li>The button is located by its parent's class, not by its text, because the text
     *       changes after the click and the indexes would shift.</li>
     *   <li>The final assertion counts the matching products clicked. It does not check
     *       the cart itself.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test
    public void addToCart() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/seleniumPractise/#/");
        //Items needed list, converted to List for a learning purpose
        String[] itemsNeeded={"Cucumber", "Beans", "Apple"};
        List<String> itemsNeededList= Arrays.asList(itemsNeeded);
        System.out.println("itemsNeededList.size() = " + itemsNeededList.size());

        //Wait until the products are loaded
        waitForVisible(By.cssSelector("h4.product-name"), 10);

        //Get all the elements using product heading
        List<WebElement> products=d.findElements(By.cssSelector("h4.product-name"));
        String listFormattedValue="";
        int counter=0;
        for(int i=0; i<products.size(); i++){

            listFormattedValue=products.get(i).getText().split("-")[0].trim();
            if(itemsNeededList.contains(listFormattedValue)) {
                System.out.println("Match value: "+products.get(i).getText());
                d.findElements(By.xpath("//div[@class='product-action']/button")).get(i).click();
                Thread.sleep(2000);
                counter++;
                System.out.println("Items added: "+counter);
                //Stop the loop once all the needed items are added
                if(counter==itemsNeededList.size()) {
                    break;
                }
            }
        }
        //Fail the test if any needed item was not found
        Assert.assertEquals(counter, itemsNeededList.size(), "All needed items were not added to the cart");
        Thread.sleep(2000);

        //click on the Add to Cart button
        d.findElement(By.xpath("//a[contains(@class, 'cart-icon')]")).click();
        //Click on the Proceed to Checkout button
        waitForClickable(By.xpath("//button[contains(text(), 'PROCEED TO')]"), 10).click();
        waitForVisible(By.cssSelector(".promoCode"), 10).sendKeys("rahulshettyacademy");
        waitForClickable(By.xpath("//button[text()='Apply']"), 10).click();
        //Print if coupon code successfully applied;
        String promoMsg=waitForVisible(By.className("promoInfo"),15).getText();
        if(!promoMsg.equalsIgnoreCase("Code applied ..!")) {
            System.out.println("Invalid Promo Code");
        } else
            System.out.println("Test Case Passed - Valid Promo Code");

        waitForVisible(By.xpath("//button[text()='Place Order']"), 5).click();
        Thread.sleep(2);

        //Select Country on the next page
        WebElement country=d.findElement(By.xpath("//div[@class='wrapperTwo']//div/select"));
        Select countryOption=new Select(country);
        countryOption.selectByValue("India");
        //Click on the check box
        d.findElement(By.className("chkAgree")).click();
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