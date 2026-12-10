package com.lifelink.database;

import com.lifelink.utilities.AppConfig;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Database connection management.
 *
 * Settings are read once from config/db.properties (falls back to sensible defaults).
 * Each DAO call opens a short-lived connection inside try-with-resources, which keeps
 * the code simple and thread-safe for our background threads.
 */
public final class DBConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/lifelink_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static final String url;
    private static final String user;
    private static final String password;

    // static initialiser: runs once when the class is first used
    static {
        Properties props = new Properties();
        File file = new File(AppConfig.DB_CONFIG_FILE);
        if (file.exists()) {
            try (InputStream in = new BufferedInputStream(new FileInputStream(file))) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("[DB] Could not read " + file.getAbsolutePath() + ": " + e.getMessage());
            }
        } else {
            System.err.println("[DB] " + file.getAbsolutePath() + " not found - using default settings.");
        }
        url = props.getProperty("db.url", DEFAULT_URL).trim();
        user = props.getProperty("db.user", DEFAULT_USER).trim();
        password = props.getProperty("db.password", DEFAULT_PASSWORD);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] MySQL Connector/J not found on the classpath. Add mysql-connector-j to lib/ (see README).");
        }
    }

    private DBConnection() { }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Returns null when the connection works, otherwise a human-readable reason. */
    public static String testConnection() {
        try (Connection c = getConnection()) {
            return c.isValid(3) ? null : "Connection is not valid.";
        } catch (SQLException e) {
            return e.getMessage();
        }
    }

    public static String getUrl() {
        return url;
    }
}
