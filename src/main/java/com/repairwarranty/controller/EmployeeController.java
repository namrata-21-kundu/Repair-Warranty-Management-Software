package com.repairwarranty.controller;

import com.repairwarranty.service.RepairRequestService;
import com.repairwarranty.service.RepairUpdateService;
import com.repairwarranty.service.DiagnosisService;
import com.repairwarranty.model.Diagnosis;
import com.repairwarranty.model.RepairRequest;

public class EmployeeController {

    private final RepairRequestService repairRequestService;
    private final RepairUpdateService repairUpdateService;
    private final DiagnosisService diagnosisService;

    public EmployeeController() {
        this.repairRequestService = new RepairRequestService();
        this.repairUpdateService = new RepairUpdateService();
        this.diagnosisService = new DiagnosisService();
    }

    // View all repair requests
public void viewAllRepairRequests() throws java.sql.SQLException {

    var repairs = repairRequestService.getAllRepairRequests();

    if (repairs.isEmpty()) {
        System.out.println("No repair requests found.");
        return;
    }

    System.out.println("\n========== ALL REPAIR REQUESTS ==========");

    for (var repair : repairs) {
        System.out.println("\nRepair ID: " + repair.getRepairId());
        System.out.println("Repair Code: " + repair.getRepairCode());
        System.out.println("Customer ID: " + repair.getCustomerId());
        System.out.println("Device ID: " + repair.getDeviceId());
        System.out.println("Issue: " + repair.getIssueDescription());
        System.out.println("Status: " + repair.getStatus());
        System.out.println("-----------------------------------------");
    }
}

// Update repair request status
public void updateRepairStatus(
        int repairId,
        RepairRequest.Status newStatus,
        Integer employeeId,
        String remarks) throws java.sql.SQLException {

    boolean updated = repairRequestService.updateRepairStatus(
            repairId,
            newStatus,
            employeeId,
            remarks
    );

    if (updated) {
        System.out.println("Repair status updated successfully!");
        System.out.println("New Status: " + newStatus);
    } else {
        System.out.println("Unable to update repair status.");
    }
}

// Record repair diagnosis
public void recordDiagnosis(
        int repairId,
        int employeeId,
        String problemFound,
        String recommendedSolution,
        java.math.BigDecimal estimatedCost)
        throws java.sql.SQLException {

    Diagnosis diagnosis = new Diagnosis();

    diagnosis.setRepairId(repairId);
    diagnosis.setEmployeeId(employeeId);
    diagnosis.setProblemFound(problemFound);
    diagnosis.setRecommendedSolution(recommendedSolution);
    diagnosis.setEstimatedCost(estimatedCost);

    boolean saved = diagnosisService.addDiagnosis(diagnosis);

    if (saved) {
        System.out.println("Diagnosis recorded successfully!");
    } else {
        System.out.println("Unable to record diagnosis.");
    }
}

// View repair progress history
public void viewRepairHistory(int repairId)
        throws java.sql.SQLException {

    repairUpdateService.displayRepairHistory(repairId);
}
}