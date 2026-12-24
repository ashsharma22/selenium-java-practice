package core;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

public class T05_AddToCart {
    WebDriver d;
    @BeforeMethod
    public void setup() {
        d=new ChromeDriver();
        d.manage().window().maximize();
    }

    @Test
    public void addToCart() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/seleniumPractise/#/");
        //Items needed list, converted to List for a learning purpose
        String[] itemsNeeded={"Cucumber", "Beans", "Apple"};
        List<String> itemsNeededList= Arrays.asList(itemsNeeded);
        System.out.println("itemsNeededList.size() = " + itemsNeededList.size());

        //Get all the elements using product heading
        List<WebElement> products=d.findElements(By.cssSelector("h4.product-name"));
        String listFormattedValue="";
        int counter=0;
        for(int i=0; i<products.size(); i++){

            listFormattedValue=products.get(i).getText().split("-")[0].trim();
            if(itemsNeededList.contains(listFormattedValue)) {
                System.out.println("Match value: "+d.findElements(By.cssSelector("h4.product-name")).get(i).getText());
                d.findElements(By.xpath("//div[@class='product-action']/button")).get(i).click();
                Thread.sleep(2000);
                if(counter< itemsNeededList.size()) {
                    System.out.println(counter++);
                } else {
                    break;
                }
            }
        }
        Thread.sleep(2000);
    }



    @AfterMethod(alwaysRun = true)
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
