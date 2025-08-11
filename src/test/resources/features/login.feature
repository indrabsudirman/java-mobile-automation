@Login
Feature: Login Flow

    @SuccessLogin @Positive @Regression @Smoke
    Scenario: User should be able to login successfully
        Given User is on login screen
        When User fills valid credentials
        Then User should be successfully logged in

    @FailureLogin @Negative @Regression @Smoke
    Scenario: User should not be able to login with invalid credentials
        Given User is on login screen
        When User fills invalid credentials
        Then User should not be logged in
