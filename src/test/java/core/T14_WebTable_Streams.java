package core;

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
import java.util.List;
import java.util.stream.Collectors;

public class T14_WebTable_Streams {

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
     * Go to the app, order vegetable by ascending order, and get them to webelement list
     * sort the list
     */
    @Test
    public void webTableStreamTest() {
        d.get("https://rahulshettyacademy.com/greenkart/#/offers");
        d.findElement(By.cssSelector("span[class='sort-icon sort-descending'][aria-hidden='true']")).click();
        List<String> expectedList=List.of("Almond", "Apple", "Banana", "Beans", "Brinjal");
        //Capture all WebElements into list
        List<WebElement> webList=d.findElements(By.xpath("//tr/td[1]"));
        //Get text of each WebElement and store in List<String>
        List<String> actualList=webList.stream().map(s -> s.getText()).sorted().toList();
        System.out.println("Actual List: " + actualList);
        System.out.println("Expected List: "+expectedList);
        Assert.assertTrue(expectedList.equals(actualList));
    }

    /**
     * Go to the app, get the price of the specific vegetable only
     * if unable to find the item in the list, then move to next page, until last page is there.
     */
    @Test
    public void getPriceOfVegetable() {
        d.get("https://rahulshettyacademy.com/greenkart/#/offers");
        d.findElement(By.cssSelector("span[class='sort-icon sort-descending'][aria-hidden='true']")).click();

        //Capture all WebElements into list
        List<WebElement> webList=d.findElements(By.xpath("//tr/td[1]"));

        List<String> price;

        do {
            List<WebElement> webList1=d.findElements(By.xpath("//tr/td[1]"));
            //Get text of each WebElement and store in List<String>
            price=webList1.stream().filter(s-> s.getText().contains("Rice"))
                    .map(s -> getVegiPrice(s)).toList();
            price.forEach(s -> System.out.println("s = " + s));

            if(price.size()<1) {
                waitForVisible(By.cssSelector("[aria-label='Next']"),10).click();
            }
        } while(price.size()<1);

    }

    private static String getVegiPrice(WebElement s) {
        return s.findElement(By.xpath("following-sibling::td[1]")).getText();
    }

    /**
     * Filter the webtable and then check if table is displaying the correct values in the first column
     */
    @Test
    public void filterWebTableTest() {
        d.get("https://rahulshettyacademy.com/greenkart/#/offers");
        d.findElement(By.cssSelector("#search-field")).sendKeys("Rice");
        List<WebElement> veggies=d.findElements(By.xpath("//tr/td[1]"));
        List<WebElement> filteredList=veggies.stream().filter(veggie -> veggie.getText().contains("Rice")).toList();
        Assert.assertEquals(veggies.size(), filteredList.size());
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
