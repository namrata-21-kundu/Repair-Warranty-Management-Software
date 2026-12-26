package com.repairwarranty.controller;

import com.repairwarranty.service.EmployeeService;
import com.repairwarranty.service.CustomerService;
import com.repairwarranty.service.RepairRequestService;
import com.repairwarranty.service.WarrantyService;

import java.sql.SQLException;

import com.repairwarranty.dao.PaymentDAO;
import com.repairwarranty.model.Customer;
import com.repairwarranty.model.Employee;
import com.repairwarranty.security.UserSession;

public class AdminController {

    private final EmployeeService employeeService;
    private final CustomerService customerService;
    private final RepairRequestService repairRequestService;
    private final WarrantyService warrantyService;
    private final PaymentDAO paymentDAO;

    public AdminController() {
        this.employeeService = new EmployeeService();
        this.customerService = new CustomerService();
        this.repairRequestService = new RepairRequestService();
        this.warrantyService = new WarrantyService();
        this.paymentDAO = new PaymentDAO();
    }

    // Register a new employee
public void registerEmployee(
        Employee employee,
        String password,
        UserSession session) throws java.sql.SQLException {

    boolean registered = employeeService.registerEmployee(
            employee,
            password,
            session
    );

    if (registered) {
        System.out.println("Employee registered successfully!");
    } else {
        System.out.println("Unable to register employee.");
    }
}

// View all registered employees
public void viewAllEmployees() throws java.sql.SQLException {

    var employees = employeeService.getAllEmployees();

    if (employees.isEmpty()) {
        System.out.println("No employees found.");
        return;
    }

    System.out.println("\n========== EMPLOYEE DIRECTORY ==========");

    for (var employee : employees) {
        System.out.println("\nEmployee ID: " + employee.getEmployeeId());
        System.out.println("Name: " + employee.getFullName());
        System.out.println("Email: " + employee.getEmail());
        System.out.println("Role: " + employee.getRole());
        System.out.println("Status: "
                + (employee.isActive() ? "ACTIVE" : "INACTIVE"));
        System.out.println("----------------------------------------");
    }
}

// View all registered customers
public void viewAllCustomers() throws java.sql.SQLException {

    var customers = customerService.getAllCustomers();

    if (customers.isEmpty()) {
        System.out.println("No customers found.");
        return;
    }

    System.out.println("\n========== CUSTOMER DIRECTORY ==========");

    for (var customer : customers) {
        System.out.println("\nCustomer ID: " + customer.getCustomerId());
        System.out.println("Name: " + customer.getFullName());
        System.out.println("Email: " + customer.getEmail());
        System.out.println("Phone: " + customer.getPhone());
        System.out.println("----------------------------------------");
    }
}

// View all repair requests
public void viewAllRepairRequests() throws java.sql.SQLException {

    var repairs = repairRequestService.getAllRepairRequests();

    if (repairs.isEmpty()) {
        System.out.println("No repair requests found.");
        return;
    }

    System.out.println("\n========== REPAIR REQUESTS ==========");

    for (var repair : repairs) {
        System.out.println("\nRepair ID: " + repair.getRepairId());
        System.out.println("Repair Code: " + repair.getRepairCode());
        System.out.println("Customer ID: " + repair.getCustomerId());
        System.out.println("Device ID: " + repair.getDeviceId());
        System.out.println("Issue: " + repair.getIssueDescription());
        System.out.println("Status: " + repair.getStatus());
        System.out.println("-------------------------------------");
    }
}

// View all registered warranties
public void viewAllWarranties() throws java.sql.SQLException {

    var warranties = warrantyService.getAllWarranties();

    if (warranties.isEmpty()) {
        System.out.println("No warranties found.");
        return;
    }

    System.out.println("\n========== WARRANTY RECORDS ==========");

    for (var warranty : warranties) {
        System.out.println("\nWarranty ID: " + warranty.getWarrantyId());
        System.out.println("Device ID: " + warranty.getDeviceId());
        System.out.println("Start Date: " + warranty.getWarrantyStart());
        System.out.println("End Date: " + warranty.getWarrantyEnd());
        System.out.println("Coverage: " + warranty.getCoverageDetails());
        System.out.println("Status: "
                + (warranty.isActive() ? "ACTIVE" : "EXPIRED"));
        System.out.println("--------------------------------------");
    }
}

// View all payment records
public void viewAllPayments() throws java.sql.SQLException {

    var payments = paymentDAO.getAllPayments();

    if (payments.isEmpty()) {
        System.out.println("No payment records found.");
        return;
    }

    System.out.println("\n========== PAYMENT RECORDS ==========");

    for (var payment : payments) {
        System.out.println("\nPayment ID: " + payment.getPaymentId());
        System.out.println("Repair ID: " + payment.getRepairId());
        System.out.println("Amount: ₹" + payment.getAmount());
        System.out.println("Payment Method: " + payment.getPaymentMethod());
        System.out.println("Reference: "
                + (payment.getPaymentReference() == null
                ? "N/A" : payment.getPaymentReference()));
        System.out.println("Payment Date: " + payment.getPaymentDate());
        System.out.println("-------------------------------------");
    }
}

// Update employee information
public void updateEmployee(
        Employee employee,
        UserSession session) throws java.sql.SQLException {

    boolean updated = employeeService.updateEmployee(
            employee,
            session
    );

    if (updated) {
        System.out.println("Employee details updated successfully!");
    } else {
        System.out.println("Unable to update employee details.");
    }
}


// Find customer by ID
public void viewCustomerById(int customerId)
        throws java.sql.SQLException {

    var customer = customerService.getCustomerById(customerId);

    if (customer == null) {
        System.out.println("Customer not found.");
        return;
    }

    System.out.println("\n========== CUSTOMER DETAILS ==========");
    System.out.println("Customer ID: " + customer.getCustomerId());
    System.out.println("Name: " + customer.getFullName());
    System.out.println("Email: " + customer.getEmail());
    System.out.println("Phone: " + customer.getPhone());
    System.out.println("======================================");
}

// Update customer details
public void updateCustomer(Customer customer) throws SQLException {

    boolean updated = customerService.updateCustomer(customer);

    if (updated) {
        System.out.println("Customer details updated successfully.");
    } else {
        System.out.println("Customer update failed.");
    }
}

// Delete customer
public void deleteCustomer(int customerId) throws SQLException {

    boolean deleted = customerService.deleteCustomer(customerId);

    if (deleted) {
        System.out.println("Customer deleted successfully.");
    } else {
        System.out.println("Customer deletion failed.");
    }
}

// Deactivate an employee
public void deactivateEmployee(
        int employeeId,
        UserSession session) throws SQLException {

    boolean deactivated =
            employeeService.deactivateEmployee(employeeId, session);

    if (deactivated) {
        System.out.println("Employee deactivated successfully.");
    } else {
        System.out.println("Employee deactivation failed.");
    }
}
}