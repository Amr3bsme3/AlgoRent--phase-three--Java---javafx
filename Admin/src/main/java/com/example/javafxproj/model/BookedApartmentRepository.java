package com.example.javafxproj.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository class for BookedApartment-related database operations.
 * Manages data in the Booked_Appart table.
 * Optimized for AlgoRent_oop database.
 */
public class BookedApartmentRepository {

    /**
     * Retrieves all booked apartments with detailed information.
     * Simplified for AlgoRent_oop database.
     * 
     * @return List of all booked apartments
     */
    public List<BookedApartment> findAll() {
        List<BookedApartment> bookedApartments = new ArrayList<>();
        // Simplified query that selects only needed fields
        String query = "SELECT ba.booked_appartId, ba.apartment_id, ba.user_id, " +
                      "ba.NumOfbookedSlots, ba.price, " +
                      "u.name as user_name, a.description, a.location " +
                      "FROM Booked_Appart ba " +
                      "JOIN Users u ON ba.user_id = u.user_id " +
                      "JOIN Apartment a ON ba.apartment_id = a.apartment_id " +
                      "ORDER BY ba.booked_appartId DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bookedApartments.add(mapResultSetToBookedApartment(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving booked apartments: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return getMockBookedApartments();
            }
        }
        
        return bookedApartments;
    }
    
    /**
     * Retrieves booked apartments for a specific user.
     * Simplified for AlgoRent_oop database.
     * 
     * @param userId The user ID
     * @return List of booked apartments for the specified user
     */
    public List<BookedApartment> findByUserId(int userId) {
        List<BookedApartment> bookedApartments = new ArrayList<>();
        // Simplified query that selects only needed fields
        String query = "SELECT ba.booked_appartId, ba.apartment_id, ba.user_id, " +
                      "ba.NumOfbookedSlots, ba.price, " +
                      "u.name as user_name, a.description, a.location " +
                      "FROM Booked_Appart ba " +
                      "JOIN Users u ON ba.user_id = u.user_id " +
                      "JOIN Apartment a ON ba.apartment_id = a.apartment_id " +
                      "WHERE ba.user_id = ? " +
                      "ORDER BY ba.booked_appartId DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bookedApartments.add(mapResultSetToBookedApartment(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user booked apartments: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return getMockBookedApartments().stream()
                    .filter(ba -> ba.getUserId() == userId)
                    .collect(java.util.stream.Collectors.toList());
            }
        }
        
        return bookedApartments;
    }
    
    /**
     * Retrieves a specific booked apartment by ID.
     * Simplified for AlgoRent_oop database.
     * 
     * @param bookedApartmentId The booked apartment ID
     * @return The booked apartment, or null if not found
     */
    public BookedApartment findById(int bookedApartmentId) {
        // Simplified query that selects only needed fields
        String query = "SELECT ba.booked_appartId, ba.apartment_id, ba.user_id, " +
                      "ba.NumOfbookedSlots, ba.price, " +
                      "u.name as user_name, a.description, a.location " +
                      "FROM Booked_Appart ba " +
                      "JOIN Users u ON ba.user_id = u.user_id " +
                      "JOIN Apartment a ON ba.apartment_id = a.apartment_id " +
                      "WHERE ba.booked_appartId = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, bookedApartmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                BookedApartment bookedApartment = mapResultSetToBookedApartment(rs);
                rs.close();
                stmt.close();
                return bookedApartment;
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving booked apartment by ID: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return getMockBookedApartments().stream()
                    .filter(ba -> ba.getBookedApartmentId() == bookedApartmentId)
                    .findFirst()
                    .orElse(null);
            }
        }
        
        return null;
    }
    
    /**
     * Maps a ResultSet row to a BookedApartment object.
     * Simplified for AlgoRent_oop schema.
     * 
     * @param rs The ResultSet
     * @return The mapped BookedApartment
     * @throws SQLException if a database error occurs
     */
    private BookedApartment mapResultSetToBookedApartment(ResultSet rs) throws SQLException {
        BookedApartment bookedApartment = new BookedApartment();
        
        bookedApartment.setBookedApartmentId(rs.getInt("booked_appartId"));
        bookedApartment.setApartmentId(rs.getInt("apartment_id"));
        bookedApartment.setUserId(rs.getInt("user_id"));
        bookedApartment.setNumOfBookedSlots(rs.getInt("NumOfbookedSlots"));
        bookedApartment.setPrice(rs.getFloat("price"));
        
        // Some fields from original DB don't exist in new schema - use defaults
        bookedApartment.setBookingDate(LocalDateTime.now());
        bookedApartment.setPaymentStatus("Pending");
        bookedApartment.setStartDate(LocalDate.now());
        bookedApartment.setEndDate(LocalDate.now().plusDays(30));
        
        // Set related entity data
        bookedApartment.setUserName(rs.getString("user_name"));
        bookedApartment.setApartmentDescription(rs.getString("description"));
        bookedApartment.setApartmentLocation(rs.getString("location"));
        
        return bookedApartment;
    }

    /**
     * Count the number of bookings for a specific apartment.
     * Simplified for AlgoRent_oop schema.
     * 
     * @param apartmentId The apartment ID
     * @return The number of bookings
     */
    public int countByApartmentId(int apartmentId) {
        String query = "SELECT COUNT(*) AS bookingCount FROM Booked_Appart WHERE apartment_id = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, apartmentId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                int count = rs.getInt("bookingCount");
                rs.close();
                stmt.close();
                return count;
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error counting bookings for apartment: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return (int) getMockBookedApartments().stream()
                    .filter(ba -> ba.getApartmentId() == apartmentId)
                    .count();
            }
        }
        
        return 0;
    }
    
    /**
     * Provides mock booked apartment data when database connection is unavailable.
     * @return List of mock booked apartments
     */
    private List<BookedApartment> getMockBookedApartments() {
        List<BookedApartment> mockBookings = new ArrayList<>();
        
        BookedApartment booking1 = new BookedApartment();
        booking1.setBookedApartmentId(1);
        booking1.setApartmentId(1);
        booking1.setUserId(1);
        booking1.setNumOfBookedSlots(1);
        booking1.setPrice(900.0f);
        booking1.setBookingDate(LocalDateTime.now().minusDays(5));
        booking1.setPaymentStatus("Pending");
        booking1.setStartDate(LocalDate.now());
        booking1.setEndDate(LocalDate.now().plusMonths(3));
        booking1.setUserName("John Student");
        booking1.setApartmentDescription("Modern studio apartment");
        booking1.setApartmentLocation("Downtown");
        
        BookedApartment booking2 = new BookedApartment();
        booking2.setBookedApartmentId(2);
        booking2.setApartmentId(2);
        booking2.setUserId(2);
        booking2.setNumOfBookedSlots(2);
        booking2.setPrice(1500.0f);
        booking2.setBookingDate(LocalDateTime.now().minusDays(10));
        booking2.setPaymentStatus("Booked");
        booking2.setStartDate(LocalDate.now().minusDays(7));
        booking2.setEndDate(LocalDate.now().plusMonths(6));
        booking2.setUserName("Sarah Student");
        booking2.setApartmentDescription("Spacious 2-bedroom apartment");
        booking2.setApartmentLocation("Uptown");
        
        mockBookings.add(booking1);
        mockBookings.add(booking2);
        
        return mockBookings;
    }
    
    /**
     * Updates the payment status of a booked apartment.
     * 
     * @param bookedApartmentId The ID of the booked apartment
     * @param status The new payment status (e.g., "Pending", "Booked", "Finalized")
     * @return true if successful, false otherwise
     */
    public boolean updatePaymentStatus(int bookedApartmentId, String status) {
        String query = "UPDATE Booked_Appart SET payment_status = ? WHERE booked_appartId = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setString(1, status);
            stmt.setInt(2, bookedApartmentId);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating payment status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get the most booked apartments
     * 
     * @param limit The maximum number of apartments to return
     * @return List of apartments with booking counts
     */
    public List<BookingStatistics> getMostBookedApartments(int limit) {
        List<BookingStatistics> statistics = new ArrayList<>();
        
        String query = "SELECT a.apartment_id, a.description, a.location, u.name as owner_name, u.user_id as owner_id, " +
                      "COUNT(b.booked_appartId) as booking_count, SUM(b.price) as total_revenue " +
                      "FROM Apartment a " +
                      "JOIN Users u ON a.users_id = u.user_id " +
                      "JOIN Booked_Appart b ON a.apartment_id = b.apartment_id " +
                      "GROUP BY a.apartment_id, a.description, a.location, u.name, u.user_id " +
                      "ORDER BY booking_count DESC, total_revenue DESC " +
                      "OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BookingStatistics stat = mapResultSetToBookingStatistics(rs);
                    statistics.add(stat);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving most booked apartments: " + e.getMessage());
            e.printStackTrace();
        }
        
        return statistics;
    }

    /**
     * Get the least booked apartments
     * 
     * @param limit The maximum number of apartments to return
     * @return List of apartments with booking counts
     */
    public List<BookingStatistics> getLeastBookedApartments(int limit) {
        List<BookingStatistics> statistics = new ArrayList<>();
        
        String query = "SELECT a.apartment_id, a.description, a.location, u.name as owner_name, u.user_id as owner_id, " +
                      "COUNT(b.booked_appartId) as booking_count, SUM(b.price) as total_revenue " +
                      "FROM Apartment a " +
                      "JOIN Users u ON a.users_id = u.user_id " +
                      "LEFT JOIN Booked_Appart b ON a.apartment_id = b.apartment_id " +
                      "WHERE a.show = 2 " + // Only approved apartments
                      "GROUP BY a.apartment_id, a.description, a.location, u.name, u.user_id " +
                      "ORDER BY booking_count ASC, total_revenue ASC " +
                      "OFFSET 0 ROWS FETCH NEXT ? ROWS ONLY";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query)) {
            
            stmt.setInt(1, limit);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    BookingStatistics stat = mapResultSetToBookingStatistics(rs);
                    statistics.add(stat);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving least booked apartments: " + e.getMessage());
            e.printStackTrace();
        }
        
        return statistics;
    }

    /**
     * Get booking statistics by date range
     * 
     * @param startDate The start date
     * @param endDate The end date
     * @return List of booking statistics by date
     */
    public List<Map<String, Object>> getBookingStatisticsByDateRange(LocalDate startDate, LocalDate endDate) {
        List<Map<String, Object>> statistics = new ArrayList<>();
        
        String query = "SELECT CONVERT(date, booking_date) as booking_day, " +
                      "COUNT(*) as booking_count, SUM(price) as total_revenue " +
                      "FROM Booked_Appart " +
                      "WHERE booking_date BETWEEN ? AND ? " +
                      "GROUP BY CONVERT(date, booking_date) " +
                      "ORDER BY booking_day";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query)) {
            
            stmt.setDate(1, java.sql.Date.valueOf(startDate));
            stmt.setDate(2, java.sql.Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> entry = new HashMap<>();
                    java.sql.Date bookingDay = rs.getDate("booking_day");
                    entry.put("date", bookingDay.toLocalDate());
                    entry.put("bookingCount", rs.getInt("booking_count"));
                    entry.put("revenue", rs.getDouble("total_revenue"));
                    statistics.add(entry);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving booking statistics by date: " + e.getMessage());
            e.printStackTrace();
        }
        
        return statistics;
    }

    /**
     * Get total revenue for a date range
     * 
     * @param startDate The start date
     * @param endDate The end date
     * @return The total revenue
     */
    public double getTotalRevenue(LocalDate startDate, LocalDate endDate) {
        String query = "SELECT SUM(price) as total_revenue FROM Booked_Appart " +
                      "WHERE booking_date BETWEEN ? AND ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = DatabaseConnection.prepareStatement(query)) {
            
            stmt.setDate(1, java.sql.Date.valueOf(startDate));
            stmt.setDate(2, java.sql.Date.valueOf(endDate));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total_revenue");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error calculating total revenue: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0.0;
    }

    /**
     * Map ResultSet to BookingStatistics
     */
    private BookingStatistics mapResultSetToBookingStatistics(ResultSet rs) throws SQLException {
        int apartmentId = rs.getInt("apartment_id");
        String description = rs.getString("description");
        String location = rs.getString("location");
        String ownerName = rs.getString("owner_name");
        int ownerId = rs.getInt("owner_id");
        int bookingCount = rs.getInt("booking_count");
        double revenue = rs.getDouble("total_revenue");
        
        return new BookingStatistics(apartmentId, description, location, ownerId, ownerName, bookingCount, revenue);
    }
} 