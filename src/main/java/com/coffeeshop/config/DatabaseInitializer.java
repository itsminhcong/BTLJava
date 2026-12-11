package com.coffeeshop.config;

import com.coffeeshop.utils.PasswordUtil;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private static boolean initialized;

    private DatabaseInitializer() {
    }

    public static synchronized void initialize()
            throws IOException, SQLException, GeneralSecurityException {
        if (initialized) {
            return;
        }
        DatabaseConfig.ensureDatabaseExists();
        try (Connection connection = DatabaseConfig.getConnection()) {
            DatabaseInitializer initializer = new DatabaseInitializer();
            initializer.runSchema(connection);
            initializer.seedCategories(connection);
            initializer.seedAdministrator(connection);
        }
        initialized = true;
    }

    private void runSchema(Connection connection) throws IOException, SQLException {
        try (InputStream input =
                     DatabaseInitializer.class.getResourceAsStream("/database/schema.sql")) {
            if (input == null) {
                throw new IOException("Missing database/schema.sql from application resources");
            }
            String schema = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            try (Statement statement = connection.createStatement()) {
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) {
                        statement.execute(sql.trim());
                    }
                }
            }
        }
    }

    private void seedCategories(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT IGNORE INTO categories (name) VALUES (?)")) {
            for (String name : new String[]{"Cà phê", "Trà", "Đồ uống khác"}) {
                statement.setString(1, name);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private void seedAdministrator(Connection connection)
            throws SQLException, GeneralSecurityException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            result.next();
            if (result.getLong(1) > 0) {
                return;
            }
        }

        String password = System.getenv("COFFEESHOP_ADMIN_PASSWORD");
        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Set COFFEESHOP_ADMIN_PASSWORD before the first run to create the admin account.");
        }

        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)")) {
            statement.setString(1, "admin");
            statement.setString(2, PasswordUtil.hash(password));
            statement.setString(3, "ADMIN");
            statement.executeUpdate();
        }
    }
}
