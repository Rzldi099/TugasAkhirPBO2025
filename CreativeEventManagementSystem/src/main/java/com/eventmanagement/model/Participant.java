package com.eventmanagement.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Kelas Participant yang mewarisi User (pewarisan)
 */
public class Participant extends User {
    private String participantId;
    private List<Ticket> tickets;
    private int ticketsBought;

    public Participant(String participantId, String email, String name) {
        super(participantId, email, name);
        this.participantId = participantId;
        this.tickets = new ArrayList<>();
        this.ticketsBought = 0;
    }

    // Getter dan Setter
    public String getParticipantId() {
        return participantId;
    }

    public void setParticipantId(String participantId) {
        this.participantId = participantId;
    }

    public List<Ticket> getTickets() {
        return tickets;
    }

    public int getTicketsBought() {
        return ticketsBought;
    }

    // Method untuk menambah tiket
    public void addTicket(Ticket ticket) {
        tickets.add(ticket);
        ticketsBought++;
        System.out
                .println("Tiket " + ticket.getTicketId() + " ditambahkan ke peserta " + getName());
    }

    // Method untuk mendaftar event
    public void registerEvent(Event event) {
        System.out.println("Peserta " + getName() + " mendaftar event: " + event.getName());
    }

    // Method untuk membatalkan pendaftaran
    public void cancelRegistration(String ticketId) {
        tickets.removeIf(ticket -> ticket.getTicketId().equals(ticketId));
        System.out.println("Pendaftaran untuk tiket " + ticketId + " dibatalkan");
    }

    // Method untuk melihat semua tiket
    public void viewTickets() {
        if (tickets.isEmpty()) {
            System.out.println("Belum ada tiket yang dibeli.");
        } else {
            System.out.println("Daftar Tiket untuk " + getName() + ":");
            for (Ticket ticket : tickets) {
                System.out.println(
                        "- " + ticket.getTicketId() + " (Event: " + ticket.getEventId() + ")");
            }
        }
    }

    @Override
    public void displayProfile() {
        System.out.println("=== PROFIL PESERTA ===");
        System.out.println("ID Peserta: " + participantId);
        System.out.println("Nama: " + getName());
        System.out.println("Email: " + getEmail());
        System.out.println("Jumlah Tiket Dibeli: " + ticketsBought);
    }
}
