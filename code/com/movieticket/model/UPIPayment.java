package com.movieticket.model;

import com.movieticket.exception.PaymentFailedException;

/**
 * Unified Payments Interface (UPI) processor.
 * Demonstrates Inheritance and Runtime Polymorphism.
 */
public class UPIPayment extends Payment {
    private String upiId; // e.g. "pranshul@oksbi" or "rahul@paytm"

    public UPIPayment(String paymentId, double amount, String upiId) {
        super(paymentId, amount);
        this.upiId = upiId;
    }

    @Override
    public boolean processPayment(double amount) throws PaymentFailedException {
        if (upiId == null || !upiId.contains("@") || upiId.trim().length() < 4) {
            setSuccessful(false);
            throw new PaymentFailedException("UPI", amount, "Invalid UPI Virtual Payment Address (VPA) format. Expected username@bank.");
        }

        // Mock UPI Gateway API ping
        setSuccessful(true);
        setTransactionReference("UPI-REF-" + System.currentTimeMillis() % 10000000);
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "UPI (" + upiId + ")";
    }

    public String getUpiId() {
        return upiId;
    }
}
