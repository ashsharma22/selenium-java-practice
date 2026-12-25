package core;

import org.openqa.selenium.Proxy;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.File;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class T10_ManageCertificates {

    private WebDriver d;
    private String downloadPath;

    @BeforeMethod
    public void setUp() {
        downloadPath = Paths.get(System.getProperty("user.dir"), "downloads").toString();

        File downloadDir = new File(downloadPath);
        if (!downloadDir.exists()) {
            downloadDir.mkdirs();
        }

        // 1. Download preferences
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("download.default_directory", downloadPath);
        prefs.put("download.prompt_for_download", false);
        prefs.put("safebrowsing.enabled", true);

        // 2. Proxy configuration
        Proxy proxy = new Proxy();
        proxy.setHttpProxy("testproxy.example:8080");
        proxy.setSslProxy("testproxy.example:8080"); // Also routes HTTPS traffic through the proxy

        // 3. Combine into ChromeOptions
        ChromeOptions options = new ChromeOptions();
        options.setExperimentalOption("prefs", prefs);
        options.setProxy(proxy); // Preferred Selenium 4 shorthand for options.setCapability("proxy", proxy)
        options.setAcceptInsecureCerts(true);

        d = new ChromeDriver(options);
        d.manage().window().maximize();
    }

    @Test
    public void managerCertificates() {
        d.get("https://expired.badssl.com/");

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
}
