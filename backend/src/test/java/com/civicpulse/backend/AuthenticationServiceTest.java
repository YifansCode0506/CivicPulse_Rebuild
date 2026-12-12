package com.civicpulse.backend;

import java.nio.file.Path;
import java.sql.DriverManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationServiceTest {

    @TempDir
    Path directory;

    @Test
    void verifiesStoredCredentials() throws Exception {
        String databaseUrl =
            "jdbc:sqlite:" + directory.resolve("authentication-test.db");

        var encoder = new PasswordConfig().passwordEncoder();
        String password = "ExamplePassword123!";
        String hash = encoder.encode(password);

        try (
            var connection = DriverManager.getConnection(databaseUrl);
            var statement = connection.createStatement()
        ) {
            statement.executeUpdate("""
                CREATE TABLE users (
                    id INTEGER PRIMARY KEY,
                    email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                    password_hash TEXT NOT NULL,
                    role TEXT NOT NULL DEFAULT 'USER'
                        CHECK (role IN ('USER', 'ADMIN'))
                )
                """);

            try (
                var insert = connection.prepareStatement("""
                    INSERT INTO users (id, email, password_hash, role)
                    VALUES (1, ?, ?, 'USER')
                    """)
            ) {
                insert.setString(1, "learner@example.com");
                insert.setString(2, hash);
                insert.executeUpdate();
            }
        }

        var repository = new UserRepository(databaseUrl);
        var service = new AuthenticationService(repository, encoder);

        var user = service.authenticate(
            "LEARNER@example.com",
            password
        ).orElseThrow();

        assertEquals(
            new AuthenticatedUser(1L, "learner@example.com", "USER"),
            user
        );

        assertTrue(
            service.authenticate(
                "learner@example.com",
                "WrongPassword123!"
            ).isEmpty()
        );

        assertTrue(
            service.authenticate(
                "missing@example.com",
                password
            ).isEmpty()
        );
    }
}