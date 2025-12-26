package com.example.javafxproj.util;

/**
 * Utility class for managing user session information across the application
 */
public class SessionManager {
    // Session state flags
    /* Used to track if the user is in guest mode */
    private static boolean guestMode = false;
    /* Used to store the username of the logged-in user */
    private static String currentUsername = null;
    /* Used to store the user type (Studend, Fixer, etc.) of the logged-in user */
    private static String currentUserType = null;
    /* Used to store the admin ID of the logged-in admin */
    private static int currentAdminId = -1;
    
    /**
     * Set whether the current session is in guest mode
     * Used in LoginController when logging in as guest
     * @param isGuest true if user is accessing as a guest
     */
    public static void setGuestMode(boolean isGuest) {
        guestMode = isGuest;
        
        // Clear user info if entering guest mode
        if (isGuest) {
            currentUsername = null;
            currentUserType = null;
            currentAdminId = -1;
        }
    }
    
    /**
     * Check if the current session is in guest mode
     * Used in controllers to determine what functionality to enable/disable
     * @return true if user is accessing as a guest
     */
    public static boolean isGuestMode() {
        return guestMode;
    }
    
    /**
     * Set the current logged in user information
     * Used in LoginController when authenticating a user
     * @param username Username of the logged in user
     * @param userType Type of the logged in user (Studend, Fixer, etc.)
     */
    public static void setLoggedInUser(String username, String userType) {
        currentUsername = username;
        currentUserType = userType;
        guestMode = false;
    }
    
    /**
     * Set the current logged in admin information
     * Used in LoginController when authenticating an admin
     * @param username Admin's username/email
     * @param adminId Admin's ID from the database
     */
    public static void setLoggedInAdmin(String username, int adminId) {
        currentUsername = username;
        currentUserType = "Admin";
        currentAdminId = adminId;
        guestMode = false;
    }
    
    /**
     * Get the current username
     * Used in controllers to display user information and personalize UI
     * @return Username of the logged in user or null if guest
     */
    public static String getCurrentUsername() {
        return currentUsername;
    }
    
    /**
     * Get the current user type
     * Used in controllers to determine access rights and available functionality
     * @return Type of the logged in user or null if guest
     */
    public static String getCurrentUserType() {
        return currentUserType;
    }
    
    /**
     * Get the current admin ID
     * Used in controllers to identify which admin is performing actions
     * @return ID of the logged in admin or -1 if not an admin or not logged in
     */
    public static int getCurrentAdminId() {
        return currentAdminId;
    }
    
    /**
     * Clear all session information when logging out
     * Used in MainController.handleLogout() to reset the session
     */
    public static void logout() {
        guestMode = false;
        currentUsername = null;
        currentUserType = null;
        currentAdminId = -1;
    }
} 