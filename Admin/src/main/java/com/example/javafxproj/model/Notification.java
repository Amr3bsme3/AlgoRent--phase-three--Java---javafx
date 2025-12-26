package com.example.javafxproj.model;

import java.time.LocalDateTime;

/**
 * Model class representing a system notification.
 */
public class Notification {
    private int notificationId;
    private int adminId;
    private Integer userId;  // Can be null if notification is for a user type
    private String userType;  // Can be: Studend, Fixer, ShopOwner, ApartmentOwner, or ALL
    private int priority;     // 1: High, 2: Medium, 3: Low
    private String message;
    private LocalDateTime createdAt;
    
    /**
     * Default constructor
     */
    public Notification() {
    }
    
    /**
     * Constructor with all fields except userId
     */
    public Notification(int notificationId, int adminId, String userType, int priority,
                       String message, LocalDateTime createdAt) {
        this.notificationId = notificationId;
        this.adminId = adminId;
        this.userType = userType;
        this.priority = priority;
        this.message = message;
        this.createdAt = createdAt;
    }
    
    /**
     * Constructor with all fields including userId
     */
    public Notification(int notificationId, int adminId, Integer userId, String userType, 
                      int priority, String message, LocalDateTime createdAt) {
        this(notificationId, adminId, userType, priority, message, createdAt);
        this.userId = userId;
    }
    
    // Getters and Setters
    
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
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public String getUserType() {
        return userType;
    }
    
    public void setUserType(String userType) {
        this.userType = userType;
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
    
    /**
     * Get the priority text based on the priority value
     * 1: High, 2: Medium, 3: Low
     */
    public String getPriorityText() {
        switch(priority) {
            case 1: return "High";
            case 2: return "Medium";
            case 3: return "Low";
            default: return "Unknown";
        }
    }
    
    @Override
    public String toString() {
        return message;
    }
} 