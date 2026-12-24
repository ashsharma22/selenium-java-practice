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
import java.util.List;

/**
 * Selenium practice: static, dynamic and auto suggestive dropdowns, checkbox and calendar.
 *
 * <ul>
 *   <li>{@link #selectDropdownTest()} - static dropdown using {@link Select}</li>
 *   <li>{@link #addPassengersDropdown()} - dropdown not made with a select tag</li>
 *   <li>{@link #dynamicDropdown()} - destination list depends on the origin</li>
 *   <li>{@link #autoSuggestive()} - auto suggestive dropdown</li>
 *   <li>{@link #checkBoxTest()} - checkbox selection and count</li>
 *   <li>{@link #selectCalendarDate()} - round trip with a calendar date</li>
 * </ul>
 *
 * <p>Each test gets its own browser: {@link #setup()} opens it and
 * {@link #teardown()} closes it.</p>
 */
public class T03_Dropdowns {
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
     * This test is for a static dropdown, using the Select class.
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>{@code Select} works only when the element has a select tag. For any other tag it
     *       throws UnexpectedTagNameException.</li>
     *   <li>Three ways to select: by index, by value and by visible text.</li>
     *   <li>The index starts from 0. Options here: 0 = Select, 1 = INR, 2 = AED, 3 = USD.</li>
     *   <li>{@code getFirstSelectedOption()} returns the option selected at that moment.</li>
     * </ul>
     */
    @Test (priority = 1)
    public void selectDropdownTest() {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");

        //Currency dropdown
        WebElement currencyXPath=d.findElement(By.id("ctl00_mainContent_DropDownListCurrency"));
        Select currencyDropdown=new Select(currencyXPath);
        currencyDropdown.selectByIndex(2); //Select AED

        String getFirstSelectedOption=currencyDropdown.getFirstSelectedOption().getText();
        System.out.println("Get First Selected Option: "+getFirstSelectedOption);
        Assert.assertEquals(getFirstSelectedOption, "AED");

        currencyDropdown.selectByValue("INR");
        Assert.assertEquals(currencyDropdown.getFirstSelectedOption().getText(), "INR");

        currencyDropdown.selectByVisibleText("USD");
        Assert.assertEquals(currencyDropdown.getFirstSelectedOption().getText(), "USD");
    }

    /**
     * This test is for a dropdown that is not made with a select tag.
     *
     * <p>Steps: open the passengers box, click the plus button 4 times, click Done and
     * verify the total.</p>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>The Select class cannot be used here, so each element is clicked directly.</li>
     *   <li>The default is 1 adult. The loop runs 4 times (i = 1 to 4), so the total is 5.</li>
     * </ul>
     */
    @Test (priority = 2)
    public void addPassengersDropdown(){
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");

        waitForVisible(By.id("divpaxinfo"), 2).click();
        waitForClickable(By.id("hrefIncAdt"),2);
        //Total default adults - should be 1
        String defaultAdults=d.findElement(By.id("divpaxinfo")).getText();
        System.out.println("Total Default Adults: "+defaultAdults);
        Assert.assertEquals(defaultAdults, "1 Adult");

        int i=1;
        while(i<5) {
            //Add 4 more adults, so the total becomes 5
            d.findElement(By.id("hrefIncAdt")).click();
            i++;
        }
        //Click on the done button
        d.findElement(By.id("btnclosepaxoption")).click();
        //Print Total Adults
        String totalAdults=d.findElement(By.id("divpaxinfo")).getText();
        System.out.println("Total Adults: "+totalAdults);
        Assert.assertEquals(totalAdults, "5 Adult");
    }

    /**
     * This test is for a dynamic dropdown, where the destination list depends on the origin.
     *
     * <p>Steps: select Bengaluru as origin, select Chennai as destination and verify both.</p>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>A space in the XPath, as in {@code //div[...] //a[...]}, is optional. The
     *       {@code //} after the parent is what finds a descendant at any level.</li>
     *   <li>Chennai is in both the origin and destination lists, so the parent div is used
     *       to pick it from the destination list.</li>
     *   <li>The text inside an input box is read with {@code getDomProperty("value")}.
     *       {@code getText()} returns an empty string for it.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test(priority = 3)
    public void dynamicDropdown() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");
        waitForClickable(By.id("ctl00_mainContent_ddl_originStation1_CTXT"), 2).click();

        /* Select Bengaluru using Parent to Child relationship.
         * This will work also without giving parent:
         * //a[contains(text(), 'Bengaluru')]
         */
        d.findElement(By.xpath("//div[@id='glsctl00_mainContent_ddl_originStation1_CTNR'] //a[contains(text(), 'Bengaluru')]")).click();
        Thread.sleep(1000);

        /* Select Chennai using Parent to Child relationship.
         * Parent is needed here, as Chennai is in both origin and destination dropdowns.
         */
        waitForClickable(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT"), 2).click();
        d.findElement(By.xpath("//div[@id='ctl00_mainContent_ddl_destinationStation1_CTNR'] //a[contains(text(), 'MAA')]")).click();
        Thread.sleep(1000);

        //Verify the selected cities
        Assert.assertEquals(d.findElement(By.id("ctl00_mainContent_ddl_originStation1_CTXT")).getDomProperty("value"), "Bengaluru (BLR)");
        Assert.assertEquals(d.findElement(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT")).getDomProperty("value"), "Chennai (MAA)");
    }

    /**
     * Select India from the auto suggestive dropdown.
     *
     * <p>Steps: type IND, wait for the suggestions, click India and verify the text box.</p>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>Suggestions load only after typing, so wait for them before {@code findElements()}.</li>
     *   <li>IND gives 3 suggestions: British Indian Ocean Territory, India and Indonesia.
     *       So match the full text, not a part of it.</li>
     *   <li>The selected text is read with {@code getDomProperty("value")}, not {@code getText()}.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test (priority = 4)
    public void autoSuggestive() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");
        waitForVisible(By.id("autosuggest"), 5).sendKeys("IND");

        //Wait until the suggestions are displayed
        waitForVisible(By.cssSelector("li[class='ui-menu-item']"), 5);
        List<WebElement> options=d.findElements(By.cssSelector("li[class='ui-menu-item']"));

        for(WebElement option:options) {
            System.out.println("For Loop");
            if(option.getText().equalsIgnoreCase("India")) {
                System.out.println("Condition True");
                option.click();
                break;
            }
        }
        Thread.sleep(1000);
        String selectedCountry=d.findElement(By.id("autosuggest")).getDomProperty("value");
        System.out.println("selectedCountry = " + selectedCountry);
        Assert.assertEquals(selectedCountry, "India");
    }

    /**
     * Checkbox learning - find out if the checkbox is selected before and after the click.
     * Find out total checkboxes on the page.
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>{@code isSelected()} tells if the checkbox is ticked. {@code isEnabled()} tells
     *       if it can be clicked. They are not the same.</li>
     *   <li>{@code [name*='...']} in CSS matches a part of the attribute value.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test (priority = 5)
    public void checkBoxTest() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");
        WebElement checkBox=d.findElement(By.cssSelector("[name*='SeniorCitizenDiscount']"));

        boolean checkBoxSelected=checkBox.isSelected();
        System.out.println("checkBoxSelected = " + checkBoxSelected);
        Assert.assertFalse(checkBoxSelected, "Checkbox should not be selected by default");

        checkBox.click();
        Thread.sleep(2000);

        checkBoxSelected=checkBox.isSelected();
        System.out.println("checkBoxSelected = " + checkBoxSelected);
        Assert.assertTrue(checkBoxSelected, "Checkbox should be selected after the click");

        //Find out total checkboxes on the page
        int size=d.findElements(By.xpath("//*[@type='checkbox']")).size();
        System.out.println("size = " + size);
    }

    /**
     * Select round trip, source and destination, then select the highlighted date.
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>The return date looks disabled (opacity 0.5) for One Way, and becomes active for
     *       Round Trip. {@code isEnabled()} may not show this, so the style attribute is checked.</li>
     *   <li>The calendar opens by itself after the destination is selected.</li>
     *   <li>{@code .ui-state-active} is the highlighted date of the calendar. On this practice
     *       site it is a fixed date (5 May 2019), not today's date.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test (priority = 6)
    public void selectCalendarDate() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");

        //Click on Round Trip radio button
        waitForClickable(By.id("ctl00_mainContent_rbtnl_Trip_1"), 2).click();

        String attributeName=d.findElement(By.id("Div1")).getDomAttribute("style");
        System.out.println("attributeName = " + attributeName);

        //Opacity 0.5 means the return date is still disabled
        Assert.assertFalse(attributeName.contains("0.5"), "Return date is disabled for Round Trip: "+attributeName);

        waitForClickable(By.id("ctl00_mainContent_ddl_originStation1_CTXT"), 2).click();

        /* Select Bengaluru using Parent to Child relationship.
         * This will work also without giving parent:
         * //a[contains(text(), 'Bengaluru')]
         */
        d.findElement(By.xpath("//div[@id='glsctl00_mainContent_ddl_originStation1_CTNR'] //a[contains(text(), 'Bengaluru')]")).click();

        /* Select Chennai using Parent to Child relationship.
         * Parent is needed here, as Chennai is in both origin and destination dropdowns.
         */
        waitForClickable(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT"), 2).click();
        d.findElement(By.xpath("//div[@id='ctl00_mainContent_ddl_destinationStation1_CTNR'] //a[contains(text(), 'MAA')]")).click();

        //Wait for the calendar and click on the highlighted date
        waitForClickable(By.cssSelector(".ui-state-default.ui-state-active"), 5).click();
        Thread.sleep(1000);
    }

    /**
     * Closes all browser windows and ends the session after each test.
     *
     * <p>{@code alwaysRun = true} runs this even if the setup or the test fails.
     * The null check avoids a NullPointerException if the browser never started.</p>
     */
    @AfterMethod (alwaysRun = true)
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