package Lamdatest;

import java.lang.reflect.Method;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;

public class InputFormSubmitParallelTest {

    private static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    private static ThreadLocal<WebDriverWait> wait = new ThreadLocal<>();

    public WebDriver getDriver(){ return driver.get(); }
    public WebDriverWait getWait(){ return wait.get(); }

    @DataProvider(name="browserData", parallel=true)
    public Object[][] browserData(){
        return new Object[][]{
                {"Windows 10","chrome","latest"},
                {"macOS Catalina","safari","latest"}
        };
    }

    @Test(dataProvider="browserData")
    public void inputFormTest(String platform,String browser,String version, Method method) throws Exception {

        HashMap<String,Object> ltOptions=new HashMap<>();
        ltOptions.put("username", "maheshbabuchekka17");  // replace with env variable if preferred
        ltOptions.put("accessKey", "LT_zYAnxH2Mpl8bFsz8x7V4c3OXJDEZozCHl5bVUu2U8YTBLZl");
        ltOptions.put("build","ParallelBuildINPUT");
        ltOptions.put("name",method.getName()+"-"+browser);
        ltOptions.put("w3c",true);

        WebDriver remoteDriver;

        if(browser.equalsIgnoreCase("chrome")){
            ChromeOptions options=new ChromeOptions();
            options.setPlatformName(platform);
            options.setBrowserVersion(version);
            options.setCapability("LT:Options",ltOptions);
            remoteDriver=new RemoteWebDriver(new URL("https://hub.lambdatest.com/wd/hub"),options);
        } else {
            SafariOptions options=new SafariOptions();
            options.setPlatformName(platform);
            options.setBrowserVersion(version);
            options.setCapability("LT:Options",ltOptions);
            remoteDriver=new RemoteWebDriver(new URL("https://hub.lambdatest.com/wd/hub"),options);
        }

        driver.set(remoteDriver);
        wait.set(new WebDriverWait(getDriver(), Duration.ofSeconds(20)));

        getDriver().get("https://www.testmuai.com/selenium-playground/");

        // Locator 1 - LinkText
        getDriver().findElement(By.linkText("Input Form Submit")).click();

        // Locator 2 - Name
        WebElement nameField=getWait().until(
                ExpectedConditions.visibilityOfElementLocated(By.name("name")));
        nameField.sendKeys("Mahesh");

        // Locator 3 - CSS
        getDriver().findElement(By.cssSelector("input[name='email']")).sendKeys("mahesh@test.com");

        // Locator 4 - XPath
        getDriver().findElement(By.xpath("//button[text()='Submit']")).click();

        WebElement success=getWait().until(
                ExpectedConditions.visibilityOfElementLocated(By.className("success-msg")));

        Assert.assertTrue(success.getText().contains("Thanks"));

        getDriver().quit();
        driver.remove();
    }
}