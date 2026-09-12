package com.movieticket.exception;

/**
 * Thrown when payment authorization or gateway verification fails.
 */
public class PaymentFailedException extends MovieBookingException {
    private final String paymentMode;
    private final double amount;

    public PaymentFailedException(String paymentMode, double amount, String reason) {
        super(String.format("Payment of ₹%.2f via %s failed: %s", amount, paymentMode, reason));
        this.paymentMode = paymentMode;
        this.amount = amount;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public double getAmount() {
        return amount;
    }
}
