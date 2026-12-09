package com.civicpulse.backend;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EventController {

    @GetMapping("/api/events")
    public List<CommunityEvent> getEvents() throws SQLException {
        List<CommunityEvent> events = new ArrayList<>();

        try (
            var connection = DriverManager.getConnection(
                "jdbc:sqlite:civicpulse.db"
            );
            var statement = connection.createStatement();
            var result = statement.executeQuery(
                "SELECT id, title, location FROM events ORDER BY id"
            )
        ) {
            while (result.next()) {
                CommunityEvent event = new CommunityEvent(
                    result.getLong("id"),
                    result.getString("title"),
                    result.getString("location")
                );

                events.add(event);
            }
        }

        return events;
    }
}