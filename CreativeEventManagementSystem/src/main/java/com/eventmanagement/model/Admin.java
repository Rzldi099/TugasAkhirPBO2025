package com.eventmanagement.model;

/**
 * Kelas Admin yang mewarisi User (pewarisan)
 */
public class Admin extends User {
    private int adminLevel;

    public Admin(String userId, String email, String name) {
        super(userId, email, name);
        this.adminLevel = 1; // Default level
    }

    // Getter dan Setter
    public int getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(int adminLevel) {
        if (adminLevel >= 1 && adminLevel <= 3) {
            this.adminLevel = adminLevel;
        }
    }

    // Method khusus Admin
    public void createEvent(String eventName) {
        System.out.println("Admin " + getName() + " membuat event: " + eventName);
    }

    public void deleteEvent(String eventId) {
        System.out.println("Admin " + getName() + " menghapus event ID: " + eventId);
    }

    public String generateReport() {
        return "Laporan generasi oleh Admin " + getName() + " (Level: " + adminLevel + ")";
    }

    @Override
    public void displayProfile() {
        System.out.println("=== PROFIL ADMIN ===");
        System.out.println("ID: " + getUserId());
        System.out.println("Nama: " + getName());
        System.out.println("Email: " + getEmail());
        System.out.println("Level Admin: " + adminLevel);
    }
}
