
package com.repairwarranty.service;

import com.repairwarranty.dao.DeviceDAO;
import com.repairwarranty.dao.WarrantyDAO;
import com.repairwarranty.model.Device;
import com.repairwarranty.model.Warranty;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class WarrantyService {

    private final WarrantyDAO warrantyDAO;
    private final DeviceDAO deviceDAO;

    public WarrantyService() {
        this.warrantyDAO = new WarrantyDAO();
        this.deviceDAO = new DeviceDAO();
    }

    // Register a warranty for a device
    public boolean registerWarranty(Warranty warranty)
            throws SQLException {

        if (warranty == null) {
            throw new IllegalArgumentException(
                    "Warranty details cannot be null."
            );
        }

        if (warranty.getDeviceId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid device ID."
            );
        }

        Device device =
                deviceDAO.getDeviceById(warranty.getDeviceId());

        if (device == null) {
            throw new IllegalArgumentException(
                    "Device does not exist."
            );
        }

        if (warrantyDAO.getWarrantyByDeviceId(
                warranty.getDeviceId()) != null) {
            throw new IllegalArgumentException(
                    "A warranty is already registered for this device."
            );
        }

        if (warranty.getWarrantyStart() == null ||
                warranty.getWarrantyEnd() == null) {
            throw new IllegalArgumentException(
                    "Warranty start and end dates are required."
            );
        }

        if (warranty.getWarrantyEnd().isBefore(
                warranty.getWarrantyStart())) {
            throw new IllegalArgumentException(
                    "Warranty end date cannot be before start date."
            );
        }

        if (warranty.getCoverageDetails() == null ||
                warranty.getCoverageDetails().isBlank()) {
            throw new IllegalArgumentException(
                    "Warranty coverage details are required."
            );
        }

        return warrantyDAO.addWarranty(warranty);
    }

    // Retrieve warranty by ID
    public Warranty getWarrantyById(int warrantyId)
            throws SQLException {

        if (warrantyId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid warranty ID."
            );
        }

        return warrantyDAO.getWarrantyById(warrantyId);
    }

    // Retrieve warranty associated with a device
    public Warranty getWarrantyByDeviceId(int deviceId)
            throws SQLException {

        if (deviceId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid device ID."
            );
        }

        return warrantyDAO.getWarrantyByDeviceId(deviceId);
    }

    // Retrieve all warranties
    public List<Warranty> getAllWarranties() throws SQLException {

        return warrantyDAO.getAllWarranties();
    }

    // Check whether a device has an active warranty
    public boolean isWarrantyActive(int deviceId)
            throws SQLException {

        if (deviceId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid device ID."
            );
        }

        return warrantyDAO.hasActiveWarranty(deviceId);
    }

    // Check whether a warranty is currently expired
    public boolean isWarrantyExpired(int deviceId)
            throws SQLException {

        Warranty warranty =
                warrantyDAO.getWarrantyByDeviceId(deviceId);

        if (warranty == null) {
            return false;
        }

        return warranty.getWarrantyEnd().isBefore(LocalDate.now());
    }
}
