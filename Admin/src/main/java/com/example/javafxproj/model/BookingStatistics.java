package com.example.javafxproj.model;

/**
 * Model class representing booking statistics data for an apartment.
 */
public class BookingStatistics {
    private int apartmentId;
    private String description;
    private String location;
    private int ownerId;
    private String ownerName;
    private int bookingCount;
    private double revenue;
    
    /**
     * Default constructor
     */
    public BookingStatistics() {
    }
    
    /**
     * Constructor with all fields
     */
    public BookingStatistics(int apartmentId, String description, String location, 
                            int ownerId, String ownerName, int bookingCount, double revenue) {
        this.apartmentId = apartmentId;
        this.description = description;
        this.location = location;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.bookingCount = bookingCount;
        this.revenue = revenue;
    }
    
    // Getters and setters
    
    public int getApartmentId() {
        return apartmentId;
    }
    
    public void setApartmentId(int apartmentId) {
        this.apartmentId = apartmentId;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getLocation() {
        return location;
    }
    
    public void setLocation(String location) {
        this.location = location;
    }
    
    public int getOwnerId() {
        return ownerId;
    }
    
    public void setOwnerId(int ownerId) {
        this.ownerId = ownerId;
    }
    
    public String getOwnerName() {
        return ownerName;
    }
    
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }
    
    public int getBookingCount() {
        return bookingCount;
    }
    
    public void setBookingCount(int bookingCount) {
        this.bookingCount = bookingCount;
    }
    
    public double getRevenue() {
        return revenue;
    }
    
    public void setRevenue(double revenue) {
        this.revenue = revenue;
    }
    
    @Override
    public String toString() {
        return String.format("Apartment #%d: %s - %s (Owner: %s) - Bookings: %d, Revenue: $%.2f", 
                          apartmentId, description, location, ownerName, bookingCount, revenue);
    }
} 