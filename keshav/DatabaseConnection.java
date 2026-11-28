package com.nextstep.database;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

// This class handles the MySQL database connection for the NextStep application.
public class DatabaseConnection {

    // These store the database URL, username, and password
    private static String dbUrl;
    private static String dbUser;
    private static String dbPassword;

    // This block runs once when the class is first used
    // It loads the MySQL JDBC driver so Java can talk to MySQL
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Error: MySQL Driver not found. Please add MySQL jar to lib folder.");
        }
    }

    // This method reads database settings from the config file
    private static void loadConfig() {
        // If already loaded, no need to load again
        if (dbUrl != null) {
            return;
        }

        // Try to read from config/db.properties file
        try {
            Properties props = new Properties();
            FileInputStream file = new FileInputStream("config/db.properties");
            props.load(file);
            file.close();

            dbUrl      = props.getProperty("db.url");
            dbUser     = props.getProperty("db.user");
            dbPassword = props.getProperty("db.password");

        } catch (IOException e) {
            // If file not found, use default values
            System.out.println("Warning: config/db.properties not found. Using default settings.");
            dbUrl      = "jdbc:mysql://localhost:3306/nextstep_db";
            dbUser     = "root";
            dbPassword = "";
        }
    }

    // This method returns a connection to the MySQL database
    // Every DAO class calls this method to run SQL queries
    public static Connection getConnection() throws SQLException {
        loadConfig(); // make sure settings are loaded first
        Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        return conn;
    }
}
