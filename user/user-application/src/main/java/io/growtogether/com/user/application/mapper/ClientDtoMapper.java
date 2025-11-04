package io.growtogether.com.user.application.mapper;

import io.growtogether.com.finbill.user.domain.model.Client;
import io.growtogether.com.finbill.user.domain.model.PaginatedResponse;
import io.growtogether.com.user.application.request.ClientRequest;
import io.growtogether.com.user.application.response.ClientResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ClientDtoMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Client mapToClient(ClientRequest clientRequest);

    ClientResponse mapToClientResponse(Client client);

    PaginatedResponse<ClientResponse> mapToPaginatedClientResponse(PaginatedResponse<Client> paginatedResponse);
}
