@regression @home @ui @REQ-HOME-001
Feature: Home Page Functionality
  As a logged in user
  I want to interact with the home page
  So that I can use the application features

  @smoke @TC-UI-004
  Scenario: Verify welcome message after login
    Given I am on the login page
    When I enter username "admin" and password "admin123"
    And I click the login button
    Then I should see the welcome message displayed
