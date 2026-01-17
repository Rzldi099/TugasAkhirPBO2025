package com.eventmanagement.model;

/**
 * Kelas dasar User dengan enkapsulasi penuh
 */
public abstract class User {
    // Atribut private (enkapsulasi)
    private String userId;
    private String email;
    private String name;
    
    // Constructor
    public User(String userId, String email, String name) {
        this.userId = userId;
        this.email = email;
        this.name = name;
    }
    
    // Getter dan Setter (enkapsulasi)
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        if (userId != null && !userId.trim().isEmpty()) {
            this.userId = userId;
        }
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        if (email != null && email.contains("@")) {
            this.email = email;
        }
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
    }
    
    // Abstract method (polimorfisme)
    public abstract void displayProfile();
    
    // Concrete method
    public void login() {
        System.out.println("User " + name + " berhasil login.");
    }
    
    public void logout() {
        System.out.println("User " + name + " berhasil logout.");
    }
    
    @Override
    public String toString() {
        return "User ID: " + userId + ", Nama: " + name + ", Email: " + email;
    }
}