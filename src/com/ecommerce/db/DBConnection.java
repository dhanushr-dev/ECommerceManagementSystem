package com.ecommerce.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton class for managing the database connection.
 * Uses JDBC to connect to the MySQL database.
 */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/ecommerce_db";
    private static final String USER = "root";
    private static final String PASSWORD = "80732@Dhanu";

    private static Connection connection;

    // Private constructor to prevent instantiation
    private DBConnection() {
    }

    /**
     * Returns a single shared Connection instance.
     * Creates a new connection if one doesn't exist or is closed.
     *
     * @return Connection object
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            System.err.println("============================================");
            System.err.println(" ERROR: MySQL JDBC Driver not found!");
            System.err.println(" Make sure mysql-connector-java is in your");
            System.err.println(" classpath.");
            System.err.println("============================================");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("============================================");
            System.err.println(" ERROR: Could not connect to the database!");
            System.err.println(" URL : " + URL);
            System.err.println(" User: " + USER);
            System.err.println(" Check that MySQL is running and the");
            System.err.println(" database 'ecommerce_db' exists.");
            System.err.println("============================================");
            e.printStackTrace();
        }
        return connection;
    }
}
