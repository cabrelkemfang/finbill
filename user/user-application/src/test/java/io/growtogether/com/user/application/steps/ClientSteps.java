package io.growtogether.com.user.application.steps;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.growtogether.com.user.application.request.ClientRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RequiredArgsConstructor
public class ClientSteps {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private ClientRequest clientRequest;
    private ResultActions resultActions;

    @Given("The user is on the client creation page and wants to create a client with the following details:")
    public void theUserIsOnTheClientCreationPageAndWantsToCreateAClientWithTheFollowingDetails(DataTable dataTable) {
        List<Map<String, String>> rows = dataTable.asMaps(String.class, String.class);
        Map<String, String> clientData = rows.get(0);

        clientRequest = ClientRequest.builder()
                .firstName(clientData.get("First Name"))
                .lastName(clientData.get("Last Name"))
                .email(clientData.get("Email"))
                .phoneNumber(clientData.get("Phone Number"))
                .build();
    }

    @When("The user submits the request to create the client")
    public void theUserSubmitsTheRequestToCreateTheClient() throws Exception {
        String requestBody = objectMapper.writeValueAsString(clientRequest);

        resultActions = mockMvc.perform(post("/api/clients")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody));
    }

    @Then("The client should be successfully created with the message: {string}")
    public void theClientShouldBeSuccessfullyCreatedWithTheMessage(String expectedMessage) throws Exception {
        resultActions
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(content().string(containsString(expectedMessage)));
    }
}

