package com.example.javafxproj.model;

import java.time.LocalDateTime;

/**
 * Model class representing an apartment-specific notification.
 */
public class NotificationApartment {
    private int notificationId;
    private int adminId;
    private int bookedApartmentId;
    private int priority;
    private String message;
    private LocalDateTime createdAt;
    
    // Additional properties for display
    private String adminName;
    private String userName;
    private String apartmentDescription;
    private String bookingStatus;
    
    /**
     * Default constructor
     */
    public NotificationApartment() {
    }
    
    /**
     * Constructor with essential fields
     */
    public NotificationApartment(int notificationId, int adminId, int bookedApartmentId, int priority, 
                               String message, LocalDateTime createdAt) {
        this.notificationId = notificationId;
        this.adminId = adminId;
        this.bookedApartmentId = bookedApartmentId;
        this.priority = priority;
        this.message = message;
        this.createdAt = createdAt;
    }
    
    /**
     * Full constructor with display fields
     */
    public NotificationApartment(int notificationId, int adminId, int bookedApartmentId, int priority, 
                               String message, LocalDateTime createdAt, String adminName, 
                               String userName, String apartmentDescription, String bookingStatus) {
        this(notificationId, adminId, bookedApartmentId, priority, message, createdAt);
        this.adminName = adminName;
        this.userName = userName;
        this.apartmentDescription = apartmentDescription;
        this.bookingStatus = bookingStatus;
    }
    
    // Getters and setters
    public int getNotificationId() {
        return notificationId;
    }
    
    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }
    
    public int getAdminId() {
        return adminId;
    }
    
    public void setAdminId(int adminId) {
        this.adminId = adminId;
    }
    
    public int getBookedApartmentId() {
        return bookedApartmentId;
    }
    
    public void setBookedApartmentId(int bookedApartmentId) {
        this.bookedApartmentId = bookedApartmentId;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        this.priority = priority;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getAdminName() {
        return adminName;
    }
    
    public void setAdminName(String adminName) {
        this.adminName = adminName;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getApartmentDescription() {
        return apartmentDescription;
    }
    
    public void setApartmentDescription(String apartmentDescription) {
        this.apartmentDescription = apartmentDescription;
    }
    
    public String getBookingStatus() {
        return bookingStatus;
    }
    
    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }
} 