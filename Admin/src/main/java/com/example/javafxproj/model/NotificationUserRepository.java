package com.example.javafxproj.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for handling user-specific notifications.
 */
public class NotificationUserRepository {
    
    /**
     * Creates a new user-specific notification in the database.
     * 
     * @param notification The notification to create
     * @return true if successful, false otherwise
     */
    public boolean create(Notification notification) {
        String query = "INSERT INTO Notifications_Users (admin_id, user_id, priority, message, created_at) " +
                      "VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("Database connection failed.");
                return false;
            }
            
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, notification.getAdminId());
            stmt.setInt(2, notification.getUserId());
            stmt.setInt(3, notification.getPriority());
            stmt.setString(4, notification.getMessage());
            stmt.setTimestamp(5, Timestamp.valueOf(notification.getCreatedAt()));
            
            boolean result = stmt.executeUpdate() > 0;
            stmt.close();
            return result;
        } catch (SQLException e) {
            System.err.println("Error creating user notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Retrieves all notifications for a specific user.
     * 
     * @param userId The ID of the user
     * @return List of notifications for the specified user
     */
    public List<Notification> findByUserId(int userId) {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM Notifications_Users WHERE user_id = ? ORDER BY created_at DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user notifications: " + e.getMessage());
            e.printStackTrace();
        }
        
        return notifications;
    }
    
    /**
     * Deletes a user-specific notification by its ID.
     * 
     * @param notificationId The ID of the notification to delete
     * @return true if successful, false otherwise
     */
    public boolean delete(int notificationId) {
        String query = "DELETE FROM Notifications_Users WHERE notification_id = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, notificationId);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Retrieves all user-specific notifications.
     * 
     * @return List of all user-specific notifications
     */
    public List<Notification> findAll() {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM Notifications_Users ORDER BY created_at DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("Database connection failed.");
                return notifications;
            }
            
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user notifications: " + e.getMessage());
            e.printStackTrace();
        }
        
        return notifications;
    }
    
    /**
     * Retrieves notifications created on a specific date.
     * 
     * @param date The date to filter by
     * @return List of notifications created on the specified date
     */
    public List<Notification> findByDate(LocalDate date) {
        List<Notification> notifications = new ArrayList<>();
        
        // Calculate start and end of the day
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        String query = "SELECT * FROM Notifications_Users WHERE created_at BETWEEN ? AND ? " +
                      "ORDER BY created_at DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setTimestamp(1, Timestamp.valueOf(startOfDay));
            stmt.setTimestamp(2, Timestamp.valueOf(endOfDay));
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user notifications by date: " + e.getMessage());
            e.printStackTrace();
        }
        
        return notifications;
    }
    
    /**
     * Maps a ResultSet row to a Notification object
     */
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        int notificationId = rs.getInt("notification_id");
        int adminId = rs.getInt("admin_id");
        int userId = rs.getInt("user_id");
        int priority = rs.getInt("priority");
        String message = rs.getString("message");
        LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
        
        return new Notification(notificationId, adminId, userId, null, priority, message, createdAt);
    }
} 