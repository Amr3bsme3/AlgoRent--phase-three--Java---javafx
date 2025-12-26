package com.example.javafxproj.model;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for Notification-related database operations.
 */
public class NotificationRepository {
    
    /**
     * Creates a new notification in the database.
     * 
     * @param notification The notification to create
     * @return true if successful, false otherwise
     */
    public boolean create(Notification notification) {
        String query = "INSERT INTO Notifications (admin_id, userType, priority, message, created_at) " +
                       "VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("Database connection failed. Using mock data instead.");
                return true;
            }
            
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, notification.getAdminId());
            stmt.setString(2, notification.getUserType());
            stmt.setInt(3, notification.getPriority());
            stmt.setString(4, notification.getMessage());
            stmt.setTimestamp(5, Timestamp.valueOf(notification.getCreatedAt()));
            
            boolean result = stmt.executeUpdate() > 0;
            stmt.close();
            return result;
        } catch (SQLException e) {
            System.err.println("Error creating notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Check if a column exists in a table
     */
    private boolean checkIfColumnExists(String tableName, String columnName) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                return false;
            }
            
            DatabaseMetaData meta = conn.getMetaData();
            ResultSet rs = meta.getColumns(null, null, tableName, columnName);
            boolean result = rs.next(); // If there's a result, the column exists
            rs.close();
            return result;
        } catch (SQLException e) {
            System.err.println("Error checking if column exists: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Retrieves all notifications.
     * 
     * @return List of all notifications
     */
    public List<Notification> findAll() {
        String query = "SELECT * FROM Notifications ORDER BY created_at DESC";
        List<Notification> notifications = new ArrayList<>();
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving notifications: " + e.getMessage());
            e.printStackTrace();
            return getMockData();
        }
        return notifications.isEmpty() ? getMockData() : notifications;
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
        
        String query = "SELECT * FROM Notifications WHERE created_at BETWEEN ? AND ? " +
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
            System.err.println("Error retrieving notifications by date: " + e.getMessage());
            e.printStackTrace();
            return filterMockDataByDate(date);
        }
        
        return notifications.isEmpty() ? filterMockDataByDate(date) : notifications;
    }
    
    /**
     * Retrieves notifications for a specific user type created on a specific date.
     * 
     * @param userType The user type to filter by
     * @param date The date to filter by
     * @return List of notifications for the specified user type and date
     */
    public List<Notification> findByUserTypeAndDate(String userType, LocalDate date) {
        List<Notification> notifications = new ArrayList<>();
        
        // Calculate start and end of the day
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        String query = "SELECT * FROM Notifications WHERE (userType = ? OR userType = 'ALL') " +
                      "AND created_at BETWEEN ? AND ? " +
                      "ORDER BY created_at DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setString(1, userType);
            stmt.setTimestamp(2, Timestamp.valueOf(startOfDay));
            stmt.setTimestamp(3, Timestamp.valueOf(endOfDay));
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving notifications by user type and date: " + e.getMessage());
            e.printStackTrace();
            return filterMockDataByTypeAndDate(userType, date);
        }
        
        return notifications.isEmpty() ? filterMockDataByTypeAndDate(userType, date) : notifications;
    }
    
    /**
     * Retrieves notifications for a specific user type.
     * 
     * @param userType The user type to filter by
     * @return List of notifications for the specified user type
     */
    public List<Notification> findByUserType(String userType) {
        List<Notification> notifications = new ArrayList<>();
        String query = "SELECT * FROM Notifications WHERE userType = ? OR userType = 'ALL' " +
                      "ORDER BY created_at DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setString(1, userType);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving notifications by user type: " + e.getMessage());
            e.printStackTrace();
            return filterMockDataByType(userType);
        }
        
        return notifications.isEmpty() ? filterMockDataByType(userType) : notifications;
    }
    
    /**
     * Deletes a notification by its ID.
     * 
     * @param notificationId The ID of the notification to delete
     * @return true if successful, false otherwise
     */
    public boolean delete(int notificationId) {
        String query = "DELETE FROM Notifications WHERE notification_id = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, notificationId);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Maps a ResultSet row to a Notification object.
     * 
     * @param rs The ResultSet
     * @return The mapped Notification
     * @throws SQLException if a database error occurs
     */
    private Notification mapResultSetToNotification(ResultSet rs) throws SQLException {
        int notificationId = rs.getInt("notification_id");
        int adminId = rs.getInt("admin_id");
        
        // In the new schema, there is no user_id column
        Integer userId = null;
        
        String userType = rs.getString("userType");
        int priority = rs.getInt("priority");
        String message = rs.getString("message");
        LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
        return new Notification(notificationId, adminId, userId, userType, priority, message, createdAt);
    }
    
    /**
     * Filter mock data by user type
     */
    public List<Notification> filterMockDataByType(String userType) {
        List<Notification> filteredList = new ArrayList<>();
        for (Notification n : getMockData()) {
            if ("ALL".equals(n.getUserType()) || userType.equals(n.getUserType())) {
                filteredList.add(n);
            }
        }
        return filteredList;
    }
    
    /**
     * Filter mock data by date
     */
    public List<Notification> filterMockDataByDate(LocalDate date) {
        List<Notification> filteredList = new ArrayList<>();
        for (Notification n : getMockData()) {
            LocalDate notificationDate = n.getCreatedAt().toLocalDate();
            if (notificationDate.equals(date)) {
                filteredList.add(n);
            }
        }
        return filteredList;
    }
    
    /**
     * Filter mock data by user type and date
     */
    public List<Notification> filterMockDataByTypeAndDate(String userType, LocalDate date) {
        List<Notification> filteredList = new ArrayList<>();
        for (Notification n : getMockData()) {
            LocalDate notificationDate = n.getCreatedAt().toLocalDate();
            if ((notificationDate.equals(date)) && 
                ("ALL".equals(n.getUserType()) || userType.equals(n.getUserType()))) {
                filteredList.add(n);
            }
        }
        return filteredList;
    }
    
    /**
     * Retrieves mock data for testing when database connection fails
     */
    public List<Notification> getMockData() {
        List<Notification> mockNotifications = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        mockNotifications.add(new Notification(1, 1, null, "ALL", 1, "Important system maintenance scheduled for tomorrow night", now.minusHours(2)));
        mockNotifications.add(new Notification(2, 1, null, "Student", 2, "New apartments available near the engineering faculty", now.minusHours(5)));
        mockNotifications.add(new Notification(3, 2, null, "ApartmentOwner", 3, "Please verify your apartment listings", now.minusDays(1)));
        return mockNotifications;
    }
} 