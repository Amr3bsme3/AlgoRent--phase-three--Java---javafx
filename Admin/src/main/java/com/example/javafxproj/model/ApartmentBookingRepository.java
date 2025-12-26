package com.example.javafxproj.model;

import com.example.javafxproj.util.SessionManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for managing apartment booking data.
 * Provides data access methods for retrieving booked apartments and handling the finalization process.
 */
public class ApartmentBookingRepository {
    /** Database connection manager */
    private final DatabaseConnection databaseConnection;

    /**
     * Constructs a new ApartmentBookingRepository with a database connection.
     */
    public ApartmentBookingRepository() {
        databaseConnection = new DatabaseConnection();
    }

    /**
     * Retrieves all booked apartments that have not yet been finalized.
     * This method fetches apartments where:
     * - The apartment's availability is still 1 (available)
     * - At least one student has a booking with 'done' field is NULL (not yet finalized)
     * 
     * For each apartment, it calculates:
     * - The current booking count vs. total capacity
     * - Whether the apartment has reached full capacity
     * 
     * Results are ordered by booking count (descending) so full apartments appear first.
     *
     * @return A list of ApartmentBooking objects representing all booked apartments
     */
    public List<ApartmentBooking> findAllBookedApartments() {
        List<ApartmentBooking> bookings = new ArrayList<>();
        
        // Revised query to avoid DISTINCT with ORDER BY issue by using a derived table
        String query = "SELECT apt.apartment_id, apt.apartment_name, apt.gov, apt.makan, " +
                "apt.capacity, apt.current_count, apt.owner_id, apt.owner_email " +
                "FROM ( " +
                "    SELECT a.apartment_id, a.description AS apartment_name, a.gov, a.makan, " +
                "    a.capacity, " +
                "    (SELECT COUNT(*) FROM Booked_Appart WHERE apartment_id = a.apartment_id) AS current_count, " +
                "    a.users_id AS owner_id, " +
                "    (SELECT email FROM users WHERE user_id = a.users_id) AS owner_email " +
                "    FROM Apartment a " +
                "    WHERE EXISTS (SELECT 1 FROM Booked_Appart ba JOIN users u ON ba.user_id = u.user_id " +
                "                 WHERE ba.apartment_id = a.apartment_id AND u.done = 0) " +
                "    AND a.availability = 1 " +
                ") apt " +
                "ORDER BY apt.current_count DESC, apt.apartment_id";

        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement preparedStatement = databaseConnection.prepareStatement(query)) {

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    int currentCount = resultSet.getInt("current_count");
                    int capacity = resultSet.getInt("capacity");
                    boolean isFullCapacity = currentCount >= capacity;
                    
                    ApartmentBooking booking = new ApartmentBooking(
                            0, // Placeholder for bookingId as we're now dealing with apartments, not individual bookings
                            resultSet.getInt("apartment_id"),
                            resultSet.getString("apartment_name"),
                            resultSet.getString("gov"),
                            resultSet.getString("makan"),
                            currentCount,
                            capacity,
                            resultSet.getInt("owner_id"),
                            resultSet.getString("owner_email"),
                            isFullCapacity
                    );
                    bookings.add(booking);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching booked apartments: " + e.getMessage());
        }

        return bookings;
    }

    /**
     * Finalizes an apartment booking by updating both the user status and apartment availability.
     * This method:
     * 1. Updates the 'done' field to 1 for ALL students who booked this apartment
     * 2. Updates the apartment's availability to 0 (no longer available for booking)
     * 
     * This operation is performed within a transaction to ensure data consistency.
     *
     * @param apartmentId The ID of the apartment being finalized
     * @return true if the finalization was successful, false otherwise
     */
    public boolean finalizeBooking(int apartmentId) {
        String findBookedUsersQuery = "SELECT ba.user_id FROM Booked_Appart ba WHERE ba.apartment_id = ?";
        String updateUserQuery = "UPDATE users SET done = 1 WHERE user_id = ?";
        String updateApartmentQuery = "UPDATE Apartment SET availability = 0 WHERE apartment_id = ?";
        
        Connection connection = null;
        PreparedStatement findStmt = null;
        PreparedStatement userStmt = null;
        PreparedStatement apartmentStmt = null;
        ResultSet userResultSet = null;
        
        try {
            connection = databaseConnection.getConnection();
            connection.setAutoCommit(false);
            
            // Find all users who booked this apartment
            findStmt = connection.prepareStatement(findBookedUsersQuery);
            findStmt.setInt(1, apartmentId);
            userResultSet = findStmt.executeQuery();
            
            // Update status for each user who booked this apartment
            userStmt = connection.prepareStatement(updateUserQuery);
            while (userResultSet.next()) {
                int userId = userResultSet.getInt("user_id");
                userStmt.setInt(1, userId);
                userStmt.executeUpdate();
            }
            
            // Update apartment availability
            apartmentStmt = connection.prepareStatement(updateApartmentQuery);
            apartmentStmt.setInt(1, apartmentId);
            apartmentStmt.executeUpdate();
            
            connection.commit();
            return true;
        } catch (SQLException e) {
            try {
                if (connection != null) connection.rollback();
            } catch (SQLException ex) {
                System.err.println("Error rolling back transaction: " + ex.getMessage());
            }
            System.err.println("Error finalizing booking: " + e.getMessage());
            return false;
        } finally {
            try {
                if (userResultSet != null) userResultSet.close();
                if (findStmt != null) findStmt.close();
                if (userStmt != null) userStmt.close();
                if (apartmentStmt != null) apartmentStmt.close();
                if (connection != null) {
                    connection.setAutoCommit(true);
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error closing resources: " + e.getMessage());
            }
        }
    }
    
    /**
     * Retrieves all user IDs that have booked a specific apartment.
     * 
     * @param apartmentId The ID of the apartment
     * @return A list of user IDs who have booked the apartment
     */
    public List<Integer> findUsersByApartmentId(int apartmentId) {
        List<Integer> userIds = new ArrayList<>();
        String query = "SELECT ba.user_id FROM Booked_Appart ba WHERE ba.apartment_id = ?";
        
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            
            preparedStatement.setInt(1, apartmentId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    userIds.add(resultSet.getInt("user_id"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding users for apartment: " + e.getMessage());
        }
        
        return userIds;
    }

    /**
     * Legacy method for backward compatibility.
     * @deprecated Use finalizeBooking(int apartmentId) instead
     */
    @Deprecated
    public boolean finalizeBooking(int userId, int apartmentId) {
        // Call the new method that updates all users
        return finalizeBooking(apartmentId);
    }
    
    /**
     * Adds a notification for the user regarding their apartment booking.
     * This is typically called after a booking has been finalized to inform the student
     * about the status change and provide the apartment owner's contact information.
     *
     * @param userId  The ID of the user to receive the notification
     * @param message The notification message content
     * @return true if the notification was added successfully, false otherwise
     */
    public boolean addNotification(int userId, String message) {
        // Use Notifications_Users table which requires admin_id
        // Get current admin ID from SessionManager
        int adminId = SessionManager.getCurrentAdminId();
        
        if (adminId <= 0) {
            System.err.println("Error: No admin logged in for sending notifications");
            return false;
        }
        
        String query = "INSERT INTO Notifications_Users (admin_id, user_id, message, created_at) " +
                      "VALUES (?, ?, ?, GETDATE())";
        
        try (Connection connection = databaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(query)) {
            
            preparedStatement.setInt(1, adminId);
            preparedStatement.setInt(2, userId);
            preparedStatement.setString(3, message);
            int rowsAffected = preparedStatement.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error adding notification: " + e.getMessage());
            return false;
        }
    }
} 