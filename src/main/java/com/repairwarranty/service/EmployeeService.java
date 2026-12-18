
package com.repairwarranty.service;

import com.repairwarranty.dao.EmployeeDAO;
import com.repairwarranty.model.Employee;

import java.sql.SQLException;
import java.util.List;

public class EmployeeService {

    private final EmployeeDAO employeeDAO;

    public EmployeeService() {
        this.employeeDAO = new EmployeeDAO();
    }

    // Register a new employee
    public boolean registerEmployee(Employee employee)
            throws SQLException {

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Employee details cannot be null."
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
                    "Please enter a valid email address."
            );
        }

        if (employee.getPasswordHash() == null ||
                employee.getPasswordHash().isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        if (employee.getRole() == null) {
            throw new IllegalArgumentException(
                    "Employee role is required."
            );
        }

        Employee existingEmployee =
                employeeDAO.getEmployeeByEmail(employee.getEmail());

        if (existingEmployee != null) {
            throw new IllegalArgumentException(
                    "An employee with this email already exists."
            );
        }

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
    public boolean updateEmployee(Employee employee)
            throws SQLException {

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
}
