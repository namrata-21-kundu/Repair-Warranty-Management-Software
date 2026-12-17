
package com.repairwarranty.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    public enum PaymentMethod {
        CASH,
        UPI,
        CARD,
        BANK_TRANSFER
    }

    private int paymentId;
    private int repairId;
    private BigDecimal amount;
    private PaymentMethod paymentMethod;
    private String paymentReference;
    private LocalDateTime paymentDate;

    public Payment() {
    }

    public Payment(int repairId, BigDecimal amount,
                   PaymentMethod paymentMethod,
                   String paymentReference) {
        this.repairId = repairId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentReference = paymentReference;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
}
