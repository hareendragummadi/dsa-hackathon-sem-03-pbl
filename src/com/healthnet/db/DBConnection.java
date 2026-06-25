package com.healthnet.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central place that knows how to talk to the Postgres database.
 * Change URL / USER / PASSWORD here if your pgAdmin setup is different.
 */
public class DBConnection {

    private static final String URL = "jdbc:postgresql://localhost:5432/ps_db";
    private static final String USER = "postgres";      // change if you use a different role
    private static final String PASSWORD = "2007";

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException e) {
            System.out.println("\033[31m[DB ERROR] Could not connect to ps_db: " + e.getMessage() + "\033[0m");
        }
        return connection;
    }

    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.out.println("[DB ERROR] Could not close connection: " + e.getMessage());
        }
    }
}
