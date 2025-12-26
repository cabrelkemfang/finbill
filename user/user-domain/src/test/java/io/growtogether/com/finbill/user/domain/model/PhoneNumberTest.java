package io.growtogether.com.finbill.user.domain.model;

import io.growtogether.com.finbill.user.domain.exception.InvalidPhoneNumberException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("PhoneNumber Value Object Tests")
class PhoneNumberTest {

    @Test
    @DisplayName("Should create phone number when valid international format is provided")
    void should_CreatePhoneNumber_When_ValidInternationalFormat() {
        // Given
        String validPhoneNumber = "+1234567890";

        // When
        PhoneNumber phoneNumber = new PhoneNumber(validPhoneNumber);

        // Then
        assertThat(phoneNumber.number()).isEqualTo("+1234567890");
    }

    @Test
    @DisplayName("Should throw InvalidPhoneNumberException when phone number is blank")
    void should_ThrowException_When_PhoneNumberIsBlank() {
        // Given
        String blankPhoneNumber = "";

        // When & Then
        assertThatThrownBy(() -> new PhoneNumber(blankPhoneNumber))
                .isInstanceOf(InvalidPhoneNumberException.class)
                .hasMessageContaining("The phone number provided is invalid:");
    }

    @Test
    @DisplayName("Should throw InvalidPhoneNumberException when phone number format is invalid")
    void should_ThrowException_When_PhoneNumberIsInvalid() {
        // Given
        String invalidPhoneNumber = "0123456789";

        // When & Then
        assertThatThrownBy(() -> new PhoneNumber(invalidPhoneNumber))
                .isInstanceOf(InvalidPhoneNumberException.class)
                .hasMessage("The phone number provided is invalid: " + invalidPhoneNumber);
    }
}

