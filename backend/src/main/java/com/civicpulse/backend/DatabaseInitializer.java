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

            statement.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY,
                    email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                    password_hash TEXT NOT NULL,
                    role TEXT NOT NULL DEFAULT 'USER'
                        CHECK (role IN ('USER', 'ADMIN'))
                )
            """);
            System.out.println("Users table is ready.");


            int insertedCount = statement.executeUpdate("""
                INSERT INTO events (id, title, location)
                VALUES
                    (1, 'Weekend Park Cleanup', 'Central Park'),
                    (2, 'Neighbourhood Book Swap', 'Community Library')
                ON CONFLICT(id) DO NOTHING
            """);
            System.out.println("Sample events inserted: " + insertedCount);

            System.out.println("SQLite database is ready.");
        }
    }
}