package com.example.javafxproj.model;

import com.example.javafxproj.util.SessionManager;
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
 * Repository class for handling apartment-specific notifications.
 */
public class NotificationApartmentRepository {
    
    /**
     * Creates a new apartment-specific notification in the database.
     * 
     * @param notification The notification to create
     * @return true if successful, false otherwise
     */
    public boolean create(NotificationApartment notification) {
        String query = "INSERT INTO Notifications_Apartment (admin_id, booked_appartId, priority, message, created_at) " +
                      "VALUES (?, ?, ?, ?, ?)";
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn == null) {
                System.out.println("Database connection failed.");
                return false;
            }
            
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, notification.getAdminId());
            stmt.setInt(2, notification.getBookedApartmentId());
            stmt.setInt(3, notification.getPriority());
            stmt.setString(4, notification.getMessage());
            stmt.setTimestamp(5, Timestamp.valueOf(notification.getCreatedAt()));
            
            boolean result = stmt.executeUpdate() > 0;
            stmt.close();
            return result;
        } catch (SQLException e) {
            System.err.println("Error creating apartment notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Retrieves all notifications for a specific booked apartment.
     * 
     * @param bookedApartmentId The ID of the booked apartment
     * @return List of notifications for the specified apartment
     */
    public List<NotificationApartment> findByBookedApartmentId(int bookedApartmentId) {
        List<NotificationApartment> notifications = new ArrayList<>();
        String query = "SELECT na.*, a.name as admin_name, u.name as user_name, ap.description as apartment_description, ba.payment_status " +
                      "FROM Notifications_Apartment na " +
                      "JOIN Admin a ON na.admin_id = a.admin_id " +
                      "JOIN Booked_Appart ba ON na.booked_appartId = ba.booked_appartId " +
                      "JOIN Users u ON ba.user_id = u.user_id " +
                      "JOIN Apartment ap ON ba.apartment_id = ap.apartment_id " +
                      "WHERE na.booked_appartId = ? " +
                      "ORDER BY na.created_at DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, bookedApartmentId);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                notifications.add(mapResultSetToNotification(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving apartment notifications: " + e.getMessage());
            e.printStackTrace();
        }
        
        return notifications;
    }
    
    /**
     * Retrieves all notifications for a specific user's booked apartments.
     * 
     * @param userId The ID of the user
     * @return List of notifications for the user's booked apartments
     */
    public List<NotificationApartment> findByUserId(int userId) {
        List<NotificationApartment> notifications = new ArrayList<>();
        String query = "SELECT na.*, a.name as admin_name, u.name as user_name, ap.description as apartment_description, ba.payment_status " +
                      "FROM Notifications_Apartment na " +
                      "JOIN Admin a ON na.admin_id = a.admin_id " +
                      "JOIN Booked_Appart ba ON na.booked_appartId = ba.booked_appartId " +
                      "JOIN Users u ON ba.user_id = u.user_id " +
                      "JOIN Apartment ap ON ba.apartment_id = ap.apartment_id " +
                      "WHERE ba.user_id = ? " +
                      "ORDER BY na.created_at DESC";
        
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
            System.err.println("Error retrieving user apartment notifications: " + e.getMessage());
            e.printStackTrace();
        }
        
        return notifications;
    }
    
    /**
     * Deletes an apartment-specific notification by its ID.
     * 
     * @param notificationId The ID of the notification to delete
     * @return true if successful, false otherwise
     */
    public boolean delete(int notificationId) {
        String query = "DELETE FROM Notifications_Apartment WHERE notification_id = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, notificationId);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting apartment notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Retrieves all apartment-specific notifications.
     * 
     * @return List of all apartment-specific notifications
     */
    public List<NotificationApartment> findAll() {
        List<NotificationApartment> notifications = new ArrayList<>();
        String query = "SELECT na.*, a.name as admin_name, u.name as user_name, ap.description as apartment_description, ba.payment_status " +
                      "FROM Notifications_Apartment na " +
                      "JOIN Admin a ON na.admin_id = a.admin_id " +
                      "JOIN Booked_Appart ba ON na.booked_appartId = ba.booked_appartId " +
                      "JOIN Users u ON ba.user_id = u.user_id " +
                      "JOIN Apartment ap ON ba.apartment_id = ap.apartment_id " +
                      "ORDER BY na.created_at DESC";
        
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
            System.err.println("Error retrieving apartment notifications: " + e.getMessage());
            e.printStackTrace();
        }
        
        return notifications;
    }
    
    /**
     * Retrieves apartment notifications created on a specific date.
     * 
     * @param date The date to filter by
     * @return List of notifications created on the specified date
     */
    public List<NotificationApartment> findByDate(LocalDate date) {
        List<NotificationApartment> notifications = new ArrayList<>();
        
        // Calculate start and end of the day
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        
        String query = "SELECT * FROM Notifications_Apartment WHERE created_at BETWEEN ? AND ? " +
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
            System.err.println("Error retrieving apartment notifications by date: " + e.getMessage());
            e.printStackTrace();
        }
        
        return notifications;
    }
    
    /**
     * Maps a ResultSet row to a NotificationApartment object
     */
    private NotificationApartment mapResultSetToNotification(ResultSet rs) throws SQLException {
        int notificationId = rs.getInt("notification_id");
        int adminId = rs.getInt("admin_id");
        int bookedApartmentId = rs.getInt("booked_appartId");
        int priority = rs.getInt("priority");
        String message = rs.getString("message");
        LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
        
        String adminName = rs.getString("admin_name");
        String userName = rs.getString("user_name");
        String apartmentDescription = rs.getString("apartment_description");
        String bookingStatus = rs.getString("payment_status");
        
        return new NotificationApartment(notificationId, adminId, bookedApartmentId, priority, 
                                       message, createdAt, adminName, userName, 
                                       apartmentDescription, bookingStatus);
    }
    
    /**
     * Send finalized booking notification to a user for their booked apartment
     * 
     * @param bookedApartmentId The ID of the booked apartment
     * @param adminId The ID of the admin (if ≤0, will use current admin from SessionManager)
     * @param status The new status ("Booked" or "Finalized")
     * @return true if successful, false otherwise
     */
    public boolean sendBookingStatusNotification(int bookedApartmentId, int adminId, String status) {
        try {
            // If admin ID is not valid, get it from SessionManager
            if (adminId <= 0) {
                adminId = SessionManager.getCurrentAdminId();
            }
            
            // First get the booked apartment details
            BookedApartmentRepository baRepo = new BookedApartmentRepository();
            BookedApartment bookedApartment = baRepo.findById(bookedApartmentId);
            
            if (bookedApartment == null) {
                System.err.println("Error: Booked apartment not found");
                return false;
            }
            
            // Create notification
            NotificationApartment notification = new NotificationApartment();
            notification.setAdminId(adminId);
            notification.setBookedApartmentId(bookedApartmentId);
            notification.setPriority(1); // High priority
            notification.setMessage("Your apartment booking status has been updated to: " + status + 
                                  ". Please check your booking details.");
            notification.setCreatedAt(LocalDateTime.now());
            
            // Also update the booked apartment status
            boolean statusUpdated = baRepo.updatePaymentStatus(bookedApartmentId, status);
            
            if (!statusUpdated) {
                System.err.println("Error updating booked apartment status");
                return false;
            }
            
            // Also send a notification to the user directly
            NotificationUserRepository userNotificationRepo = new NotificationUserRepository();
            Notification userNotification = new Notification();
            userNotification.setAdminId(adminId);
            userNotification.setUserId(bookedApartment.getUserId());
            userNotification.setPriority(1);
            userNotification.setMessage("Your apartment booking for " + bookedApartment.getApartmentDescription() + 
                                      " has been updated to status: " + status);
            userNotification.setCreatedAt(LocalDateTime.now());
            
            boolean userNotified = userNotificationRepo.create(userNotification);
            
            if (!userNotified) {
                System.err.println("Error creating user notification");
            }
            
            // Create the apartment notification
            return create(notification);
            
        } catch (Exception e) {
            System.err.println("Error sending booking status notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
} 