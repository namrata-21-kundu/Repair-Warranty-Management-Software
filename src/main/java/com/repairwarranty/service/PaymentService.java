
package com.repairwarranty.service;

import com.repairwarranty.dao.PaymentDAO;
import com.repairwarranty.dao.RepairRequestDAO;
import com.repairwarranty.model.Payment;
import com.repairwarranty.model.RepairRequest;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class PaymentService {

    private final PaymentDAO paymentDAO;
    private final RepairRequestDAO repairRequestDAO;

    public PaymentService() {
        this.paymentDAO = new PaymentDAO();
        this.repairRequestDAO = new RepairRequestDAO();
    }

    public boolean addPayment(Payment payment) throws SQLException {

        if (payment == null) {
            throw new IllegalArgumentException(
                "Payment cannot be null."
            );
        }

        if (payment.getRepairId() <= 0) {
            throw new IllegalArgumentException(
                "Invalid repair ID."
            );
        }

        if (payment.getAmount() == null ||
            payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Payment amount must be greater than zero."
            );
        }

        if (payment.getPaymentMethod() == null) {
            throw new IllegalArgumentException(
                "Payment method must be specified."
            );
        }

        RepairRequest repair =
                repairRequestDAO.getRepairById(payment.getRepairId());

        if (repair == null) {
            throw new IllegalArgumentException(
                "Repair request not found."
            );
        }

        BigDecimal finalCost = repair.getFinalCost();

        if (finalCost == null ||
            finalCost.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Final repair cost must be set before accepting payment."
            );
        }

        List<Payment> existingPayments =
                paymentDAO.getPaymentsByRepairId(payment.getRepairId());

        BigDecimal totalPaid = BigDecimal.ZERO;

        for (Payment existingPayment : existingPayments) {
            totalPaid = totalPaid.add(existingPayment.getAmount());
        }

        BigDecimal balance = finalCost.subtract(totalPaid);

        if (payment.getAmount().compareTo(balance) > 0) {
            throw new IllegalArgumentException(
                "Payment exceeds the outstanding balance of "
                + balance + "."
            );
        }

        return paymentDAO.addPayment(payment);
    }

    public Payment getPaymentById(int paymentId)
            throws SQLException {

        if (paymentId <= 0) {
            throw new IllegalArgumentException(
                "Invalid payment ID."
            );
        }

        return paymentDAO.getPaymentById(paymentId);
    }

    public List<Payment> getPaymentsByRepairId(int repairId)
            throws SQLException {

        if (repairId <= 0) {
            throw new IllegalArgumentException(
                "Invalid repair ID."
            );
        }

        RepairRequest repair =
                repairRequestDAO.getRepairById(repairId);

        if (repair == null) {
            throw new IllegalArgumentException(
                "Repair request not found."
            );
        }

        return paymentDAO.getPaymentsByRepairId(repairId);
    }

    public BigDecimal getTotalPaid(int repairId)
            throws SQLException {

        if (repairId <= 0) {
            throw new IllegalArgumentException(
                "Invalid repair ID."
            );
        }

        List<Payment> payments =
                getPaymentsByRepairId(repairId);

        BigDecimal total = BigDecimal.ZERO;

        for (Payment payment : payments) {
            total = total.add(payment.getAmount());
        }

        return total;
    }

    public BigDecimal getOutstandingBalance(int repairId)
            throws SQLException {

        RepairRequest repair =
                repairRequestDAO.getRepairById(repairId);

        if (repair == null) {
            throw new IllegalArgumentException(
                "Repair request not found."
            );
        }

        BigDecimal finalCost = repair.getFinalCost();

        if (finalCost == null) {
            finalCost = BigDecimal.ZERO;
        }

        return finalCost.subtract(getTotalPaid(repairId));
    }
}
