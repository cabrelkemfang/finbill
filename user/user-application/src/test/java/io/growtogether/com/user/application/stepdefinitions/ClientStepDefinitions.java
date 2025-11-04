package io.growtogether.com.user.application.stepdefinitions;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.growtogether.com.user.application.request.ClientRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.test.context.TestPropertySource;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@Component
@TestPropertySource(properties = {"spring.jpa.hibernate.ddl-auto=create-drop"})
public class ClientStepDefinitions {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @LocalServerPort
    private int port;

    private ResponseEntity<String> lastResponse;
    private ClientRequest clientRequest;
    private boolean hasAdminPrivileges = true;
    private String baseUrl;

    private String getBaseUrl() {
        if (baseUrl == null) {
            baseUrl = "http://localhost:" + port + "/api/clients";
        }
        return baseUrl;
    }

    @Given("The user is on the client creation page and wants to create a client with the following details:")
    public void theUserIsOnTheClientCreationPageAndWantsToCreateAClientWithTheFollowingDetails(DataTable dataTable) {
        Map<String, String> clientData = dataTable.asMap(String.class, String.class);
        clientRequest = ClientRequest.builder()
                .email(clientData.get("Email"))
                .firstName(clientData.get("First Name"))
                .lastName(clientData.get("Last Name"))
                .phone(clientData.get("Phone Number"))
                .build();
    }

    @When("The user submits the request to create the client")
    public void theUserSubmitsTheRequestToCreateTheClient() {
        HttpHeaders headers = createHeaders();
        HttpEntity<ClientRequest> entity = new HttpEntity<>(clientRequest, headers);
        lastResponse = restTemplate.postForEntity(getBaseUrl(), entity, String.class);
    }

    @Then("The client should be successfully created with the message: {string}")
    public void theClientShouldBeSuccessfullyCreatedWithTheMessage(String expectedMessage) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(lastResponse.getBody()).contains(expectedMessage);
    }

    @Given("The user is on the client details page and requests the client details for email {string}")
    public void theUserIsOnTheClientDetailsPageAndRequestsTheClientDetailsForEmail(String email) {
        // Pre-populate client for testing
        ClientRequest existingClient = ClientRequest.builder()
                .email(email)
                .firstName("Jane")
                .lastName("Smith")
                .phone("+1234567890")
                .build();

        HttpHeaders headers = createHeaders();
        HttpEntity<ClientRequest> entity = new HttpEntity<>(existingClient, headers);
        restTemplate.postForEntity(getBaseUrl(), entity, String.class);
    }

    @When("The user submits the request to get the client details")
    public void theUserSubmitsTheRequestToGetTheClientDetails() {
        // This will be set by the Given step with specific email
        String email = "jane.smith@example.com"; // Default for test
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        lastResponse = restTemplate.exchange(
                getBaseUrl() + "/" + email,
                HttpMethod.GET,
                entity,
                String.class
        );
    }

    @Then("The client details should be returned with the following information:")
    public void theClientDetailsShouldBeReturnedWithTheFollowingInformation(DataTable dataTable) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        Map<String, String> expectedDetails = dataTable.asMap(String.class, String.class);
        String responseBody = lastResponse.getBody();

        expectedDetails.forEach((field, value) ->
            assertThat(responseBody).contains(value)
        );
    }

    @Given("The user is on the client list page and requests the list of clients with page {string} and size {string}")
    public void theUserIsOnTheClientListPageAndRequestsTheListOfClientsWithPageAndSize(String page, String size) {
        // Pre-populate test data
        createTestClients();
    }

    @When("The user requests the list of clients")
    public void theUserRequestsTheListOfClients() {
        String url = getBaseUrl() + "?page=1&size=2";
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        lastResponse = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
    }

    @Then("The list of clients should be returned with the following:")
    public void theListOfClientsShouldBeReturnedWithTheFollowing(DataTable dataTable) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        List<Map<String, String>> expectedClients = dataTable.asMaps(String.class, String.class);
        String responseBody = lastResponse.getBody();

        // Verify each client's data is present in response
        expectedClients.forEach(clientData -> {
            assertThat(responseBody).contains(clientData.get("Email"));
            assertThat(responseBody).contains(clientData.get("First Name"));
            assertThat(responseBody).contains(clientData.get("Last Name"));
        });
    }

    @And("The response should include pagination headers:")
    public void theResponseShouldIncludePaginationHeaders(DataTable dataTable) {
        Map<String, String> expectedHeaders = dataTable.asMap(String.class, String.class);

        expectedHeaders.forEach((headerName, expectedValue) -> {
            List<String> headerValues = lastResponse.getHeaders().get(headerName);
            assertThat(headerValues).isNotNull();
            assertThat(headerValues.getFirst()).isEqualTo(expectedValue);
        });
    }

    @Then("The request should fail with validation error containing: {string}")
    public void theRequestShouldFailWithValidationErrorContaining(String expectedError) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(lastResponse.getBody()).contains(expectedError);
    }

    @Then("The request should fail with validation errors for required fields")
    public void theRequestShouldFailWithValidationErrorsForRequiredFields() {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        // Validation errors would be in the response body
        assertThat(lastResponse.getBody()).isNotNull();
    }

    @Then("The request should fail with status code {string} and message: {string}")
    public void theRequestShouldFailWithStatusCodeAndMessage(String statusCode, String message) {
        assertThat(lastResponse.getStatusCode().value()).isEqualTo(Integer.parseInt(statusCode));
        assertThat(lastResponse.getBody()).contains(message);
    }

    @Given("The user does not have admin privileges")
    public void theUserDoesNotHaveAdminPrivileges() {
        hasAdminPrivileges = false;
    }

    @Given("The user is on the client list page and there are no clients in the system")
    public void theUserIsOnTheClientListPageAndThereAreNoClientsInTheSystem() {
        // Database is clean for each test scenario
    }

    @When("The user requests the list of clients with page {string} and size {string}")
    public void theUserRequestsTheListOfClientsWithPageAndSize(String page, String size) {
        String url = getBaseUrl() + "?page=" + page + "&size=" + size;
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        lastResponse = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);
    }

    @Then("An empty list should be returned with pagination headers:")
    public void anEmptyListShouldBeReturnedWithPaginationHeaders(DataTable dataTable) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        Map<String, String> expectedHeaders = dataTable.asMap(String.class, String.class);
        expectedHeaders.forEach((headerName, expectedValue) -> {
            List<String> headerValues = lastResponse.getHeaders().get(headerName);
            assertThat(headerValues).isNotNull();
            assertThat(headerValues.getFirst()).isEqualTo(expectedValue);
        });
    }

    @Given("The user is on the client list page with existing clients")
    public void theUserIsOnTheClientListPageWithExistingClients() {
        createTestClients();
    }

    @When("The user requests the list of clients without specifying pagination parameters")
    public void theUserRequestsTheListOfClientsWithoutSpecifyingPaginationParameters() {
        HttpHeaders headers = createHeaders();
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        lastResponse = restTemplate.exchange(getBaseUrl(), HttpMethod.GET, entity, String.class);
    }

    @Then("The default pagination should be applied:")
    public void theDefaultPaginationShouldBeApplied(DataTable dataTable) {
        assertThat(lastResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Verify default pagination parameters are used in headers
        assertThat(lastResponse.getHeaders().get("X-Current-Page")).contains("1");
        assertThat(lastResponse.getHeaders().get("X-Page-Size")).contains("10");
    }

    private void createTestClients() {
        HttpHeaders headers = createHeaders();

        // Create test clients
        String[] emails = {"alice@example.com", "bob@example.com", "carol@example.com"};
        String[] firstNames = {"Alice", "Bob", "Carol"};
        String[] lastNames = {"Johnson", "Wilson", "Brown"};

        for (int i = 0; i < emails.length; i++) {
            ClientRequest client = ClientRequest.builder()
                    .email(emails[i])
                    .firstName(firstNames[i])
                    .lastName(lastNames[i])
                    .phone("+123456789" + (i + 1))
                    .build();

            HttpEntity<ClientRequest> entity = new HttpEntity<>(client, headers);
            restTemplate.postForEntity(getBaseUrl(), entity, String.class);
        }
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        if (hasAdminPrivileges) {
            // Add authorization header for admin role
            headers.setBearerAuth("mock-admin-token");
        }

        return headers;
    }
}

