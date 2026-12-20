
package com.repairwarranty.dao;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.RepairRequest;
import com.repairwarranty.model.RepairUpdate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RepairUpdateDAO {

    // Record a repair status update
    public boolean addRepairUpdate(RepairUpdate update)
            throws SQLException {

        try (Connection connection = DBConnection.getConnection()) {
            return addRepairUpdate(connection, update);
        }
    }

    // Record a repair status update using an existing connection
    public boolean addRepairUpdate(
            Connection connection,
            RepairUpdate update) throws SQLException {

        String sql = """
                INSERT INTO repair_updates
                (repair_id, employee_id, previous_status,
                 new_status, remarks)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, update.getRepairId());

            if (update.getEmployeeId() != null) {
                statement.setInt(2, update.getEmployeeId());
            } else {
                statement.setNull(2, java.sql.Types.INTEGER);
            }

            if (update.getPreviousStatus() != null) {
                statement.setString(
                        3, update.getPreviousStatus().name()
                );
            } else {
                statement.setNull(3, java.sql.Types.VARCHAR);
            }

            statement.setString(4, update.getNewStatus().name());
            statement.setString(5, update.getRemarks());

            return statement.executeUpdate() > 0;
        }
    }

    // Retrieve update history for a repair request
    public List<RepairUpdate> getUpdatesByRepairId(int repairId)
            throws SQLException {

        List<RepairUpdate> updates = new ArrayList<>();

        String sql = """
                SELECT * FROM repair_updates
                WHERE repair_id = ?
                ORDER BY updated_at ASC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    updates.add(mapRepairUpdate(result));
                }
            }
        }

        return updates;
    }

    // Retrieve all repair updates
    public List<RepairUpdate> getAllUpdates() throws SQLException {

        List<RepairUpdate> updates = new ArrayList<>();

        String sql = """
                SELECT * FROM repair_updates
                ORDER BY updated_at DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                updates.add(mapRepairUpdate(result));
            }
        }

        return updates;
    }

    // Convert database record into RepairUpdate object
    private RepairUpdate mapRepairUpdate(ResultSet result)
            throws SQLException {

        RepairUpdate update = new RepairUpdate();

        update.setUpdateId(result.getInt("update_id"));
        update.setRepairId(result.getInt("repair_id"));

        int employeeId = result.getInt("employee_id");

        update.setEmployeeId(
                result.wasNull() ? null : employeeId
        );

        String previousStatus = result.getString("previous_status");

        update.setPreviousStatus(
                previousStatus == null
                        ? null
                        : RepairRequest.Status.valueOf(previousStatus)
        );

        update.setNewStatus(
                RepairRequest.Status.valueOf(
                        result.getString("new_status")
                )
        );

        update.setRemarks(result.getString("remarks"));

        if (result.getTimestamp("updated_at") != null) {
            update.setUpdatedAt(
                    result.getTimestamp("updated_at").toLocalDateTime()
            );
        }

        return update;
    }
}
