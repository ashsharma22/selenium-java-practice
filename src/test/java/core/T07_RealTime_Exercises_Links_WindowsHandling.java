package core;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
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
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/**
 * Selenium practice: real-time exercises on counting and checking links.
 *
 * <ul>
 *   <li>{@link #countLinksOpenLinksInSameTab()} - count links on the page, in the footer and
 *       in one footer column, then open the links of that column one by one in the same tab</li>
 *   <li>{@link #openLinksInDifferentTab()} - open the links of that column in separate tabs,
 *       then switch to each tab and verify its title</li>
 * </ul>
 *
 * <p>Each test gets its own browser: {@link #setup()} opens it and
 * {@link #teardown()} closes it.</p>
 */
public class T07_RealTime_Exercises_Links_WindowsHandling {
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
     * This test counts links by limiting the scope, then opens each link of the first
     * footer column.
     *
     * <p>Steps:</p>
     * <ol>
     *   <li>Open the practice page and count all the links on it.</li>
     *   <li>Find the footer section and count only the links inside it.</li>
     *   <li>Find the first column of the footer and count only its links.</li>
     *   <li>Click each link of that column, verify the page title and go back.</li>
     * </ol>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>Every link has the tag {@code a}, so {@code findElements(By.tagName("a")).size()}
     *       gives the number of links.</li>
     *   <li>Limiting the scope: {@code d.findElements()} searches the whole page, but
     *       {@code footerSection.findElements()} searches only inside the footer.</li>
     *   <li>Links inside an iframe are not counted, because the driver is on the main page.</li>
     *   <li>An XPath that starts with {@code //} searches the whole page, even when it is called
     *       on an element. To search only inside the element, it must start with {@code .//}.</li>
     *   <li>The loop starts from 1, so the first link (the column heading) is skipped.</li>
     *   <li>{@code columnDriver} is found again in every loop. The page can reload after going
     *       back, and the old element would throw StaleElementReferenceException.</li>
     *   <li>After the click, wait for the URL to change. After going back, wait for the practice
     *       page URL.</li>
     *   <li>Each link name is a part of its page title, for example "JMeter" in "Apache JMeter".
     *       So the title is used to verify that the right page is opened.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test (priority = 1)
    public void countLinksOpenLinksInSameTab() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/AutomationPractice/");
        waitForVisible(By.tagName("a"), 5);

        //1 - Find out total links on the page
        System.out.println("Total Links on the page: " + d.findElements(By.tagName("a")).size());

        //2 - Find out total links on the footer section, by limiting the scope
        WebElement footerSection=d.findElement(By.xpath("//div[@id='gf-BIG']"));
        int size=footerSection.findElements(By.tagName("a")).size();
        System.out.println("Footer Section - Total links: " + size);

        //3 - find out total links on the footer section in first column only
        WebElement columnDriver=footerSection.findElement(By.xpath(".//td[1]/ul"));
        size=columnDriver.findElements(By.tagName("a")).size();
        System.out.println("First Column Footer Section - Total links: " + size);

        String pageUrl=d.getCurrentUrl();
        WebDriverWait wait=new WebDriverWait(d, Duration.ofSeconds(10));

        //click on each link in columnDriver, except the heading, and see if link is working
        for(int i=1; i<size; i++) {
            //Find the column again, as the old one can be stale after going back
            columnDriver=waitForVisible(By.xpath("//div[@id='gf-BIG']//td[1]/ul"), 10);
            WebElement link=columnDriver.findElements(By.tagName("a")).get(i);
            String linkName=link.getText();
            link.click();

            //Wait until the new page is opened and its title is loaded
            wait.until(ExpectedConditions.not(ExpectedConditions.urlToBe(pageUrl)));
            wait.until(driver -> !driver.getTitle().isEmpty());
            String title=d.getTitle();
            System.out.println("Page Title: "+title);
            Assert.assertTrue(title.contains(linkName), "Wrong page opened for link: "+linkName+", title: "+title);
            Thread.sleep(2000); //only to watch the run

            //Go back and wait for the practice page
            d.navigate().back();
            wait.until(ExpectedConditions.urlToBe(pageUrl));
        }
    }

    /**
     * This test opens each link of the first footer column in a new tab, then switches to
     * every new tab and verifies its title.
     *
     * <p>Steps:</p>
     * <ol>
     *   <li>Open the practice page and find the first column of the footer.</li>
     *   <li>Count the links in that column.</li>
     *   <li>Press CTRL + ENTER on each link, so it opens in a new tab.</li>
     *   <li>Wait until all the tabs are open.</li>
     *   <li>Get all the window handles, switch to each new tab and verify its title.</li>
     * </ol>
     *
     * <p>Key points:</p>
     * <ul>
     *   <li>{@code Keys.chord(Keys.CONTROL, Keys.ENTER)} presses both keys together, like a
     *       keyboard shortcut. On Mac, use {@code Keys.COMMAND} in place of CONTROL.</li>
     *   <li>The driver stays on the practice page while the tabs open. So there is no need to
     *       go back, and {@code columnDriver} does not become stale.</li>
     *   <li>The loop starts from 1, so the first link (the column heading) is skipped.</li>
     *   <li>{@code getWindowHandles()} returns the handles of all the tabs as a Set, including
     *       the practice page. So the parent handle is skipped.</li>
     *   <li>{@code hasNext()} checks if one more handle is left, and {@code next()} returns it.
     *       Call {@code next()} only once in each loop.</li>
     *   <li>Wait for the number of windows before {@code getWindowHandles()}. Otherwise a tab
     *       that opens late is missed without any error.</li>
     *   <li>The order of the handles is not guaranteed, so each title is compared with all the
     *       link names, not with the link at the same position.</li>
     * </ul>
     *
     * @throws InterruptedException if {@code Thread.sleep()} is interrupted
     */
    @Test (priority = 2)
    public void openLinksInDifferentTab() throws InterruptedException {
        d.get("https://rahulshettyacademy.com/AutomationPractice/");
        waitForVisible(By.tagName("a"), 5);

        //1 - find out total links on the footer section in first column only
        WebElement columnDriver=d.findElement(By.xpath("//div[@id='gf-BIG']//td[1]/ul"));
        int size=columnDriver.findElements(By.tagName("a")).size();
        System.out.println("First Column Footer Section - Total links: " + size);

        String parent=d.getWindowHandle();
        List<String> linkNames=new ArrayList<>();
        String clickOnLinksTab= Keys.chord(Keys.CONTROL, Keys.ENTER);

        //open each link in a new tab, except the heading, and store its name
        for(int i=1; i<size; i++) {
            WebElement link=columnDriver.findElements(By.tagName("a")).get(i);
            linkNames.add(link.getText());
            link.sendKeys(clickOnLinksTab);
        }

        //Wait until all the tabs are open: 1 practice page + (size-1) links = size
        WebDriverWait wait=new WebDriverWait(d, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.numberOfWindowsToBe(size));

        //Get window handles
        Set<String> windows=d.getWindowHandles();
        Iterator<String> itr= windows.iterator();
        while(itr.hasNext()) {
            String window=itr.next();
            //Skip the practice page
            if(window.equals(parent)) {
                continue;
            }
            d.switchTo().window(window);
            wait.until(driver -> !driver.getTitle().isEmpty());
            String title=d.getTitle();
            System.out.println("Page Title: "+title);

            //The title should have the name of one of the opened links
            String matchedLink=null;
            for(String linkName : linkNames) {
                if(title.contains(linkName)) {
                    matchedLink=linkName;
                }
            }
            Assert.assertNotNull(matchedLink, "Title does not match any link: "+title);
            //Remove it, so that two tabs cannot match the same link
            linkNames.remove(matchedLink);
            Thread.sleep(2000); //only to watch the run
        }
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