
package com.repairwarranty.dao;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.Device;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DeviceDAO {

    // Register a new device
    public boolean addDevice(Device device) throws SQLException {

        String sql = """
                INSERT INTO devices
                (customer_id, device_type, brand, model,
                 serial_number, purchase_date)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, device.getCustomerId());
            statement.setString(2, device.getDeviceType());
            statement.setString(3, device.getBrand());
            statement.setString(4, device.getModel());
            statement.setString(5, device.getSerialNumber());

            if (device.getPurchaseDate() != null) {
                statement.setDate(
                        6, java.sql.Date.valueOf(device.getPurchaseDate())
                );
            } else {
                statement.setNull(6, java.sql.Types.DATE);
            }

            return statement.executeUpdate() > 0;
        }
    }

    // Find device using its ID
    public Device getDeviceById(int deviceId) throws SQLException {

        String sql = "SELECT * FROM devices WHERE device_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, deviceId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapDevice(result);
                }
            }
        }

        return null;
    }

    // Retrieve all devices belonging to a customer
    public List<Device> getDevicesByCustomerId(int customerId)
            throws SQLException {

        List<Device> devices = new ArrayList<>();

        String sql = "SELECT * FROM devices WHERE customer_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    devices.add(mapDevice(result));
                }
            }
        }

        return devices;
    }

    // Retrieve all registered devices
    public List<Device> getAllDevices() throws SQLException {

        List<Device> devices = new ArrayList<>();

        String sql = "SELECT * FROM devices";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                devices.add(mapDevice(result));
            }
        }

        return devices;
    }

    // Update device details
    public boolean updateDevice(Device device) throws SQLException {

        String sql = """
                UPDATE devices
                SET device_type = ?, brand = ?, model = ?,
                    serial_number = ?, purchase_date = ?
                WHERE device_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, device.getDeviceType());
            statement.setString(2, device.getBrand());
            statement.setString(3, device.getModel());
            statement.setString(4, device.getSerialNumber());

            if (device.getPurchaseDate() != null) {
                statement.setDate(
                        5, java.sql.Date.valueOf(device.getPurchaseDate())
                );
            } else {
                statement.setNull(5, java.sql.Types.DATE);
            }

            statement.setInt(6, device.getDeviceId());

            return statement.executeUpdate() > 0;
        }
    }

    // Convert database record into Device object
    private Device mapDevice(ResultSet result) throws SQLException {

        Device device = new Device();

        device.setDeviceId(result.getInt("device_id"));
        device.setCustomerId(result.getInt("customer_id"));
        device.setDeviceType(result.getString("device_type"));
        device.setBrand(result.getString("brand"));
        device.setModel(result.getString("model"));
        device.setSerialNumber(result.getString("serial_number"));

        if (result.getDate("purchase_date") != null) {
            device.setPurchaseDate(
                    result.getDate("purchase_date").toLocalDate()
            );
        }

        if (result.getTimestamp("created_at") != null) {
            device.setCreatedAt(
                    result.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return device;
    }
}
