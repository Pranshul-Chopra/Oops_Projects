package com.movieticket.model;

import com.movieticket.exception.PaymentFailedException;

/**
 * Internet Banking payment processor.
 * Demonstrates Inheritance and Runtime Polymorphism.
 */
public class NetBankingPayment extends Payment {
    private String bankName;
    private String accountNumber;

    public NetBankingPayment(String paymentId, double amount, String bankName, String accountNumber) {
        super(paymentId, amount);
        this.bankName = bankName;
        this.accountNumber = accountNumber;
    }

    @Override
    public boolean processPayment(double amount) throws PaymentFailedException {
        if (bankName == null || bankName.trim().isEmpty()) {
            setSuccessful(false);
            throw new PaymentFailedException("Net Banking", amount, "Bank name cannot be empty.");
        }
        if (accountNumber == null || accountNumber.trim().length() < 6) {
            setSuccessful(false);
            throw new PaymentFailedException("Net Banking", amount, "Invalid account number.");
        }

        setSuccessful(true);
        setTransactionReference("NB-" + bankName.toUpperCase().replace(" ", "") + "-" + Math.abs(accountNumber.hashCode() % 100000));
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Net Banking (" + bankName + ")";
    }

    public String getBankName() {
        return bankName;
    }
}
