package com.example.javafxproj.model;

import java.time.LocalDateTime;

/**
 * Model class representing an Apartment in the system.
 */
public class Apartment {
    private int apartmentId;
    private int userId;
    private String ownerName;
    private String description;
    private String location;
    private float price;
    private int bedrooms;
    private int bathrooms;
    private String imageUrl;
    private int show;  // 0: Rejected, 1: Pending, 2: Approved
    private LocalDateTime submissionDate;
    
    /**
     * Default constructor
     */
    public Apartment() {
    }
    
    /**
     * Constructor with all fields
     */
    public Apartment(int apartmentId, int userId, String ownerName, String description, 
                    String location, float price, int bedrooms, int bathrooms, 
                    String imageUrl, int show, LocalDateTime submissionDate) {
        this.apartmentId = apartmentId;
        this.userId = userId;
        this.ownerName = ownerName;
        this.description = description;
        this.location = location;
        this.price = price;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.imageUrl = imageUrl;
        this.show = show;
        this.submissionDate = submissionDate;
    }
    
    // Getters and Setters
    
    public int getApartmentId() {
        return apartmentId;
    }
    
    public void setApartmentId(int apartmentId) {
        this.apartmentId = apartmentId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getOwnerName() {
        return ownerName;
    }
    
    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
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
    
    public float getPrice() {
        return price;
    }
    
    public void setPrice(float price) {
        this.price = price;
    }
    
    public int getBedrooms() {
        return bedrooms;
    }
    
    public void setBedrooms(int bedrooms) {
        this.bedrooms = bedrooms;
    }
    
    public int getBathrooms() {
        return bathrooms;
    }
    
    public void setBathrooms(int bathrooms) {
        this.bathrooms = bathrooms;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public int getShow() {
        return show;
    }
    
    public void setShow(int show) {
        this.show = show;
    }
    
    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }
    
    public void setSubmissionDate(LocalDateTime submissionDate) {
        this.submissionDate = submissionDate;
    }
    
    /**
     * Get the status text based on the show value
     * 0: Rejected, 1: Pending, 2: Approved
     */
    public String getStatusText() {
        switch(show) {
            case 0: return "Rejected";
            case 1: return "Pending";
            case 2: return "Approved";
            default: return "Unknown";
        }
    }
    
    public int getOwnerId() {
        return userId;
    }
    
    @Override
    public String toString() {
        return description + " (" + location + ")";
    }
} 