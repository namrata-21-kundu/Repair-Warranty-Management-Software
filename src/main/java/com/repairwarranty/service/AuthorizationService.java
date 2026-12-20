
package com.repairwarranty.service;

import com.repairwarranty.exception.AuthorizationException;
import com.repairwarranty.model.Employee;
import com.repairwarranty.security.UserSession;

public class AuthorizationService {

    public void requireLogin(UserSession session) {

        if (session == null) {
            throw new AuthorizationException(
                "Please log in to access this feature."
            );
        }
    }

    public void requireCustomer(UserSession session) {

        requireLogin(session);

        if (!session.isCustomer()) {
            throw new AuthorizationException(
                "This operation is available only to customers."
            );
        }
    }

    public void requireEmployee(UserSession session) {

        requireLogin(session);

        if (!session.isEmployee()) {
            throw new AuthorizationException(
                "This operation is available only to employees."
            );
        }
    }

    public void requireAdmin(UserSession session) {

        requireEmployee(session);

        if (session.getEmployee().getRole() != Employee.Role.ADMIN) {
            throw new AuthorizationException(
                "Administrator access required."
            );
        }
    }

    public void requireTechnician(UserSession session) {

        requireEmployee(session);

        Employee.Role role = session.getEmployee().getRole();

        if (role != Employee.Role.TECHNICIAN &&
            role != Employee.Role.ADMIN) {

            throw new AuthorizationException(
                "Technician access required."
            );
        }
    }

    public void requireEmployeeOrAdmin(UserSession session) {

        requireEmployee(session);

        Employee.Role role = session.getEmployee().getRole();

        if (role != Employee.Role.EMPLOYEE &&
            role != Employee.Role.ADMIN) {

            throw new AuthorizationException(
                "Employee or administrator access required."
            );
        }
    }
}
