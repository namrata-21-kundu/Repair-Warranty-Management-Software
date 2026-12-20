
package com.repairwarranty.dao;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.RepairRequest;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RepairRequestDAO {

    // Create a new repair request
    public boolean addRepairRequest(RepairRequest request)
            throws SQLException {

        String sql = """
                INSERT INTO repair_requests
                (repair_code, customer_id, device_id,
                 issue_description, status, estimated_cost, final_cost)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        String repairCode = "SRV-" +
                UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase();

        request.setRepairCode(repairCode);

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, request.getRepairCode());
            statement.setInt(2, request.getCustomerId());
            statement.setInt(3, request.getDeviceId());
            statement.setString(4, request.getIssueDescription());
            statement.setString(5, request.getStatus().name());
            statement.setBigDecimal(6, request.getEstimatedCost());
            statement.setBigDecimal(7, request.getFinalCost());

            return statement.executeUpdate() > 0;
        }
    }

    // Find repair request by ID
    public RepairRequest getRepairById(int repairId)
            throws SQLException {

        String sql = """
                SELECT * FROM repair_requests
                WHERE repair_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapRepairRequest(result);
                }
            }
        }

        return null;
    }

    // Find repair request using its unique repair code
    public RepairRequest getRepairByCode(String repairCode)
            throws SQLException {

        String sql = """
                SELECT * FROM repair_requests
                WHERE repair_code = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, repairCode);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapRepairRequest(result);
                }
            }
        }

        return null;
    }

    // Retrieve all repair requests
    public List<RepairRequest> getAllRepairRequests()
            throws SQLException {

        List<RepairRequest> requests = new ArrayList<>();

        String sql = "SELECT * FROM repair_requests";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                requests.add(mapRepairRequest(result));
            }
        }

        return requests;
    }

    // Retrieve repair requests belonging to a customer
    public List<RepairRequest> getRepairsByCustomerId(int customerId)
            throws SQLException {

        List<RepairRequest> requests = new ArrayList<>();

        String sql = """
                SELECT * FROM repair_requests
                WHERE customer_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    requests.add(mapRepairRequest(result));
                }
            }
        }

        return requests;
    }

    // Update repair status
   
// Update repair status
public boolean updateRepairStatus(
        int repairId,
        RepairRequest.Status status) throws SQLException {

    try (Connection connection = DBConnection.getConnection()) {
        return updateRepairStatus(connection, repairId, status);
    }
}

// Update repair status using an existing connection
public boolean updateRepairStatus(
        Connection connection,
        int repairId,
        RepairRequest.Status status) throws SQLException {

    String sql = """
            UPDATE repair_requests
            SET status = ?
            WHERE repair_id = ?
            """;

    try (PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, status.name());
        statement.setInt(2, repairId);

        return statement.executeUpdate() > 0;
    }
}


    // Update estimated and final repair costs
    public boolean updateRepairCosts(
            int repairId,
            java.math.BigDecimal estimatedCost,
            java.math.BigDecimal finalCost)
            throws SQLException {

        String sql = """
                UPDATE repair_requests
                SET estimated_cost = ?, final_cost = ?
                WHERE repair_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setBigDecimal(1, estimatedCost);
            statement.setBigDecimal(2, finalCost);
            statement.setInt(3, repairId);

            return statement.executeUpdate() > 0;
        }
    }

    // Convert database record into RepairRequest object
    private RepairRequest mapRepairRequest(ResultSet result)
            throws SQLException {

        RepairRequest request = new RepairRequest();

        request.setRepairId(result.getInt("repair_id"));
        request.setRepairCode(result.getString("repair_code"));
        request.setCustomerId(result.getInt("customer_id"));
        request.setDeviceId(result.getInt("device_id"));

        request.setIssueDescription(
                result.getString("issue_description")
        );

        request.setStatus(
                RepairRequest.Status.valueOf(result.getString("status"))
        );

        request.setEstimatedCost(result.getBigDecimal("estimated_cost"));
        request.setFinalCost(result.getBigDecimal("final_cost"));

        if (result.getTimestamp("created_at") != null) {
            request.setCreatedAt(
                    result.getTimestamp("created_at").toLocalDateTime()
            );
        }

        if (result.getTimestamp("updated_at") != null) {
            request.setUpdatedAt(
                    result.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return request;
    }
}
