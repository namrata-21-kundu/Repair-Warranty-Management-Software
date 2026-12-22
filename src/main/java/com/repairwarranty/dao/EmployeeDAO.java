
package com.repairwarranty.dao;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    // Add a new employee
    public boolean addEmployee(Employee employee) throws SQLException {

        String sql = """
                INSERT INTO employees
                (full_name, email, password_hash, role)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, employee.getFullName());
            statement.setString(2, employee.getEmail());
            statement.setString(3, employee.getPasswordHash());
            statement.setString(4, employee.getRole().name());

            return statement.executeUpdate() > 0;
        }
    }

    // Find employee using ID
    public Employee getEmployeeById(int employeeId) throws SQLException {

        String sql = "SELECT * FROM employees WHERE employee_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, employeeId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapEmployee(result);
                }
            }
        }

        return null;
    }

    // Find employee using email
    public Employee getEmployeeByEmail(String email) throws SQLException {

        String sql = "SELECT * FROM employees WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapEmployee(result);
                }
            }
        }

        return null;
    }

    // Retrieve all employees
    public List<Employee> getAllEmployees() throws SQLException {

        List<Employee> employees = new ArrayList<>();

        String sql = "SELECT * FROM employees";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                employees.add(mapEmployee(result));
            }
        }

        return employees;
    }

    // Update employee details
    public boolean updateEmployee(Employee employee) throws SQLException {

        String sql = """
                UPDATE employees
                SET full_name = ?, email = ?, role = ?
                WHERE employee_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, employee.getFullName());
            statement.setString(2, employee.getEmail());
            statement.setString(3, employee.getRole().name());
            statement.setInt(4, employee.getEmployeeId());

            return statement.executeUpdate() > 0;
        }
    }

    // Deactivate an employee
    public boolean deactivateEmployee(int employeeId) throws SQLException {

        String sql = """
                UPDATE employees
                SET is_active = FALSE
                WHERE employee_id = ? AND is_active = TRUE
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, employeeId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert database record into Employee object
    private Employee mapEmployee(ResultSet result) throws SQLException {

        Employee employee = new Employee();

        employee.setEmployeeId(result.getInt("employee_id"));
        employee.setFullName(result.getString("full_name"));
        employee.setEmail(result.getString("email"));
        employee.setPasswordHash(result.getString("password_hash"));

        employee.setRole(
                Employee.Role.valueOf(result.getString("role"))
        );

        employee.setActive(result.getBoolean("is_active"));

        if (result.getTimestamp("created_at") != null) {
            employee.setCreatedAt(
                    result.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return employee;
    }
}
