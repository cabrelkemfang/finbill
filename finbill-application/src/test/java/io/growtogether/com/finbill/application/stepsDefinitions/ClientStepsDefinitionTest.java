package io.growtogether.com.finbill.application.stepsDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.growtogether.com.user.application.request.ClientRequest;
import io.growtogether.com.user.application.response.ClientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.assertj.RestTestClientResponse;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor
public class ClientStepsDefinitionTest {

    private final RestTestClient restTestClient;
    private ClientRequest clientRequest;
    private RestTestClient.ResponseSpec responseSpec;
    private String email;
    private ClientResponse responseBody;

    @Given("The user is on the client creation page and wants to create a client with the following details:")
    public void theUserIsOnTheClientCreationPageAndWantsToCreateAClientWithTheFollowingDetails(ClientRequest clientRequest) {
        this.clientRequest = clientRequest;
    }

    @When("The user submits the request to create the client")
    public void theUserSubmitsTheRequestToCreateTheClient() throws Exception {
        responseSpec = restTestClient.post()
                .uri("/api/clients")
                .body(clientRequest)
                .exchange();
    }

    @Then("The client should be successfully created with the message: {string}")
    public void theClientShouldBeSuccessfullyCreatedWithTheMessage(String expectedMessage) throws Exception {
        var restTestClientResponse = RestTestClientResponse.from(responseSpec);
        assertThat(restTestClientResponse)
                .hasStatus2xxSuccessful()
                .bodyText()
                .isEqualTo(expectedMessage);
    }

    @Given("The user is on the client details page and requests the client details for email {string}")
    public void theUserIsOnTheClientDetailsPageAndRequestsTheClientDetailsForEmail(String email) {
        this.email = email;
    }

    @When("The user submits the request to get the client details")
    @WithMockUser
    public void theUserSubmitsTheRequestToGetTheClientDetails() {
        responseBody = restTestClient.get()
                .uri("/api/clients/{email}", email)
                .exchange()
                .expectBody(ClientResponse.class)
                .returnResult()
                .getResponseBody();
    }

    @Then("The client details should be returned with the following information:")
    public void theClientDetailsShouldBeReturnedWithTheFollowingInformation(ClientResponse expextedClientResponse) {
        assertThat(responseBody)
                .isNotNull()
                .isEqualTo(expextedClientResponse);
    }
}

