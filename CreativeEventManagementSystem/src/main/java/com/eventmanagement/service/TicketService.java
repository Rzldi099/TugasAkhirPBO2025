package com.eventmanagement.service;

import com.eventmanagement.model.Ticket;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class untuk manajemen tiket
 */
public class TicketService {
    private List<Ticket> tickets;
    
    public TicketService() {
        this.tickets = new ArrayList<>();
    }
    
    // Method untuk menambah tiket
    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
        System.out.println("Tiket " + ticket.getTicketId() + " berhasil ditambahkan.");
    }
    
    // Method untuk menghapus tiket
    public boolean removeTicket(String ticketId) {
        return tickets.removeIf(ticket -> ticket.getTicketId().equals(ticketId));
    }
    
    // Method untuk mendapatkan semua tiket
    public List<Ticket> getAllTickets() {
        return new ArrayList<>(tickets);
    }
    
    // Method untuk mencari tiket berdasarkan ID
    public Ticket getTicketById(String ticketId) {
        return tickets.stream()
                     .filter(ticket -> ticket.getTicketId().equals(ticketId))
                     .findFirst()
                     .orElse(null);
    }
    
    // Method untuk mendapatkan tiket berdasarkan event ID
    public List<Ticket> getTicketsByEventId(String eventId) {
        List<Ticket> result = new ArrayList<>();
        for (Ticket ticket : tickets) {
            if (ticket.getEventId().equals(eventId)) {
                result.add(ticket);
            }
        }
        return result;
    }
    
    // Method untuk mendapatkan tiket berdasarkan participant ID
    public List<Ticket> getTicketsByParticipantId(String participantId) {
        List<Ticket> result = new ArrayList<>();
        for (Ticket ticket : tickets) {
            if (ticket.getParticipantId().equals(participantId)) {
                result.add(ticket);
            }
        }
        return result;
    }
    
    // Method untuk validasi tiket
    public boolean validateTicket(String ticketId) {
        Ticket ticket = getTicketById(ticketId);
        if (ticket != null) {
            return ticket.validateTicket();
        }
        return false;
    }
    
    // Method untuk mendapatkan statistik tiket
    public String getTicketStatistics() {
        int totalTickets = tickets.size();
        int paidTickets = 0;
        int validTickets = 0;
        
        for (Ticket ticket : tickets) {
            if (ticket.isPaid()) {
                paidTickets++;
            }
            if (ticket.isValid()) {
                validTickets++;
            }
        }
        
        return "Total Tiket: " + totalTickets + 
               "\nTiket Terbayar: " + paidTickets + 
               "\nTiket Valid: " + validTickets + 
               "\nPersentase Pembayaran: " + (totalTickets > 0 ? (paidTickets * 100.0 / totalTickets) : 0) + "%";
    }
}