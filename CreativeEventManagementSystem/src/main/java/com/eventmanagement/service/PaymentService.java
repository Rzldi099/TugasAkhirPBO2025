package com.eventmanagement.service;

import com.eventmanagement.model.payment.Payment;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class untuk manajemen pembayaran dengan polimorfisme
 */
public class PaymentService {
    private List<Payment> paymentHistory;

    public PaymentService() {
        this.paymentHistory = new ArrayList<>();
    }

    // Method untuk memproses pembayaran (menggunakan interface Payment - polimorfisme)
    public boolean processPayment(Payment payment, double amount) {
        payment.processPayment(amount);
        paymentHistory.add(payment);

        if (payment.isPaymentSuccessful()) {
            System.out.println("✅ Transaksi berhasil ditambahkan ke riwayat.");
            return true;
        } else {
            System.out.println("❌ Transaksi gagal.");
            return false;
        }
    }

    // Method untuk refund pembayaran
    public boolean refundPayment(String transactionId) {
        for (Payment payment : paymentHistory) {
            // Karena kita tidak memiliki getTransactionId() di interface,
            // kita perlu mengecek implementasi spesifik
            if (payment instanceof com.eventmanagement.model.payment.CreditCardpayment) {
                com.eventmanagement.model.payment.CreditCardpayment cc =
                        (com.eventmanagement.model.payment.CreditCardpayment) payment;
                if (cc.getTransactionId().equals(transactionId)) {
                    payment.refundPayment(transactionId);
                    return true;
                }
            } else if (payment instanceof com.eventmanagement.model.payment.EwalletPayment) {
                com.eventmanagement.model.payment.EwalletPayment ew =
                        (com.eventmanagement.model.payment.EwalletPayment) payment;
                if (ew.getTransactionId().equals(transactionId)) {
                    payment.refundPayment(transactionId);
                    return true;
                }
            }
        }
        System.out.println("Transaksi dengan ID " + transactionId + " tidak ditemukan.");
        return false;
    }

    // Method untuk mendapatkan semua riwayat pembayaran
    public List<Payment> getPaymentHistory() {
        return new ArrayList<>(paymentHistory);
    }

    // Method untuk mendapatkan riwayat pembayaran yang berhasil
    public List<Payment> getSuccessfulPayments() {
        List<Payment> successful = new ArrayList<>();
        for (Payment payment : paymentHistory) {
            if (payment.isPaymentSuccessful()) {
                successful.add(payment);
            }
        }
        return successful;
    }

    // Method untuk menghitung total pendapatan
    public double calculateTotalRevenue() {
        double total = 0;
        for (Payment payment : getSuccessfulPayments()) {
            total += payment.getAmount();
        }
        return total;
    }

    // Method untuk mendapatkan statistik pembayaran
    public String getPaymentStatistics() {
        int totalPayments = paymentHistory.size();
        int successfulPayments = getSuccessfulPayments().size();
        int failedPayments = totalPayments - successfulPayments;

        return "Total Transaksi: " + totalPayments + "\nTransaksi Berhasil: " + successfulPayments
                + "\nTransaksi Gagal: " + failedPayments + "\nSuccess Rate: "
                + (totalPayments > 0 ? (successfulPayments * 100.0 / totalPayments) : 0) + "%";
    }
}
