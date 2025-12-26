package io.growtogether.com.finbill.user.domain.service;

import io.growtogether.com.finbill.user.domain.exception.ClientNotFoundException;
import io.growtogether.com.finbill.user.domain.exception.EmailAlreadyExistsException;
import io.growtogether.com.finbill.user.domain.model.Client;
import io.growtogether.com.finbill.user.domain.model.Email;
import io.growtogether.com.finbill.user.domain.model.PaginatedResponse;
import io.growtogether.com.finbill.user.domain.model.PhoneNumber;
import io.growtogether.com.finbill.user.domain.repository.ClientRepositoryPort;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Domain Client Service Tests")
class DomainClientServiceTest {

    @Mock
    private ClientRepositoryPort clientRepositoryPort;

    @InjectMocks
    private DomainClientService domainClientService;

    @Test
    @DisplayName("Given a new client with unique email, When registering, Then should save client and return UUID")
    void should_RegisterClient_When_EmailDoesNotExist() {
        // Given
        Email email = new Email("newclient@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+1234567890");
        Client client = Client.create("John", "Doe", email, phoneNumber);
        UUID expectedId = UUID.randomUUID();

        when(clientRepositoryPort.existsByEmail(email.email())).thenReturn(false);
        when(clientRepositoryPort.saveClient(client)).thenReturn(expectedId);

        // When
        UUID result = domainClientService.registerClient(client);

        // Then
        assertThat(result).isEqualTo(expectedId);
        verify(clientRepositoryPort).existsByEmail(email.email());
        verify(clientRepositoryPort).saveClient(client);
    }

    @Test
    @DisplayName("Given a client with existing email, When registering, Then should throw EmailAlreadyExistsException")
    void should_ThrowEmailAlreadyExistsException_When_EmailExists() {
        // Given
        Email email = new Email("existing@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+9876543210");
        Client client = Client.create("Jane", "Smith", email, phoneNumber);

        when(clientRepositoryPort.existsByEmail(email.email())).thenReturn(true);

        // When & Then
        assertThatThrownBy(() -> domainClientService.registerClient(client))
                .isInstanceOf(EmailAlreadyExistsException.class)
                .hasMessageContaining("The email provided already exists:");

        verify(clientRepositoryPort).existsByEmail(email.email());
        verify(clientRepositoryPort, never()).saveClient(any(Client.class));
    }

    @Test
    @DisplayName("Given existing clients, When finding clients with pagination, Then should return paginated response")
    void should_ReturnPaginatedClients_When_FindClientsRequested() {
        // Given
        int page = 0;
        int size = 10;
        Email email1 = new Email("client1@example.com");
        Email email2 = new Email("client2@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+1234567890");

        Client client1 = Client.create("Client", "One", email1, phoneNumber);
        Client client2 = Client.create("Client", "Two", email2, phoneNumber);

        PaginatedResponse<Client> expectedResponse = new PaginatedResponse<>(
                List.of(client1, client2),
                2,
                1,
                0,
                10
        );

        when(clientRepositoryPort.retrieveClients(page, size)).thenReturn(expectedResponse);

        // When
        PaginatedResponse<Client> result = domainClientService.findClients(page, size);

        // Then
        assertThat(result)
                .satisfies(response -> {
                    assertThat(response.content())
                            .hasSize(2)
                            .usingRecursiveComparison()
                            .isEqualTo(expectedResponse.content());
                    assertThat(response.currentPage()).isEqualTo(page);
                    assertThat(response.pageSize()).isEqualTo(size);
                    assertThat(response.totalElements()).isEqualTo(2);
                    assertThat(response.totalPages()).isEqualTo(1);
                });
    }

    @Test
    @DisplayName("Given no clients exist, When finding clients, Then should return empty paginated response")
    void should_ReturnEmptyPaginatedResponse_When_NoClientsExist() {
        // Given
        int page = 0;
        int size = 10;
        PaginatedResponse<Client> emptyResponse = new PaginatedResponse<>(
                List.of(),
                page,
                size,
                0,
                0
        );

        when(clientRepositoryPort.retrieveClients(page, size)).thenReturn(emptyResponse);

        // When
        PaginatedResponse<Client> result = domainClientService.findClients(page, size);

        // Then
        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isZero();
        verify(clientRepositoryPort).retrieveClients(page, size);
    }

    @Test
    @DisplayName("Given an existing client email, When finding client by email, Then should return the client")
    void should_ReturnClient_When_EmailExists() {
        // Given
        Email email = new Email("found@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+5555555555");
        Client expectedClient = Client.create("Found", "User", email, phoneNumber);

        when(clientRepositoryPort.findClientByEmail(email.email()))
                .thenReturn(Optional.of(expectedClient));

        // When
        Client result = domainClientService.findClientByEmail(email);

        // Then
        assertThat(result)
                .isEqualTo(expectedClient);
        verify(clientRepositoryPort).findClientByEmail(email.email());
    }

    @Test
    @DisplayName("Given a non-existing client email, When finding client by email, Then should throw ClientNotFoundException")
    void should_ThrowClientNotFoundException_When_EmailDoesNotExist() {
        // Given
        Email email = new Email("notfound@example.com");

        when(clientRepositoryPort.findClientByEmail(email.email()))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> domainClientService.findClientByEmail(email))
                .isInstanceOf(ClientNotFoundException.class)
                .hasMessageContaining("Client with email " + email + " not found");

        verify(clientRepositoryPort).findClientByEmail(email.email());
    }
}


