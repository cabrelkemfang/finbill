package io.growtogether.com.finbill.user.domain.model;

import io.growtogether.com.finbill.user.domain.exception.InvalidEmailException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("Email Value Object Tests")
class EmailTest {

    @Test
    @DisplayName("Should create email when valid format is provided")
    void should_CreateEmail_When_ValidFormatProvided() {
        // Given
        String validEmail = "john.doe@gmail.com";

        // When
        Email email = new Email(validEmail);

        // Then
        assertThat(email.email()).isEqualTo("john.doe@gmail.com");
    }

    @Test
    @DisplayName("Should throw InvalidEmailException when email is blank")
    void should_ThrowException_When_EmailIsBlank() {
        // Given
        String blankEmail = "";

        // When & Then
        assertThatThrownBy(() -> new Email(blankEmail))
                .isInstanceOf(InvalidEmailException.class)
                .hasMessageContaining("The email provided is invalid:");
    }



    @Test
    @DisplayName("Should throw InvalidEmailException when email is not valid")
    void should_ThrowException_When_EmailHasNoLocalPart() {
        // Given
        String invalidEmail = "@example.com";

        // When & Then
        assertThatThrownBy(() -> new Email(invalidEmail))
                .isInstanceOf(InvalidEmailException.class)
                .hasMessageContaining("@example.com");
    }
}

