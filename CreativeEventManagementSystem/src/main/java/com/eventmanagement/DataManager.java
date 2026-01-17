package com.eventmanagement;

import com.eventmanagement.model.*;
import com.eventmanagement.service.*;
import com.eventmanagement.blockchain.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Central data manager untuk berbagi data antar GUI panels
 */
public class DataManager {
    private static DataManager instance;

    // Services
    private EventService eventService;
    private TicketService ticketService;
    private PaymentService paymentService;
    private CertificateService certificateService;
    private List<Participant> participants;
    private List<Admin> admins;

    private DataManager() {
        // Initialize semua services
        eventService = new EventService();
        ticketService = new TicketService();
        paymentService = new PaymentService();
        certificateService = CertificateService.getInstance();
        participants = new ArrayList<>();
        admins = new ArrayList<>();

        // Initialize sample data
        initializeSampleData();
    }

    public static DataManager getInstance() {
        if (instance == null) {
            instance = new DataManager();
        }
        return instance;
    }

    private void initializeSampleData() {

        // Create admin
        Admin admin = new Admin("ADM001", "admin@event.com", "Admin Utama");
        admin.setAdminLevel(1);
        admins.add(admin);

        // Create sample participants
        participants.add(new Participant("P001", "budi@email.com", "Budi Santoso"));
        participants.add(new Participant("P002", "sari@email.com", "Sari Wijaya"));
        participants.add(new Participant("P003", "agus@email.com", "Agus Prasetyo"));

        System.out.println("DataManager initialized with sample data");
    }

    // Getter methods untuk services dan data
    public EventService getEventService() {
        return eventService;
    }

    public TicketService getTicketService() {
        return ticketService;
    }

    public PaymentService getPaymentService() {
        return paymentService;
    }

    public CertificateService getCertificateService() {
        return certificateService;
    }

    public List<Participant> getParticipants() {
        return participants;
    }

    public List<Admin> getAdmins() {
        return admins;
    }

    // Helper methods untuk menambah data
    public void addParticipant(Participant participant) {
        participants.add(participant);
    }

    public Participant getParticipantById(String id) {
        return participants.stream().filter(p -> p.getParticipantId().equals(id)).findFirst()
                .orElse(null);
    }

    public Event getEventById(String id) {
        return eventService.getEventById(id);
    }

    public List<Event> getAllEvents() {
        return eventService.getAllEvents();
    }

    // Statistics
    public String getStatistics() {
        return String.format("Events: %d | Participants: %d | Tickets: %d | Payments: %d",
                eventService.getAllEvents().size(), participants.size(),
                ticketService.getAllTickets().size(),
                paymentService.getSuccessfulPayments().size());
    }
}
