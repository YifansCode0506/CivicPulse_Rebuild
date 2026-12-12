package com.civicpulse.backend;

public record StoredUser(
    long id,
    String email,
    String passwordHash,
    String role
) {}