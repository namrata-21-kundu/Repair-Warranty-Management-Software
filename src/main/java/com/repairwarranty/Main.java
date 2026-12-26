package com.repairwarranty;

import com.repairwarranty.controller.AdminController;
import com.repairwarranty.controller.CustomerController;
import com.repairwarranty.controller.EmployeeController;
import com.repairwarranty.database.DBConnection;
import com.repairwarranty.exception.AuthenticationException;
import com.repairwarranty.exception.AuthorizationException;
import com.repairwarranty.exception.BusinessRuleException;
import com.repairwarranty.model.Customer;
import com.repairwarranty.model.Device;
import com.repairwarranty.model.Employee;
import com.repairwarranty.model.RepairRequest;
import com.repairwarranty.security.UserSession;
import com.repairwarranty.service.AdminSetupService;
import com.repairwarranty.service.AuthenticationService;
import com.repairwarranty.service.AuthorizationService;
import com.repairwarranty.service.CustomerService;
import com.repairwarranty.service.DeviceService;
import com.repairwarranty.service.EmployeeService;
import com.repairwarranty.service.RepairRequestService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    private static final AuthenticationService authenticationService =
            new AuthenticationService();
    private static final AuthorizationService authorizationService =
            new AuthorizationService();
    private static final CustomerService customerService =
            new CustomerService();
    private static final DeviceService deviceService =
            new DeviceService();
    private static final EmployeeService employeeService =
            new EmployeeService();
    private static final RepairRequestService repairRequestService =
            new RepairRequestService();
    private static final AdminSetupService adminSetupService =
            new AdminSetupService();
    private static final AdminController adminController =
            new AdminController();
    private static final EmployeeController employeeController =
            new EmployeeController();
    private static final CustomerController customerController =
            new CustomerController();

    private static UserSession currentSession;

    public static void main(String[] args) {

        if (!checkDatabaseConnection()) {
            return;
        }

        try {
            setupInitialAdmin();
            showMainMenu();

        } catch (IllegalStateException e) {
            System.out.println("Application startup failed: "
                    + e.getMessage());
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

    private static void setupInitialAdmin() {

        try {
            if (!employeeService.getAllEmployees().isEmpty()) {
                return;
            }

            System.out.println("\n========================================");
            System.out.println("       INITIAL ADMINISTRATOR SETUP");
            System.out.println("========================================");
            System.out.println("No employee accounts found.");
            System.out.println("Create the first administrator account.\n");

            String name = readRequiredString(
                    "Enter administrator name: "
            );

            String email = readRequiredString(
                    "Enter administrator email: "
            );

            String password = readRequiredString(
                    "Enter administrator password: "
            );

            boolean created = adminSetupService.createInitialAdmin(
                    name, email, password
            );

            if (created) {
                System.out.println("\nAdministrator account created successfully!");
            } else {
                System.out.println("\nAdministrator account creation failed.");
            }

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (IllegalArgumentException | IllegalStateException e) {
            System.out.println("\nSetup failed: " + e.getMessage());
            System.out.println("The application will continue without "
                    + "an administrator account.");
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
                    loginAdministrator();
                    break;

                case 2:
                    loginEmployee();
                    break;

                case 3:
                    loginCustomer();
                    break;

                case 4:
                    registerCustomer();
                    break;

                case 5:
                    System.out.println("\nThank you for using ServiceVault!");
                    return;

                default:
                    System.out.println("\nInvalid choice. Please try again.");
            }

        } while (choice != 5);
    }

    private static int readChoice() {

        try {
            return Integer.parseInt(readLine().trim());

        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static void loginAdministrator() {

        try {
            Employee employee = authenticateEmployee(
                    "administrator"
            );

            if (employee.getRole() != Employee.Role.ADMIN) {
                System.out.println("\nAdministrator access required.");
                return;
            }

            currentSession =
                    UserSession.createEmployeeSession(employee);

            showAdministratorDashboard();

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthenticationException | AuthorizationException
                 | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void loginEmployee() {

        try {
            Employee employee = authenticateEmployee("employee");

            if (employee.getRole() == Employee.Role.ADMIN) {
                System.out.println("\nUse Administrator Login for "
                        + "administrator accounts.");
                return;
            }

            currentSession =
                    UserSession.createEmployeeSession(employee);

            showEmployeeDashboard();

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthenticationException | AuthorizationException
                 | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static Employee authenticateEmployee(String accountType)
            throws SQLException {

        System.out.println("\n========== " + accountType.toUpperCase(Locale.ROOT)
                + " LOGIN ==========");

        String email = readRequiredString("Email: ");
        String password = readRequiredString("Password: ");

        return authenticationService.loginEmployee(email, password);
    }

    private static void loginCustomer() {

        try {
            System.out.println("\n========== CUSTOMER LOGIN ==========");

            String email = readRequiredString("Email: ");
            String password = readRequiredString("Password: ");

            Customer customer =
                    authenticationService.loginCustomer(email, password);

            currentSession =
                    UserSession.createCustomerSession(customer);

            showCustomerDashboard();

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthenticationException | AuthorizationException
                 | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void registerCustomer() {

        try {
            System.out.println("\n========== CUSTOMER REGISTRATION ==========");

            Customer customer = new Customer();
            customer.setFullName(readRequiredString("Full name: "));
            customer.setEmail(readRequiredString("Email: "));
            customer.setPhone(readRequiredString("Phone (10 digits): "));
            customer.setAddress(readOptionalString("Address (optional): "));

            String password = readRequiredString("Password: ");

            if (customerService.registerCustomer(customer, password)) {
                System.out.println("\nCustomer registered successfully!");
            } else {
                System.out.println("\nCustomer registration failed.");
            }

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void showAdministratorDashboard() {

        try {
            authorizationService.requireAdmin(currentSession);

            int choice;

            do {
                System.out.println("\n========================================");
                System.out.println("          ADMINISTRATOR DASHBOARD");
                System.out.println("========================================");
                System.out.println("1. Register Employee");
                System.out.println("2. View Employees");
                System.out.println("3. Update Employee Information");
                System.out.println("4. Deactivate Employee");
                System.out.println("5. View Customers");
                System.out.println("6. Manage Repair Requests");
                System.out.println("7. View Warranties");
                System.out.println("8. View Payments");
                System.out.println("9. Logout");
                System.out.println("========================================");

                choice = readChoice();

                switch (choice) {
                    case 1 -> registerEmployee();
                    case 2 -> viewEmployees();
                    case 3 -> updateEmployee();
                    case 4 -> deactivateEmployee();
                    case 5 -> viewCustomers();
                    case 6 -> manageRepairRequests();
                    case 7 -> viewWarranties();
                    case 8 -> viewPayments();
                    case 9 -> logout();
                    default -> System.out.println(
                            "\nInvalid choice. Please try again."
                    );
                }

            } while (choice != 9);

        } catch (AuthorizationException e) {
            printOperationError(e);
            logout();
        }
    }

    private static void registerEmployee() {

        try {
            Employee employee = new Employee();
            employee.setFullName(readRequiredString("Employee name: "));
            employee.setEmail(readRequiredString("Employee email: "));
            employee.setRole(readEnum(
                    Employee.Role.class,
                    "Role (ADMIN, TECHNICIAN, EMPLOYEE): "
            ));

            String password = readRequiredString("Password: ");

            adminController.registerEmployee(
                    employee,
                    password,
                    currentSession
            );

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthorizationException | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void viewEmployees() {

        try {
            adminController.viewAllEmployees();
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void updateEmployee() {

        try {
            Employee employee = new Employee();
            employee.setEmployeeId(readPositiveInt("Employee ID: "));
            employee.setFullName(readRequiredString("Employee name: "));
            employee.setEmail(readRequiredString("Employee email: "));
            employee.setRole(readEnum(
                    Employee.Role.class,
                    "Role (ADMIN, TECHNICIAN, EMPLOYEE): "
            ));

            adminController.updateEmployee(employee, currentSession);

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthorizationException | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void deactivateEmployee() {

        try {
            int employeeId = readPositiveInt("Employee ID: ");
            adminController.deactivateEmployee(
                    employeeId,
                    currentSession
            );
        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthorizationException | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void viewCustomers() {

        try {
            adminController.viewAllCustomers();
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void manageRepairRequests() {

        int choice;

        do {
            System.out.println("\n========== MANAGE REPAIR REQUESTS ==========");
            System.out.println("1. View All Repair Requests");
            System.out.println("2. Update Repair Status");
            System.out.println("3. View Repair History");
            System.out.println("4. Back");

            choice = readChoice();

            switch (choice) {
                case 1 -> viewAllRepairRequests();
                case 2 -> updateRepairStatus();
                case 3 -> viewRepairHistory();
                case 4 -> {
                }
                default -> System.out.println(
                        "\nInvalid choice. Please try again."
                );
            }

        } while (choice != 4);
    }

    private static void viewAllRepairRequests() {

        try {
            employeeController.viewAllRepairRequests();
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void viewWarranties() {

        try {
            adminController.viewAllWarranties();
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void viewPayments() {

        try {
            adminController.viewAllPayments();
        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void showEmployeeDashboard() {

        try {
            authorizationService.requireEmployee(currentSession);

            if (currentSession.getEmployee().getRole()
                    == Employee.Role.ADMIN) {
                throw new AuthorizationException(
                        "Use Administrator Login for administrator accounts."
                );
            }

            int choice;

            do {
                System.out.println("\n========================================");
                System.out.println("            EMPLOYEE DASHBOARD");
                System.out.println("========================================");
                System.out.println("1. View Repair Requests");
                System.out.println("2. Record Diagnosis");
                System.out.println("3. Update Repair Status");
                System.out.println("4. View Repair History");
                System.out.println("5. Logout");
                System.out.println("========================================");

                choice = readChoice();

                switch (choice) {
                    case 1 -> viewAllRepairRequests();
                    case 2 -> recordDiagnosis();
                    case 3 -> updateRepairStatus();
                    case 4 -> viewRepairHistory();
                    case 5 -> logout();
                    default -> System.out.println(
                            "\nInvalid choice. Please try again."
                    );
                }

            } while (choice != 5);

        } catch (AuthorizationException e) {
            printOperationError(e);
            logout();
        }
    }

    private static void recordDiagnosis() {

        try {
            int repairId = readPositiveInt("Repair ID: ");
            String problemFound =
                    readRequiredString("Problem found: ");
            String recommendedSolution =
                    readRequiredString("Recommended solution: ");
            BigDecimal estimatedCost =
                    readBigDecimal("Estimated cost: ");

            employeeController.recordDiagnosis(
                    repairId,
                    currentSession.getUserId(),
                    problemFound,
                    recommendedSolution,
                    estimatedCost
            );

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthorizationException | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void updateRepairStatus() {

        try {
            int repairId = readPositiveInt("Repair ID: ");
            RepairRequest.Status status = readEnum(
                    RepairRequest.Status.class,
                    "New status: "
            );
            String remarks = readRequiredString("Remarks: ");

            employeeController.updateRepairStatus(
                    repairId,
                    status,
                    currentSession.getUserId(),
                    remarks
            );

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthorizationException | BusinessRuleException
                 | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void viewRepairHistory() {

        try {
            int repairId = readPositiveInt("Repair ID: ");
            employeeController.viewRepairHistory(repairId);
        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void showCustomerDashboard() {

        try {
            authorizationService.requireCustomer(currentSession);

            int choice;

            do {
                System.out.println("\n========================================");
                System.out.println("             CUSTOMER DASHBOARD");
                System.out.println("========================================");
                System.out.println("1. Register Device");
                System.out.println("2. Submit Repair Request");
                System.out.println("3. Track Repair");
                System.out.println("4. View Repair History");
                System.out.println("5. Logout");
                System.out.println("========================================");

                choice = readChoice();

                switch (choice) {
                    case 1 -> registerDevice();
                    case 2 -> submitRepairRequest();
                    case 3 -> trackRepair();
                    case 4 -> viewCustomerRepairHistory();
                    case 5 -> logout();
                    default -> System.out.println(
                            "\nInvalid choice. Please try again."
                    );
                }

            } while (choice != 5);

        } catch (AuthorizationException e) {
            printOperationError(e);
            logout();
        }
    }

    private static void registerDevice() {

        try {
            Device device = new Device();
            device.setCustomerId(currentSession.getUserId());
            device.setDeviceType(readRequiredString("Device type: "));
            device.setBrand(readRequiredString("Brand: "));
            device.setModel(readRequiredString("Model: "));
            device.setSerialNumber(
                    readOptionalString("Serial number (optional): ")
            );
            device.setPurchaseDate(
                    readOptionalDate("Purchase date (YYYY-MM-DD): ")
            );

            if (deviceService.registerDevice(device)) {
                System.out.println("\nDevice registered successfully!");
                showCustomerDevices();
            } else {
                System.out.println("\nDevice registration failed.");
            }

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthorizationException | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void submitRepairRequest() {

        try {
            showCustomerDevices();

            RepairRequest request = new RepairRequest();
            request.setCustomerId(currentSession.getUserId());
            request.setDeviceId(readPositiveInt("Device ID: "));
            request.setIssueDescription(
                    readRequiredString("Issue description: ")
            );

            if (repairRequestService.createRepairRequest(request)) {
                System.out.println("\nRepair request submitted!");
                System.out.println("Repair code: "
                        + request.getRepairCode());
            } else {
                System.out.println("\nRepair request submission failed.");
            }

        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (AuthorizationException | IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void showCustomerDevices() {

        try {
            var devices = deviceService.getDevicesByCustomerId(
                    currentSession.getUserId()
            );

            if (devices.isEmpty()) {
                System.out.println("\nNo registered devices found.");
                return;
            }

            System.out.println("\n========== YOUR DEVICES ==========");

            for (Device device : devices) {
                System.out.println("Device ID: " + device.getDeviceId());
                System.out.println("Type: " + device.getDeviceType());
                System.out.println("Brand: " + device.getBrand());
                System.out.println("Model: " + device.getModel());
                System.out.println("---------------------------------");
            }

        } catch (SQLException e) {
            printDatabaseError(e);
        }
    }

    private static void trackRepair() {

        try {
            String repairCode =
                    readRequiredString("Repair code: ");
            customerController.trackRepair(repairCode);
        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void viewCustomerRepairHistory() {

        try {
            String repairCode =
                    readRequiredString("Repair code: ");
            customerController.viewRepairHistory(repairCode);
        } catch (SQLException e) {
            printDatabaseError(e);
        } catch (IllegalArgumentException e) {
            printOperationError(e);
        }
    }

    private static void logout() {
        currentSession = null;
        System.out.println("\nLogged out successfully.");
    }

    private static String readRequiredString(String prompt) {

        while (true) {
            System.out.print(prompt);
            String value = readLine().trim();

            if (!value.isBlank()) {
                return value;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    private static String readOptionalString(String prompt) {

        System.out.print(prompt);
        String value = readLine().trim();

        return value.isBlank() ? null : value;
    }

    private static int readPositiveInt(String prompt) {

        while (true) {
            System.out.print(prompt);

            try {
                int value = Integer.parseInt(readLine().trim());

                if (value > 0) {
                    return value;
                }

            } catch (NumberFormatException ignored) {
            }

            System.out.println("Please enter a valid positive number.");
        }
    }

    private static BigDecimal readBigDecimal(String prompt) {

        while (true) {
            System.out.print(prompt);

            try {
                BigDecimal value =
                        new BigDecimal(readLine().trim());

                if (value.compareTo(BigDecimal.ZERO) >= 0) {
                    return value;
                }

            } catch (NumberFormatException ignored) {
            }

            System.out.println("Please enter a valid non-negative amount.");
        }
    }

    private static LocalDate readOptionalDate(String prompt) {

        while (true) {
            System.out.print(prompt);
            String value = readLine().trim();

            if (value.isBlank()) {
                return null;
            }

            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Please enter a valid date in YYYY-MM-DD format."
                );
            }
        }
    }

    private static <E extends Enum<E>> E readEnum(
            Class<E> enumClass,
            String prompt) {

        while (true) {
            System.out.print(prompt);
            String value = readLine().trim()
                    .toUpperCase(Locale.ROOT);

            try {
                return Enum.valueOf(enumClass, value);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid value. Allowed values: "
                        + java.util.Arrays.toString(enumClass.getEnumConstants()));
            }
        }
    }

    private static void printDatabaseError(SQLException exception) {
        System.out.println("\nDatabase operation failed.");
        System.out.println("Reason: " + exception.getMessage());
    }

    private static void printOperationError(Exception exception) {
        System.out.println("\nOperation failed: " + exception.getMessage());
    }

    private static String readLine() {

        try {
            return scanner.nextLine();
        } catch (NoSuchElementException e) {
            throw new IllegalStateException(
                    "Input stream is closed.",
                    e
            );
        }
    }
}
