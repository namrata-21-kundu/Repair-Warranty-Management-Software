
package com.repairwarranty;

import com.repairwarranty.database.DBConnection;
import java.sql.Connection;
import java.sql.SQLException;

public class Main {

    public static void main(String[] args) {

        try (Connection connection = DBConnection.getConnection()) {

            System.out.println("================================");
            System.out.println("  REPAIR & WARRANTY SYSTEM");
            System.out.println("================================");
            System.out.println("Database connected successfully!");
            System.out.println("Database: " +
                    connection.getCatalog());

        } catch (SQLException e) {

            System.out.println("Database connection failed!");
            e.printStackTrace();

        } catch (IllegalStateException e) {

            System.out.println(e.getMessage());
        }
    }
}
