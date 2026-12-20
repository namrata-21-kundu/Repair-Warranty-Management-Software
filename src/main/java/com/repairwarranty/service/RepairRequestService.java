
package com.repairwarranty.service;

import com.repairwarranty.dao.CustomerDAO;
import com.repairwarranty.dao.DeviceDAO;
import com.repairwarranty.dao.RepairRequestDAO;
import com.repairwarranty.model.Customer;
import com.repairwarranty.model.Device;
import com.repairwarranty.model.RepairRequest;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.dao.RepairUpdateDAO;
import com.repairwarranty.model.RepairUpdate;
import java.sql.Connection;

public class RepairRequestService {

    private final RepairRequestDAO repairRequestDAO;
    private final CustomerDAO customerDAO;
    private final DeviceDAO deviceDAO;
    private final RepairWorkflowService repairWorkflowService =
        new RepairWorkflowService();
private final RepairUpdateDAO repairUpdateDAO =
        new RepairUpdateDAO();
    public RepairRequestService() {
        this.repairRequestDAO = new RepairRequestDAO();
        this.customerDAO = new CustomerDAO();
        this.deviceDAO = new DeviceDAO();
    }

    // Create a new repair request
    public boolean createRepairRequest(RepairRequest request)
            throws SQLException {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Repair request cannot be null."
            );
        }

        if (request.getCustomerId() <= 0 ||
                request.getDeviceId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer or device ID."
            );
        }

        Customer customer =
                customerDAO.getCustomerById(request.getCustomerId());

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer does not exist."
            );
        }

        Device device =
                deviceDAO.getDeviceById(request.getDeviceId());

        if (device == null) {
            throw new IllegalArgumentException(
                    "Device does not exist."
            );
        }

        if (device.getCustomerId() != request.getCustomerId()) {
            throw new IllegalArgumentException(
                    "This device does not belong to the specified customer."
            );
        }

        if (request.getIssueDescription() == null ||
                request.getIssueDescription().isBlank()) {
            throw new IllegalArgumentException(
                    "Issue description is required."
            );
        }

        request.setStatus(RepairRequest.Status.REQUESTED);
        request.setEstimatedCost(BigDecimal.ZERO);
        request.setFinalCost(BigDecimal.ZERO);

        return repairRequestDAO.addRepairRequest(request);
    }

    // Retrieve repair request by ID
    public RepairRequest getRepairById(int repairId)
            throws SQLException {

        if (repairId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid repair ID."
            );
        }

        return repairRequestDAO.getRepairById(repairId);
    }

    // Track repair using its unique repair code
    public RepairRequest trackRepair(String repairCode)
            throws SQLException {

        if (repairCode == null || repairCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Repair code is required."
            );
        }

        return repairRequestDAO.getRepairByCode(
                repairCode.trim().toUpperCase()
        );
    }

    // Retrieve repairs belonging to a customer
    public List<RepairRequest> getRepairsByCustomerId(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        return repairRequestDAO.getRepairsByCustomerId(customerId);
    }

    // Retrieve all repair requests
    public List<RepairRequest> getAllRepairRequests()
            throws SQLException {

        return repairRequestDAO.getAllRepairRequests();
    }

    // Update repair status
   

public boolean updateRepairStatus(
        int repairId,
        RepairRequest.Status newStatus,
        Integer employeeId,
        String remarks) throws SQLException {

    if (repairId <= 0) {
        throw new IllegalArgumentException("Invalid repair ID.");
    }

    if (newStatus == null) {
        throw new IllegalArgumentException(
                "New repair status cannot be null."
        );
    }

    if (remarks == null || remarks.isBlank()) {
        throw new IllegalArgumentException(
                "Remarks are required for a status update."
        );
    }

    RepairRequest repair =
            repairRequestDAO.getRepairById(repairId);

    if (repair == null) {
        throw new IllegalArgumentException(
                "Repair request not found."
        );
    }

    RepairRequest.Status previousStatus = repair.getStatus();

    repairWorkflowService.validateTransition(
            previousStatus,
            newStatus
    );

    RepairUpdate update = new RepairUpdate();

    update.setRepairId(repairId);
    update.setEmployeeId(employeeId);
    update.setPreviousStatus(previousStatus);
    update.setNewStatus(newStatus);
    update.setRemarks(remarks.trim());

    try (Connection connection = DBConnection.getConnection()) {

        connection.setAutoCommit(false);

        try {
            boolean statusUpdated =
                    repairRequestDAO.updateRepairStatus(
                            connection, repairId, newStatus
                    );

            if (!statusUpdated) {
                throw new SQLException(
                        "Failed to update repair status."
                );
            }

            boolean historySaved =
                    repairUpdateDAO.addRepairUpdate(
                            connection, update
                    );

            if (!historySaved) {
                throw new SQLException(
                        "Failed to save repair update history."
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



    // Update repair costs
    public boolean updateRepairCosts(
            int repairId,
            BigDecimal estimatedCost,
            BigDecimal finalCost)
            throws SQLException {

        if (repairId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid repair ID."
            );
        }

        if (estimatedCost == null || finalCost == null ||
                estimatedCost.compareTo(BigDecimal.ZERO) < 0 ||
                finalCost.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Repair costs cannot be negative or null."
            );
        }

        RepairRequest request =
                repairRequestDAO.getRepairById(repairId);

        if (request == null) {
            throw new IllegalArgumentException(
                    "Repair request does not exist."
            );
        }

        return repairRequestDAO.updateRepairCosts(
                repairId, estimatedCost, finalCost
        );
    }
}
