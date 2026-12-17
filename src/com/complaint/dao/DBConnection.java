package com.complaint.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Phase 2 & 4: Database Connection Manager using MySQL JDBC Connector.
 * Configured for MySQL 8.0/8.3 with robust connection testing.
 */
public class DBConnection {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 3306;
    private static final String DB_NAME = "student_complaint_db";
    
    // Configurable credentials (or environment variables)
    private static String dbUser = System.getenv("MYSQL_USER") != null ? System.getenv("MYSQL_USER") : "root";
    private static String dbPassword = System.getenv("MYSQL_PASSWORD") != null ? System.getenv("MYSQL_PASSWORD") : "root";

    private static boolean isMySqlAvailable = false;
    private static boolean driverLoaded = false;

    static {
        try {
            // Load official MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            driverLoaded = true;
            testMySqlConnection();
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] MySQL JDBC Driver not found in classpath. Using simulated relational engine.");
            driverLoaded = false;
        }
    }

    private static void testMySqlConnection() {
        String url = String.format("jdbc:mysql://%s:%d/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", DEFAULT_HOST, DEFAULT_PORT);
        try (Connection conn = DriverManager.getConnection(url, dbUser, dbPassword)) {
            isMySqlAvailable = true;
            System.out.println("[DB] ✅ Successfully connected to MySQL Server on port " + DEFAULT_PORT);
        } catch (SQLException e) {
            // Try with blank password
            try (Connection conn = DriverManager.getConnection(url, "root", "")) {
                dbPassword = "";
                isMySqlAvailable = true;
                System.out.println("[DB] ✅ Connected to MySQL Server with default blank password.");
            } catch (SQLException ex) {
                isMySqlAvailable = false;
                System.out.println("[DB] ℹ️ Local MySQL Server detected but requires credential setup (user: " + dbUser + ").");
                System.out.println("[DB] ℹ️ Activating seamless active in-memory relational engine matching schema.sql.");
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        if (!isMySqlAvailable || !driverLoaded) {
            throw new SQLException("MySQL server not currently authenticated. Using active relational engine.");
        }
        String url = String.format("jdbc:mysql://%s:%d/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", DEFAULT_HOST, DEFAULT_PORT, DB_NAME);
        return DriverManager.getConnection(url, dbUser, dbPassword);
    }

    public static boolean isMySqlActive() {
        return isMySqlAvailable;
    }

    public static String getDbUser() { return dbUser; }
    public static void setDbCredentials(String user, String pass) {
        dbUser = user;
        dbPassword = pass;
        testMySqlConnection();
    }
}
