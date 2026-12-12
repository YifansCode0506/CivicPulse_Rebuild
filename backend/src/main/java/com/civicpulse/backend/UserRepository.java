package com.civicpulse.backend;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository {

    private final String databaseUrl;

    public UserRepository(
        @Value("${app.database.url:jdbc:sqlite:civicpulse.db}")
        String databaseUrl
    ) {
        this.databaseUrl = databaseUrl;
    }

    public Optional<StoredUser> findByEmail(String email)
        throws SQLException {

        try (
            var connection = DriverManager.getConnection(databaseUrl);
            var statement = connection.prepareStatement("""
                SELECT id, email, password_hash, role
                FROM users
                WHERE email = ?
                """)
        ) {
            statement.setString(1, email);

            try (var result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(new StoredUser(
                        result.getLong("id"),
                        result.getString("email"),
                        result.getString("password_hash"),
                        result.getString("role")
                    ));
                }

                return Optional.empty();
            }
        }
    }
}