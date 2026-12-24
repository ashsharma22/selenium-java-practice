package core;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.Set;

/**
 * Selenium practice: Actions class, child windows and frames.
 *
 * <ul>
 *   <li>{@link #mouseHover()} - hover, right click and keyboard actions using {@link Actions}</li>
 *   <li>{@link #childWindow()} - switch between parent and child windows</li>
 *   <li>{@link #frameTest()} - switch into an iframe and drag and drop</li>
 * </ul>
 *
 * <p>Each test gets its own browser: {@link #setup()} opens it and
 * {@link #teardown()} closes it. The tests do not depend on each other;
 * {@code priority} only fixes the order in which they run.</p>
 *
 * <p>Note: the tests have no assertions. They fail only when Selenium throws
 * an exception, such as element not found or a timeout.</p>
 */
public class T06_Actions_ChildWindow_Frames {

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
     * This test is to learn how to handle the mouse hover operations
     *
     * <p>Steps:</p>
     * <ol>
     *   <li>Open Amazon and wait for the Account &amp; Lists menu.</li>
     *   <li>Type in the search box with SHIFT held, release SHIFT, then double click to select a word.</li>
     *   <li>Move to Account &amp; Lists and right click.</li>
     *   <li>Click the Account link in the menu.</li>
     * </ol>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>Actions methods only queue steps. Nothing runs until {@code perform()} is called.</li>
     *   <li>{@code perform()} calls {@code build()} internally, so {@code build()} is optional.</li>
     *   <li>Every {@code keyDown()} needs a matching {@code keyUp()}. Otherwise the key stays
     *       pressed, and a later click becomes a Shift+click.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test (priority = 1)
    public void mouseHover() throws InterruptedException {
        d.get("https://www.amazon.com/");
        waitForVisible(By.cssSelector("#nav-link-accountList"), 10);
        WebElement searchTextBox=d.findElement(By.xpath("//div[@class='nav-search-field '] //input[@id='twotabsearchtextbox']"));
        searchTextBox.sendKeys("Test");
        searchTextBox.clear();

        WebElement accountLists=d.findElement(By.cssSelector("div#nav-link-accountList"));
        Actions act=new Actions(d);

        //Search Text Box, Type the search item in capital and select that text
        act.moveToElement(searchTextBox).click()
                .keyDown(Keys.SHIFT).sendKeys("Motivational Books").keyUp(Keys.SHIFT)
                .doubleClick().build().perform();
        Thread.sleep(2000);

        //Move to Account & List menu, and right click using contextClick(). if we remove contextClick, then its normal mouse hover
        act.moveToElement(accountLists).contextClick().build().perform();
        Thread.sleep(1000);
        //click on the element - Account
        WebElement account=d.findElement(By.xpath("//div[@id='nav-al-your-account']//span[text()='Account']"));
        act.moveToElement(account).click().build().perform();

        Thread.sleep(2000);
    }

    /**
     * This test is for parent and child window handling
     *
     * <p>Steps:</p>
     * <ol>
     *   <li>Open the login page and store the parent window handle.</li>
     *   <li>Click the link that opens a child window and wait until there are 2 windows.</li>
     *   <li>Switch to the child, read the email id from the red text and close the child.</li>
     *   <li>Switch back to the parent and enter the email id in the username field.</li>
     * </ol>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>{@code getWindowHandle()} returns the current window's handle;
     *       {@code getWindowHandles()} returns the handles of all open windows as a Set.</li>
     *   <li>Opening a new window does not move the driver to it. {@code switchTo().window()} is needed.</li>
     *   <li>{@code close()} closes only the current window; {@code quit()} ends the whole session.</li>
     *   <li>After {@code close()}, switch back to the parent before finding any element.</li>
     *   <li>The order of {@code getWindowHandles()} is not guaranteed, so the child is found by
     *       comparing each handle with the parent.</li>
     *   <li>Compare handles with {@code equals()}, not {@code !=}, because they are Strings.</li>
     *   <li>Email extraction: {@code split("at")[1]} takes the text after the first "at", and
     *       {@code split(" ")[1]} takes the first word from it. Index 0 is empty because
     *       that text starts with a space.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test (priority = 2)
    public void childWindow() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/loginpagePractise/");

        // 1. Store parent BEFORE the click
        String parent = d.getWindowHandle();

        //click on the  Free access to --- and from that page copy "mentor@rahulshettyacademy.com"
        d.findElement(By.xpath("//a[contains(text(), 'ResumeAssistance')]")).click();

        // 2. Wait until the second window opens
        new WebDriverWait(d, Duration.ofSeconds(5))
                .withMessage("Unable to load within 5 seconds")
                .until(ExpectedConditions.numberOfWindowsToBe(2));

        //Get window handles
        Set<String> windows=d.getWindowHandles();
        String child = null;
        //The handle that is not the parent is the child
        for (String window : windows) {
            if (!window.equals(parent)) {
                child = window;
            }
        }

        //Switch to child window
        d.switchTo().window(child);

        String emailId=d.findElement(By.className("red")).getText().split("at")[1].split(" ")[1];
        System.out.println("emailId = " + emailId);
        d.close();

        //Switch to parent window
        d.switchTo().window(parent);
        WebElement userName=d.findElement(By.id("username"));

        //wait for total windows to be
        new WebDriverWait(d, Duration.ofSeconds(5)).withMessage("waited for 5 seconds")
                .until(ExpectedConditions.numberOfWindowsToBe(1));

        //Enter email id in the user name filed
        userName.clear();
        userName.sendKeys(emailId);
        Thread.sleep(2000);
    }

    /**
     * This test is for frame handling, with drag and drop inside the frame.
     *
     * <p>Steps:</p>
     * <ol>
     *   <li>Open the jQuery UI droppable page and print the number of iframes.</li>
     *   <li>Switch to the first frame.</li>
     *   <li>Drag the source box and drop it on the target box.</li>
     *   <li>Switch back to the main page.</li>
     * </ol>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>Elements inside an iframe cannot be found until the driver switches to that frame.</li>
     *   <li>{@code switchTo().frame()} accepts an index (starts from 0), a name or id, or a WebElement.</li>
     *   <li>{@code defaultContent()} goes to the main page; {@code parentFrame()} goes up one level only.</li>
     *   <li>{@code frameName} is a WebElement, used only by the commented alternative.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test (priority = 3)
    public void frameTest() throws InterruptedException {
        d.get("https://jqueryui.com/droppable/");

        //Frame Name
        WebElement frameName=d.findElement(By.cssSelector(".demo-frame"));

        //Number of frames in the application
        System.out.println("Total Frames on this page: "+d.findElements(By.tagName("iframe")).size());
        //Frames index start from 0
        d.switchTo().frame(0);
        //d.switchTo().frame(frameName); Use this or above line. anything is fine.

        WebElement draggable=d.findElement(By.id("draggable"));
        WebElement droppable=d.findElement(By.cssSelector("#droppable"));

        Actions act=new Actions(d);
        act.dragAndDrop(draggable, droppable).build().perform();
        Thread.sleep(2000);
        //come out of frames
        d.switchTo().defaultContent();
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