package com.wastemanagement.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens a JDBC connection from config/db.properties.
 * Each DAO method opens and closes its own connection. There is no pool,
 * which keeps the project easy to explain in a viva.
 */
public final class DatabaseConnection {

    private static final Properties PROPERTIES = new Properties();

    static {
        Path path = Path.of("config", "db.properties");
        if (Files.exists(path)) {
            try (InputStream input = Files.newInputStream(path)) {
                PROPERTIES.load(input);
            } catch (IOException ex) {
                throw new ExceptionInInitializerError("Could not read config/db.properties: " + ex.getMessage());
            }
        }
    }

    private DatabaseConnection() {
    }

    // REPORT:START jdbc-connect
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC driver was not found. Add lib/mysql-connector-j to the classpath.", ex);
        }
        String url = PROPERTIES.getProperty("jdbc.url",
                "jdbc:mysql://localhost:3306/waste_management_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata");
        String username = PROPERTIES.getProperty("jdbc.username", "root");
        String password = PROPERTIES.getProperty("jdbc.password", "");
        return DriverManager.getConnection(url, username, password);
    }
    // REPORT:END jdbc-connect

    public static String connectionHint(SQLException ex) {
        String message = ex.getMessage() == null ? "" : ex.getMessage();
        if (message.contains("Access denied")) {
            return "MySQL refused the username or password in config/db.properties.";
        }
        if (message.contains("Communications link failure") || message.contains("Connection refused")) {
            return "Could not reach MySQL. Start the MySQL server and check jdbc.url.";
        }
        if (message.contains("Unknown database")) {
            return "The database waste_management_db does not exist. Run database/waste_management_db.sql first.";
        }
        return "Database error: " + message;
    }
}
