package com.eventmanagement.model;

import java.util.Date;

/**
 * Kelas CreativeEvent yang mewarisi Event (pewarisan)
 * Menambahkan fitur khusus untuk event kreatif
 */
public class CreativeEvent extends Event {
    private String theme;
    private String artType;
    private boolean requiresMaterials;
    
    public CreativeEvent(String eventId, String name, Date date, String location, double price) {
        super(eventId, name, date, location, price);
        this.theme = "General";
        this.artType = "Mixed Media";
        this.requiresMaterials = false;
    }
    
    // Getter dan Setter
    public String getTheme() {
        return theme;
    }
    
    public void setTheme(String theme) {
        this.theme = theme;
    }
    
    public String getArtType() {
        return artType;
    }
    
    public void setArtType(String artType) {
        this.artType = artType;
    }
    
    public boolean isRequiresMaterials() {
        return requiresMaterials;
    }
    
    public void setRequiresMaterials(boolean requiresMaterials) {
        this.requiresMaterials = requiresMaterials;
    }
    
    // Method khusus untuk CreativeEvent
    public void setupWorkshop() {
        System.out.println("Menyiapkan workshop untuk " + getArtType() + " dengan tema: " + theme);
        if (requiresMaterials) {
            System.out.println("Material khusus diperlukan untuk event ini.");
        }
    }
    
    public void displayArt() {
        System.out.println("Memamerkan karya " + getArtType() + " dengan tema: " + theme);
    }
    
    public String getThemeDetails() {
        return "Tema: " + theme + ", Jenis Seni: " + artType + ", Butuh Material: " + requiresMaterials;
    }
    
    // Override method dari superclass (polimorfisme)
    @Override
    public void displayEventDetails() {
        super.displayEventDetails();
        System.out.println("Tema: " + theme);
        System.out.println("Jenis Seni: " + artType);
        System.out.println("Butuh Material: " + (requiresMaterials ? "Ya" : "Tidak"));
    }
    
    // Override method calculateRevenue dengan perhitungan khusus
    @Override
    public double calculateRevenue() {
        double baseRevenue = super.getPrice() * 150; // Creative event biasanya lebih banyak peserta
        double premiumFactor = 1.5; // Faktor premium untuk event kreatif
        return baseRevenue * premiumFactor;
    }
    
    @Override
    public String toString() {
        return super.toString() + " [Tema=" + theme + ", Jenis=" + artType + "]";
    }
}