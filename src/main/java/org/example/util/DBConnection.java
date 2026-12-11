
package org.example.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection() throws SQLException {

        // Read database configuration from environment variables
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        // Check whether all required variables are configured
        if (url == null || user == null || password == null) {
            throw new SQLException(
                    "Database environment variables are missing! " +
                            "Please configure DB_URL, DB_USER and DB_PASSWORD."
            );
        }

        try {

            // Load PostgreSQL JDBC Driver
            Class.forName("org.postgresql.Driver");

            // Establish database connection
            return DriverManager.getConnection(
                    url,
                    user,
                    password
            );

        } catch (ClassNotFoundException e) {

            throw new SQLException(
                    "PostgreSQL JDBC Driver not found!", e
            );
        }
    }
}
