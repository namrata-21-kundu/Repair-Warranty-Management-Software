
package com.repairwarranty.service;

import com.repairwarranty.dao.EmployeeDAO;
import com.repairwarranty.model.Employee;
import com.repairwarranty.security.PasswordUtil;
import com.repairwarranty.security.UserSession;

import java.sql.SQLException;
import java.util.List;

public class EmployeeService {

    private final EmployeeDAO employeeDAO;

    public EmployeeService() {
        this.employeeDAO = new EmployeeDAO();
    }

    // Register a new employee
    public boolean registerEmployee(
            Employee employee,
            String password,
            UserSession session) throws SQLException {

        AuthorizationService authorizationService =
                new AuthorizationService();

        authorizationService.requireAdmin(session);

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Employee details cannot be null."
            );
        }

        if (employee.getFullName() == null ||
                employee.getFullName().isBlank()) {
            throw new IllegalArgumentException(
                    "Employee name cannot be empty."
            );
        }

        if (employee.getEmail() == null ||
                !employee.getEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Invalid email address."
            );
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        if (employee.getRole() == null) {
            throw new IllegalArgumentException(
                    "Employee role must be specified."
            );
        }

        if (employeeDAO.getEmployeeByEmail(
                employee.getEmail().trim()) != null) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        employee.setPasswordHash(
                PasswordUtil.hashPassword(password)
        );

        return employeeDAO.addEmployee(employee);
    }

    // Retrieve employee by ID
    public Employee getEmployeeById(int employeeId)
            throws SQLException {

        if (employeeId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid employee ID."
            );
        }

        return employeeDAO.getEmployeeById(employeeId);
    }

    // Retrieve all employees
    public List<Employee> getAllEmployees() throws SQLException {
        return employeeDAO.getAllEmployees();
    }

    // Update employee information
    public boolean updateEmployee(
            Employee employee,
            UserSession session) throws SQLException {

        AuthorizationService authorizationService =
                new AuthorizationService();

        authorizationService.requireAdmin(session);

        if (employee == null || employee.getEmployeeId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid employee details."
            );
        }

        if (employee.getFullName() == null ||
                employee.getFullName().isBlank()) {
            throw new IllegalArgumentException(
                    "Employee name is required."
            );
        }

        if (employee.getEmail() == null ||
                !employee.getEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Invalid employee email."
            );
        }

        if (employee.getRole() == null) {
            throw new IllegalArgumentException(
                    "Employee role is required."
            );
        }

        return employeeDAO.updateEmployee(employee);
    }

    // Deactivate an employee
    public boolean deactivateEmployee(
            int employeeId,
            UserSession session) throws SQLException {

        AuthorizationService authorizationService =
                new AuthorizationService();

        authorizationService.requireAdmin(session);

        if (employeeId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid employee ID."
            );
        }

        Employee employee = employeeDAO.getEmployeeById(employeeId);

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Employee not found."
            );
        }

        if (!employee.isActive()) {
            throw new IllegalArgumentException(
                    "Employee is already inactive."
            );
        }

        return employeeDAO.deactivateEmployee(employeeId);
    }
}
