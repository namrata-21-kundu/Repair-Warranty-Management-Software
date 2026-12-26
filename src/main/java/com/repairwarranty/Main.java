package com.repairwarranty;

import com.repairwarranty.dao.EmployeeDAO;
import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.Employee;
import com.repairwarranty.service.AdminSetupService;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final EmployeeDAO employeeDAO = new EmployeeDAO();
    private static final AdminSetupService adminSetupService =
            new AdminSetupService();

    public static void main(String[] args) {

        if (!checkDatabaseConnection()) {
            return;
        }

        try {
            setupInitialAdmin();
            showMainMenu();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    private static boolean checkDatabaseConnection() {

        try (Connection connection = DBConnection.getConnection()) {

            System.out.println("========================================");
            System.out.println("             SERVICEVAULT");
            System.out.println("     REPAIR & WARRANTY MANAGEMENT");
            System.out.println("========================================");
            System.out.println("Database connected successfully!");
            System.out.println("Database: " + connection.getCatalog());

            return true;

        } catch (SQLException | IllegalStateException e) {

            System.out.println("Database connection failed!");
            System.out.println("Reason: " + e.getMessage());

            return false;
        }
    }

    private static void setupInitialAdmin() throws SQLException {

        if (!employeeDAO.getAllEmployees().isEmpty()) {
            return;
        }

        System.out.println("\n========================================");
        System.out.println("       INITIAL ADMINISTRATOR SETUP");
        System.out.println("========================================");
        System.out.println("No employee accounts found.");
        System.out.println("Create the first administrator account.\n");

        System.out.print("Enter administrator name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter administrator email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter administrator password: ");
        String password = scanner.nextLine();

        try {
            boolean created = adminSetupService.createInitialAdmin(
                    name, email, password
            );

            if (created) {
                System.out.println("\nAdministrator account created successfully!");
            } else {
                System.out.println("\nAdministrator account creation failed.");
            }

        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\nSetup failed: " + e.getMessage());
            System.out.println("Please restart the application to try again.");
            throw new IllegalStateException("Initial admin setup failed.");
        }
    }

    private static void showMainMenu() {

        int choice;

        do {

            System.out.println("\n========================================");
            System.out.println("              MAIN MENU");
            System.out.println("========================================");
            System.out.println("1. Administrator Login");
            System.out.println("2. Employee Login");
            System.out.println("3. Customer Login");
            System.out.println("4. Customer Registration");
            System.out.println("5. Exit");
            System.out.println("========================================");

            System.out.print("Enter your choice: ");

            choice = readChoice();

            switch (choice) {

                case 1:
                    System.out.println("\nAdministrator login will be implemented next.");
                    break;

                case 2:
                    System.out.println("\nEmployee login will be implemented next.");
                    break;

                case 3:
                    System.out.println("\nCustomer login will be implemented next.");
                    break;

                case 4:
                    System.out.println("\nCustomer registration will be implemented next.");
                    break;

                case 5:
                    System.out.println("\nThank you for using ServiceVault!");
                    break;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }

        } while (choice != 5);
    }

    private static int readChoice() {

        try {
            return Integer.parseInt(scanner.nextLine().trim());

        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
