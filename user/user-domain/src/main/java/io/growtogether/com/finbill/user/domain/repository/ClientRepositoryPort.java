package io.growtogether.com.finbill.user.domain.repository;

import io.growtogether.com.finbill.user.domain.model.Client;
import io.growtogether.com.finbill.user.domain.model.PaginatedResponse;

import java.util.Optional;
import java.util.UUID;

public interface ClientRepositoryPort {

    boolean existsByEmail(String email);

    Optional<Client> findClientByEmail(String email);

    UUID saveClient(Client client);

    PaginatedResponse<Client> retrieveClients(int page, int size);
}
