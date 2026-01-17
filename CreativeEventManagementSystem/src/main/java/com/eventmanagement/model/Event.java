package com.eventmanagement.model;

import java.util.Date;

/**
 * Kelas Event dengan enkapsulasi penuh
 */
public class Event {
    // Atribut private (enkapsulasi)
    private String eventId;
    private String name;
    private Date date;
    private String location;
    private double price;
    
    // Constructor
    public Event(String eventId, String name, Date date, String location, double price) {
        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.location = location;
        this.price = price;
    }
    
    // Getter dan Setter
    public String getEventId() {
        return eventId;
    }
    
    public void setEventId(String eventId) {
        this.eventId = eventId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Date getDate() {
        return date;
    }
    
    public void setDate(Date date) {
        this.date = date;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        if (price >= 0) {
            this.price = price;
        }
    }
    
    // Method untuk menampilkan detail event
    public void displayEventDetails() {
        System.out.println("ID Event: " + eventId);
        System.out.println("Nama: " + name);
        System.out.println("Tanggal: " + date);
        System.out.println("Lokasi: " + location);
        System.out.println("Harga: Rp " + price);
    }
    
    // Method untuk memperbarui event
    public void updateEvent(String name, Date date, String location, double price) {
        this.name = name;
        this.date = date;
        this.location = location;
        setPrice(price);
        System.out.println("Event " + eventId + " berhasil diperbarui.");
    }
    
    // Method untuk menghitung revenue (dapat dioverride di subclass)
    public double calculateRevenue() {
        // Ini adalah implementasi dasar
        // Di subclass CreativeEvent, kita bisa override method ini
        return price * 100; // Asumsi 100 peserta default
    }
    
    @Override
    public String toString() {
        return "Event [ID=" + eventId + ", Nama=" + name + ", Tanggal=" + date + "]";
    }
}