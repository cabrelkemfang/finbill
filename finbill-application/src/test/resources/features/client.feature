Feature: Client management operations

  Scenario: Create Client
    Given The user is on the client creation page and wants to create a client with the following details:
      | First Name | Last Name | Email              | Phone Number |
      | John       | Doe       | john.doe@gmail.com | +1234567890  |
    When The user submits the request to create the client
    Then The client should be successfully created with the message: "Client created successfully"

  Scenario: Get Client by Email
    Given The user is on the client details page and requests the client details for email "john.doe@gmail.com"
    When The user submits the request to get the client details
    Then The client details should be returned with the following information:
      | First Name | Last Name | Email              | Phone Number | Status | Created Date        | Updated Date        |
      | John       | Doe       | john.doe@gmail.com | +1234567890  | ACTIVE | 2025-10-18 12:30:43 | 2025-10-18 12:30:43 |
#
#  Scenario: Get All Clients with Pagination
#    Given The user is on the client list page and requests the list of clients with page "1" and size "2"
#    When The user requests the list of clients
#    Then The list of clients should be returned with the following:
#      | Email               | First Name | Last Name | Phone Number |
#      | alice@example.com   | Alice      | Johnson   | +1234567891  |
#      | bob@example.com     | Bob        | Wilson    | +1234567892  |
#    And The response should include pagination headers:
#      | Header         | Value |
#      | X-Total-Count  | 3     |
#      | X-Total-Pages  | 2     |
#      | X-Current-Page | 1     |
#      | X-Page-Size    | 2     |
#
#  Scenario: Create Client with invalid email
#    Given The user is on the client creation page and wants to create a client with the following details:
#      | First Name | Last Name | Email     | Phone Number |
#      | John       | Doe       | test.com  | +1234567890  |
#    When The user submits the request to create the client
#    Then The request should fail with validation error containing: "Email must be valid"
#
#  Scenario: Create Client with missing required fields
#    Given The user is on the client creation page and wants to create a client with the following details:
#      | First Name | Last Name | Email | Phone Number |
#      |            |           |       |              |
#    When The user submits the request to create the client
#    Then The request should fail with validation errors for required fields
#
#  Scenario: Get Client with non-existent email
#    Given The user is on the client details page and requests the client details for email "nonexistent@example.com"
#    When The user submits the request to get the client details
#    Then The request should fail with status code "404" and message: "Client not found"
#
#  Scenario: Access denied for non-admin user
#    Given The user does not have admin privileges
#    When The user requests the list of clients
#    Then The request should fail with status code "403" and message: "Access denied"
#
#  Scenario: Get empty client list
#    Given The user is on the client list page and there are no clients in the system
#    When The user requests the list of clients with page "1" and size "10"
#    Then An empty list should be returned with pagination headers:
#      | Header         | Value |
#      | X-Total-Count  | 0     |
#      | X-Total-Pages  | 0     |
#      | X-Current-Page | 1     |
#      | X-Page-Size    | 10    |
#
#  Scenario: Get clients with default pagination
#    Given The user is on the client list page with existing clients
#    When The user requests the list of clients without specifying pagination parameters
#    Then The default pagination should be applied:
#      | Parameter | Default Value |
#      | page      | 1             |
#      | size      | 10            |

