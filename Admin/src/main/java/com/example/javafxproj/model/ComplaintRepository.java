package com.example.javafxproj.model;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository class for handling database operations related to complaints.
 * Manages data in the Complins table.
 */
public class ComplaintRepository {
    
    /**
     * Find all complaints with joined user information
     */
    public List<Complaint> findAll() throws SQLException {
        List<Complaint> complaints = new ArrayList<>();
        
        String sql = "SELECT c.complinsID, c.Priority, c.ProblemType, c.Description, " +
                   "c.users_id, c.created_at, c.status, u.name, u.email, u.usertype " +
                   "FROM Complins c " +
                   "LEFT JOIN Users u ON c.users_id = u.user_id " +
                   "ORDER BY c.created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Complaint complaint = mapResultSetToComplaint(rs);
                complaints.add(complaint);
            }
        }
        
        return complaints;
    }
    
    /**
     * Find complaints by priority level
     */
    public List<Complaint> findByPriority(int priority) throws SQLException {
        List<Complaint> complaints = new ArrayList<>();
        
        String sql = "SELECT c.complinsID, c.Priority, c.ProblemType, c.Description, " +
                   "c.users_id, c.created_at, c.status, u.name, u.email, u.usertype " +
                   "FROM Complins c " +
                   "LEFT JOIN Users u ON c.users_id = u.user_id " +
                   "WHERE c.Priority = ? " +
                   "ORDER BY c.created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(sql)) {
            
            stmt.setInt(1, priority);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Complaint complaint = mapResultSetToComplaint(rs);
                    complaints.add(complaint);
                }
            }
        }
        
        return complaints;
    }
    
    /**
     * Find complaints by problem type
     */
    public List<Complaint> findByProblemType(String problemType) throws SQLException {
        List<Complaint> complaints = new ArrayList<>();
        
        String sql = "SELECT c.complinsID, c.Priority, c.ProblemType, c.Description, " +
                   "c.users_id, c.created_at, c.status, u.name, u.email, u.usertype " +
                   "FROM Complins c " +
                   "LEFT JOIN Users u ON c.users_id = u.user_id " +
                   "WHERE c.ProblemType = ? " +
                   "ORDER BY c.created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(sql)) {
            
            stmt.setString(1, problemType);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Complaint complaint = mapResultSetToComplaint(rs);
                    complaints.add(complaint);
                }
            }
        }
        
        return complaints;
    }
    
    /**
     * Search complaints by description keywords
     */
    public List<Complaint> searchByDescription(String keyword) throws SQLException {
        List<Complaint> complaints = new ArrayList<>();
        
        String sql = "SELECT c.complinsID, c.Priority, c.ProblemType, c.Description, " +
                   "c.users_id, c.created_at, c.status, u.name, u.email, u.usertype " +
                   "FROM Complins c " +
                   "LEFT JOIN Users u ON c.users_id = u.user_id " +
                   "WHERE c.Description LIKE ? " +
                   "ORDER BY c.created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + keyword + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Complaint complaint = mapResultSetToComplaint(rs);
                    complaints.add(complaint);
                }
            }
        }
        
        return complaints;
    }
    
    /**
     * Update complaint status
     */
    public boolean updateStatus(int complaintId, String status) throws SQLException {
        String sql = "UPDATE Complins SET status = ? WHERE complinsID = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, complaintId);
            
            int rowsAffected = stmt.executeUpdate();
            return rowsAffected > 0;
        }
    }
    
    /**
     * Get complaint statistics
     */
    public Map<String, Integer> getStatistics() throws SQLException {
        Map<String, Integer> stats = new HashMap<>();
        
        // Count complaints by priority
        String prioritySql = "SELECT Priority, COUNT(*) as count FROM Complins GROUP BY Priority";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(prioritySql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                int priority = rs.getInt("Priority");
                int count = rs.getInt("count");
                
                String priorityKey = "priority" + priority;
                stats.put(priorityKey, count);
            }
        }
        
        // Count complaints by problem type
        String typeSql = "SELECT ProblemType, COUNT(*) as count FROM Complins GROUP BY ProblemType";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(typeSql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String type = rs.getString("ProblemType");
                int count = rs.getInt("count");
                
                String typeKey = "type_" + type.replace(" ", "_").toLowerCase();
                stats.put(typeKey, count);
            }
        }
        
        // Count complaints by status
        String statusSql = "SELECT status, COUNT(*) as count FROM Complins GROUP BY status";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(statusSql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("count");
                
                String statusKey = "status_" + status.replace(" ", "_").toLowerCase();
                stats.put(statusKey, count);
            }
        }
        
        // Get total count
        String totalSql = "SELECT COUNT(*) as total FROM Complins";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(totalSql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                int total = rs.getInt("total");
                stats.put("total", total);
            }
        }
        
        return stats;
    }
    
    /**
     * Get all unique problem types
     */
    public List<String> getProblemTypes() throws SQLException {
        List<String> types = new ArrayList<>();
        
        String sql = "SELECT DISTINCT ProblemType FROM Complins ORDER BY ProblemType";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                types.add(rs.getString("ProblemType"));
            }
        }
        
        return types;
    }
    
    /**
     * Map a ResultSet row to a Complaint object
     */
    private Complaint mapResultSetToComplaint(ResultSet rs) throws SQLException {
        int complaintId = rs.getInt("complinsID");
        int priority = rs.getInt("Priority");
        String problemType = rs.getString("ProblemType");
        String description = rs.getString("Description");
        int userId = rs.getInt("users_id");
        
        // Handle timestamp conversion to LocalDateTime
        Timestamp timestamp = rs.getTimestamp("created_at");
        LocalDateTime createdAt = timestamp != null ? timestamp.toLocalDateTime() : null;
        
        String status = rs.getString("status");
        
        // User information
        String userName = rs.getString("name");
        String userEmail = rs.getString("email");
        String userType = rs.getString("usertype");
        
        return new Complaint(complaintId, priority, problemType, description, userId, 
                          createdAt, status, userName, userEmail, userType);
    }
} 