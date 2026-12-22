
package com.repairwarranty.controller;

import com.repairwarranty.model.RepairRequest;
import com.repairwarranty.service.RepairRequestService;

import java.sql.SQLException;

public class CustomerController {

    private final RepairRequestService repairRequestService;

    public CustomerController() {
        this.repairRequestService = new RepairRequestService();
    }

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
}
