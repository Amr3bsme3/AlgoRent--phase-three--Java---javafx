package com.example.javafxproj.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for Shop-related database operations.
 */
public class ShopRepository {
    
    /**
     * Retrieves all shops from the database.
     * 
     * @return List of all shops
     */
    public List<Shop> findAll() {
        List<Shop> shops = new ArrayList<>();
        String query = "SELECT s.*, u.name as owner_name FROM Shop s " +
                      "LEFT JOIN Users u ON s.users_id = u.user_id " +
                      "ORDER BY s.shopID";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                shops.add(mapResultSetToShop(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving shops: " + e.getMessage());
            e.printStackTrace();
        }
        
        return shops;
    }
    
    /**
     * Retrieves a shop by its ID.
     * 
     * @param shopId The shop ID
     * @return The shop, or null if not found
     */
    public Shop findById(int shopId) {
        String query = "SELECT s.*, u.name as owner_name FROM Shop s " +
                      "LEFT JOIN Users u ON s.users_id = u.user_id " +
                      "WHERE s.shopID = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, shopId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Shop shop = mapResultSetToShop(rs);
                rs.close();
                stmt.close();
                return shop;
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving shop by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Retrieves shops by owner ID.
     * 
     * @param userId The user ID of the shop owner
     * @return List of shops owned by the specified user
     */
    public List<Shop> findByOwnerId(int userId) {
        List<Shop> shops = new ArrayList<>();
        String query = "SELECT s.*, u.name as owner_name FROM Shop s " +
                      "LEFT JOIN Users u ON s.users_id = u.user_id " +
                      "WHERE s.users_id = ? " +
                      "ORDER BY s.shopID";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                shops.add(mapResultSetToShop(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving shops by owner ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return shops;
    }
    
    /**
     * Maps a ResultSet row to a Shop object.
     * 
     * @param rs The ResultSet
     * @return The mapped Shop
     * @throws SQLException if a database error occurs
     */
    private Shop mapResultSetToShop(ResultSet rs) throws SQLException {
        int shopId = rs.getInt("shopID");
        String shopName = rs.getString("shopName");
        
        Integer apGovId = null;
        try {
            apGovId = rs.getInt("ap_gov_id");
            if (rs.wasNull()) {
                apGovId = null;
            }
        } catch (SQLException e) {
            // ap_gov_id column doesn't exist or is null
        }
        
        String gov = null;
        try {
            gov = rs.getString("gov");
        } catch (SQLException e) {
            // gov column doesn't exist
        }
        
        String makan = null;
        try {
            makan = rs.getString("makan");
        } catch (SQLException e) {
            // makan column doesn't exist
        }
        
        int userId = rs.getInt("users_id");
        
        String ownerName = null;
        try {
            ownerName = rs.getString("owner_name");
        } catch (SQLException e) {
            // owner_name column doesn't exist
        }
        
        return new Shop(shopId, shopName, apGovId, gov, makan, userId, ownerName);
    }
} 