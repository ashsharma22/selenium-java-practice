package core;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Iterator;
import java.util.Set;

public class T16_NewWindow {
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
     * Selenium 4 feature to open a new tab or windows
     * Go to 2nd url, get first course, and then come back to parent window
     * enter first course in the name field
     * @throws InterruptedException
     */
    @Test
    public void newWindow() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/angularpractice/");
        Thread.sleep(2000);
        d.switchTo().newWindow(WindowType.TAB); // This will open the blank tab; Selenium 4 feature

        //Get Parent and child window handles
        Set<String> handles=d.getWindowHandles();
        Iterator<String> itr=handles.iterator();
        String parentWindowId= itr.next();
        String childWindowId=itr.next();

        d.switchTo().window(childWindowId);
        d.get("https://rahulshettyacademy.com/course-library");
        Thread.sleep(3000);
        //Get the first course from here and then paste it back to parent window in the name field
        String firstCourseText=d.findElements(By.xpath("//div[@class='flex flex-col flex-grow p-5 gap-0']/h3")).get(0).getText();
        System.out.println("firstCourseText = " + firstCourseText);


        //Switch to parent window
        d.switchTo().window(parentWindowId);
        waitForVisible(By.name("name"), 10).sendKeys(firstCourseText);
        Thread.sleep(2000);
    }

    @Test
    public void particalScreenShot() throws InterruptedException, IOException {
        d.get("https://rahulshettyacademy.com/angularpractice/");
        Thread.sleep(2000);

        WebElement name=d.findElement(By.name("name"));
        name.sendKeys("Ashwani");
        File file=name.getScreenshotAs(OutputType.FILE);

        // 3. Create the destination folder if it does not already exist
        Path screenshotDir = Paths.get(System.getProperty("user.dir"), "screenshots");
        Files.createDirectories(screenshotDir);

        // 4. Copy the temporary screenshot file to the local destination
        Path destinationPath = screenshotDir.resolve("name.png");
        Files.copy(file.toPath(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

        System.out.println("Screenshot saved at: " + destinationPath.toAbsolutePath());

        //Get the height and width of the element
        System.out.println(name.getRect().height);
        System.out.println(name.getRect().getDimension().height);
        System.out.println(name.getRect().getDimension().getHeight());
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
