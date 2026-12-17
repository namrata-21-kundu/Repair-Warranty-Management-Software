
package com.repairwarranty.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Warranty {

    private int warrantyId;
    private int deviceId;
    private LocalDate warrantyStart;
    private LocalDate warrantyEnd;
    private String coverageDetails;
    private String warrantyProvider;
    private LocalDateTime createdAt;

    public Warranty() {
    }

    public Warranty(int deviceId, LocalDate warrantyStart,
                    LocalDate warrantyEnd, String coverageDetails,
                    String warrantyProvider) {
        this.deviceId = deviceId;
        this.warrantyStart = warrantyStart;
        this.warrantyEnd = warrantyEnd;
        this.coverageDetails = coverageDetails;
        this.warrantyProvider = warrantyProvider;
    }

    public int getWarrantyId() {
        return warrantyId;
    }

    public void setWarrantyId(int warrantyId) {
        this.warrantyId = warrantyId;
    }

    public int getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(int deviceId) {
        this.deviceId = deviceId;
    }

    public LocalDate getWarrantyStart() {
        return warrantyStart;
    }

    public void setWarrantyStart(LocalDate warrantyStart) {
        this.warrantyStart = warrantyStart;
    }

    public LocalDate getWarrantyEnd() {
        return warrantyEnd;
    }

    public void setWarrantyEnd(LocalDate warrantyEnd) {
        this.warrantyEnd = warrantyEnd;
    }

    public String getCoverageDetails() {
        return coverageDetails;
    }

    public void setCoverageDetails(String coverageDetails) {
        this.coverageDetails = coverageDetails;
    }

    public String getWarrantyProvider() {
        return warrantyProvider;
    }

    public void setWarrantyProvider(String warrantyProvider) {
        this.warrantyProvider = warrantyProvider;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isActive() {
        LocalDate today = LocalDate.now();

        return !today.isBefore(warrantyStart)
                && !today.isAfter(warrantyEnd);
    }
}
