package com.movieticket.interfaces;

import com.movieticket.exception.PaymentFailedException;

/**
 * Interface defining contract for payment processing.
 * Enables loose coupling and runtime polymorphism across diverse payment gateways.
 */
public interface Payable {
    boolean processPayment(double amount) throws PaymentFailedException;
    String getPaymentReceipt();
}
