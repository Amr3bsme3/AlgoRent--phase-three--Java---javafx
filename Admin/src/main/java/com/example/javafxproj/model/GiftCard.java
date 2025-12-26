package com.example.javafxproj.model;

import java.time.LocalDate;

/**
 * Model class representing a gift card in the system.
 */
public class GiftCard {
    /* Used in GiftCardRepository to identify gift cards, displayed in GiftCardController.setupGiftCardTable */
    private int giftCardId;
    /* Used in GiftCardRepository and GiftCardController to track gift card value and display in table */
    private int balance;
    /* Used in GiftCardRepository and GiftCardController to validate validity period */
    private LocalDate startDate;
    /* Used in GiftCardRepository and GiftCardController to validate expiration */
    private LocalDate endDate;
    /* Used in GiftCardRepository to track usage status */
    private boolean isUsed;
    /* Used in GiftCardRepository to associate gift cards with users */
    private int userId;
    /* Used in GiftCardRepository to associate gift cards with shops */
    private int shopId;
    /* Used in GiftCardController for display purposes without needing to join with Users table */
    private String userName;
    /* Used in GiftCardController for display purposes without needing to join with Shop table */
    private String shopName;

    /**
     * Default constructor
     */
    public GiftCard() {
    }

    /**
     * Constructor with all fields.
     * Used in GiftCardRepository.mapResultSetToGiftCard and GiftCardController.handleGenerate.
     */
    public GiftCard(int giftCardId, int balance, LocalDate startDate, LocalDate endDate, 
                   boolean isUsed, int userId, int shopId) {
        this.giftCardId = giftCardId;
        this.balance = balance;
        this.startDate = startDate;
        this.endDate = endDate;
        this.isUsed = isUsed;
        this.userId = userId;
        this.shopId = shopId;
    }

    /**
     * Constructor with display names.
     * Used in GiftCardRepository.mapResultSetToGiftCard to populate display fields.
     */
    public GiftCard(int giftCardId, int balance, LocalDate startDate, LocalDate endDate, 
                   boolean isUsed, int userId, int shopId, String userName, String shopName) {
        this(giftCardId, balance, startDate, endDate, isUsed, userId, shopId);
        this.userName = userName;
        this.shopName = shopName;
    }

    // Getters and setters
    
    /**
     * Used in GiftCardController.setupGiftCardTable to display ID in table
     * Used in GiftCardRepository for database operations
     */
    public int getGiftCardId() {
        return giftCardId;
    }

    /**
     * Used in GiftCardRepository after creating a new gift card
     */
    public void setGiftCardId(int giftCardId) {
        this.giftCardId = giftCardId;
    }

    /**
     * Used in GiftCardController.setupGiftCardTable to display balance in table
     * Used in GiftCardRepository for database operations
     */
    public int getBalance() {
        return balance;
    }

    /**
     * Used in GiftCardController.handleGenerate when creating a new gift card
     */
    public void setBalance(int balance) {
        this.balance = balance;
    }

    /**
     * Used in GiftCardController.setupGiftCardTable to format and display the date
     * Used in GiftCardRepository for database operations
     */
    public LocalDate getStartDate() {
        return startDate;
    }

    /**
     * Used in GiftCardController.handleGenerate when creating a new gift card
     */
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    /**
     * Used in GiftCardController.setupGiftCardTable to format and display the date
     * Used in GiftCardRepository for database operations
     */
    public LocalDate getEndDate() {
        return endDate;
    }

    /**
     * Used in GiftCardController.handleGenerate when creating a new gift card
     */
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    /**
     * Check if the gift card is used
     * A gift card is considered used if:
     * 1. The balance is 0 (fully spent) OR
     * 2. The end date has passed (expired)
     * 
     * Used in GiftCardController.setupGiftCardTable to determine display status
     * Used in GiftCardRepository for database operations
     * 
     * @return true if the gift card is considered used
     */
    public boolean isUsed() {
        return this.balance <= 0 || isExpired();
    }

    /**
     * Set the manual override for used status
     * Note: This will be overridden by isUsed() calculations
     * Used in GiftCardRepository for database operations
     */
    public void setUsed(boolean used) {
        isUsed = used;
    }

    /**
     * Used in GiftCardController to associate gift cards with users
     * Used in GiftCardRepository for database operations
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Used in GiftCardController.handleGenerate when creating a new gift card
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Used in GiftCardController to associate gift cards with shops
     * Used in GiftCardRepository for database operations
     */
    public int getShopId() {
        return shopId;
    }

    /**
     * Used in GiftCardController.handleGenerate when creating a new gift card
     */
    public void setShopId(int shopId) {
        this.shopId = shopId;
    }

    /**
     * Used in GiftCardController.setupGiftCardTable to display user name in table
     */
    public String getUserName() {
        return userName;
    }

    /**
     * Used in GiftCardRepository.mapResultSetToGiftCard when populating from database
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * Used in GiftCardController.setupGiftCardTable to display shop name in table
     */
    public String getShopName() {
        return shopName;
    }

    /**
     * Used in GiftCardRepository.mapResultSetToGiftCard when populating from database
     */
    public void setShopName(String shopName) {
        this.shopName = shopName;
    }
    
    /**
     * Check if the gift card is currently valid based on dates and balance
     * Used in GiftCardController.setupGiftCardTable to determine display status
     * Used in GiftCardController.applyGiftCardFilter for filtering
     */
    public boolean isValid() {
        LocalDate today = LocalDate.now();
        return !isUsed() && today.isAfter(startDate.minusDays(1)) && today.isBefore(endDate.plusDays(1));
    }
    
    /**
     * Checks if the gift card has expired
     * Used in GiftCardController.setupGiftCardTable to determine display status
     * Used in GiftCardController.applyGiftCardFilter for filtering
     */
    public boolean isExpired() {
        return LocalDate.now().isAfter(endDate);
    }
    
    /**
     * Returns the status of the gift card as a string
     * Used in GiftCardController.setupGiftCardTable to display status in table
     */
    public String getStatus() {
        if (balance <= 0) {
            return "Used";
        } else if (isExpired()) {
            return "Expired";
        } else if (isValid()) {
            return "Active";
        } else {
            return "Not Active Yet";
        }
    }
} 