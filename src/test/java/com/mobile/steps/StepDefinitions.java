package com.mobile.steps;

import org.openqa.selenium.support.PageFactory;
import org.testng.Assert;

import com.mobile.hooks.Hooks;
import com.mobile.pageobjects.LoginPage;

import io.appium.java_client.AppiumDriver;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.qameta.allure.Allure;

import com.mobile.utils.TestDataLoader;

public class StepDefinitions {

  private final AppiumDriver driver;
  private LoginPage loginPage;

  public StepDefinitions(Hooks hooks) {
    this.driver = hooks.getDriver();
    PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    loginPage = new LoginPage(driver);
  }

  @Given("User is on login screen")
  public void user_is_on_login_screen() {
    loginPage.isLoginPageDisplayed();
  }

  @When("User fills valid credentials")
  public void user_fills_valid_credentials() {
    Allure.link("Slack Owner", "https://slack.com/");
    Allure.link("Docs", "https://dev.example.com/docs");
    Allure.issue("AUTH-123", "https://example.com/issues/AUTH-123");
    Allure.tms("TMS-456", "https://example.com/tms/TMS-456");
    loginPage.setEmail(TestDataLoader.get("valid_username"));
    loginPage.setPassword(TestDataLoader.get("valid_password"));
    loginPage.tapOnLogin();
  }

  @When("User fills invalid credentials")
  public void user_fills_invalid_credentials() {
    Allure.link("Slack Owner", "https://slack.com/");
    Allure.link("Docs", "https://dev.example.com/docs");
    Allure.issue("AUTH-123", "https://example.com/issues/AUTH-123");
    Allure.tms("TMS-456", "https://example.com/tms/TMS-456");
    loginPage.setEmail(TestDataLoader.get("invalid_username"));
    loginPage.setPassword(TestDataLoader.get("invalid_password"));
    loginPage.tapOnLogin();
  }

  @Then("User should be successfully logged in")
  public void user_should_be_successfully_logged_in() {
    Assert.assertTrue(loginPage.isHomePageDisplayed(),
        "Home page is not displayed!");
    Assert.assertTrue(loginPage.isHomeMessageDisplayed(),
        "Home message is not displayed!");
  }

  @Then("User should not be logged in")
  public void user_should_not_be_logged_in() {
    Assert.assertEquals(loginPage.getErrorText(),
        "Email atau password salah.",
        "Error message is not displayed!");
    Assert.assertTrue(loginPage.isLoginPageDisplayed(),
        "Login page is not displayed!");
  }
}
