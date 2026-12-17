
package com.repairwarranty.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/repair_warranty_db";

    public static Connection getConnection() throws SQLException {

        String user = System.getenv("REPAIR_DB_USER");
        String password = System.getenv("REPAIR_DB_PASSWORD");

        if (user == null || user.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                "Set the REPAIR_DB_USER and REPAIR_DB_PASSWORD environment variables."
            );
        }

        return DriverManager.getConnection(URL, user, password);
    }
}
