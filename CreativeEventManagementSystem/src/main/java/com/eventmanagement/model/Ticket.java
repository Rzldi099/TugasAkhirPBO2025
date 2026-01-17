package com.eventmanagement.model;

import java.util.Date;

/**
 * Kelas Ticket dengan enkapsulasi penuh
 */
public class Ticket {
    private String ticketId;
    private String eventId;
    private String participantId;
    private Date purchaseDate;
    private double price;
    private boolean isPaid;
    private boolean isValid;
    
    public Ticket(String ticketId, String eventId, String participantId, Date purchaseDate, double price) {
        this.ticketId = ticketId;
        this.eventId = eventId;
        this.participantId = participantId;
        this.purchaseDate = purchaseDate;
        this.price = price;
        this.isPaid = false;
        this.isValid = true;
    }
    
    // Getter dan Setter
    public String getTicketId() {
        return ticketId;
    }
    
    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }
    
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getParticipantId() {
        return participantId;
    }
    
    public void setParticipantId(String participantId) {
        this.participantId = participantId;
    }
    
    public Date getPurchaseDate() {
        return purchaseDate;
    }
    
    public void setPurchaseDate(Date purchaseDate) {
        this.purchaseDate = purchaseDate;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public boolean isPaid() {
        return isPaid;
    }
    
    public void setPaid(boolean paid) {
        isPaid = paid;
    }
    
    public boolean isValid() {
        return isValid;
    }
    
    public void setValid(boolean valid) {
        isValid = valid;
    }
    
    // Method untuk generate QR code (simulasi)
    public String generateQR() {
        return "QR_CODE_" + ticketId + "_" + eventId + "_" + participantId;
    }
    
    // Method untuk validasi tiket
    public boolean validateTicket() {
        if (!isPaid) {
            System.out.println("Tiket belum dibayar!");
            return false;
        }
        
        Date now = new Date();
        long diff = now.getTime() - purchaseDate.getTime();
        long days = diff / (24 * 60 * 60 * 1000);
        
        // Tiket valid jika dibeli dalam 30 hari terakhir
        boolean valid = days <= 30 && isValid;
        
        if (!valid) {
            System.out.println("Tiket sudah kadaluarsa!");
        }
        
        return valid;
    }
    
    // Method untuk mendapatkan info tiket
    public String getTicketInfo() {
        return "Tiket ID: " + ticketId + 
               "\nEvent ID: " + eventId + 
               "\nPeserta ID: " + participantId + 
               "\nTanggal Pembelian: " + purchaseDate + 
               "\nHarga: Rp " + price + 
               "\nStatus Bayar: " + (isPaid ? "LUNAS" : "BELUM LUNAS") + 
               "\nValid: " + (isValid ? "YA" : "TIDAK");
    }
    
    @Override
    public String toString() {
        return "Ticket [ID=" + ticketId + ", Event=" + eventId + ", Status=" + (isPaid ? "Paid" : "Unpaid") + "]";
    }
}