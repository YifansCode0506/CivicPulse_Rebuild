package com.civicpulse.backend;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateEventRequest(
    @NotBlank(message = "Event title is required.")
    @Size(
        max = 100,
        message = "Event title must not exceed 100 characters."
    )
    String title,

    @NotBlank(message = "Event location is required.")
    @Size(
        max = 200,
        message = "Event location must not exceed 200 characters."
    )
    String location
) {}