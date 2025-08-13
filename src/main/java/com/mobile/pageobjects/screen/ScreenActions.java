package com.mobile.pageobjects.screen;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.mobile.enums.WaitStrategy;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

public class ScreenActions {

  protected AppiumDriver driver; // **ubah ke instance variable, jangan static**
  private static final long EXPLICIT_WAIT = 15;

  // Konstruktor harus menerima driver instance
  public ScreenActions(AppiumDriver driver) {
    this.driver = driver;
    PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(EXPLICIT_WAIT)), this);
  }

  private String getPlatformName() {
    Object platform = driver.getCapabilities().getCapability("platformName");
    return platform != null ? platform.toString().toLowerCase() : "";
  }

  protected boolean isAndroid() {
    return getPlatformName().contains("android");
  }

  protected boolean isIOS() {
    return getPlatformName().contains("ios");
  }

  /* ===== Action Methods with WebElement ===== */
  protected void click(WebElement element) {
    waitFor(element, WaitStrategy.CLICKABLE);
    element.click();
  }

  protected void enter(WebElement element, String value) {
    if (isAndroid()) {
      waitFor(element, WaitStrategy.VISIBLE);
      element.click();
      JavascriptExecutor js = (JavascriptExecutor) driver;
      Map<String, Object> args = new HashMap<>();
      args.put("text", value);
      js.executeScript("mobile: type", args);
    } else {
      waitFor(element, WaitStrategy.VISIBLE);
      element.click();
      element.sendKeys(value);
    }

  }

  protected String getText(WebElement element, WaitStrategy strategy) {
    waitFor(element, strategy);
    return element.getText();
  }

  protected boolean isElementDisplayed(WebElement element) {
    try {
      waitFor(element, WaitStrategy.VISIBLE);
      return element.isDisplayed();
    } catch (Exception e) {
      return false;
    }
  }

  /* ===== Overloaded waitFor for WebElement ===== */
  private void waitFor(WebElement element, WaitStrategy strategy) {
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT));
    switch (strategy) {
      case CLICKABLE:
        wait.until(ExpectedConditions.elementToBeClickable(element));
        break;
      case VISIBLE:
        wait.until(ExpectedConditions.visibilityOf(element));
        break;
      case NONE:
        break;
      default:
        throw new IllegalArgumentException("PRESENCE not supported with WebElement. Use By locator instead.");
    }
  }

  /* ===== Overloaded waitFor for By locator ===== */
  protected void waitFor(By locator, WaitStrategy strategy) {
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(EXPLICIT_WAIT));
    switch (strategy) {
      case CLICKABLE:
        wait.until(ExpectedConditions.elementToBeClickable(locator));
        break;
      case PRESENCE:
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        break;
      case VISIBLE:
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        break;
      case NONE:
        break;
    }
  }
}
