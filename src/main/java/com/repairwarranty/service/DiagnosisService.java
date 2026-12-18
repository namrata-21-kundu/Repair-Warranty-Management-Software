
package com.repairwarranty.service;

import com.repairwarranty.dao.DiagnosisDAO;
import com.repairwarranty.dao.EmployeeDAO;
import com.repairwarranty.dao.RepairRequestDAO;
import com.repairwarranty.model.Diagnosis;
import com.repairwarranty.model.Employee;
import com.repairwarranty.model.RepairRequest;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class DiagnosisService {

    private final DiagnosisDAO diagnosisDAO;
    private final EmployeeDAO employeeDAO;
    private final RepairRequestDAO repairRequestDAO;

    public DiagnosisService() {
        this.diagnosisDAO = new DiagnosisDAO();
        this.employeeDAO = new EmployeeDAO();
        this.repairRequestDAO = new RepairRequestDAO();
    }

    public boolean addDiagnosis(Diagnosis diagnosis) throws SQLException {

        if (diagnosis == null) {
            throw new IllegalArgumentException("Diagnosis cannot be null.");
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
            throw new IllegalArgumentException("Repair request not found.");
        }

        Employee employee =
                employeeDAO.getEmployeeById(diagnosis.getEmployeeId());

        if (employee == null) {
            throw new IllegalArgumentException("Employee not found.");
        }

        if (employee.getRole() != Employee.Role.TECHNICIAN &&
            employee.getRole() != Employee.Role.ADMIN) {
            throw new IllegalArgumentException(
                "Only technicians or administrators can add diagnoses."
            );
        }

        if (repair.getStatus() != RepairRequest.Status.REQUESTED &&
            repair.getStatus() != RepairRequest.Status.UNDER_INSPECTION) {
            throw new IllegalArgumentException(
                "This repair request is not ready for diagnosis."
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

        if (cost == null || cost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "Estimated cost cannot be negative or null."
            );
        }

        return diagnosisDAO.addDiagnosis(diagnosis);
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
            throw new IllegalArgumentException("Invalid repair ID.");
        }

        RepairRequest repair =
                repairRequestDAO.getRepairById(repairId);

        if (repair == null) {
            throw new IllegalArgumentException("Repair request not found.");
        }

        return diagnosisDAO.getDiagnosesByRepairId(repairId);
    }
}
