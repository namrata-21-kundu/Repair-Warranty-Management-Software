
package com.repairwarranty.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/repair_warranty_db";

    public static Connection getConnection() throws SQLException {

        String user = getEnvironmentVariable(
                "DB_USER", "REPAIR_DB_USER"
        );
        String password = getEnvironmentVariable(
                "DB_PASSWORD", "REPAIR_DB_PASSWORD"
        );

        if (user == null || user.isBlank()
                || password == null || password.isBlank()) {
            throw new IllegalStateException(
                "Set DB_USER and DB_PASSWORD environment variables."
            );
        }

        return DriverManager.getConnection(URL, user, password);
    }

    private static String getEnvironmentVariable(String... names) {
        for (String name : names) {
            String value = System.getenv(name);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}
