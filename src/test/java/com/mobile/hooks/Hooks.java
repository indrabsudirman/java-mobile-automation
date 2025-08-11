package com.mobile.hooks;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;
import java.util.Properties;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import com.mobile.driver.DriverFactory;
import com.mobile.pageobjects.LoginPage;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.screenrecording.CanRecordScreen;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.qameta.allure.Allure;

public class Hooks {

  private AppiumDriver driver;
  private LoginPage loginPage;
  private boolean isScreenRecordEnabled;

  @Before
  public void setUp(Scenario scenario) {
    System.out.println("=== Before Scenario ===");

    String recordFlag = System.getProperty("screen_record");

    if (recordFlag == null) {
      recordFlag = System.getenv("SCREEN_RECORD");
    }

    if (recordFlag == null) {
      try (InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
        if (input != null) {
          Properties props = new Properties();
          props.load(input);
          recordFlag = props.getProperty("screen_record", "false");
        } else {
          System.out.println("config.properties not found in resources");
          recordFlag = "false";
        }
      } catch (IOException e) {
        e.printStackTrace();
        recordFlag = "false";
      }
    }

    isScreenRecordEnabled = Boolean.parseBoolean(recordFlag.trim());
    System.out.println("Screen recording enabled: " + isScreenRecordEnabled);

    try {
      DriverFactory.quitDriver();
      driver = DriverFactory.getDriver("android");

      if (isScreenRecordEnabled) {
        ((CanRecordScreen) driver).startRecordingScreen();
        System.out.println("Screen recording started for scenario: " + scenario.getName());
      } else {
        System.out.println("Screen recording is disabled by config.");
      }

      loginPage = new LoginPage(driver);

    } catch (Exception e) {
      e.printStackTrace();
      throw new RuntimeException("Failed to initialize driver", e);
    }
  }

  @After
  public void tearDown(Scenario scenario) {
    System.out.println("=== After Scenario ===");

    try {
      // Stop recording if enabled
      if (isScreenRecordEnabled) {
        String base64Video = ((CanRecordScreen) driver).stopRecordingScreen();

        byte[] decodedVideo = Base64.getDecoder().decode(base64Video);

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String videoName = scenario.getName().replaceAll(" ", "_") + "_" + timestamp + ".mp4";

        File videoFile = new File("target/videos/" + videoName);
        videoFile.getParentFile().mkdirs();
        try (FileOutputStream fos = new FileOutputStream(videoFile)) {
          fos.write(decodedVideo);
        }

        Allure.addAttachment("Screen Recording", "video/mp4", new ByteArrayInputStream(decodedVideo), ".mp4");
      }

      // Capture screenshot if test failed
      if (scenario.isFailed()) {
        byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

        // Save to local file
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String screenshotName = scenario.getName().replaceAll(" ", "_") + "_" + timestamp + ".png";
        File screenshotFile = new File("target/screenshots/" + screenshotName);
        screenshotFile.getParentFile().mkdirs();
        try (FileOutputStream fos = new FileOutputStream(screenshotFile)) {
          fos.write(screenshot);
        }

        // Attach to Allure
        Allure.addAttachment("Failure Screenshot", "image/png", new ByteArrayInputStream(screenshot), ".png");
      }

    } catch (Exception e) {
      e.printStackTrace();
    } finally {
      DriverFactory.quitDriver();
    }
  }

  public AppiumDriver getDriver() {
    return driver;
  }
}
