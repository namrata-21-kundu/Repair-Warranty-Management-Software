
package com.repairwarranty.service;

import com.repairwarranty.dao.CustomerDAO;
import com.repairwarranty.model.Customer;

import java.sql.SQLException;
import java.util.List;

public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    // Register a new customer
    public boolean registerCustomer(Customer customer)
            throws SQLException {

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer details cannot be null."
            );
        }

        if (customer.getFullName() == null ||
                customer.getFullName().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }

        if (customer.getEmail() == null ||
                !customer.getEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Please enter a valid email address."
            );
        }

        if (customer.getPhone() == null ||
                !customer.getPhone().matches("\\d{10}")) {
            throw new IllegalArgumentException(
                    "Phone number must contain exactly 10 digits."
            );
        }

        if (customer.getPasswordHash() == null ||
                customer.getPasswordHash().isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        Customer existingCustomer =
                customerDAO.getCustomerByEmail(customer.getEmail());

        if (existingCustomer != null) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        return customerDAO.addCustomer(customer);
    }

    // Retrieve customer by ID
    public Customer getCustomerById(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        return customerDAO.getCustomerById(customerId);
    }

    // Retrieve all customers
    public List<Customer> getAllCustomers() throws SQLException {

        return customerDAO.getAllCustomers();
    }

    // Update customer information
    public boolean updateCustomer(Customer customer)
            throws SQLException {

        if (customer == null || customer.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer details."
            );
        }

        if (customer.getFullName() == null ||
                customer.getFullName().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }

        if (customer.getEmail() == null ||
                !customer.getEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Invalid email address."
            );
        }

        if (customer.getPhone() == null ||
                !customer.getPhone().matches("\\d{10}")) {
            throw new IllegalArgumentException(
                    "Invalid phone number."
            );
        }

        return customerDAO.updateCustomer(customer);
    }
}
