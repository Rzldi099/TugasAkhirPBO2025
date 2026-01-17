package com.eventmanagement.model.payment;

/**
 * Interface Payment untuk polimorfisme
 */
public interface Payment {
    void processPayment(double amount);

    void refundPayment(String transactionId);

    String getReceipt();

    boolean isPaymentSuccessful();

    double getAmount();
}
