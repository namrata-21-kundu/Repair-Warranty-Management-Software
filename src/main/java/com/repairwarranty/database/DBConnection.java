
package com.repairwarranty.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/repair_warranty_db";

    public static Connection getConnection() throws SQLException {

        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (user == null || user.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                "Database credentials are missing. Set DB_USER and "
                        + "DB_PASSWORD environment variables."
            );
        }

        return DriverManager.getConnection(URL, user.trim(), password);
    }
}
