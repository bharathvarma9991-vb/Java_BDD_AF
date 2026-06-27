@api @regression
Feature: User API - CRUD Operations
  As an API consumer
  I want to manage users via REST API
  So that I can perform user management operations

  Background:
    Given the API client is initialized

  @smoke @TC-001
  Scenario: Create a new user successfully
    Given I have a user payload with name "John Doe" and job "QA Engineer"
    When I send a POST request to "/api/users"
    Then the response status code should be 201
    And the response should contain "name" as "John Doe"
    And the response should contain "job" as "QA Engineer"
    And the response should match JSON schema "create-user-schema.json"
    And the response time should be less than 3000 milliseconds

  @smoke @TC-002
  Scenario: Get user by ID
    When I send a GET request to "/api/users/2"
    Then the response status code should be 200
    And the response should contain "data.id" as "2"
    And the response should match JSON schema "get-user-schema.json"

  @TC-003
  Scenario: Update user details
    Given I have a user payload with name "Jane Smith" and job "Sr. QA Engineer"
    When I send a PUT request to "/api/users/2"
    Then the response status code should be 200
    And the response should contain "name" as "Jane Smith"
    And the response should contain "updatedAt" is not null

  @TC-004
  Scenario: Delete user
    When I send a DELETE request to "/api/users/2"
    Then the response status code should be 204

  @negative @TC-005
  Scenario: Get non-existent user returns 404
    When I send a GET request to "/api/users/99999"
    Then the response status code should be 404

  @TC-006
  Scenario: List users with pagination
    When I send a GET request to "/api/users" with query params:
      | page     | 2 |
      | per_page | 5 |
    Then the response status code should be 200
    And the response list "data" should not be empty
    And the response should contain "page" as "2"

  @negative @TC-007
  Scenario Outline: Validate user creation with invalid data
    Given I have a user payload with name "<name>" and job "<job>"
    When I send a POST request to "/api/users"
    Then the response status code should be <status_code>

    Examples:
      | name | job        | status_code |
      |      | Engineer   | 201         |
      | John |            | 201         |

  @auth @TC-008
  Scenario: Access protected endpoint with authentication
    Given I authenticate with valid credentials
    When I send a GET request to "/api/protected/resource"
    Then the response status code should be 200

  @auth @negative @TC-009
  Scenario: Access protected endpoint without authentication returns 401
    When I send a GET request to "/api/protected/resource" without auth
    Then the response status code should be 401
