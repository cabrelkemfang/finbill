package io.growtogether.com.finbill.application.stepsDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.growtogether.com.user.application.request.ClientRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.assertj.RestTestClientResponse;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor
public class ClientStepsDefinitionTest {

    private final RestTestClient restTestClient;
    private ClientRequest clientRequest;
    private RestTestClient.ResponseSpec responseSpec;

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
}

