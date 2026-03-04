package Lamdatest;

import java.lang.reflect.Method;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class DragDropSliderParallelTest {

    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();

    public WebDriver getDriver() {
        return driver.get();
    }

    // Parallel DataProvider
    @DataProvider(name = "browserData", parallel = true)
    public Object[][] browserData() {
        return new Object[][] {
                {"Windows 10", "chrome", "latest"},
                {"macOS Catalina", "safari", "latest"}
        };
    }

    @Test(dataProvider = "browserData")
    public void dragSliderTest(String platform, String browser, String version, Method method) throws Exception {

        HashMap<String, Object> ltOptions = new HashMap<>();
        ltOptions.put("username", "maheshbabuchekka17");
        ltOptions.put("accessKey", "LT_zYAnxH2Mpl8bFsz8x7V4c3OXJDEZozCHl5bVUu2U8YTBLZl");
        ltOptions.put("build", "ParallelBuild_Slider");
        ltOptions.put("project", "TestMu AI");
        ltOptions.put("name", method.getName() + " - " + browser);
        ltOptions.put("w3c", true);

        WebDriver remoteDriver;

        if (browser.equalsIgnoreCase("chrome")) {
            ChromeOptions options = new ChromeOptions();
            options.setPlatformName(platform);
            options.setBrowserVersion(version);
            options.setCapability("LT:Options", ltOptions);

            remoteDriver = new RemoteWebDriver(
                    new URL("https://hub.lambdatest.com/wd/hub"), options);

        } else {
            SafariOptions options = new SafariOptions();
            options.setPlatformName(platform);
            options.setBrowserVersion(version);
            options.setCapability("LT:Options", ltOptions);

            remoteDriver = new RemoteWebDriver(
                    new URL("https://hub.lambdatest.com/wd/hub"), options);
        }

        driver.set(remoteDriver);
        getDriver().manage().window().maximize();

        // =====================
        // TEST STEPS
        // =====================

        // 1️⃣ LinkText locator
        getDriver().get("https://www.testmuai.com/selenium-playground/");
        getDriver().findElement(By.linkText("Drag & Drop Sliders")).click();

        // 2️⃣ XPath locator
        WebElement slider = getDriver().findElement(
                By.xpath("(//input[@type='range'])[1]"));

        // 3️⃣ JavaScript interaction
        JavascriptExecutor js = (JavascriptExecutor) getDriver();
        js.executeScript("arguments[0].value='95';", slider);
        js.executeScript("arguments[0].dispatchEvent(new Event('input'));", slider);

        // 4️⃣ Get attribute (ID locator for value display)
        WebElement rangeValue = getDriver().findElement(By.id("rangeSuccess"));
        String finalValue = rangeValue.getText();

        Assert.assertEquals(finalValue, "95", "Slider value is not 95");

        System.out.println("Slider moved to 95 on " + platform + " - " + browser);

        getDriver().quit();
        driver.remove();
    }
}