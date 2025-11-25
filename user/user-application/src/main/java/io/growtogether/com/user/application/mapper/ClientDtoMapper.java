package io.growtogether.com.user.application.mapper;

import io.growtogether.com.finbill.user.domain.model.Client;
import io.growtogether.com.finbill.user.domain.model.Email;
import io.growtogether.com.finbill.user.domain.model.PaginatedResponse;
import io.growtogether.com.finbill.user.domain.model.PhoneNumber;
import io.growtogether.com.user.application.request.ClientRequest;
import io.growtogether.com.user.application.response.ClientResponse;
import org.mapstruct.Mapper;

@Mapper
public interface ClientDtoMapper {

    default Client mapToClient(ClientRequest clientRequest) {
        return Client.create(
                clientRequest.getFirstName(),
                clientRequest.getLastName(),
                new Email(clientRequest.getEmail()),
                new PhoneNumber(clientRequest.getPhoneNumber())
        );
    }

    default ClientResponse mapToClientResponse(Client client) {
        return new ClientResponse(
                client.id().id(),
                client.firstNameValue(),
                client.lastNameValue(),
                client.emailAddress().email(),
                client.contactNumber().phoneNumber(),
                client.currentStatus().name(),
                client.creationDate(),
                client.lastModifiedDate()
        );
    }

    default PaginatedResponse<ClientResponse> mapToPaginatedClientResponse(PaginatedResponse<Client> paginatedResponse) {
        var clientResponses = paginatedResponse.content().stream()
                .map(this::mapToClientResponse)
                .toList();

        return new PaginatedResponse<>(
                clientResponses,
                paginatedResponse.totalElements(),
                paginatedResponse.totalPages(),
                paginatedResponse.currentPage(),
                paginatedResponse.pageSize()
        );
    }
}
