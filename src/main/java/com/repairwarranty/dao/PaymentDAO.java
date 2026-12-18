
package com.repairwarranty.dao;

import com.repairwarranty.database.DBConnection;
import com.repairwarranty.model.Payment;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PaymentDAO {

    // Record a payment
    public boolean addPayment(Payment payment) throws SQLException {

        String sql = """
                INSERT INTO payments
                (repair_id, amount, payment_method, payment_reference)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, payment.getRepairId());
            statement.setBigDecimal(2, payment.getAmount());
            statement.setString(3, payment.getPaymentMethod().name());
            statement.setString(4, payment.getPaymentReference());

            return statement.executeUpdate() > 0;
        }
    }

    // Find payment using payment ID
    public Payment getPaymentById(int paymentId) throws SQLException {

        String sql = "SELECT * FROM payments WHERE payment_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, paymentId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapPayment(result);
                }
            }
        }

        return null;
    }

    // Retrieve all payments associated with a repair
    public List<Payment> getPaymentsByRepairId(int repairId)
            throws SQLException {

        List<Payment> payments = new ArrayList<>();

        String sql = """
                SELECT * FROM payments
                WHERE repair_id = ?
                ORDER BY payment_date DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, repairId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    payments.add(mapPayment(result));
                }
            }
        }

        return payments;
    }

    // Retrieve all payment records
    public List<Payment> getAllPayments() throws SQLException {

        List<Payment> payments = new ArrayList<>();

        String sql = "SELECT * FROM payments ORDER BY payment_date DESC";

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(sql)) {

            while (result.next()) {
                payments.add(mapPayment(result));
            }
        }

        return payments;
    }

    // Convert database record into Payment object
    private Payment mapPayment(ResultSet result) throws SQLException {

        Payment payment = new Payment();

        payment.setPaymentId(result.getInt("payment_id"));
        payment.setRepairId(result.getInt("repair_id"));
        payment.setAmount(result.getBigDecimal("amount"));

        payment.setPaymentMethod(
                Payment.PaymentMethod.valueOf(
                        result.getString("payment_method")
                )
        );

        payment.setPaymentReference(
                result.getString("payment_reference")
        );

        if (result.getTimestamp("payment_date") != null) {
            payment.setPaymentDate(
                    result.getTimestamp("payment_date").toLocalDateTime()
            );
        }

        return payment;
    }
}
