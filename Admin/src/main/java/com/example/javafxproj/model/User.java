package com.example.javafxproj.model;

import java.time.LocalDateTime;

/**
 * Model class representing a User in the system.
 * Updated for AlgoRent_oop database schema.
 */
public class User {
    /* Used in UserRepository.mapResultSetToUser, accessed in UserManagementController and GiftCardController */
    private int userId;
    /* Used in UserRepository.mapResultSetToUser, displayed in UserManagementController.showUserDetails */
    private String name;
    /* Used in UserRepository.mapResultSetToUser, displayed in UserManagementController.showUserDetails */
    private String email;
    /* Used in UserRepository.mapResultSetToUser, displayed in UserManagementController.showUserDetails and UserRepository.findByUserType */
    private String userType;
    /* Used in UserRepository.mapResultSetToUser, displayed in UserManagementController.showUserDetails */
    private String fixerType;
    /* Used in UserRepository.mapResultSetToUser, displayed in UserManagementController.showUserDetails */
    private Integer apGovId;
    /* Used in UserRepository.mapResultSetToUser, displayed in UserManagementController.showUserDetails */
    private String gov;
    /* Used in UserRepository.mapResultSetToUser, displayed in UserManagementController.showUserDetails */
    private String makan;
    /* Used in UserRepository.mapResultSetToUser, displayed in UserManagementController.showUserDetails */
    private LocalDateTime createdAt;
    /* Used in UserRepository for historical display only, actual column no longer exists in database */
    private boolean isActive;
    /* New field for AlgoRent_oop schema - indicates if user tasks are done */
    private boolean done;
    /* New field for AlgoRent_oop schema - indicates if user can rate apartments */
    private boolean canRate;
    
    /**
     * Default constructor
     */
    public User() {
    }
    
    /**
     * Constructor with all fields for AlgoRent_oop schema
     */
    public User(int userId, String name, String email, String userType, 
                String fixerType, Integer apGovId, String gov, String makan,
                LocalDateTime createdAt, boolean isActive, boolean done, boolean canRate) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.userType = userType;
        this.fixerType = fixerType;
        this.apGovId = apGovId;
        this.gov = gov;
        this.makan = makan;
        this.createdAt = createdAt;
        this.isActive = isActive;
        this.done = done;
        this.canRate = canRate;
    }
    
    /**
     * Constructor without new fields (backward compatibility)
     */
    public User(int userId, String name, String email, String userType, 
                String fixerType, Integer apGovId, String gov, String makan,
                LocalDateTime createdAt, boolean isActive) {
        this(userId, name, email, userType, fixerType, apGovId, gov, makan, createdAt, isActive, false, false);
    }
    
    /**
     * Constructor with essential fields (backward compatibility)
     * @deprecated This constructor uses the old field structure, use the new constructor instead
     */
    @Deprecated
    public User(int userId, String name, String email, String userType, 
                String fixerType, LocalDateTime registrationDate, boolean isActive) {
        this(userId, name, email, userType, fixerType, null, null, null, registrationDate, isActive, false, false);
    }
    
    // Getters and Setters
    
    /**
     * Used in UserManagementController.showUserDetails and GiftCardController to reference user
     */
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    /**
     * Used in UserManagementController.showUserDetails and GiftCardController for display
     */
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    /**
     * Used in UserManagementController.showUserDetails
     */
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * Used in UserManagementController.showUserDetails
     */
    public String getUserType() {
        return userType;
    }
    
    public void setUserType(String userType) {
        this.userType = userType;
    }
    
    /**
     * Used in UserManagementController.showUserDetails
     */
    public String getFixerType() {
        return fixerType;
    }
    
    public void setFixerType(String fixerType) {
        this.fixerType = fixerType;
    }
    
    /**
     * Used in UserManagementController.showUserDetails
     */
    public Integer getApGovId() {
        return apGovId;
    }
    
    public void setApGovId(Integer apGovId) {
        this.apGovId = apGovId;
    }
    
    /**
     * Used in UserManagementController.showUserDetails
     */
    public String getGov() {
        return gov;
    }
    
    public void setGov(String gov) {
        this.gov = gov;
    }
    
    /**
     * Used in UserManagementController.showUserDetails
     */
    public String getMakan() {
        return makan;
    }
    
    public void setMakan(String makan) {
        this.makan = makan;
    }
    
    /**
     * Used in UserManagementController.showUserDetails
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    /**
     * @deprecated Use getCreatedAt() instead
     */
    @Deprecated
    public LocalDateTime getRegistrationDate() {
        return createdAt;
    }
    
    /**
     * @deprecated Use setCreatedAt() instead
     */
    @Deprecated
    public void setRegistrationDate(LocalDateTime registrationDate) {
        this.createdAt = registrationDate;
    }
    
    /**
     * The isActive field is maintained for backward compatibility but the column
     * no longer exists in the database according to UserRepository
     */
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    /**
     * Used in UserManagementController.showUserDetails to display user status
     */
    public String getStatusText() {
        return isActive ? "Active" : "Suspended";
    }
    
    /**
     * New getter for the done field in AlgoRent_oop schema
     * @return whether the user has completed their tasks
     */
    public boolean isDone() {
        return done;
    }
    
    /**
     * New setter for the done field in AlgoRent_oop schema
     * @param done whether the user has completed their tasks
     */
    public void setDone(boolean done) {
        this.done = done;
    }
    
    /**
     * New getter for the canRate field in AlgoRent_oop schema
     * @return whether the user can rate apartments
     */
    public boolean isCanRate() {
        return canRate;
    }
    
    /**
     * New setter for the canRate field in AlgoRent_oop schema
     * @param canRate whether the user can rate apartments
     */
    public void setCanRate(boolean canRate) {
        this.canRate = canRate;
    }
    
    @Override
    public String toString() {
        return name;
    }
} 