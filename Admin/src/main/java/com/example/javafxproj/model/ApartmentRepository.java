package com.example.javafxproj.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repository class for Apartment-related database operations.
 * Optimized for AlgoRent_oop database schema.
 */
public class ApartmentRepository {
    
    /**
     * Retrieves all pending apartment requests (show = 1)
     * Apartments with show = 0 (rejected) or show = 2 (approved) are not returned
     * 
     * @return List of pending apartment requests
     */
    public List<Apartment> findAllPendingRequests() {
        List<Apartment> apartments = new ArrayList<>();
        // Simplified query with only needed fields
        String query = "SELECT a.apartment_id, a.users_id, a.description, a.location, a.price, " +
                       "a.show, a.date_of_insert, u.name as owner_name " +
                       "FROM Apartment a " +
                       "JOIN Users u ON a.users_id = u.user_id " +
                       "WHERE a.show = 1 " +
                       "ORDER BY a.date_of_insert DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                apartments.add(mapResultSetToApartment(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving pending apartment requests: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return getMockData();
            }
            
            // Return empty list if database connection fails
            return new ArrayList<>();
        }
        
        return apartments;
    }
    
    /**
     * Retrieves an apartment by its ID.
     * 
     * @param apartmentId The apartment ID
     * @return The apartment, or null if not found
     */
    public Apartment findById(int apartmentId) {
        // Simplified query with only needed fields
        String query = "SELECT a.apartment_id, a.users_id, a.description, a.location, a.price, " +
                       "a.show, a.date_of_insert, u.name as owner_name " +
                       "FROM Apartment a " +
                       "JOIN Users u ON a.users_id = u.user_id " +
                       "WHERE a.apartment_id = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, apartmentId);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Apartment apartment = mapResultSetToApartment(rs);
                rs.close();
                stmt.close();
                return apartment;
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving apartment by ID: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return getMockData().stream()
                    .filter(a -> a.getApartmentId() == apartmentId)
                    .findFirst()
                    .orElse(null);
            }
        }
        
        return null;
    }
    
    /**
     * Approves an apartment request (sets show = 2).
     * 
     * @param apartmentId The apartment ID
     * @return true if successful, false otherwise
     */
    public boolean approveRequest(int apartmentId) {
        return updateApartmentStatus(apartmentId, 2);
    }
    
    /**
     * Rejects an apartment request (sets show = 0).
     * 
     * @param apartmentId The apartment ID
     * @return true if successful, false otherwise
     */
    public boolean rejectRequest(int apartmentId) {
        return updateApartmentStatus(apartmentId, 0);
    }
    
    /**
     * Updates an apartment's show status.
     * Simplified for AlgoRent_oop schema.
     * 
     * @param apartmentId The apartment ID
     * @param showStatus The new show status (0: Rejected, 1: Pending, 2: Approved)
     * @return true if successful, false otherwise
     */
    private boolean updateApartmentStatus(int apartmentId, int showStatus) {
        String query = "UPDATE Apartment SET show = ? WHERE apartment_id = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, showStatus);
            stmt.setInt(2, apartmentId);
            
            int rowsAffected = stmt.executeUpdate();
            stmt.close();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating apartment status: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Searches for apartments by location or description.
     * Only returns pending apartments (show = 1).
     * Simplified for AlgoRent_oop schema.
     * 
     * @param searchTerm The search term
     * @return List of pending apartments matching the search criteria
     */
    public List<Apartment> search(String searchTerm) {
        List<Apartment> apartments = new ArrayList<>();
        // Simplified query with fewer search conditions
        String query = "SELECT a.apartment_id, a.users_id, a.description, a.location, a.price, " +
                       "a.show, a.date_of_insert, u.name as owner_name " +
                       "FROM Apartment a " +
                       "JOIN Users u ON a.users_id = u.user_id " +
                       "WHERE a.show = 1 AND " +  // Only pending apartments
                       "(a.location LIKE ? OR a.description LIKE ? OR u.name LIKE ?) " +
                       "ORDER BY a.date_of_insert DESC";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                apartments.add(mapResultSetToApartment(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error searching apartments: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                String pattern = searchTerm.toLowerCase();
                return getMockData().stream()
                    .filter(a -> a.getLocation().toLowerCase().contains(pattern) || 
                               a.getDescription().toLowerCase().contains(pattern))
                    .collect(java.util.stream.Collectors.toList());
            }
        }
        
        return apartments;
    }
    
    /**
     * Maps a ResultSet row to an Apartment object.
     * Simplified for AlgoRent_oop schema with proper null handling.
     * 
     * @param rs The ResultSet
     * @return The mapped Apartment
     * @throws SQLException if a database error occurs
     */
    private Apartment mapResultSetToApartment(ResultSet rs) throws SQLException {
        Apartment apartment = new Apartment();
        
        apartment.setApartmentId(rs.getInt("apartment_id"));
        apartment.setUserId(rs.getInt("users_id"));
        apartment.setOwnerName(rs.getString("owner_name"));
        apartment.setDescription(rs.getString("description"));
        apartment.setLocation(rs.getString("location"));
        apartment.setPrice(rs.getFloat("price"));
        
        // Set default values for bedrooms and bathrooms since they don't exist in the new schema
        apartment.setBedrooms(1);
        apartment.setBathrooms(1);
        
        // Use a default image URL
        apartment.setImageUrl("/images/default-apartment.jpg");
        
        apartment.setShow(rs.getInt("show"));
        
        Timestamp timestamp = rs.getTimestamp("date_of_insert");
        if (timestamp != null) {
            apartment.setSubmissionDate(timestamp.toLocalDateTime());
        } else {
            apartment.setSubmissionDate(LocalDateTime.now());
        }
        
        return apartment;
    }
    
    /**
     * Retrieves mock data for testing when database connection fails
     */
    public List<Apartment> getMockData() {
        List<Apartment> mockApartments = new ArrayList<>();
        
        Apartment apt1 = new Apartment();
        apt1.setApartmentId(1);
        apt1.setUserId(1);
        apt1.setOwnerName("John Owner");
        apt1.setDescription("Modern studio apartment");
        apt1.setLocation("Downtown");
        apt1.setPrice(900.0f);
        apt1.setBedrooms(1);
        apt1.setBathrooms(1);
        apt1.setImageUrl("/images/default-apartment.jpg");
        apt1.setShow(1);
        apt1.setSubmissionDate(LocalDateTime.now().minusDays(2));
        
        Apartment apt2 = new Apartment();
        apt2.setApartmentId(2);
        apt2.setUserId(2);
        apt2.setOwnerName("Jane Owner");
        apt2.setDescription("Spacious 2-bedroom apartment");
        apt2.setLocation("Uptown");
        apt2.setPrice(1500.0f);
        apt2.setBedrooms(2);
        apt2.setBathrooms(2);
        apt2.setImageUrl("/images/default-apartment.jpg");
        apt2.setShow(1);
        apt2.setSubmissionDate(LocalDateTime.now().minusDays(5));
        
        mockApartments.add(apt1);
        mockApartments.add(apt2);
        
        return mockApartments;
    }
} 