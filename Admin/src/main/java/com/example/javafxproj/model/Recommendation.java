package com.example.javafxproj.model;

/**
 * Model class representing a user's shop recommendation.
 */
public class Recommendation {
    /* Used in RecommendationRepository to identify recommendations */
    private int recommendationId;
    /* Used in RecommendationRepository and GiftCardController to associate recommendations with users */
    private int userId;
    /* Used in RecommendationRepository and GiftCardController to associate recommendations with shops */
    private int shopId;
    /* Used for display purposes in UI tables/lists */
    private String userName;
    /* Used in GiftCardController.setupRecommendationTable to display the shop name in recommendations table */
    private String shopName;

    /**
     * Default constructor
     */
    public Recommendation() {
    }

    /**
     * Constructor with all fields.
     * Used in RecommendationRepository.create when a new recommendation is created.
     */
    public Recommendation(int recommendationId, int userId, int shopId) {
        this.recommendationId = recommendationId;
        this.userId = userId;
        this.shopId = shopId;
    }

    /**
     * Constructor with display names.
     * Used in RecommendationRepository.mapResultSetToRecommendation when fetching from database.
     */
    public Recommendation(int recommendationId, int userId, int shopId, String userName, String shopName) {
        this(recommendationId, userId, shopId);
        this.userName = userName;
        this.shopName = shopName;
    }

    // Getters and setters
    
    /**
     * Used in RecommendationRepository for database operations
     */
    public int getRecommendationId() {
        return recommendationId;
    }

    /**
     * Used when a new recommendation is created with generated ID
     */
    public void setRecommendationId(int recommendationId) {
        this.recommendationId = recommendationId;
    }

    /**
     * Used in RecommendationRepository and GiftCardController to associate recommendations with users
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Used when creating a new recommendation
     */
    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Used in RecommendationRepository and GiftCardController to associate recommendations with shops
     */
    public int getShopId() {
        return shopId;
    }

    /**
     * Used when creating a new recommendation
     */
    public void setShopId(int shopId) {
        this.shopId = shopId;
    }

    /**
     * Used for display purposes in UI components
     */
    public String getUserName() {
        return userName;
    }

    /**
     * Used when populating a recommendation from database
     */
    public void setUserName(String userName) {
        this.userName = userName;
    }

    /**
     * Used in GiftCardController.setupRecommendationTable for display in recommendation table
     */
    public String getShopName() {
        return shopName;
    }

    /**
     * Used when populating a recommendation from database
     */
    public void setShopName(String shopName) {
        this.shopName = shopName;
    }
} 