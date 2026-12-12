package com.civicpulse.backend;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginRequestTest {

    @Test
    void validatesLoginInput() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();

            var validRequest = new LoginRequest(
                "learner@example.com",
                "ExamplePassword123!"
            );
            assertTrue(validator.validate(validRequest).isEmpty());

            var missingPassword = new LoginRequest(
                "learner@example.com",
                ""
            );
            assertFalse(validator.validate(missingPassword).isEmpty());

            var invalidEmail = new LoginRequest(
                "not-an-email",
                "ExamplePassword123!"
            );
            assertFalse(validator.validate(invalidEmail).isEmpty());
        }
    }
}