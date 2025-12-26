package com.example.javafxproj.model;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for Recommendation-related database operations.
 */
public class RecommendationRepository {
    
    /**
     * Retrieves all recommendations from the database with user and shop names.
     * 
     * @return List of all recommendations
     */
    public List<Recommendation> findAll() {
        List<Recommendation> recommendations = new ArrayList<>();
        String query = "SELECT r.*, u.name as user_name, s.shopName as shop_name " +
                      "FROM Recommendations r " +
                      "JOIN Users u ON r.user_id = u.user_id " +
                      "JOIN Shop s ON r.shopID = s.shopID";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                recommendations.add(mapResultSetToRecommendation(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving recommendations: " + e.getMessage());
            e.printStackTrace();
        }
        
        return recommendations;
    }
    
    /**
     * Retrieves recommendations for a specific user.
     * 
     * @param userId The user ID
     * @return List of recommendations for the specified user
     */
    public List<Recommendation> findByUserId(int userId) {
        List<Recommendation> recommendations = new ArrayList<>();
        String query = "SELECT r.*, u.name as user_name, s.shopName as shop_name " +
                      "FROM Recommendations r " +
                      "JOIN Users u ON r.user_id = u.user_id " +
                      "JOIN Shop s ON r.shopID = s.shopID " +
                      "WHERE r.user_id = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                recommendations.add(mapResultSetToRecommendation(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user recommendations: " + e.getMessage());
            e.printStackTrace();
        }
        
        return recommendations;
    }
    
    /**
     * Retrieves recommendations for a specific user and shop.
     * 
     * @param userId The user ID
     * @param shopId The shop ID
     * @return The recommendation, or null if not found
     */
    public Recommendation findByUserAndShop(int userId, int shopId) {
        String query = "SELECT r.*, u.name as user_name, s.shopName as shop_name " +
                      "FROM Recommendations r " +
                      "JOIN Users u ON r.user_id = u.user_id " +
                      "JOIN Shop s ON r.shopID = s.shopID " +
                      "WHERE r.user_id = ? AND r.shopID = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, shopId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Recommendation recommendation = mapResultSetToRecommendation(rs);
                rs.close();
                stmt.close();
                return recommendation;
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user-shop recommendation: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Creates a new recommendation in the database.
     * 
     * @param userId The user ID
     * @param shopId The shop ID
     * @return The created recommendation or null if creation failed
     */
    public Recommendation create(int userId, int shopId) {
        // First check if recommendation already exists
        Recommendation existingRecommendation = findByUserAndShop(userId, shopId);
        if (existingRecommendation != null) {
            return existingRecommendation;
        }
        
        String query = "INSERT INTO Recommendations (user_id, shopID) VALUES (?, ?)";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, userId);
            stmt.setInt(2, shopId);
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows == 0) {
                stmt.close();
                return null;
            }
            
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int recommendationId = generatedKeys.getInt(1);
                    return new Recommendation(recommendationId, userId, shopId);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating recommendation: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Deletes a recommendation by user ID and shop ID.
     * 
     * @param userId The user ID
     * @param shopId The shop ID
     * @return true if successful, false otherwise
     */
    public boolean delete(int userId, int shopId) {
        String query = "DELETE FROM Recommendations WHERE user_id = ? AND shopID = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, shopId);
            
            int affectedRows = stmt.executeUpdate();
            stmt.close();
            
            return affectedRows > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting recommendation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Maps a ResultSet row to a Recommendation object.
     * 
     * @param rs The ResultSet
     * @return The mapped Recommendation
     * @throws SQLException if a database error occurs
     */
    private Recommendation mapResultSetToRecommendation(ResultSet rs) throws SQLException {
        int recommendationId = rs.getInt("recommendation_id");
        int userId = rs.getInt("user_id");
        int shopId = rs.getInt("shopID");
        
        String userName = rs.getString("user_name");
        String shopName = rs.getString("shop_name");
        
        return new Recommendation(recommendationId, userId, shopId, userName, shopName);
    }
} 