package com.civicpulse.backend;

import java.sql.DriverManager;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Override
    public void run(String... args) throws Exception {
        try (
            var connection = DriverManager.getConnection(
                "jdbc:sqlite:civicpulse.db"
            );
            var statement = connection.createStatement()
        ) {
            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS events (
                    id INTEGER PRIMARY KEY,
                    title TEXT NOT NULL,
                    location TEXT NOT NULL
                )
                """);

            System.out.println("SQLite database is ready.");
        }
    }
}