@regression @login @ui @REQ-AUTH-001
Feature: Login Functionality
  As a user
  I want to be able to login to the application
  So that I can access my account

  Background:
    Given I am on the login page

  @smoke @TC-UI-001
  Scenario: Successful login with valid credentials
    When I enter username "admin" and password "admin123"
    And I click the login button
    Then I should be logged in successfully

  @negative @TC-UI-002
  Scenario: Login with invalid credentials
    When I enter username "invalid_user" and password "wrong_pass"
    And I click the login button
    Then I should see an error message "Invalid username or password"

  @negative @TC-UI-003
  Scenario Outline: Login with various invalid credentials
    When I enter username "<username>" and password "<password>"
    And I click the login button
    Then I should see an error message "<error_message>"

    Examples:
      | username    | password  | error_message                  |
      | admin       | wrong     | Invalid username or password   |
      | unknown     | admin123  | Invalid username or password   |
      |             | admin123  | Username is required           |
      | admin       |           | Password is required           |
