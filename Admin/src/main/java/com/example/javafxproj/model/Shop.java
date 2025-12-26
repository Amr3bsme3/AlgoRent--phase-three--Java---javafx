package com.example.javafxproj.model;

/**
 * Model class representing a shop in the system.
 */
public class Shop {
    /* Used in ShopRepository to identify shops, used in GiftCardController to reference the shop */
    private int shopId;
    /* Used in ShopRepository and GiftCardController to display shop name */
    private String shopName;
    /* Used in ShopRepository to associate shop with apartment government ID */
    private Integer apGovId;
    /* Used in ShopRepository to store shop's governorate */
    private String gov;
    /* Used in ShopRepository to store shop's place */
    private String makan;
    /* Used in ShopRepository to associate shop with the owner user */
    private int userId;
    /* Used in ShopRepository and GiftCardController for display purposes */
    private String ownerName;

    /**
     * Constructor for creating a new shop.
     * 
     * @param shopId The shop ID
     * @param shopName The name of the shop
     * @param apGovId The apartment government ID
     * @param gov The government
     * @param makan The location
     * @param userId The user ID of the shop owner
     * @param ownerName The name of the shop owner
     */
    public Shop(int shopId, String shopName, Integer apGovId, String gov, String makan, int userId, String ownerName) {
        this.shopId = shopId;
        this.shopName = shopName;
        this.apGovId = apGovId;
        this.gov = gov;
        this.makan = makan;
        this.userId = userId;
        this.ownerName = ownerName;
    }
    
    /**
     * Constructor for creating a new shop without an owner.
     * 
     * @param shopId The shop ID
     * @param shopName The name of the shop
     * @param apGovId The apartment government ID
     * @param gov The government
     * @param makan The location
     */
    public Shop(int shopId, String shopName, Integer apGovId, String gov, String makan) {
        this(shopId, shopName, apGovId, gov, makan, 0, null);
    }

    // Getters and setters
    
    /**
     * Used in GiftCardController for shop identification and operations
     * Used in ShopRepository for database operations
     */
    public int getShopId() {
        return shopId;
    }

    public void setShopId(int shopId) {
        this.shopId = shopId;
    }

    /**
     * Used in GiftCardController.setupComboBoxes to display shop name
     * Used in ShopRepository for database operations
     */
    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    /**
     * Used in ShopRepository for database operations
     */
    public Integer getApGovId() {
        return apGovId;
    }

    public void setApGovId(Integer apGovId) {
        this.apGovId = apGovId;
    }

    /**
     * Used in ShopRepository for database operations
     */
    public String getGov() {
        return gov;
    }

    public void setGov(String gov) {
        this.gov = gov;
    }

    /**
     * Used in ShopRepository for database operations
     */
    public String getMakan() {
        return makan;
    }

    public void setMakan(String makan) {
        this.makan = makan;
    }

    /**
     * Used in ShopRepository for database operations
     */
    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    /**
     * Used for display purposes when showing shop owner information
     */
    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    /**
     * Used in GiftCardController.setupComboBoxes to display shop info in combo box
     */
    @Override
    public String toString() {
        return shopName;
    }
} 