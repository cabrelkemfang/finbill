package io.growtogether.com.finbill.user.domain.model;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ClientIdTest {

    @Test
    void should_CreateClientId_When_NoArgumentProvided() {
        // Arrange & Act
        ClientId clientId = new ClientId();

        // Assert
        assertThat(clientId.id()).isNotNull();
        assertThat(clientId.id()).isInstanceOf(UUID.class);
    }

    @Test
    void should_CreateClientId_When_UUIDProvided() {
        // Arrange
        UUID uuid = UUID.randomUUID();

        // Act
        ClientId clientId = new ClientId(uuid);

        // Assert
        assertThat(clientId.id()).isEqualTo(uuid);
    }

    @Test
    void should_GenerateUniqueIds_When_CreatingMultipleInstances() {
        // Arrange & Act
        ClientId clientId1 = new ClientId();
        ClientId clientId2 = new ClientId();

        // Assert
        assertThat(clientId1.id()).isNotEqualTo(clientId2.id());
    }

    @Test
    void should_BeEqual_When_SameUUIDProvided() {
        // Arrange
        UUID uuid = UUID.randomUUID();
        ClientId clientId1 = new ClientId(uuid);
        ClientId clientId2 = new ClientId(uuid);

        // Act & Assert
        assertThat(clientId1).isEqualTo(clientId2);
    }
}

