package com.repairwarranty.service;

import com.repairwarranty.dao.CustomerDAO;
import com.repairwarranty.dao.EmployeeDAO;
import com.repairwarranty.exception.AuthenticationException;
import com.repairwarranty.model.Customer;
import com.repairwarranty.model.Employee;
import com.repairwarranty.security.PasswordUtil;

import java.sql.SQLException;

public class AuthenticationService {

    private final CustomerDAO customerDAO;
    private final EmployeeDAO employeeDAO;

    public AuthenticationService() {
        this.customerDAO = new CustomerDAO();
        this.employeeDAO = new EmployeeDAO();
    }

    public Customer loginCustomer(String email, String password)
            throws SQLException {

        if (email == null || email.isBlank() ||
                password == null || password.isEmpty()) {

            throw new AuthenticationException(
                    "Email and password are required."
            );
        }

        Customer customer =
                customerDAO.getCustomerByEmail(email.trim());

        if (customer == null ||
                !PasswordUtil.verifyPassword(
                        password, customer.getPasswordHash())) {

            throw new AuthenticationException(
                    "Invalid email or password."
            );
        }

        return customer;
    }

    public Employee loginEmployee(String email, String password)
            throws SQLException {

        if (email == null || email.isBlank() ||
                password == null || password.isEmpty()) {

            throw new AuthenticationException(
                    "Email and password are required."
            );
        }

        Employee employee =
                employeeDAO.getEmployeeByEmail(email.trim());

        if (employee == null ||
                !PasswordUtil.verifyPassword(
                        password, employee.getPasswordHash())) {

            throw new AuthenticationException(
                    "Invalid email or password."
            );
        }

        if (!employee.isActive()) {
            throw new AuthenticationException(
                    "Your employee account has been deactivated. Please contact the administrator."
            );
        }

        return employee;
    }
}
