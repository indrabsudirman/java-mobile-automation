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
      String platform = System.getProperty("platform", "android");
      driver = DriverFactory.getDriver(platform);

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

        String platformName = driver.getCapabilities().getCapability("platformName").toString().toLowerCase();
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String scenarioName = scenario.getName().replaceAll(" ", "_");

        File videoDir = new File("target/videos/");
        videoDir.mkdirs();

        File finalVideoFile;

        if (platformName.contains("ios")) {
          // 1. Save as .mov first
          File movFile = new File(videoDir, scenarioName + "_" + timestamp + ".mov");
          try (FileOutputStream fos = new FileOutputStream(movFile)) {
            fos.write(decodedVideo);
          }

          // 2. Convert to mp4
          File mp4File = new File(videoDir, scenarioName + "_" + timestamp + ".mp4");
          ProcessBuilder pb = new ProcessBuilder(
              "ffmpeg", "-y", "-i", movFile.getAbsolutePath(),
              "-vcodec", "h264", "-acodec", "aac",
              mp4File.getAbsolutePath());
          pb.redirectErrorStream(true);
          pb.redirectOutput(ProcessBuilder.Redirect.DISCARD);
          pb.start().waitFor();

          finalVideoFile = mp4File;

        } else {
          // Android → langsung save mp4
          File mp4File = new File(videoDir, scenarioName + "_" + timestamp + ".mp4");
          try (FileOutputStream fos = new FileOutputStream(mp4File)) {
            fos.write(decodedVideo);
          }
          finalVideoFile = mp4File;
        }

        // Attach final mp4 file to Allure
        Allure.addAttachment("Screen Recording", "video/mp4",
            new ByteArrayInputStream(java.nio.file.Files.readAllBytes(finalVideoFile.toPath())),
            ".mp4");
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
