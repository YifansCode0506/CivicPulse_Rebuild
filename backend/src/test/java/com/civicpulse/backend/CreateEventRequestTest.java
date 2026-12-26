package com.civicpulse.backend;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateEventRequestTest {

    @Test
    void validatesEventInput() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();

            var validEvent = new CreateEventRequest(
                "Beach Cleanup",
                "Glenelg Beach"
            );

            assertTrue(validator.validate(validEvent).isEmpty());

            var blankTitle = new CreateEventRequest(
                "   ",
                "Glenelg Beach"
            );

            assertFalse(validator.validate(blankTitle).isEmpty());

            var blankLocation = new CreateEventRequest(
                "Beach Cleanup",
                ""
            );

            assertFalse(validator.validate(blankLocation).isEmpty());

            var longTitle = new CreateEventRequest(
                "A".repeat(101),
                "Glenelg Beach"
            );

            assertFalse(validator.validate(longTitle).isEmpty());

            var longLocation = new CreateEventRequest(
                "Beach Cleanup",
                "A".repeat(201)
            );

            assertFalse(validator.validate(longLocation).isEmpty());
            var boundaryEvent = new CreateEventRequest(
                "A".repeat(100),
                "B".repeat(200)
            );

            assertTrue(validator.validate(boundaryEvent).isEmpty());
        }
    }
}