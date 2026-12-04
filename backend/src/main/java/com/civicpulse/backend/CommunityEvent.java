package com.civicpulse.backend;

public record CommunityEvent(
    long id,
    String title,
    String location
) {}