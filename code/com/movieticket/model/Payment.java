package com.movieticket.model;

import com.movieticket.exception.PaymentFailedException;
import com.movieticket.interfaces.Payable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Abstract base class for all payment processing mechanisms.
 * Demonstrates Abstraction, Encapsulation, and Polymorphism.
 */
public abstract class Payment implements Payable {
    private String paymentId;
    private double amount;
    private String paymentDate;
    private boolean isSuccessful;
    private String transactionReference;

    public Payment(String paymentId, double amount) {
        this.paymentId = paymentId;
        this.amount = amount;
        this.paymentDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        this.isSuccessful = false;
        this.transactionReference = "TXN-" + System.currentTimeMillis();
    }

    // Abstract method to be overridden polymorphically by specific gateways
    @Override
    public abstract boolean processPayment(double amount) throws PaymentFailedException;

    public abstract String getPaymentMethodName();

    @Override
    public String getPaymentReceipt() {
        return String.format("Receipt [ID: %s | Mode: %s | Amount: Rs.%.2f | Date: %s | Status: %s | Ref: %s]",
                paymentId, getPaymentMethodName(), amount, paymentDate,
                (isSuccessful ? "SUCCESS" : "FAILED"), transactionReference);
    }

    public String getPaymentId() {
        return paymentId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public boolean isSuccessful() {
        return isSuccessful;
    }

    public void setSuccessful(boolean successful) {
        isSuccessful = successful;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }
}
