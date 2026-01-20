package io.growtogether.com.finbill.user.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ClientTest {

    @Test
    void should_CreateClient_When_ValidDataProvided() {
        // Arrange
        Email email = new Email("john.doe@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+1234567890");

        // Act
        Client client = Client.create("John", "Doe", email, phoneNumber);

        // Assert
        assertThat(client)
                .satisfies(c -> {
                    assertThat(c.id()).isNotNull();
                    assertThat(c.id().id()).isNotNull();
                    assertThat(c.emailAddress()).isEqualTo(email);
                    assertThat(c.currentStatus()).isEqualTo(ClientStatus.ACTIVE);
                    assertThat(c.creationDate()).isNotNull();
                    assertThat(c.lastModifiedDate()).isNotNull();
                });
    }

    @Test
    void should_SetDefaultStatus_When_ClientCreated() {
        // Arrange
        Email email = new Email("jane.smith@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+9876543210");

        // Act
        Client client = Client.create("Jane", "Smith", email, phoneNumber);

        // Assert
        assertThat(client.currentStatus()).isEqualTo(ClientStatus.ACTIVE);
    }

    @Test
    void should_SetCreationAndUpdateDates_When_ClientCreated() {
        // Arrange
        Email email = new Email("test@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+1111111111");
        LocalDateTime beforeCreation = LocalDateTime.now().minusSeconds(1);

        // Act
        Client client = Client.create("Test", "User", email, phoneNumber);
        LocalDateTime afterCreation = LocalDateTime.now().plusSeconds(1);

        // Assert
        assertThat(client.creationDate()).isAfterOrEqualTo(beforeCreation);
        assertThat(client.creationDate()).isBeforeOrEqualTo(afterCreation);
        assertThat(client.lastModifiedDate()).isAfterOrEqualTo(beforeCreation);
        assertThat(client.lastModifiedDate()).isBeforeOrEqualTo(afterCreation);
    }

    @Test
    void should_GenerateUniqueIds_When_CreatingMultipleClients() {
        // Arrange
        Email email1 = new Email("user1@example.com");
        Email email2 = new Email("user2@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+1234567890");

        // Act
        Client client1 = Client.create("User", "One", email1, phoneNumber);
        Client client2 = Client.create("User", "Two", email2, phoneNumber);

        // Assert
        assertThat(client1.id()).isNotEqualTo(client2.id());
    }

    @Test
    void should_ReconstructClient_When_RestoringFromPersistence() {
        // Arrange
        ClientId clientId = new ClientId();
        Email email = new Email("restored@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+5555555555");
        LocalDateTime createdDate = LocalDateTime.now().minusDays(10);
        LocalDateTime updatedDate = LocalDateTime.now().minusDays(2);

        // Act
        Client client = Client.reconstruct(
                clientId,
                "Restored",
                "Client",
                email,
                phoneNumber,
                ClientStatus.INACTIVE,
                createdDate,
                updatedDate
        );

        // Assert
        assertThat(client).satisfies(c -> {
            assertThat(c.id()).isEqualTo(clientId);
            assertThat(c.emailAddress()).isEqualTo(email);
            assertThat(c.currentStatus()).isEqualTo(ClientStatus.INACTIVE);
            assertThat(c.creationDate()).isEqualTo(createdDate);
            assertThat(c.lastModifiedDate()).isEqualTo(updatedDate);
        });
    }

    @Test
    void should_ReconstructClient_When_StatusIsSuspended() {
        // Arrange
        ClientId clientId = new ClientId();
        Email email = new Email("suspended@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+7777777777");
        LocalDateTime createdDate = LocalDateTime.now().minusDays(30);
        LocalDateTime updatedDate = LocalDateTime.now().minusDays(1);

        // Act
        Client client = Client.reconstruct(
            clientId,
            "Suspended",
            "User",
            email,
            phoneNumber,
            ClientStatus.SUSPENDED,
            createdDate,
            updatedDate
        );

        // Assert
        assertThat(client.currentStatus()).isEqualTo(ClientStatus.SUSPENDED);
    }

    @Test
    void should_PreserveDates_When_ClientReconstructed() {
        // Arrange
        ClientId clientId = new ClientId();
        Email email = new Email("dates@example.com");
        PhoneNumber phoneNumber = new PhoneNumber("+8888888888");
        LocalDateTime specificCreatedDate = LocalDateTime.of(2024, 1, 15, 10, 30, 0);
        LocalDateTime specificUpdatedDate = LocalDateTime.of(2024, 6, 20, 14, 45, 30);

        // Act
        Client client = Client.reconstruct(
            clientId,
            "Date",
            "Test",
            email,
            phoneNumber,
            ClientStatus.ACTIVE,
            specificCreatedDate,
            specificUpdatedDate
        );

        // Assert
        assertThat(client.creationDate()).isEqualTo(specificCreatedDate);
        assertThat(client.lastModifiedDate()).isEqualTo(specificUpdatedDate);
    }
}

