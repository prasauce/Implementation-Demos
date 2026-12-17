package RealDevices;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 mvn test -pl MobileExamples -Dtest=ParallelRealDeviceTests
 */

public class ParallelRealDeviceTests {
    private static final String timestamp = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH:mm:ss").format(LocalDateTime.now());
    @DataProvider(name = "devices", parallel = true)
    public static Object[][] getBrowserConfigurations() {
        return new Object[][] {
                {"Android", "Google Pixel.*", "^1[4-7].*"},
                {"Android", "Samsung Galaxy.*", "^1[4-7].*"},
                {"Android", "Google Pixel.*", "^1[4-7].*"},
                {"Android", "Samsung Galaxy.*", "^1[4-7].*"}
        };
    }

    @Test(dataProvider = "devices")
    public void loginTest(String platformName, String deviceName, String platformVersion) throws MalformedURLException {
        // Set the desired capabilities for Android
        MutableCapabilities caps = new MutableCapabilities();
        caps.setCapability("platformName", platformName);
        caps.setCapability("appium:app", "storage:filename=mda-2.2.0-25.apk");  // The filename of the mobile app
        caps.setCapability("appium:deviceName", deviceName);
        caps.setCapability("appium:platformVersion", platformVersion);
        caps.setCapability("appium:deviceOrientation", "portrait");
        caps.setCapability("appium:automationName", "UiAutomator2");
        MutableCapabilities sauceOptions = new MutableCapabilities();
        sauceOptions.setCapability("username", System.getenv("SAUCE_USERNAME"));
        sauceOptions.setCapability("accessKey", System.getenv("SAUCE_ACCESS_KEY"));
        sauceOptions.setCapability("build", "Parallelization-RDC-Build-"+timestamp);
        sauceOptions.setCapability("name", "Parallel Real Devices - Select Item From Catalog");
        sauceOptions.setCapability("appiumVersion", "latest");
        sauceOptions.setCapability("networkCapture", true);
        sauceOptions.setCapability("vitals", true);
        caps.setCapability("sauce:options", sauceOptions);

        URL url = new URL("https://ondemand.us-west-1.saucelabs.com:443/wd/hub");
        AndroidDriver driver = new AndroidDriver(url, caps);

        JavascriptExecutor js = driver;

        By backpack = AppiumBy.id("com.saucelabs.mydemoapp.android:id/productIV");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        wait.until(ExpectedConditions.elementToBeClickable(backpack)).click();
        js.executeScript("sauce:context=Clicking on Backpack");

        By productItem = AppiumBy.id("com.saucelabs.mydemoapp.android:id/productTV");
        String productItemName = driver.findElement(productItem).getText();

        boolean assertionPassed = productItemName.equals("Sauce Labs Backpack");

        try {
            Assert.assertTrue(assertionPassed);
        } finally {
            driver.executeScript("sauce:job-result=" + (assertionPassed ? "passed" : "failed"));
            driver.quit();
        }
    }
}
