package com.eventmanagement.util;

import java.util.Random;

/**
 * Utility class untuk generate QR Code (simulasi)
 */
public class QRGenerator {
    
    // Method untuk generate QR code sederhana (simulasi)
    public static String generateQRCode(String data) {
        // Dalam implementasi nyata, ini akan menggunakan library seperti ZXing
        // Untuk sekarang, kita buat simulasi ASCII art
        
        StringBuilder qr = new StringBuilder();
        qr.append("\n");
        qr.append("┌─────────────────────────────────┐\n");
        qr.append("│         QR CODE TIKET          │\n");
        qr.append("├─────────────────────────────────┤\n");
        qr.append("│                                 │\n");
        qr.append("│  ████████████████████████████  │\n");
        qr.append("│  ██░░░░░░░░░░░░░░░░░░░░░░░░██  │\n");
        qr.append("│  ██░░████░░████░░████░░██████  │\n");
        qr.append("│  ██░░████░░████░░████░░██████  │\n");
        qr.append("│  ██░░░░░░░░░░░░░░░░░░░░░░░░██  │\n");
        qr.append("│  ██░░████░░████░░████░░██████  │\n");
        qr.append("│  ██░░░░░░░░░░░░░░░░░░░░░░░░██  │\n");
        qr.append("│  ████████████████████████████  │\n");
        qr.append("│                                 │\n");
        qr.append("├─────────────────────────────────┤\n");
        qr.append("│ Data: " + data.substring(0, Math.min(20, data.length())) + " ".repeat(20 - Math.min(20, data.length())) + "│\n");
        qr.append("│ Hash: " + generateHash(data) + " │\n");
        qr.append("│ Valid until: 2025-12-31        │\n");
        qr.append("└─────────────────────────────────┘\n");
        
        return qr.toString();
    }
    
    // Method untuk generate hash unik
    private static String generateHash(String data) {
        Random random = new Random(data.hashCode());
        StringBuilder hash = new StringBuilder();
        String chars = "0123456789ABCDEF";
        
        for (int i = 0; i < 8; i++) {
            hash.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        return hash.toString();
    }
    
    // Method untuk validasi QR code
    public static boolean validateQR(String qrData, String expectedData) {
        return qrData.contains(expectedData);
    }
    
    // Method untuk generate QR code untuk event
    public static String generateEventQR(String eventId, String eventName) {
        return generateQRCode("EVENT:" + eventId + ":" + eventName);
    }
    
    // Method untuk generate QR code untuk tiket
    public static String generateTicketQR(String ticketId, String eventId, String participantId) {
        return generateQRCode("TICKET:" + ticketId + ":" + eventId + ":" + participantId);
    }
}