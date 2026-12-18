
package com.repairwarranty.dao;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.Warranty;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class WarrantyDAO {

    // Register a warranty
    public boolean addWarranty(Warranty warranty) throws SQLException {

        String sql = """
                INSERT INTO warranties
                (device_id, warranty_start, warranty_end,
                 coverage_details, warranty_provider)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, warranty.getDeviceId());
            statement.setDate(
                    2, java.sql.Date.valueOf(warranty.getWarrantyStart())
            );
            statement.setDate(
                    3, java.sql.Date.valueOf(warranty.getWarrantyEnd())
            );
            statement.setString(4, warranty.getCoverageDetails());
            statement.setString(5, warranty.getWarrantyProvider());

            return statement.executeUpdate() > 0;
        }
    }

    // Find warranty using warranty ID
    public Warranty getWarrantyById(int warrantyId) throws SQLException {

        String sql = "SELECT * FROM warranties WHERE warranty_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, warrantyId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapWarranty(result);
                }
            }
        }

        return null;
    }

    // Find warranty associated with a device
    public Warranty getWarrantyByDeviceId(int deviceId)
            throws SQLException {

        String sql = "SELECT * FROM warranties WHERE device_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, deviceId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapWarranty(result);
                }
            }
        }

        return null;
    }

    // Retrieve all warranties
    public List<Warranty> getAllWarranties() throws SQLException {

        List<Warranty> warranties = new ArrayList<>();

        String sql = "SELECT * FROM warranties";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                warranties.add(mapWarranty(result));
            }
        }

        return warranties;
    }

    // Update warranty information
    public boolean updateWarranty(Warranty warranty) throws SQLException {

        String sql = """
                UPDATE warranties
                SET warranty_start = ?, warranty_end = ?,
                    coverage_details = ?, warranty_provider = ?
                WHERE warranty_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(
                    1, java.sql.Date.valueOf(warranty.getWarrantyStart())
            );
            statement.setDate(
                    2, java.sql.Date.valueOf(warranty.getWarrantyEnd())
            );
            statement.setString(3, warranty.getCoverageDetails());
            statement.setString(4, warranty.getWarrantyProvider());
            statement.setInt(5, warranty.getWarrantyId());

            return statement.executeUpdate() > 0;
        }
    }

    // Check whether a device has an active warranty
    public boolean hasActiveWarranty(int deviceId) throws SQLException {

        Warranty warranty = getWarrantyByDeviceId(deviceId);

        return warranty != null && warranty.isActive();
    }

    // Convert database record into Warranty object
    private Warranty mapWarranty(ResultSet result) throws SQLException {

        Warranty warranty = new Warranty();

        warranty.setWarrantyId(result.getInt("warranty_id"));
        warranty.setDeviceId(result.getInt("device_id"));

        warranty.setWarrantyStart(
                result.getDate("warranty_start").toLocalDate()
        );

        warranty.setWarrantyEnd(
                result.getDate("warranty_end").toLocalDate()
        );

        warranty.setCoverageDetails(
                result.getString("coverage_details")
        );

        warranty.setWarrantyProvider(
                result.getString("warranty_provider")
        );

        if (result.getTimestamp("created_at") != null) {
            warranty.setCreatedAt(
                    result.getTimestamp("created_at").toLocalDateTime()
            );
        }

        return warranty;
    }
}
