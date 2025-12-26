package io.growtogether.com.finbill.application.configuration;

import io.cucumber.java.DataTableType;
import io.growtogether.com.user.application.request.ClientRequest;

import java.util.Map;

public class DataTableTransformer {
    @DataTableType
    public ClientRequest clientRequestEntryTransformer(Map<String, String> clientData) {
        return ClientRequest.builder()
                .firstName(clientData.get("First Name"))
                .lastName(clientData.get("Last Name"))
                .email(clientData.get("Email"))
                .phoneNumber(clientData.get("Phone Number"))
                .build();
    }
}
