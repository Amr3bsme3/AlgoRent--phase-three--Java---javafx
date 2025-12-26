package com.example.javafxproj.model;

import java.time.LocalDateTime;

/**
 * Model class representing a Complaint in the system.
 * Maps to the Complins table in the database.
 */
public class Complaint {
    private int complaintId;
    private int priority;
    private String problemType;
    private String description;
    private int userId;
    private LocalDateTime createdAt;
    private String status;
    
    // User information (not persisted in Complins table)
    private String userName;
    private String userEmail;
    private String userType;
    
    /**
     * Default constructor
     */
    public Complaint() {
    }
    
    /**
     * Constructor with essential fields
     */
    public Complaint(int complaintId, int priority, String problemType, String description, 
                    int userId, LocalDateTime createdAt, String status) {
        this.complaintId = complaintId;
        this.priority = priority;
        this.problemType = problemType;
        this.description = description;
        this.userId = userId;
        this.createdAt = createdAt;
        this.status = status;
    }
    
    /**
     * Full constructor including user information
     */
    public Complaint(int complaintId, int priority, String problemType, String description, 
                    int userId, LocalDateTime createdAt, String status, 
                    String userName, String userEmail, String userType) {
        this(complaintId, priority, problemType, description, userId, createdAt, status);
        this.userName = userName;
        this.userEmail = userEmail;
        this.userType = userType;
    }
    
    // Getters and Setters
    
    public int getComplaintId() {
        return complaintId;
    }
    
    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        this.priority = priority;
    }
    
    public String getProblemType() {
        return problemType;
    }
    
    public void setProblemType(String problemType) {
        this.problemType = problemType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getUserEmail() {
        return userEmail;
    }
    
    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }
    
    public String getUserType() {
        return userType;
    }
    
    public void setUserType(String userType) {
        this.userType = userType;
    }
    
    /**
     * Get priority as text (High, Medium, Low)
     */
    public String getPriorityText() {
        switch (priority) {
            case 1: return "High";
            case 2: return "Medium";
            case 3: return "Low";
            default: return "Unknown";
        }
    }
    
    @Override
    public String toString() {
        return "Complaint #" + complaintId + ": " + problemType;
    }
} 