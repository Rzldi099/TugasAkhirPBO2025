package com.eventmanagement.service;

import com.eventmanagement.model.Event;
import com.eventmanagement.model.CreativeEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Service class untuk manajemen event
 */
public class EventService {
    private List<Event> events;

    public EventService() {
        this.events = new ArrayList<>();
    }

    // Method untuk menambah event
    public void addEvent(Event event) {
        events.add(event);
        System.out.println("Event '" + event.getName() + "' berhasil ditambahkan.");
    }

    // Method untuk menghapus event
    public boolean removeEvent(String eventId) {
        return events.removeIf(event -> event.getEventId().equals(eventId));
    }

    // Method untuk mendapatkan semua event
    public List<Event> getAllEvents() {
        return new ArrayList<>(events);
    }

    // Method untuk mencari event berdasarkan ID
    public Event getEventById(String eventId) {
        return events.stream().filter(event -> event.getEventId().equals(eventId)).findFirst()
                .orElse(null);
    }

    // Method untuk mencari event berdasarkan nama
    public List<Event> searchEventsByName(String name) {
        List<Event> result = new ArrayList<>();
        for (Event event : events) {
            if (event.getName().toLowerCase().contains(name.toLowerCase())) {
                result.add(event);
            }
        }
        return result;
    }

    // Method untuk mendapatkan hanya creative events
    public List<CreativeEvent> getCreativeEvents() {
        List<CreativeEvent> creativeEvents = new ArrayList<>();
        for (Event event : events) {
            if (event instanceof CreativeEvent) {
                creativeEvents.add((CreativeEvent) event);
            }
        }
        return creativeEvents;
    }

    // Method untuk menghitung total revenue dari semua event
    public double calculateTotalRevenue() {
        double total = 0;
        for (Event event : events) {
            total += event.calculateRevenue();
        }
        return total;
    }

    // Method untuk mendapatkan statistik event
    public String getEventStatistics() {
        int totalEvents = events.size();
        int creativeEvents = getCreativeEvents().size();
        int regularEvents = totalEvents - creativeEvents;

        return "Total Events: " + totalEvents + "\nCreative Events: " + creativeEvents
                + "\nRegular Events: " + regularEvents + "\nTotal Revenue: Rp "
                + calculateTotalRevenue();
    }


}
