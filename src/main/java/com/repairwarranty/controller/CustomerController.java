
package com.repairwarranty.controller;

import com.repairwarranty.model.RepairRequest;
import com.repairwarranty.service.RepairRequestService;

import java.sql.SQLException;

import com.repairwarranty.service.RepairUpdateService;

public class CustomerController {

    private final RepairRequestService repairRequestService;

    public CustomerController() {
        this.repairRequestService = new RepairRequestService();
    }

    private final RepairUpdateService repairUpdateService =
        new RepairUpdateService();

    // Track repair using repair code
    public void trackRepair(String repairCode)
            throws SQLException {

        if (repairCode == null || repairCode.isBlank()) {
            System.out.println("Please enter a valid repair code.");
            return;
        }

        RepairRequest repair =
                repairRequestService.trackRepair(repairCode);

        if (repair == null) {
            System.out.println("No repair request found.");
            return;
        }

        System.out.println("\n========== REPAIR TRACKING ==========");

        System.out.println("Repair Code: "
                + repair.getRepairCode());

        System.out.println("Current Status: "
                + repair.getStatus());

        System.out.println("Issue Description: "
                + repair.getIssueDescription());

        System.out.println("Request Created: "
                + repair.getCreatedAt());

        System.out.println("Last Updated: "
                + repair.getUpdatedAt());

        System.out.println("=====================================");
    }

    // View repair progress history
public void viewRepairHistory(String repairCode)
        throws SQLException {

    if (repairCode == null || repairCode.isBlank()) {
        System.out.println("Please enter a valid repair code.");
        return;
    }

    RepairRequest repair =
            repairRequestService.trackRepair(repairCode);

    if (repair == null) {
        System.out.println("No repair request found.");
        return;
    }

    var updates = repairUpdateService.getUpdatesByRepairId(
            repair.getRepairId()
    );

    if (updates.isEmpty()) {
        System.out.println("No repair history available yet.");
        return;
    }

    System.out.println("\n========== REPAIR PROGRESS HISTORY ==========");

    for (var update : updates) {

        System.out.println("\nPrevious Status: "
                + (update.getPreviousStatus() == null
                ? "N/A"
                : update.getPreviousStatus()));

        System.out.println("Current Stage: "
                + update.getNewStatus());

        System.out.println("Remarks: "
                + update.getRemarks());

        System.out.println("Updated At: "
                + update.getUpdatedAt());

        System.out.println("---------------------------------------------");
    }
}
}
