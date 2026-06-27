@api @smoke @regression
Feature: API Health Check
  As a DevOps engineer
  I want to verify API service health
  So that deployments can be validated automatically

  Background:
    Given the API client is initialized

  @sanity @TC-010
  Scenario: Health check endpoint returns 200
    When I send a GET request to "/api/health"
    Then the response status code should be 200
    And the response time should be less than 1000 milliseconds

  @sanity @TC-011
  Scenario: API version endpoint returns correct version
    When I send a GET request to "/api/version"
    Then the response status code should be 200
    And the response should contain "version" is not null
