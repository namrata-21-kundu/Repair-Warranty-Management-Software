
package com.repairwarranty.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RepairRequest {

    public enum Status {
        REQUESTED,
        UNDER_INSPECTION,
        DIAGNOSED,
        AWAITING_APPROVAL,
        APPROVED,
        REJECTED,
        UNDER_REPAIR,
        COMPLETED,
        READY_FOR_PICKUP,
        CLOSED,
        CANCELLED
    }

    private int repairId;
    private String repairCode;
    private int customerId;
    private int deviceId;
    private String issueDescription;
    private Status status;
    private BigDecimal estimatedCost;
    private BigDecimal finalCost;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RepairRequest() {
    }

    public RepairRequest(String repairCode, int customerId,
                         int deviceId, String issueDescription) {
        this.repairCode = repairCode;
        this.customerId = customerId;
        this.deviceId = deviceId;
        this.issueDescription = issueDescription;
        this.status = Status.REQUESTED;
        this.estimatedCost = BigDecimal.ZERO;
        this.finalCost = BigDecimal.ZERO;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public String getRepairCode() {
        return repairCode;
    }

    public void setRepairCode(String repairCode) {
        this.repairCode = repairCode;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(int deviceId) {
        this.deviceId = deviceId;
    }

    public String getIssueDescription() {
        return issueDescription;
    }

    public void setIssueDescription(String issueDescription) {
        this.issueDescription = issueDescription;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public BigDecimal getFinalCost() {
        return finalCost;
    }

    public void setFinalCost(BigDecimal finalCost) {
        this.finalCost = finalCost;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
