
package com.repairwarranty.service;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.dao.DiagnosisDAO;
import com.repairwarranty.dao.EmployeeDAO;
import com.repairwarranty.dao.RepairRequestDAO;
import com.repairwarranty.dao.RepairUpdateDAO;
import com.repairwarranty.model.Diagnosis;
import com.repairwarranty.model.Employee;
import com.repairwarranty.model.RepairRequest;
import com.repairwarranty.model.RepairUpdate;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class DiagnosisService {

    private final DiagnosisDAO diagnosisDAO;
    private final EmployeeDAO employeeDAO;
    private final RepairRequestDAO repairRequestDAO;
    private final RepairUpdateDAO repairUpdateDAO;

    private final RepairWorkflowService repairWorkflowService =
            new RepairWorkflowService();

    public DiagnosisService() {
        this.diagnosisDAO = new DiagnosisDAO();
        this.employeeDAO = new EmployeeDAO();
        this.repairRequestDAO = new RepairRequestDAO();
        this.repairUpdateDAO = new RepairUpdateDAO();
    }

    // Add diagnosis and automatically update repair status.
    public boolean addDiagnosis(Diagnosis diagnosis)
            throws SQLException {

        if (diagnosis == null) {
            throw new IllegalArgumentException(
                    "Diagnosis cannot be null."
            );
        }

        if (diagnosis.getRepairId() <= 0 ||
                diagnosis.getEmployeeId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid repair or employee ID."
            );
        }

        RepairRequest repair =
                repairRequestDAO.getRepairById(diagnosis.getRepairId());

        if (repair == null) {
            throw new IllegalArgumentException(
                    "Repair request not found."
            );
        }

        Employee employee =
                employeeDAO.getEmployeeById(diagnosis.getEmployeeId());

        if (employee == null) {
            throw new IllegalArgumentException(
                    "Employee not found."
            );
        }

        if (employee.getRole() != Employee.Role.TECHNICIAN &&
                employee.getRole() != Employee.Role.ADMIN) {
            throw new IllegalArgumentException(
                    "Only technicians or administrators can add diagnoses."
            );
        }

        if (repair.getStatus() != RepairRequest.Status.UNDER_INSPECTION) {
            throw new IllegalArgumentException(
                    "Repair must be UNDER_INSPECTION before diagnosis."
            );
        }

        if (diagnosis.getProblemFound() == null ||
                diagnosis.getProblemFound().isBlank()) {
            throw new IllegalArgumentException(
                    "Problem description cannot be empty."
            );
        }

        if (diagnosis.getRecommendedSolution() == null ||
                diagnosis.getRecommendedSolution().isBlank()) {
            throw new IllegalArgumentException(
                    "Recommended solution cannot be empty."
            );
        }

        BigDecimal cost = diagnosis.getEstimatedCost();

        if (cost == null ||
                cost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Estimated cost cannot be negative or null."
            );
        }

        RepairRequest.Status previousStatus = repair.getStatus();
        RepairRequest.Status newStatus =
                RepairRequest.Status.DIAGNOSED;

        repairWorkflowService.validateTransition(
                previousStatus,
                newStatus
        );

        RepairUpdate update = new RepairUpdate();
        update.setRepairId(diagnosis.getRepairId());
        update.setEmployeeId(diagnosis.getEmployeeId());
        update.setPreviousStatus(previousStatus);
        update.setNewStatus(newStatus);
        update.setRemarks("Diagnosis recorded successfully.");

        // All three operations use the same database transaction.
        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                boolean diagnosisSaved =
                        diagnosisDAO.addDiagnosis(connection, diagnosis);

                if (!diagnosisSaved) {
                    throw new SQLException(
                            "Failed to save diagnosis."
                    );
                }

                boolean statusUpdated =
                        repairRequestDAO.updateRepairStatus(
                                connection,
                                diagnosis.getRepairId(),
                                newStatus
                        );

                if (!statusUpdated) {
                    throw new SQLException(
                            "Failed to update repair status."
                    );
                }

                boolean historySaved =
                        repairUpdateDAO.addRepairUpdate(
                                connection,
                                update
                        );

                if (!historySaved) {
                    throw new SQLException(
                            "Failed to save repair history."
                    );
                }

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public Diagnosis getDiagnosisById(int diagnosisId)
            throws SQLException {

        if (diagnosisId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid diagnosis ID."
            );
        }

        return diagnosisDAO.getDiagnosisById(diagnosisId);
    }

    public List<Diagnosis> getDiagnosesByRepairId(int repairId)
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

        return diagnosisDAO.getDiagnosesByRepairId(repairId);
    }
}
