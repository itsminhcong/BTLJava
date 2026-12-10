package com.coffeeshop;

import com.coffeeshop.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseTest {
    public static void main(String[] args) {
        try (Connection connection = DatabaseConfig.getConnection()) {
            if (connection != null && !connection.isClosed()) {
                System.out.println("Ket noi MySQL thanh cong!");
            }
        } catch (SQLException e) {
            System.out.println("Ket noi that bai!");
            e.printStackTrace();
        }
    }
}