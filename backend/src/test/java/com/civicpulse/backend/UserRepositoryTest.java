package com.civicpulse.backend;

import java.nio.file.Path;
import java.sql.DriverManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserRepositoryTest {

    @TempDir
    Path directory;

    @Test
    void findsUsersByEmail() throws Exception {
        String databaseUrl =
            "jdbc:sqlite:" + directory.resolve("users-test.db");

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

            statement.executeUpdate("""
                INSERT INTO users (id, email, password_hash, role)
                VALUES (1, 'learner@example.com', 'test-hash', 'USER')
                """);
        }

        var repository = new UserRepository(databaseUrl);

        var user = repository.findByEmail("LEARNER@example.com")
            .orElseThrow();

        assertEquals(1L, user.id());
        assertEquals("learner@example.com", user.email());
        assertEquals("test-hash", user.passwordHash());
        assertEquals("USER", user.role());

        assertTrue(
            repository.findByEmail("missing@example.com").isEmpty()
        );

        assertTrue(
            repository.findByEmail("' OR 1=1 --").isEmpty()
        );
    }
}