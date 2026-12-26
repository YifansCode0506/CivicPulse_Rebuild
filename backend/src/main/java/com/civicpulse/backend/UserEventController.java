package com.civicpulse.backend;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserEventController {

    private final LoginSessionService loginSessionService;

    public UserEventController(
        LoginSessionService loginSessionService
    ) {
        this.loginSessionService = loginSessionService;
    }

    @PostMapping(
        value = "/api/my-events",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<Map<String, String>> createEvent(
        @Valid @RequestBody CreateEventRequest body,
        BindingResult validation,
        HttpServletRequest request
    ) throws SQLException {

        var currentUser = loginSessionService.currentUser(request);

        if (currentUser.isEmpty()) {
            return ResponseEntity.status(401).body(
                Map.of("message", "Please sign in first.")
            );
        }

        if (validation.hasErrors()) {
            return ResponseEntity.badRequest().body(
                Map.of("message", "Invalid event details.")
            );
        }

        var user = currentUser.orElseThrow();

        try (
            var connection = DriverManager.getConnection(
                "jdbc:sqlite:civicpulse.db"
            );
            var statement = connection.createStatement()
        ) {
            statement.execute("PRAGMA foreign_keys = ON");

            try (
                var insert = connection.prepareStatement("""
                    INSERT INTO user_events (
                        title,
                        location,
                        creator_id
                    )
                    VALUES (?, ?, ?)
                    """)
            ) {
                insert.setString(1, body.title().strip());
                insert.setString(2, body.location().strip());
                insert.setLong(3, user.id());

                insert.executeUpdate();
            }
        }

        return ResponseEntity.status(201).body(
            Map.of("message", "Event created.")
        );
    }
}