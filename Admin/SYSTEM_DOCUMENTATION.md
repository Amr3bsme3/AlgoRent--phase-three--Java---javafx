# System Documentation: College Student Apartment Booking System - Admin Subsystem

This document provides a detailed explanation of all the components, functions, and implementations in the College Student Apartment Booking System's Admin Subsystem.

## System Architecture

The application follows the Model-View-Controller (MVC) architecture pattern:

- **Model**: Represents the data and business logic of the application
- **View**: Defines the UI presentation layer (FXML files and CSS)
- **Controller**: Handles user interactions and updates the view accordingly

## Package Structure

- `com.example.javafxproj`: Main application package
  - `model`: Contains data models and repositories for database interaction
  - `controller`: Contains UI controllers that handle user interactions
  - `util`: Contains utility classes for encryption, session management, etc.
  - `view`: Contains view-related helper classes
  
Resources:
- `/com/example/javafxproj/view/`: FXML files defining UI layouts
- `/com/example/javafxproj/css/`: CSS stylesheets for UI components

## Main Application

### AdminApplication.java

The entry point for the JavaFX application. Key responsibilities:

- Initializes the application environment
- Establishes database connection (with graceful fallback to mock data)
- Loads the login screen as the initial view
- Handles application startup and shutdown processes
- Generates admin password hash for initial setup

## Data Models

### User Model

**User.java**
- Represents a user in the system
- Fields:
  - `userId`: Unique identifier for the user
  - `name`: User's name
  - `email`: User's email address
  - `userType`: Type of user (Student, Fixer, ApartmentOwner, ShopOwner)
  - `fixerType`: Specialization for fixers (Plumber, Electrician, etc.)
  - `apGovId`, `gov`, `makan`: Location-related information
  - `createdAt`: Account creation timestamp
  - `isActive`: Account status flag (maintained for backward compatibility)

**UserRepository.java**
- Provides data access methods for User entities
- Methods:
  - `findAll()`: Retrieves all users from database
  - `findByUserType()`: Filters users by type
  - `search()`: Searches users by ID, name, or email
  - `findById()`: Retrieves specific user by ID
  - `updateActiveStatus()`: Updates user active status (now a no-op)
  - `getUserTypes()`: Retrieves list of all user types
  - `createUser()`: Creates a new user with password hash

### Shop and Gift Card Models

**Shop.java**
- Represents a shop in the system
- Fields:
  - `shopId`: Unique identifier for the shop
  - `shopName`: Name of the shop
  - `location`: Physical location
  - `description`: Description of the shop
  - `userId`: Owner's user ID
  - `apGovId`, `gov`, `makan`: Location-related information
  - `createdAt`: Creation timestamp
  - `ownerName`: Display name of the owner

**ShopRepository.java**
- Provides data access methods for Shop entities
- Methods:
  - `findAll()`: Retrieves all shops
  - `findById()`: Retrieves specific shop by ID
  - `findByOwnerId()`: Retrieves shops owned by specific user

**GiftCard.java**
- Represents a gift card for a specific shop and user
- Fields:
  - `giftCardId`: Unique identifier
  - `balance`: Monetary value of the gift card
  - `startDate`, `endDate`: Validity period
  - `isUsed`: Usage status
  - `userId`, `shopId`: Associated user and shop
  - `userName`, `shopName`: Display names for user and shop
- Methods:
  - `isValid()`: Checks if the gift card is currently valid
  - `isExpired()`: Checks if the gift card has expired
  - `getStatus()`: Returns the status as a string

**GiftCardRepository.java**
- Provides data access methods for GiftCard entities
- Methods:
  - `findAll()`: Retrieves all gift cards
  - `findByUserId()`: Retrieves gift cards for a specific user
  - `findById()`: Retrieves specific gift card by ID
  - `create()`: Creates a new gift card
  - `updateUsageStatus()`: Updates gift card usage status
  - `updateBalance()`: Updates gift card balance

**Recommendation.java**
- Represents a user's shop recommendation
- Fields:
  - `recommendationId`: Unique identifier
  - `userId`: User who received the recommendation
  - `shopId`: Recommended shop
  - `userName`, `shopName`: Display names

**RecommendationRepository.java**
- Provides data access methods for Recommendation entities
- Methods:
  - `findAll()`: Retrieves all recommendations
  - `findByUserId()`: Retrieves recommendations for a specific user
  - `findByUserAndShop()`: Checks if a specific recommendation exists
  - `create()`: Creates a new recommendation
  - `delete()`: Removes a recommendation

### Database Connection

**DatabaseConnection.java**
- Singleton class for managing database connections
- Uses Windows Authentication with trusted server certificate
- Fallback to mock data when database is unavailable
- Methods:
  - `getConnection()`: Retrieves or creates a database connection
  - `closeConnection()`: Properly closes the database connection
  - `prepareStatement()`: Creates prepared statements for safe queries
  - `executeQuery()`, `executeUpdate()`: Executes SQL queries

## Utilities

**MultiLayerEncryption.java**
- Provides secure password encryption and verification
- Implements a multi-layer encryption approach:
  1. Tree-based shuffling
  2. Character-position metadata encoding
- Methods:
  - `encryptPassword()`: Encrypts a password for storage
  - `verifyPassword()`: Verifies password against stored hash

**SessionManager.java**
- Manages user session state across the application
- Maintains information about the logged-in user
- Fields:
  - `guestMode`: Flag for guest mode access
  - `currentUsername`: Stores username of logged-in user
  - `currentUserType`: Stores user type of logged-in user
  - `currentAdminId`: Stores the ID of the logged-in admin
- Methods:
  - `setGuestMode()`: Enables guest mode access
  - `isGuestMode()`: Checks if current session is in guest mode
  - `setLoggedInUser()`: Sets current regular user information
  - `setLoggedInAdmin()`: Sets current admin information including admin ID
  - `getCurrentUsername()`, `getCurrentUserType()`: Gets current user info
  - `getCurrentAdminId()`: Gets current admin ID (or -1 if not admin/not logged in)
  - `logout()`: Clears all session information including admin ID

## Controllers

### LoginController.java
- Handles user authentication and login process
- UI Components:
  - Username and password fields
  - Login button with progress indicator
- Methods:
  - `handleLogin()`: Validates credentials and initiates login
  - `validateLogin()`: Checks credentials against database
  - `getAdminIdAndSetupSession()`: Retrieves admin ID from database after successful authentication and stores it in SessionManager
  - `navigateToDashboard()`: Transitions to main dashboard on success

### MainController.java
- Main navigation controller for the application
- Manages the sidebar navigation and content loading
- Methods:
  - `loadDashboard()`, `loadUserManagement()`, etc.: Load different views
  - `handleLogout()`: Manages the logout process
  - `setActiveButton()`: Updates UI to highlight active section

### DashboardController.java
- Displays statistics and charts on the main dashboard
- UI Components:
  - User statistics labels
  - User type pie chart
  - Fixer type bar chart
- Methods:
  - `loadUserStatistics()`: Loads user count statistics
  - `loadFixerStatistics()`: Loads fixer distribution data
  - `styleCharts()`: Applies styling to visualization charts
  - `setDefaultValues()`: Sets mock data when database is unavailable

### UserManagementController.java
- Manages users in the system
- UI Components:
  - User table with filtering and search
  - User type filter dropdown
  - User action buttons
- Methods:
  - `loadAllUsers()`: Loads all users into the table
  - `searchUsers()`: Filters users based on search term
  - `filterUsersByType()`: Filters users by type
  - `showUserDetails()`: Displays detailed user information
  - `toggleUserActiveStatus()`: Activates/deactivates user accounts

### GiftCardController.java
- Manages gift card generation and tracking
- UI Components:
  - User and shop selection
  - Recommendation table
  - Gift card listing with filters
  - Date pickers and balance field
- Methods:
  - `handleGenerate()`: Creates a new gift card
  - `loadUserRecommendations()`: Loads user-specific recommendations
  - `validateForm()`: Validates input before submission
  - `applyGiftCardFilter()`: Filters gift cards by status
  - `checkAndNotifyExpiringCards()`: Alerts about soon-to-expire cards
- Uses `SessionManager.getCurrentAdminId()` to attribute actions to the current admin

### NotificationsController.java
- Manages system notifications
- Uses `SessionManager.getCurrentAdminId()` to attribute notifications to the current admin
- Supports multiple notification types (general, user-specific, and apartment-specific)

### ComplaintsController.java
- Manages user complaints 
- Uses `SessionManager.getCurrentAdminId()` when updating complaint status and sending notifications

### BookingStatusController.java
- Tracks apartment booking status
- Uses `SessionManager.getCurrentAdminId()` when sending booking status updates

### Other Controllers
- **ApartmentRequestController.java**: Manages apartment listing requests
- **ApartmentFinalizationController.java**: Manages finalizing apartments and updating availability status
- **ReportsController.java**: Generates system reports

## Repository Classes with Admin ID Support

### ApartmentBookingRepository.java
- Uses `SessionManager.getCurrentAdminId()` for notifications when finalizing bookings
- Ensures all booking notifications are attributed to the correct admin

### NotificationApartmentRepository.java
- Uses `SessionManager.getCurrentAdminId()` when retrieving the current admin for apartment notifications
- Handles sending booking status notifications with proper admin attribution

### GiftCardRepository.java
- Uses `SessionManager.getCurrentAdminId()` when updating balance and sending notifications
- Ensures gift card-related notifications are properly attributed

## UI Design

### CSS Styling
- `modern-dashboard.css`: Main stylesheet for the application
- `tables.css`: Styles for data tables
- `buttons.css`: Styles for buttons and action elements
- `form-controls.css`: Styles for form elements

### FXML Views
- `LoginView.fxml`: Login screen
- `MainView.fxml`: Main application layout with sidebar
- `DashboardView.fxml`: Dashboard with statistics
- `UserManagementView.fxml`: User management interface
- `GiftCardView.fxml`: Gift card management interface
- `ApartmentFinalizationView.fxml`: Interface for managing and finalizing apartment bookings
- Additional view files for other modules

## Security Features

1. **Secure Password Storage**
   - Multi-layer encryption for password hashing
   - Custom encryption algorithms for additional security

2. **Session Management**
   - User session tracking with proper admin ID attribution
   - Role-based access control
   - Secure logout procedure with complete session cleanup

3. **SQL Injection Prevention**
   - Use of prepared statements for all database queries
   - Parameter binding for safe query execution

## Dynamic Admin ID System

1. **Implementation**
   - `SessionManager.java` maintains the current admin ID across the entire application
   - `LoginController.java` retrieves admin ID from database after successful authentication
   - Repository classes use `SessionManager.getCurrentAdminId()` to record which admin performed actions
   - All controllers accessing admin-specific features retrieve the current admin ID from SessionManager

2. **Benefits**
   - All actions in the system are properly attributed to the specific logged-in admin
   - No more hardcoded admin IDs throughout the codebase
   - Improved audit trail and accountability
   - Better security through proper authentication and session management

3. **Integration Points**
   - Notification creation
   - Booking status updates
   - Complaint responses
   - Gift card generation and management
   - User account management

## Database Schema

Based on the code, the database schema includes these main tables:

1. **Users**
   - user_id (PK)
   - name
   - email
   - password_hash
   - usertype
   - Fixertype
   - ap_gov_id
   - gov
   - makan
   - created_at

2. **Shop**
   - shopID (PK)
   - shopName
   - description
   - location
   - ap_gov_id
   - gov
   - makan
   - users_id (FK)
   - created_at

3. **GiftCard**
   - GiftCardId (PK)
   - balance
   - start_date
   - end_date
   - is_used
   - users_id (FK)
   - shopID (FK)
   - created_at

4. **Recommendations**
   - recommendation_id (PK)
   - user_id (FK)
   - shopID (FK)

5. **Admin**
   - admin_id (PK)
   - name
   - email
   - password_hash

Additional tables inferred from the controllers:
- Apartments
- Notifications
- Complaints
- Bookings

## Error Handling

1. **Database Connection Errors**
   - Graceful fallback to mock data
   - Clear error messages in the console
   - User-friendly alerts

2. **Input Validation**
   - Form field validation before submission
   - Clear error messages for invalid inputs

3. **Authentication Errors**
   - Secure handling of failed login attempts
   - User-friendly error messages

## Key Features Implementation

### Gift Card Generation
The system generates gift cards based on user shop recommendations:
1. User receives recommendation for a shop
2. Admin selects user and recommended shop
3. Admin sets gift card parameters (balance, dates)
4. System creates gift card and notifies user

### User Management
The system supports multiple user types with different roles:
1. Students: Can book apartments and receive gift cards
2. Fixers: Provide maintenance services (plumbers, electricians, etc.)
3. Apartment Owners: List and manage apartments
4. Shop Owners: Manage shops for gift card redemption

### Dashboard Visualization
Real-time statistics are displayed using:
1. Pie charts for user type distribution
2. Bar charts for fixer type distribution
3. Count metrics for quick overview

### Apartment Finalization
The system allows admins to finalize all bookings for an apartment at once:

**Database Schema Details**
- Uses `users.done` field to track booking status (NULL=pending, 1=finalized, 0=canceled)
- Uses `Apartment.availability` field to track apartment availability (1=available, 0=unavailable)
- Uses `Booked_Appart` table to track all apartment bookings

**Interface Features**
- Displays all apartments with pending bookings (not yet finalized)
- Shows apartment information, location, and current capacity count
- Visual indicators distinguish between full-capacity apartments (green buttons) and partially-filled apartments (blue buttons)
- Tooltips provide additional information about apartment capacity status
- Capacity information displayed as "X of Y" (e.g., "2 of 4" meaning 2 students out of 4 capacity)

**Process Flow**
1. Admin views the list of booked apartments sorted by capacity (full apartments first)
2. Admin selects an apartment to finalize
3. System shows a confirmation dialog with capacity information
   - Full capacity: "This apartment has reached full capacity and is ready to be finalized"
   - Partial capacity: "This apartment has NOT reached full capacity. Finalizing now will mark it as unavailable for further bookings"
4. Upon confirmation, system:
   - Updates `users.done = 1` for ALL students who booked this apartment
   - Updates `Apartment.availability = 0` for the apartment
   - Sends notifications to ALL students who booked this apartment with owner contact details
   - Removes the apartment from the UI table

**Implementation Details**
- Implemented in `ApartmentBookingRepository.java`, `ApartmentBooking.java`, and `ApartmentFinalizationController.java`
- SQL transactions ensure data consistency when updating multiple tables
- Prepared statements prevent SQL injection
- Exception handling ensures graceful error recovery
- The UI is defined in `ApartmentFinalizationView.fxml` with responsive design
- Custom table cell factory dynamically styles buttons based on apartment capacity

## Performance Considerations

1. **Database Optimization**
   - Prepared statements for query efficiency
   - Connection pooling through singleton pattern

2. **UI Responsiveness**
   - Background threads for database operations
   - Progress indicators for long-running tasks

3. **Error Resilience**
   - Graceful degradation when database is unavailable
   - Comprehensive error handling 