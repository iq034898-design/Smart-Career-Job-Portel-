package com.smartcareer;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * DATABASE CONNECTION - idr sa change hoga:
 *   - DATABASE URL: "jdbc:mysql://localhost:3306/smartcarrier_db" (port 3306 / db ka naam)
 *   - USERNAME: "root"
 *   - PASSWORD: ""   (XAMPP default khali hota hai; apna password idr dalein)
 */
public class DBConnection {
    // DB URL CHANGE IDR SA: port ya database ka naam badalna ho to yahan
    private static final String DB_URL = env("DB_URL", "jdbc:mysql://localhost:3306/smartcarrier_db");
    // DB USERNAME CHANGE IDR SA
    private static final String DB_USER = env("DB_USER", "root");
    // DB PASSWORD CHANGE IDR SA
    private static final String DB_PASSWORD = env("DB_PASSWORD", "");

    private static String env(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? fallback : v;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
    }
}