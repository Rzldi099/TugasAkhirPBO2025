package com.eventmanagement.model.payment;

import java.util.Date;
import java.text.SimpleDateFormat;

/**
 * Implementasi CreditCardPayment untuk interface Payment (polimorfisme)
 */
public class CreditCardpayment implements Payment {
    private String cardNumber;
    private String cardHolder;
    private String expiryDate;
    private String cvv;
    private String transactionId;
    private double amount;
    private boolean paymentSuccessful;
    private Date paymentDate;

    public CreditCardpayment(String cardNumber, String cardHolder, String expiryDate, String cvv) {
        this.cardNumber = maskCardNumber(cardNumber);
        this.cardHolder = cardHolder;
        this.expiryDate = expiryDate;
        this.cvv = cvv;
        this.paymentSuccessful = false;
        this.paymentDate = new Date();
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber.length() > 4) {
            return "****-****-****-" + cardNumber.substring(cardNumber.length() - 4);
        }
        return cardNumber;
    }

    // Implementasi method dari interface Payment
    @Override
    public void processPayment(double amount) {
        this.amount = amount;
        this.transactionId = "CC" + System.currentTimeMillis();

        // Simulasi proses pembayaran
        System.out.println("Memproses pembayaran kartu kredit...");

        // Validasi sederhana
        boolean validCard = cardNumber != null && cardNumber.length() >= 16;
        boolean validExpiry = expiryDate != null && expiryDate.matches("\\d{2}/\\d{2}");
        boolean validCVV = cvv != null && cvv.length() == 3;

        if (validCard && validExpiry && validCVV && amount > 0) {
            this.paymentSuccessful = true;
            System.out.println("✅ Pembayaran kartu kredit berhasil!");
        } else {
            this.paymentSuccessful = false;
            System.out.println("❌ Pembayaran kartu kredit gagal!");
        }
    }

    @Override
    public double getAmount() {
        return this.amount;
    }

    @Override
    public void refundPayment(String transactionId) {
        if (this.transactionId.equals(transactionId) && paymentSuccessful) {
            System.out
                    .println("Mengembalikan dana sebesar Rp " + amount + " ke kartu " + cardNumber);
            this.paymentSuccessful = false;
        } else {
            System.out.println("Transaksi tidak ditemukan atau belum berhasil dibayar.");
        }
    }

    @Override
    public String getReceipt() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return "\n=== STRUK PEMBAYARAN KARTU KREDIT ===\n" + "Transaction ID: " + transactionId
                + "\n" + "Card Holder: " + cardHolder + "\n" + "Card Number: " + cardNumber + "\n"
                + "Amount: Rp " + amount + "\n" + "Status: "
                + (paymentSuccessful ? "SUCCESS" : "FAILED") + "\n" + "Date: "
                + sdf.format(paymentDate) + "\n" + "======================================";
    }

    @Override
    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }

    // Getter dan Setter
    public String getCardNumber() {
        return cardNumber;
    }

    public String getCardHolder() {
        return cardHolder;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public String getTransactionId() {
        return transactionId;
    }
}
