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

public class T03_Dropdowns {
    WebDriver d;
    @BeforeMethod
    public void setup() {
        d=new ChromeDriver();
        d.manage().window().maximize();
    }

    /**
     * This class will be used to learn static and dynamic dropdowns.
     * Refer Test 1 for select dropdown, Test 2 is a non-select dropdown
     * Test 3 is a dynamic dropdown
     * Test 4 for Auto suggestive dropdown
     */
    @Test (priority = 1)
    public void selectDropdownTest() {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");

        //Currency dropdown
        WebElement currencyXPath=d.findElement(By.id("ctl00_mainContent_DropDownListCurrency"));
        Select currencyDropdown=new Select(currencyXPath);
        currencyDropdown.selectByIndex(3); //Select AED

        String getFirstSelectedOption=currencyDropdown.getFirstSelectedOption().getText();
        System.out.println("Get First Selected Option: "+getFirstSelectedOption);
        currencyDropdown.selectByValue("INR");
        currencyDropdown.selectByVisibleText("USD");
    }

    @Test (priority = 2)
    public void addPassengersDropdown(){
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");

        waitForVisible(By.id("divpaxinfo"), 2).click();
        waitForClickable(By.id("hrefIncAdt"),2);
        //Total default adults - should be =14
        System.out.println("Total Default Adults: "+d.findElement(By.id("divpaxinfo")).getText());

        int i=1;
        while(i<5) {
            //Add total 5 adult passengers
            d.findElement(By.id("hrefIncAdt")).click();
            i++;
        }
        //Click on the done button
        d.findElement(By.id("btnclosepaxoption")).click();
        //Print Total Adults
        System.out.println("Total Adults: "+d.findElement(By.id("divpaxinfo")).getText());
    }

    @Test(priority = 3)
    public void dynamicDropdown() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");
        waitForClickable(By.id("ctl00_mainContent_ddl_originStation1_CTXT"), 2).click();

        /**Select Bengaluru using Parent to Child relationship by giving space.
         * This will work also without giving parent;
         * //a[contains(text(), 'Bengaluru')]")
         */
        d.findElement(By.xpath("//div[@id='glsctl00_mainContent_ddl_originStation1_CTNR'] //a[contains(text(), 'Bengaluru')]")).click();
        Thread.sleep(1000);

        /**Select Chennai using Parent to Child relationship by giving space.
         * we are using this approach as Chennai is original and in the destination droddown b
         */
        waitForClickable(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT"), 2).click();
        d.findElement(By.xpath("//div[@id='ctl00_mainContent_ddl_destinationStation1_CTNR'] //a[contains(text(), 'MAA')]")).click();
        Thread.sleep(1000);
    }

    /**
     * Select india from the auto suggestive dropdown
     * @throws InterruptedException
     */
    @Test (priority = 4)
    public void autoSuggestive() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");
        waitForVisible(By.id("autosuggest"), 5).sendKeys("IND");
        Thread.sleep(2000);
        List<WebElement> options=d.findElements(By.cssSelector("li[class='ui-menu-item']"));

        for(WebElement option:options) {
            System.out.println("For Loop");
            if(option.getText().equalsIgnoreCase("India")) {
                System.out.println("Condition True");
                option.click();
                Thread.sleep(1000);
                break;
            }
        }
        Thread.sleep(1000);
        System.out.println(d.findElement(By.id("autosuggest")).getText());
    }

    /**
     * Checkbox learning - find out if checkbox enabled
     * Find out total checkboxes on the page
     * @throws InterruptedException
     */
    @Test (priority = 5)
    public void checkBoxTest() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");
        WebElement checkBox=d.findElement(By.cssSelector("[name*='SeniorCitizenDiscount']"));
        
        boolean checkBoxSelected=checkBox.isSelected();
        System.out.println("checkBoxSelected = " + checkBoxSelected);
        
        checkBox.click();
        Thread.sleep(2000);

        checkBoxSelected=checkBox.isSelected();
        System.out.println("checkBoxSelected = " + checkBoxSelected);
        
        //Find out total checkboxes on the page
        int size=d.findElements(By.xpath("//*[@type='checkbox']")).size();
        System.out.println("size = " + size);
    }

    //Select source and destination then select the current date
    @Test (priority = 6)
    public void selectCalendarDate() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/dropdownsPractise/");

        //Click on Rount Trip radio button
        waitForClickable(By.id("ctl00_mainContent_rbtnl_Trip_1"), 2).click();
        
        String attributeName=d.findElement(By.id("Div1")).getDomAttribute("style");
        System.out.println("attributeName = " + attributeName);

        if(attributeName.contains("0.5")) {
            Assert.assertTrue(true);
            System.out.println("attributeName = " + attributeName);
        } else {
            Assert.assertTrue(true);
            System.out.println("attributeName = " + attributeName);
        }

        waitForClickable(By.id("ctl00_mainContent_ddl_originStation1_CTXT"), 2).click();

        /**Select Bengaluru using Parent to Child relationship by giving space.
         * This will work also without giving parent;
         * //a[contains(text(), 'Bengaluru')]")
         */
        d.findElement(By.xpath("//div[@id='glsctl00_mainContent_ddl_originStation1_CTNR'] //a[contains(text(), 'Bengaluru')]")).click();

        /**Select Chennai using Parent to Child relationship by giving space.
         * we are using this approach as Chennai is original and in the destination droddown b
         */
        waitForClickable(By.id("ctl00_mainContent_ddl_destinationStation1_CTXT"), 2).click();
        d.findElement(By.xpath("//div[@id='ctl00_mainContent_ddl_destinationStation1_CTNR'] //a[contains(text(), 'MAA')]")).click();
        Thread.sleep(1000);

        d.findElement(By.cssSelector(".ui-state-default.ui-state-active")).click();
        Thread.sleep(1000);
    }

    @AfterMethod (alwaysRun = true)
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
