package com.eventmanagement.model.payment;

import java.util.Date;
import java.text.SimpleDateFormat;

/**
 * Implementasi EWalletPayment untuk interface Payment (polimorfisme)
 */
public class EwalletPayment implements Payment {
    private String walletType;
    private String phoneNumber;
    private String transactionId;
    private double amount;
    private boolean paymentSuccessful;
    private Date paymentDate;
    private String pin; // Simulasi PIN

    public EwalletPayment(String walletType, String phoneNumber) {
        this.walletType = walletType;
        this.phoneNumber = phoneNumber;
        this.paymentSuccessful = false;
        this.paymentDate = new Date();
        this.pin = "123456"; // PIN default untuk simulasi
    }

    // Implementasi method dari interface Payment
    @Override
    public void processPayment(double amount) {
        this.amount = amount;
        this.transactionId = "EW" + System.currentTimeMillis();

        // Simulasi proses pembayaran e-wallet
        System.out.println("Memproses pembayaran " + walletType + "...");
        System.out.println("Mengirim OTP ke " + phoneNumber + "...");
        System.out.println("OTP: 123456 (untuk demo)");

        // Simulasi validasi
        boolean validWallet = walletType != null && (walletType.equalsIgnoreCase("OVO")
                || walletType.equalsIgnoreCase("GOPAY") || walletType.equalsIgnoreCase("DANA"));
        boolean validPhone = phoneNumber != null && phoneNumber.length() >= 10;

        if (validWallet && validPhone && amount > 0) {
            this.paymentSuccessful = true;
            System.out.println("✅ Pembayaran " + walletType + " berhasil!");
        } else {
            this.paymentSuccessful = false;
            System.out.println("❌ Pembayaran " + walletType + " gagal!");
        }
    }

    @Override
    public void refundPayment(String transactionId) {
        if (this.transactionId.equals(transactionId) && paymentSuccessful) {
            System.out.println("Mengembalikan dana sebesar Rp " + amount + " ke " + walletType
                    + " (" + phoneNumber + ")");
            this.paymentSuccessful = false;
        } else {
            System.out.println("Transaksi tidak ditemukan atau belum berhasil dibayar.");
        }
    }

    @Override
    public double getAmount() {
        return this.amount;
    }

    @Override
    public String getReceipt() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
        return "\n=== STRUK PEMBAYARAN E-WALLET ===\n" + "Transaction ID: " + transactionId + "\n"
                + "Wallet Type: " + walletType + "\n" + "Phone Number: " + phoneNumber + "\n"
                + "Amount: Rp " + amount + "\n" + "Status: "
                + (paymentSuccessful ? "SUCCESS" : "FAILED") + "\n" + "Date: "
                + sdf.format(paymentDate) + "\n" + "==================================";
    }

    @Override
    public boolean isPaymentSuccessful() {
        return paymentSuccessful;
    }

    // Method khusus untuk EWalletPayment
    public void topUpWallet(double amount) {
        System.out.println("Top up " + walletType + " sebesar Rp " + amount + " berhasil!");
    }

    public boolean verifyPin(String inputPin) {
        return pin.equals(inputPin);
    }

    // Getter dan Setter
    public String getWalletType() {
        return walletType;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getTransactionId() {
        return transactionId;
    }
}
