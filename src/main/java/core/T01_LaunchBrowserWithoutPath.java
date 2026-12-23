package core;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class T01_LaunchBrowserWithoutPath {
    public static void main (String[] args) {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized");

        //for ci
        //options.addArguments("--headless=new"); // run without UI (CI/Jenkins)
        //options.addArguments("stable"); //Selenium Manager downloads this browser if missing

        WebDriver driver=new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.get("https://himachaliinbangalore.in/");
        System.out.println("Page Title: "+driver.getTitle());
        driver.quit();
    }
}
