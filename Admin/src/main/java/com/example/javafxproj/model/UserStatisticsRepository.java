package com.example.javafxproj.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository class for user statistics related operations.
 */
public class UserStatisticsRepository {

    /**
     * Get user registration statistics by date range
     * 
     * @param startDate The start date
     * @param endDate The end date
     * @return Map containing registration statistics
     */
    public List<Map<String, Object>> getRegistrationTrends(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        String query = "SELECT CONVERT(date, created_at) as registration_date, " +
                      "COUNT(*) as total_count, " +
                      "SUM(CASE WHEN usertype = 'Studend' THEN 1 ELSE 0 END) as student_count, " +
                      "SUM(CASE WHEN usertype = 'Fixer' THEN 1 ELSE 0 END) as fixer_count, " +
                      "SUM(CASE WHEN usertype = 'ShopOwner' THEN 1 ELSE 0 END) as shop_owner_count, " +
                      "SUM(CASE WHEN usertype = 'ApartmentOwner' THEN 1 ELSE 0 END) as apartment_owner_count " +
                      "FROM Users " +
                      "WHERE created_at BETWEEN ? AND ? " +
                      "GROUP BY CONVERT(date, created_at) " +
                      "ORDER BY registration_date";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = DatabaseConnection.prepareStatement(query);
            
            stmt.setDate(1, java.sql.Date.valueOf(startDate));
            stmt.setDate(2, java.sql.Date.valueOf(endDate));
            
            rs = stmt.executeQuery();
            while (rs.next()) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("date", rs.getDate("registration_date").toLocalDate());
                entry.put("totalCount", rs.getInt("total_count"));
                entry.put("studentCount", rs.getInt("student_count"));
                entry.put("fixerCount", rs.getInt("fixer_count"));
                entry.put("shopOwnerCount", rs.getInt("shop_owner_count"));
                entry.put("apartmentOwnerCount", rs.getInt("apartment_owner_count"));
                statistics.add(entry);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving user registration statistics: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return statistics;
    }
    
    /**
     * Get user counts by type
     * 
     * @return Map containing user counts by type
     */
    public Map<String, Integer> getUserCountsByType() {
        Map<String, Integer> counts = new HashMap<>();
        
        String query = "SELECT " +
                      "COUNT(*) as total_count, " +
                      "SUM(CASE WHEN usertype = 'Studend' THEN 1 ELSE 0 END) as student_count, " +
                      "SUM(CASE WHEN usertype = 'Fixer' THEN 1 ELSE 0 END) as fixer_count, " +
                      "SUM(CASE WHEN usertype = 'ShopOwner' THEN 1 ELSE 0 END) as shop_owner_count, " +
                      "SUM(CASE WHEN usertype = 'ApartmentOwner' THEN 1 ELSE 0 END) as apartment_owner_count " +
                      "FROM Users";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = DatabaseConnection.prepareStatement(query);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                counts.put("total", rs.getInt("total_count"));
                counts.put("student", rs.getInt("student_count"));
                counts.put("fixer", rs.getInt("fixer_count"));
                counts.put("shopOwner", rs.getInt("shop_owner_count"));
                counts.put("apartmentOwner", rs.getInt("apartment_owner_count"));
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving user counts: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return counts;
    }
    
    /**
     * Get fixer type statistics
     * 
     * @return Map containing counts of each fixer type
     */
    public Map<String, Integer> getFixerTypeStatistics() {
        Map<String, Integer> counts = new HashMap<>();
        
        String query = "SELECT " +
                      "Fixertype, COUNT(*) as count " +
                      "FROM Users " +
                      "WHERE usertype = 'Fixer' AND Fixertype IS NOT NULL " +
                      "GROUP BY Fixertype";
        
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = DatabaseConnection.prepareStatement(query);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                String fixerType = rs.getString("Fixertype");
                int count = rs.getInt("count");
                counts.put(fixerType, count);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving fixer type statistics: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(rs, stmt, conn);
        }
        
        return counts;
    }
    
    /**
     * Close database resources
     */
    private void closeResources(ResultSet rs, PreparedStatement stmt, Connection conn) {
        try {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        } catch (SQLException e) {
            System.err.println("Error closing database resources: " + e.getMessage());
        }
    }
} 