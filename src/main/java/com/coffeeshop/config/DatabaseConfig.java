package com.coffeeshop.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {
    private static final String DATABASE =
            environmentValue("COFFEESHOP_DB_NAME", "coffeeshop");
    private static final String SERVER_URL = "jdbc:mysql://"
            + environmentValue("COFFEESHOP_DB_HOST", "localhost")
            + ":"
            + environmentValue("COFFEESHOP_DB_PORT", "3306")
            + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER =
            environmentValue("COFFEESHOP_DB_USER", "root");
    private static final String PASSWORD =
            environmentValue("COFFEESHOP_DB_PASSWORD", "");

    private DatabaseConfig() {
    }

    public static void ensureDatabaseExists() throws SQLException {
        if (!DATABASE.matches("[A-Za-z0-9_]+")) {
            throw new IllegalStateException(
                    "COFFEESHOP_DB_NAME may contain only letters, numbers, and underscores");
        }

        try (Connection connection = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.execute("CREATE DATABASE IF NOT EXISTS `" + DATABASE
                    + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                SERVER_URL.replace("/?", "/" + DATABASE + "?"), USER, PASSWORD);
    }

    private static String environmentValue(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
