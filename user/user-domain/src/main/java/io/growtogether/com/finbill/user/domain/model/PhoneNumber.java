package io.growtogether.com.finbill.user.domain.model;

import io.growtogether.com.finbill.user.domain.exception.InvalidPhoneNumberException;

public record PhoneNumber(String number) {
    public PhoneNumber {
        if (number.isBlank() || !isValid(number)) {
            throw new InvalidPhoneNumberException(number);
        }
    }

    public String phoneNumber() {
        return number;
    }

    private boolean isValid(String number) {
        // Validates phone numbers in international format (e.g., +1234567890)
        return number != null && number.matches("^\\+?[1-9]\\d{1,14}$");
    }
}
