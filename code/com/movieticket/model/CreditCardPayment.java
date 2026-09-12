package com.movieticket.model;

import com.movieticket.exception.PaymentFailedException;

/**
 * Credit / Debit Card Payment processor.
 * Demonstrates Inheritance and Runtime Polymorphism.
 */
public class CreditCardPayment extends Payment {
    private String cardNumber;
    private String cardHolder;
    private String expiryDate; // MM/YY
    private String cvv;

    public CreditCardPayment(String paymentId, double amount, String cardNumber, String cardHolder, String expiryDate, String cvv) {
        super(paymentId, amount);
        this.cardNumber = cardNumber;
        this.cardHolder = cardHolder;
        this.expiryDate = expiryDate;
        this.cvv = cvv;
    }

    @Override
    public boolean processPayment(double amount) throws PaymentFailedException {
        if (cardNumber == null || cardNumber.replaceAll("\\s", "").length() < 12) {
            setSuccessful(false);
            throw new PaymentFailedException("Credit/Debit Card", amount, "Invalid card number provided (must be at least 12-16 digits).");
        }
        if (cvv == null || cvv.length() < 3) {
            setSuccessful(false);
            throw new PaymentFailedException("Credit/Debit Card", amount, "Invalid CVV (must be 3 digits).");
        }

        // Mock gateway authorization
        setSuccessful(true);
        setTransactionReference("CARD-AUTH-" + Math.abs(cardNumber.hashCode() % 1000000));
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Credit/Debit Card (" + getMaskedCardNumber() + ")";
    }

    public String getMaskedCardNumber() {
        String clean = cardNumber.replaceAll("\\s", "");
        if (clean.length() <= 4) return clean;
        return "****-****-****-" + clean.substring(clean.length() - 4);
    }
}
