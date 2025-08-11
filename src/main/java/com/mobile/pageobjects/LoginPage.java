package com.mobile.pageobjects;

import java.time.Duration;

import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import com.mobile.pageobjects.screen.ScreenActions;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.iOSXCUITFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;

import com.mobile.enums.WaitStrategy;

public class LoginPage extends ScreenActions {

  @AndroidFindBy(accessibility = "login.welcome")
  @iOSXCUITFindBy(accessibility = "login.welcome")
  private WebElement txtWelcome;

  @AndroidFindBy(accessibility = "login.email")
  @iOSXCUITFindBy(accessibility = "login.email")
  private WebElement txtFieldEmail;

  @AndroidFindBy(accessibility = "login.password")
  @iOSXCUITFindBy(accessibility = "login.password")
  private WebElement txtFieldPassword;

  @AndroidFindBy(accessibility = "Toggle Password Visibility")
  @iOSXCUITFindBy(accessibility = "Toggle Password Visibility")
  private WebElement btnTogglePasswordVisibility;

  @AndroidFindBy(accessibility = "login.button")
  @iOSXCUITFindBy(accessibility = "login.button")
  private WebElement btnLogin;
  
  @AndroidFindBy(accessibility = "login.message")
  @iOSXCUITFindBy(accessibility = "login.message")
  private WebElement errorMessage;

  @AndroidFindBy(accessibility = "home.title")
  @iOSXCUITFindBy(accessibility = "home.title")
  private WebElement txtHomeTitle;

  @AndroidFindBy(accessibility = "home.message")
  @iOSXCUITFindBy(accessibility = "home.message")
  private WebElement txtHomeMessage;

  public LoginPage(AppiumDriver driver) {
    super(driver);
    PageFactory.initElements(new AppiumFieldDecorator(driver, Duration.ofSeconds(10)), this);
  }

  public boolean isLoginPageDisplayed() {
    return isElementDisplayed(txtWelcome);
  }

  public LoginPage setEmail(String email) {
    enter(txtFieldEmail, email);
    return this;
  }

  public LoginPage setPassword(String password) {
    enter(txtFieldPassword, password);
    click(btnTogglePasswordVisibility);
    return this;
  }

  public String getErrorText() {
  return getText(errorMessage, WaitStrategy.VISIBLE);
  }

  public LoginPage tapOnLogin() {
    click(btnLogin);
    return this;
  }

  public boolean isHomePageDisplayed() {
    return isElementDisplayed(txtHomeTitle);
  }

  public boolean isHomeMessageDisplayed() {
    return isElementDisplayed(txtHomeMessage);
  }

}
