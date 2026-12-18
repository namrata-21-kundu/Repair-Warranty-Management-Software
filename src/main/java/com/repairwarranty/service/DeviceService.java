
package com.repairwarranty.service;

import com.repairwarranty.dao.CustomerDAO;
import com.repairwarranty.dao.DeviceDAO;
import com.repairwarranty.model.Customer;
import com.repairwarranty.model.Device;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DeviceService {

    private final DeviceDAO deviceDAO;
    private final CustomerDAO customerDAO;

    public DeviceService() {
        this.deviceDAO = new DeviceDAO();
        this.customerDAO = new CustomerDAO();
    }

    // Register a device for an existing customer
    public boolean registerDevice(Device device)
            throws SQLException {

        if (device == null) {
            throw new IllegalArgumentException(
                    "Device details cannot be null."
            );
        }

        if (device.getCustomerId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        Customer customer =
                customerDAO.getCustomerById(device.getCustomerId());

        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer does not exist."
            );
        }

        if (device.getDeviceType() == null ||
                device.getDeviceType().isBlank()) {
            throw new IllegalArgumentException(
                    "Device type is required."
            );
        }

        if (device.getBrand() == null ||
                device.getBrand().isBlank()) {
            throw new IllegalArgumentException(
                    "Device brand is required."
            );
        }

        if (device.getModel() == null ||
                device.getModel().isBlank()) {
            throw new IllegalArgumentException(
                    "Device model is required."
            );
        }

        if (device.getPurchaseDate() != null &&
                device.getPurchaseDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Purchase date cannot be in the future."
            );
        }

        return deviceDAO.addDevice(device);
    }

    // Retrieve device by ID
    public Device getDeviceById(int deviceId)
            throws SQLException {

        if (deviceId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid device ID."
            );
        }

        return deviceDAO.getDeviceById(deviceId);
    }

    // Retrieve devices belonging to a customer
    public List<Device> getDevicesByCustomerId(int customerId)
            throws SQLException {

        if (customerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        return deviceDAO.getDevicesByCustomerId(customerId);
    }

    // Retrieve all registered devices
    public List<Device> getAllDevices() throws SQLException {

        return deviceDAO.getAllDevices();
    }

    // Update device information
    public boolean updateDevice(Device device)
            throws SQLException {

        if (device == null || device.getDeviceId() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid device details."
            );
        }

        if (device.getDeviceType() == null ||
                device.getDeviceType().isBlank()) {
            throw new IllegalArgumentException(
                    "Device type is required."
            );
        }

        if (device.getBrand() == null ||
                device.getBrand().isBlank()) {
            throw new IllegalArgumentException(
                    "Device brand is required."
            );
        }

        if (device.getModel() == null ||
                device.getModel().isBlank()) {
            throw new IllegalArgumentException(
                    "Device model is required."
            );
        }

        if (device.getPurchaseDate() != null &&
                device.getPurchaseDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Purchase date cannot be in the future."
            );
        }

        return deviceDAO.updateDevice(device);
    }
}
