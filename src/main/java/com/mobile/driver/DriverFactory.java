package com.mobile.driver;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.remote.DesiredCapabilities;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.service.local.AppiumDriverLocalService;

public class DriverFactory {
  private static AppiumDriverLocalService service;
  private static ThreadLocal<AppiumDriver> driver = new ThreadLocal<>();

  public static AppiumDriver getDriver(String platform) throws MalformedURLException {
    if (driver.get() == null) {
      DesiredCapabilities caps = new DesiredCapabilities();

      if (platform == null || platform.equalsIgnoreCase("android")) {
        // Android configuration
        caps.setCapability("platformName", "Android");
        caps.setCapability("appium:deviceName", "emulator-5554");
        caps.setCapability("appium:automationName", "UiAutomator2");
        caps.setCapability("appium:app", System.getProperty("user.dir") + "/apps/sample_login_android.apk");
        caps.setCapability("appium:newCommandTimeout", 300);
        caps.setCapability("appium:ensureWebviewsHavePages", true);
        caps.setCapability("appium:nativeWebScreenshot", true);
        caps.setCapability("appium:connectHardwareKeyboard", true);

        driver.set(new AndroidDriver(URI.create("http://127.0.0.1:4723").toURL(), caps));
        driver.get().manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
      } else if (platform.equalsIgnoreCase("ios")) {
        // iOS configuration
        caps.setCapability("platformName", "iOS");
        caps.setCapability("appium:platformVersion", "18");
        caps.setCapability("appium:automationName", "XCUITest");
        caps.setCapability("appium:deviceName", "iPhone 16 Pro");
        caps.setCapability("appium:udid", "09F3CF2E-110B-47F5-B2D3-CAE02FC8E2C7");
        caps.setCapability("appium:app", System.getProperty("user.dir") + "/apps/sample_login_ios.app");

        driver.set(new IOSDriver(URI.create("http://127.0.0.1:4723").toURL(), caps));
      }

      driver.get().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }
    return driver.get();
  }

  public static void quitDriver() {
    if (driver.get() != null) {
      driver.get().quit();
      driver.remove();
    }
  }
}