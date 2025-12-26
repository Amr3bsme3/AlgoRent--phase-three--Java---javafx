package com.example.javafxproj.model;

import com.example.javafxproj.util.SessionManager;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for GiftCard-related database operations.
 */
public class GiftCardRepository {
    
    /**
     * Retrieves all gift cards from the database with user and shop names.
     * 
     * @return List of all gift cards
     */
    public List<GiftCard> findAll() {
        List<GiftCard> giftCards = new ArrayList<>();
        String query = "SELECT g.*, u.name as user_name, s.shopName as shop_name " +
                      "FROM GiftCard g " +
                      "JOIN Users u ON g.users_id = u.user_id " +
                      "JOIN Shop s ON g.shopID = s.shopID " +
                      "ORDER BY g.start_date DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                giftCards.add(mapResultSetToGiftCard(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving gift cards: " + e.getMessage());
            e.printStackTrace();
        }
        
        return giftCards;
    }
    
    /**
     * Retrieves gift cards for a specific user.
     * 
     * @param userId The user ID
     * @return List of gift cards for the specified user
     */
    public List<GiftCard> findByUserId(int userId) {
        List<GiftCard> giftCards = new ArrayList<>();
        String query = "SELECT g.*, u.name as user_name, s.shopName as shop_name " +
                      "FROM GiftCard g " +
                      "JOIN Users u ON g.users_id = u.user_id " +
                      "JOIN Shop s ON g.shopID = s.shopID " +
                      "WHERE g.users_id = ? " +
                      "ORDER BY g.start_date DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                giftCards.add(mapResultSetToGiftCard(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user gift cards: " + e.getMessage());
            e.printStackTrace();
        }
        
        return giftCards;
    }
    
    /**
     * Retrieves a gift card by its ID.
     * 
     * @param giftCardId The gift card ID
     * @return The gift card, or null if not found
     */
    public GiftCard findById(int giftCardId) {
        String query = "SELECT g.*, u.name as user_name, s.shopName as shop_name " +
                      "FROM GiftCard g " +
                      "JOIN Users u ON g.users_id = u.user_id " +
                      "JOIN Shop s ON g.shopID = s.shopID " +
                      "WHERE g.GiftCardId = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, giftCardId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                GiftCard giftCard = mapResultSetToGiftCard(rs);
                rs.close();
                stmt.close();
                return giftCard;
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving gift card by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Checks if a user already has an active gift card for a specific shop.
     * 
     * @param userId The user ID
     * @param shopId The shop ID
     * @return true if an active gift card exists, false otherwise
     */
    public boolean hasActiveGiftCard(int userId, int shopId) {
        String query = "SELECT COUNT(*) FROM GiftCard " +
                      "WHERE users_id = ? AND shopID = ? AND is_used = 0 " +
                      "AND end_date > GETDATE() AND balance > 0";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, shopId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt(1);
                rs.close();
                stmt.close();
                return count > 0;
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error checking for active gift card: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Creates a new gift card in the database.
     * 
     * @param giftCard The gift card to create
     * @return The created gift card with its generated ID, or null if creation failed
     */
    public GiftCard create(GiftCard giftCard) {
        // Check if user already has an active gift card for this shop
        if (hasActiveGiftCard(giftCard.getUserId(), giftCard.getShopId())) {
            System.err.println("User already has an active gift card for this shop");
            return null;
        }

        String query = "INSERT INTO GiftCard (balance, start_date, end_date, is_used, users_id, shopID) " +
                      "VALUES (?, ?, ?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, giftCard.getBalance());
            stmt.setDate(2, Date.valueOf(giftCard.getStartDate()));
            stmt.setDate(3, Date.valueOf(giftCard.getEndDate()));
            stmt.setBoolean(4, giftCard.isUsed());
            stmt.setInt(5, giftCard.getUserId());
            stmt.setInt(6, giftCard.getShopId());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                stmt.close();
                System.err.println("Creating gift card failed, no rows affected.");
                return null;
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    giftCard.setGiftCardId(generatedId);
                    return giftCard;
                } else {
                    System.err.println("Creating gift card failed, no ID obtained.");
                    return null;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating gift card: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Updates a gift card's usage status.
     * 
     * @param giftCardId The gift card ID
     * @param isUsed The new usage status
     * @return true if successful, false otherwise
     */
    public boolean updateUsageStatus(int giftCardId, boolean isUsed) {
        String query = "UPDATE GiftCard SET is_used = ? WHERE GiftCardId = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setBoolean(1, isUsed);
            stmt.setInt(2, giftCardId);
            
            int affectedRows = stmt.executeUpdate();
            stmt.close();
            
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error updating gift card status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Updates a gift card's balance and notifies the user if it becomes used.
     * 
     * @param giftCardId The gift card ID
     * @param newBalance The new balance
     * @param adminId The admin ID for the notification (if ≤0, will use current admin from SessionManager)
     * @return true if successful, false otherwise
     */
    public boolean updateBalance(int giftCardId, int newBalance, int adminId) {
        String query = "UPDATE GiftCard SET balance = ? WHERE GiftCardId = ?";
        
        try {
            // If admin ID is not valid, get it from SessionManager
            if (adminId <= 0) {
                adminId = SessionManager.getCurrentAdminId();
            }
            
            // First, get the current gift card to check if status will change
            GiftCard giftCard = findById(giftCardId);
            if (giftCard == null) {
                return false;
            }
            
            boolean wasActive = !giftCard.isUsed();
            
            // Update the balance
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, newBalance);
            stmt.setInt(2, giftCardId);
            
            int affectedRows = stmt.executeUpdate();
            stmt.close();
            
            if (affectedRows > 0) {
                // Check if the gift card status changed to used (balance is now 0)
                if (wasActive && newBalance <= 0) {
                    // Send notification to user that gift card is now used
                    NotificationUserRepository notificationRepo = new NotificationUserRepository();
                    Notification notification = new Notification();
                    notification.setAdminId(adminId);
                    notification.setUserId(giftCard.getUserId());
                    notification.setPriority(1);
                    notification.setMessage("Your gift card for " + giftCard.getShopName() + 
                                           " has been fully used. Thank you for your purchase!");
                    notification.setCreatedAt(LocalDateTime.now());
                    
                    notificationRepo.create(notification);
                }
                return true;
            }
            return false;
        } catch (SQLException e) {
            System.err.println("Error updating gift card balance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Retrieves active gift cards (not expired and with balance > 0).
     * 
     * @return List of active gift cards
     */
    public List<GiftCard> findActive() {
        List<GiftCard> allGiftCards = findAll();
        List<GiftCard> activeGiftCards = new ArrayList<>();
        
        for (GiftCard giftCard : allGiftCards) {
            if (!giftCard.isUsed()) {
                activeGiftCards.add(giftCard);
            }
        }
        
        return activeGiftCards;
    }
    
    /**
     * Retrieves used gift cards (expired or with balance = 0).
     * 
     * @return List of used gift cards
     */
    public List<GiftCard> findUsed() {
        List<GiftCard> allGiftCards = findAll();
        List<GiftCard> usedGiftCards = new ArrayList<>();
        
        for (GiftCard giftCard : allGiftCards) {
            if (giftCard.isUsed()) {
                usedGiftCards.add(giftCard);
            }
        }
        
        return usedGiftCards;
    }
    
    /**
     * Maps a ResultSet row to a GiftCard object.
     * 
     * @param rs The ResultSet
     * @return The mapped GiftCard
     * @throws SQLException if a database error occurs
     */
    private GiftCard mapResultSetToGiftCard(ResultSet rs) throws SQLException {
        int giftCardId = rs.getInt("GiftCardId");
        int balance = rs.getInt("balance");
        
        Date startDateSql = rs.getDate("start_date");
        LocalDate startDate = startDateSql != null ? startDateSql.toLocalDate() : LocalDate.now();
        
        Date endDateSql = rs.getDate("end_date");
        LocalDate endDate = endDateSql != null ? endDateSql.toLocalDate() : LocalDate.now().plusYears(1);
        
        boolean isUsed = rs.getBoolean("is_used");
        
        int userId = rs.getInt("users_id");
        int shopId = rs.getInt("shopID");
        
        String userName = rs.getString("user_name");
        String shopName = rs.getString("shop_name");
        
        return new GiftCard(giftCardId, balance, startDate, endDate, isUsed, userId, shopId, userName, shopName);
    }
} 