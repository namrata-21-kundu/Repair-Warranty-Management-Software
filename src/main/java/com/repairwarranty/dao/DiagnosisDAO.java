
package com.repairwarranty.dao;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.Diagnosis;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DiagnosisDAO {

    // Keep this method for any existing code that uses addDiagnosis(diagnosis).
public boolean addDiagnosis(Diagnosis diagnosis) throws SQLException {

    try (Connection connection = DBConnection.getConnection()) {
        return addDiagnosis(connection, diagnosis);
    }
}

// This method uses the caller's connection so it can participate
// in a larger database transaction.
public boolean addDiagnosis(Connection connection, Diagnosis diagnosis)
        throws SQLException {

    String sql = """
            INSERT INTO diagnoses
            (repair_id, employee_id, problem_found,
             recommended_solution, parts_required, estimated_cost)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

    try (PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, diagnosis.getRepairId());
        statement.setInt(2, diagnosis.getEmployeeId());
        statement.setString(3, diagnosis.getProblemFound());
        statement.setString(4, diagnosis.getRecommendedSolution());
        statement.setString(5, diagnosis.getPartsRequired());
        statement.setBigDecimal(6, diagnosis.getEstimatedCost());

        return statement.executeUpdate() > 0;
    }
}

    // Find diagnosis using its ID
    public Diagnosis getDiagnosisById(int diagnosisId)
            throws SQLException {

        String sql = """
                SELECT * FROM diagnoses
                WHERE diagnosis_id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, diagnosisId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapDiagnosis(result);
                }
            }
        }

        return null;
    }

    // Retrieve diagnosis associated with a repair request
    public List<Diagnosis> getDiagnosesByRepairId(int repairId)
            throws SQLException {

        List<Diagnosis> diagnoses = new ArrayList<>();

        String sql = """
                SELECT * FROM diagnoses
                WHERE repair_id = ?
                ORDER BY diagnosed_at DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    diagnoses.add(mapDiagnosis(result));
                }
            }
        }

        return diagnoses;
    }

    // Retrieve all diagnoses
    public List<Diagnosis> getAllDiagnoses() throws SQLException {

        List<Diagnosis> diagnoses = new ArrayList<>();

        String sql = "SELECT * FROM diagnoses";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                diagnoses.add(mapDiagnosis(result));
            }
        }

        return diagnoses;
    }

    // Convert database record into Diagnosis object
    private Diagnosis mapDiagnosis(ResultSet result)
            throws SQLException {

        Diagnosis diagnosis = new Diagnosis();

        diagnosis.setDiagnosisId(result.getInt("diagnosis_id"));
        diagnosis.setRepairId(result.getInt("repair_id"));
        diagnosis.setEmployeeId(result.getInt("employee_id"));

        diagnosis.setProblemFound(
                result.getString("problem_found")
        );

        diagnosis.setRecommendedSolution(
                result.getString("recommended_solution")
        );

        diagnosis.setPartsRequired(
                result.getString("parts_required")
        );

        diagnosis.setEstimatedCost(
                result.getBigDecimal("estimated_cost")
        );

        if (result.getTimestamp("diagnosed_at") != null) {
            diagnosis.setDiagnosedAt(
                    result.getTimestamp("diagnosed_at").toLocalDateTime()
            );
        }

        return diagnosis;
    }
}
