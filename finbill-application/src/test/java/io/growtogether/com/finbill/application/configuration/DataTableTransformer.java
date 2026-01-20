package io.growtogether.com.finbill.application.configuration;

import io.cucumber.java.DataTableType;
import io.growtogether.com.user.application.request.ClientRequest;
import io.growtogether.com.user.application.response.ClientResponse;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

public class DataTableTransformer {
    // Define custom date-time formatter for your feature files
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @DataTableType
    public ClientRequest clientRequestEntryTransformer(Map<String, String> clientData) {
        return ClientRequest.builder()
                .firstName(clientData.get("First Name"))
                .lastName(clientData.get("Last Name"))
                .email(clientData.get("Email"))
                .phoneNumber(clientData.get("Phone Number"))
                .build();
    }

    @DataTableType
    public ClientResponse ClientResponseEntryTransformer(Map<String, String> clientData) {
        return ClientResponse.builder()
                .firstName(clientData.get("First Name"))
                .lastName(clientData.get("Last Name"))
                .email(clientData.get("Email"))
                .phoneNumber(clientData.get("Phone Number"))
                .status(clientData.get("Status"))
                .createdDate(LocalDateTime.parse(clientData.get("Created Date"), FORMATTER))
                .updatedDate(LocalDateTime.parse(clientData.get("Updated Date"), FORMATTER))
                .build();
    }
}
