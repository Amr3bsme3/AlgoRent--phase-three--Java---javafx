package com.example.javafxproj.model;

import java.sql.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Repository class for complaint statistics operations.
 */
public class ComplaintStatisticsRepository {

    /**
     * Get complaint statistics by status
     * 
     * @return Map containing complaint counts by status
     */
    public Map<String, Integer> getComplaintCountsByStatus() {
        Map<String, Integer> counts = new HashMap<>();
        
        String query = "SELECT status, COUNT(*) as count FROM Complins GROUP BY status";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                counts.put(status, count);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaint counts by status: " + e.getMessage());
            e.printStackTrace();
        }
        
        return counts;
    }
    
    /**
     * Get complaint resolution metrics
     * 
     * @return Map containing resolution metrics
     */
    public Map<String, Object> getResolutionMetrics() {
        Map<String, Object> metrics = new HashMap<>();
        
        String query = "SELECT " +
                      "COUNT(*) as total_count, " +
                      "SUM(CASE WHEN status = 'Resolved' OR status = 'Closed' THEN 1 ELSE 0 END) as resolved_count, " +
                      "SUM(CASE WHEN status = 'Open' THEN 1 ELSE 0 END) as open_count, " +
                      "SUM(CASE WHEN status = 'In Progress' THEN 1 ELSE 0 END) as in_progress_count, " +
                      "AVG(CASE WHEN status = 'Resolved' OR status = 'Closed' THEN " +
                      "DATEDIFF(day, created_at, GETDATE()) ELSE NULL END) as avg_resolution_days " +
                      "FROM Complins";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                metrics.put("totalCount", rs.getInt("total_count"));
                metrics.put("resolvedCount", rs.getInt("resolved_count"));
                metrics.put("openCount", rs.getInt("open_count"));
                metrics.put("inProgressCount", rs.getInt("in_progress_count"));
                metrics.put("averageResolutionDays", rs.getDouble("avg_resolution_days"));
                
                // Calculate resolution rate (percentage)
                int totalCount = rs.getInt("total_count");
                int resolvedCount = rs.getInt("resolved_count");
                double resolutionRate = totalCount > 0 ? (resolvedCount * 100.0 / totalCount) : 0;
                metrics.put("resolutionRate", resolutionRate);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaint resolution metrics: " + e.getMessage());
            e.printStackTrace();
        }
        
        return metrics;
    }
    
    /**
     * Get complaint statistics by priority
     * 
     * @return Map containing complaint counts by priority
     */
    public Map<String, Integer> getComplaintCountsByPriority() {
        Map<String, Integer> counts = new HashMap<>();
        
        String query = "SELECT Priority, COUNT(*) as count FROM Complins GROUP BY Priority";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                int priority = rs.getInt("Priority");
                int count = rs.getInt("count");
                
                // Convert priority to text representation
                String priorityText;
                switch (priority) {
                    case 1: priorityText = "High"; break;
                    case 2: priorityText = "Medium"; break;
                    case 3: priorityText = "Low"; break;
                    default: priorityText = "Unknown"; break;
                }
                
                counts.put(priorityText, count);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaint counts by priority: " + e.getMessage());
            e.printStackTrace();
        }
        
        return counts;
    }
    
    /**
     * Get complaint statistics by problem type
     * 
     * @return Map containing complaint counts by problem type
     */
    public Map<String, Integer> getComplaintCountsByProblemType() {
        Map<String, Integer> counts = new HashMap<>();
        
        String query = "SELECT ProblemType, COUNT(*) as count FROM Complins GROUP BY ProblemType";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String problemType = rs.getString("ProblemType");
                int count = rs.getInt("count");
                counts.put(problemType, count);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaint counts by problem type: " + e.getMessage());
            e.printStackTrace();
        }
        
        return counts;
    }
    
    /**
     * Get complaint trends over time
     * 
     * @param startDate The start date
     * @param endDate The end date
     * @return List of complaint statistics by date
     */
    public List<Map<String, Object>> getComplaintTrends(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> trends = new ArrayList<>();
        
        String query = "SELECT CONVERT(date, created_at) as complaint_date, " +
                      "COUNT(*) as total_count, " +
                      "SUM(CASE WHEN status = 'Resolved' OR status = 'Closed' THEN 1 ELSE 0 END) as resolved_count, " +
                      "SUM(CASE WHEN Priority = 1 THEN 1 ELSE 0 END) as high_priority_count, " +
                      "SUM(CASE WHEN Priority = 2 THEN 1 ELSE 0 END) as medium_priority_count, " +
                      "SUM(CASE WHEN Priority = 3 THEN 1 ELSE 0 END) as low_priority_count " +
                      "FROM Complins " +
                      "WHERE created_at BETWEEN ? AND ? " +
                      "GROUP BY CONVERT(date, created_at) " +
                      "ORDER BY complaint_date";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query)) {
            
            stmt.setDate(1, java.sql.Date.valueOf(startDate));
            stmt.setDate(2, java.sql.Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("date", rs.getDate("complaint_date").toLocalDate());
                    entry.put("totalCount", rs.getInt("total_count"));
                    entry.put("resolvedCount", rs.getInt("resolved_count"));
                    entry.put("highPriorityCount", rs.getInt("high_priority_count"));
                    entry.put("mediumPriorityCount", rs.getInt("medium_priority_count"));
                    entry.put("lowPriorityCount", rs.getInt("low_priority_count"));
                    trends.add(entry);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving complaint trends: " + e.getMessage());
            e.printStackTrace();
        }
        
        return trends;
    }
} 