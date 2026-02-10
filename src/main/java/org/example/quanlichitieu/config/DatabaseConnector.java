package org.example.quanlichitieu.config;

import lombok.Getter;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Getter
public class DatabaseConnector {
    private static DatabaseConnector instance = null;
    private Connection connection;

    private DatabaseConnector() {
        try {
            String password = ConfigManager.getProperty("password");
            String url = ConfigManager.getProperty("url");
            String username = ConfigManager.getProperty("user");
            connection = DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database connection", e);
        }
    }

    public static DatabaseConnector getInstance() {
        if (instance == null) {
            instance = new DatabaseConnector();
        }
        return instance;
    }

    public Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                String password = ConfigManager.getProperty("password");
                String url = ConfigManager.getProperty("url");
                String username = ConfigManager.getProperty("user");
                connection = DriverManager.getConnection(url, username, password);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get database connection", e);
        }
        return connection;
    }
}
