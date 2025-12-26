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
 * Repository class for User-related database operations.
 * Optimized for AlgoRent_oop database schema.
 */
public class UserRepository {
    
    /**
     * Retrieves all users from the database.
     * Simplified query for AlgoRent_oop schema.
     * 
     * @return List of all users
     */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        // Simplified query that selects only needed fields
        String query = "SELECT user_id, name, email, usertype, Fixertype, ap_gov_id, gov, makan, created_at, done, canRate " +
                       "FROM Users ORDER BY user_id";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving users: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return getMockUsers();
            }
        }
        
        return users;
    }
    
    /**
     * Retrieves users filtered by user type.
     * Simplified query for AlgoRent_oop schema.
     * 
     * @param userType The user type to filter by
     * @return List of users of the specified type
     */
    public List<User> findByUserType(String userType) {
        List<User> users = new ArrayList<>();
        // Simplified query that selects only needed fields
        String query = "SELECT user_id, name, email, usertype, Fixertype, ap_gov_id, gov, makan, created_at, done, canRate " +
                       "FROM Users WHERE usertype = ? ORDER BY user_id";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setString(1, userType);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving users by type: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return getMockUsers().stream()
                    .filter(u -> userType.equals(u.getUserType()))
                    .collect(java.util.stream.Collectors.toList());
            }
        }
        
        return users;
    }
    
    /**
     * Searches for users by ID, name, or email.
     * Simplified query for AlgoRent_oop schema.
     * 
     * @param searchTerm The search term
     * @return List of users matching the search criteria
     */
    public List<User> search(String searchTerm) {
        List<User> users = new ArrayList<>();
        // Simplified search query using fewer conditions
        String query = "SELECT user_id, name, email, usertype, Fixertype, ap_gov_id, gov, makan, created_at, done, canRate " +
                       "FROM Users WHERE " +
                       "name LIKE ? OR " +
                       "email LIKE ? " +
                       "ORDER BY user_id";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            String searchPattern = "%" + searchTerm + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                users.add(mapResultSetToUser(rs));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error searching users: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                String pattern = searchTerm.toLowerCase();
                return getMockUsers().stream()
                    .filter(u -> u.getName().toLowerCase().contains(pattern) || 
                               u.getEmail().toLowerCase().contains(pattern))
                    .collect(java.util.stream.Collectors.toList());
            }
        }
        
        return users;
    }
    
    /**
     * Retrieves a user by their ID.
     * Simplified query for AlgoRent_oop schema.
     * 
     * @param userId The user ID
     * @return The user, or null if not found
     */
    public User findById(int userId) {
        // Simplified query that selects only needed fields
        String query = "SELECT user_id, name, email, usertype, Fixertype, ap_gov_id, gov, makan, created_at, done, canRate " +
                       "FROM Users WHERE user_id = ?";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = mapResultSetToUser(rs);
                rs.close();
                stmt.close();
                return user;
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user by ID: " + e.getMessage());
            if (DatabaseConnection.isUsingMockData()) {
                return getMockUsers().stream()
                    .filter(u -> u.getUserId() == userId)
                    .findFirst()
                    .orElse(null);
            }
        }
        
        return null;
    }
    
    /**
     * Updates a user's active status.
     * This method is effectively a no-op as the is_active column no longer exists.
     * Previously used in UserManagementController.toggleUserActiveStatus().
     * 
     * @param userId The user ID
     * @param isActive The new active status
     * @return true, indicating success (column no longer exists in database)
     */
    public boolean updateActiveStatus(int userId, boolean isActive) {
        // The is_active column doesn't exist in the database anymore,
        // so we'll just return true without performing any database operation
        System.out.println("Note: is_active column doesn't exist in database. Status change only stored in memory.");
        return true;
    }
    
    /**
     * Maps a ResultSet row to a User object.
     * Updated for AlgoRent_oop schema with better null handling.
     * 
     * @param rs The ResultSet
     * @return The mapped User
     * @throws SQLException if a database error occurs
     */
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        User user = new User();
        
        user.setUserId(rs.getInt("user_id"));
        user.setName(rs.getString("name"));
        user.setEmail(rs.getString("email"));
        user.setUserType(rs.getString("usertype"));
        
        // Handle nullable columns with proper null checks
        String fixerType = rs.getString("Fixertype");
        user.setFixerType(rs.wasNull() ? null : fixerType);
        
        int apGovId = rs.getInt("ap_gov_id");
        user.setApGovId(rs.wasNull() ? null : apGovId);
        
        user.setGov(rs.getString("gov"));
        user.setMakan(rs.getString("makan"));
        
        // Handle the done and canRate fields
        try {
            boolean done = rs.getBoolean("done");
            user.setDone(!rs.wasNull() && done);
        } catch (SQLException e) {
            user.setDone(false);
        }
        
        try {
            boolean canRate = rs.getBoolean("canRate");
            user.setCanRate(!rs.wasNull() && canRate);
        } catch (SQLException e) {
            user.setCanRate(false);
        }
        
        // Set a default active status since it doesn't exist in the new schema
        user.setActive(true);
        
        // Set created date
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        } else {
            user.setCreatedAt(LocalDateTime.now());
        }
        
        return user;
    }
    
    /**
     * Provides mock user data when database connection is unavailable.
     * @return List of mock users
     */
    private List<User> getMockUsers() {
        List<User> mockUsers = new ArrayList<>();
        
        // Add some mock users for testing
        User student = new User();
        student.setUserId(1);
        student.setName("John Student");
        student.setEmail("john@example.com");
        student.setUserType("Studend");
        student.setActive(true);
        student.setCreatedAt(LocalDateTime.now().minusDays(30));
        
        User owner = new User();
        owner.setUserId(2);
        owner.setName("Alice Owner");
        owner.setEmail("alice@example.com");
        owner.setUserType("ApartmentOwner");
        owner.setActive(true);
        owner.setCreatedAt(LocalDateTime.now().minusDays(60));
        
        User fixer = new User();
        fixer.setUserId(3);
        fixer.setName("Bob Fixer");
        fixer.setEmail("bob@example.com");
        fixer.setUserType("Fixer");
        fixer.setFixerType("Electrician");
        fixer.setActive(true);
        fixer.setCreatedAt(LocalDateTime.now().minusDays(45));
        
        mockUsers.add(student);
        mockUsers.add(owner);
        mockUsers.add(fixer);
        
        return mockUsers;
    }
    
    /**
     * Gets a list of all distinct user types.
     * Used in UserManagementController to populate user type filter dropdown
     * 
     * @return List of user types
     */
    public List<String> getUserTypes() {
        List<String> userTypes = new ArrayList<>();
        String query = "SELECT DISTINCT usertype FROM Users ORDER BY usertype";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                userTypes.add(rs.getString("usertype"));
            }
            
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error retrieving user types: " + e.getMessage());
            e.printStackTrace();
        }
        
        return userTypes;
    }
    
    /**
     * Creates a new user in the database
     * Used in UserManagementController.createNewUser()
     * 
     * @param user The user to create
     * @param passwordHash The hashed password for the user
     * @return true if successful, false otherwise
     */
    public boolean createUser(User user, String passwordHash) {
        String query = "INSERT INTO Users (name, email, password_hash, usertype, Fixertype, ap_gov_id, gov, makan, created_at) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try {
            PreparedStatement stmt = DatabaseConnection.prepareStatement(query);
            stmt.setString(1, user.getName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, passwordHash);
            stmt.setString(4, user.getUserType());
            
            // Handle nullable fields
            if (user.getFixerType() != null && !user.getFixerType().isEmpty()) {
                stmt.setString(5, user.getFixerType());
            } else {
                stmt.setNull(5, java.sql.Types.VARCHAR);
            }
            
            if (user.getApGovId() != null) {
                stmt.setInt(6, user.getApGovId());
            } else {
                stmt.setNull(6, java.sql.Types.INTEGER);
            }
            
            if (user.getGov() != null && !user.getGov().isEmpty()) {
                stmt.setString(7, user.getGov());
            } else {
                stmt.setNull(7, java.sql.Types.VARCHAR);
            }
            
            if (user.getMakan() != null && !user.getMakan().isEmpty()) {
                stmt.setString(8, user.getMakan());
            } else {
                stmt.setNull(8, java.sql.Types.VARCHAR);
            }
            
            // Set created_at timestamp
            stmt.setTimestamp(9, java.sql.Timestamp.valueOf(LocalDateTime.now()));
            
            int result = stmt.executeUpdate();
            stmt.close();
            
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
} 