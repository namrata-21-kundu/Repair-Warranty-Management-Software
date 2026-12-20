
package com.repairwarranty.service;

import com.repairwarranty.dao.EmployeeDAO;
import com.repairwarranty.dao.RepairRequestDAO;
import com.repairwarranty.dao.RepairUpdateDAO;
import com.repairwarranty.model.Employee;
import com.repairwarranty.model.RepairRequest;
import com.repairwarranty.model.RepairUpdate;

import java.sql.SQLException;
import java.util.List;

public class RepairUpdateService {

    private final RepairUpdateDAO repairUpdateDAO;
    private final RepairRequestDAO repairRequestDAO;
    private final EmployeeDAO employeeDAO;

    public RepairUpdateService() {
        this.repairUpdateDAO = new RepairUpdateDAO();
        this.repairRequestDAO = new RepairRequestDAO();
        this.employeeDAO = new EmployeeDAO();
    }

    public boolean addRepairUpdate(RepairUpdate update)
            throws SQLException {

        if (update == null) {
            throw new IllegalArgumentException(
                "Repair update cannot be null."
            );
        }

        if (update.getRepairId() <= 0) {
            throw new IllegalArgumentException(
                "Invalid repair ID."
            );
        }

        RepairRequest repair =
                repairRequestDAO.getRepairById(update.getRepairId());

        if (repair == null) {
            throw new IllegalArgumentException(
                "Repair request not found."
            );
        }

        if (update.getNewStatus() == null) {
            throw new IllegalArgumentException(
                "New repair status cannot be null."
            );
        }

        if (update.getPreviousStatus() != repair.getStatus()) {
            throw new IllegalArgumentException(
                "Previous status does not match the current repair status."
            );
        }

        if (update.getPreviousStatus() == update.getNewStatus()) {
            throw new IllegalArgumentException(
                "New status must be different from previous status."
            );
        }

        if (update.getEmployeeId() != null) {

            if (update.getEmployeeId() <= 0) {
                throw new IllegalArgumentException(
                    "Invalid employee ID."
                );
            }

            Employee employee =
                    employeeDAO.getEmployeeById(update.getEmployeeId());

            if (employee == null) {
                throw new IllegalArgumentException(
                    "Employee not found."
                );
            }
        }

        if (update.getRemarks() == null ||
            update.getRemarks().isBlank()) {
            throw new IllegalArgumentException(
                "Update remarks cannot be empty."
            );
        }

        return repairUpdateDAO.addRepairUpdate(update);
    }

    public List<RepairUpdate> getUpdatesByRepairId(int repairId)
        throws SQLException {

    if (repairId <= 0) {
        throw new IllegalArgumentException(
                "Invalid repair ID."
        );
    }

    RepairRequest repair =
            repairRequestDAO.getRepairById(repairId);

    if (repair == null) {
        throw new IllegalArgumentException(
                "Repair request not found."
        );
    }

    return repairUpdateDAO.getUpdatesByRepairId(repairId);
}

// Retrieve repair history using repair code
public List<RepairUpdate> getUpdatesByRepairCode(String repairCode)
        throws SQLException {

    if (repairCode == null || repairCode.isBlank()) {
        throw new IllegalArgumentException(
                "Repair code is required."
        );
    }

    RepairRequest repair =
            repairRequestDAO.getRepairByCode(
                    repairCode.trim().toUpperCase()
            );

    if (repair == null) {
        throw new IllegalArgumentException(
                "Repair request not found."
        );
    }

    return repairUpdateDAO.getUpdatesByRepairId(
            repair.getRepairId()
    );
}

    public List<RepairUpdate> getAllUpdates()
            throws SQLException {

        return repairUpdateDAO.getAllUpdates();
    }
}
