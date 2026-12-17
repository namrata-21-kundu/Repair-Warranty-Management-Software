
package com.repairwarranty.model;

import java.time.LocalDateTime;

public class RepairUpdate {

    private int updateId;
    private int repairId;
    private Integer employeeId;
    private RepairRequest.Status previousStatus;
    private RepairRequest.Status newStatus;
    private String remarks;
    private LocalDateTime updatedAt;

    public RepairUpdate() {
    }

    public RepairUpdate(int repairId, Integer employeeId,
                        RepairRequest.Status previousStatus,
                        RepairRequest.Status newStatus,
                        String remarks) {
        this.repairId = repairId;
        this.employeeId = employeeId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.remarks = remarks;
    }

    public int getUpdateId() {
        return updateId;
    }

    public void setUpdateId(int updateId) {
        this.updateId = updateId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public Integer getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Integer employeeId) {
        this.employeeId = employeeId;
    }

    public RepairRequest.Status getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(RepairRequest.Status previousStatus) {
        this.previousStatus = previousStatus;
    }

    public RepairRequest.Status getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(RepairRequest.Status newStatus) {
        this.newStatus = newStatus;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
