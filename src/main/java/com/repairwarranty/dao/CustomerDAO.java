
package com.repairwarranty.dao;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    // Register a new customer
    public boolean addCustomer(Customer customer) throws SQLException {

        String sql = """
                INSERT INTO customers
                (full_name, email, phone, password_hash, address)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getPasswordHash());
            statement.setString(5, customer.getAddress());

            return statement.executeUpdate() > 0;
        }
    }

    // Find customer using customer ID
    public Customer getCustomerById(int customerId) throws SQLException {

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapCustomer(result);
                }
            }
        }

        return null;
    }

    // Find customer using email
    public Customer getCustomerByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM customers WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapCustomer(result);
                }
            }
        }

        return null;
    }

    // Retrieve all customers
    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = "SELECT * FROM customers";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                customers.add(mapCustomer(result));
            }
        }

        return customers;
    }

    // Update customer details
    public boolean updateCustomer(Customer customer) throws SQLException {

        String sql = """
                UPDATE customers
                SET full_name = ?, email = ?, phone = ?, address = ?
                WHERE customer_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, customer.getFullName());
            statement.setString(2, customer.getEmail());
            statement.setString(3, customer.getPhone());
            statement.setString(4, customer.getAddress());
            statement.setInt(5, customer.getCustomerId());

            return statement.executeUpdate() > 0;
        }
    }

    // Delete customer
    public boolean deleteCustomer(int customerId) throws SQLException {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert database record into Customer object
    private Customer mapCustomer(ResultSet result) throws SQLException {

        Customer customer = new Customer();

        customer.setCustomerId(result.getInt("customer_id"));
        customer.setFullName(result.getString("full_name"));
        customer.setEmail(result.getString("email"));
        customer.setPhone(result.getString("phone"));
        customer.setPasswordHash(result.getString("password_hash"));
        customer.setAddress(result.getString("address"));

        if (result.getTimestamp("created_at") != null) {
            customer.setCreatedAt(
                    result.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return customer;
    }
}
