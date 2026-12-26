package com.repairwarranty.service;

import com.repairwarranty.dao.EmployeeDAO;
import com.repairwarranty.model.Employee;
import com.repairwarranty.security.PasswordUtil;

import java.sql.SQLException;

public class AdminSetupService {

    private final EmployeeDAO employeeDAO;

    public AdminSetupService() {
        this.employeeDAO = new EmployeeDAO();
    }

    public boolean createInitialAdmin(
            String fullName,
            String email,
            String password) throws SQLException {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Admin name cannot be empty."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Admin email cannot be empty."
            );
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        if (!employeeDAO.getAllEmployees().isEmpty()) {
            throw new IllegalStateException(
                    "Initial administrator setup is already completed."
            );
        }

        if (employeeDAO.getEmployeeByEmail(email.trim()) != null) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        Employee admin = new Employee();

        admin.setFullName(fullName.trim());
        admin.setEmail(email.trim());
        admin.setPasswordHash(
                PasswordUtil.hashPassword(password)
        );
        admin.setRole(Employee.Role.ADMIN);
        admin.setActive(true);

        return employeeDAO.addEmployee(admin);
    }
}
