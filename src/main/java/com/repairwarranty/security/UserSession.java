
package com.repairwarranty.security;

import com.repairwarranty.model.Customer;
import com.repairwarranty.model.Employee;

public class UserSession {

    private final Customer customer;
    private final Employee employee;

    private UserSession(Customer customer, Employee employee) {
        this.customer = customer;
        this.employee = employee;
    }

    public static UserSession createCustomerSession(Customer customer) {

        if (customer == null) {
            throw new IllegalArgumentException(
                "Customer cannot be null."
            );
        }

        return new UserSession(customer, null);
    }

    public static UserSession createEmployeeSession(Employee employee) {

        if (employee == null) {
            throw new IllegalArgumentException(
                "Employee cannot be null."
            );
        }

        return new UserSession(null, employee);
    }

    public boolean isCustomer() {
        return customer != null;
    }

    public boolean isEmployee() {
        return employee != null;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Employee getEmployee() {
        return employee;
    }

    public int getUserId() {

        if (isCustomer()) {
            return customer.getCustomerId();
        }

        return employee.getEmployeeId();
    }

    public String getUserName() {

        if (isCustomer()) {
            return customer.getFullName();
        }

        return employee.getFullName();
    }

    public String getUserRole() {

        if (isCustomer()) {
            return "CUSTOMER";
        }

        return employee.getRole().name();
    }
}

