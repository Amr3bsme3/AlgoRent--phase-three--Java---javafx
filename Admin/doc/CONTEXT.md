# Admin Subsystem Context File

## Project Overview

This document describes the Admin UI subsystem for a college student apartment booking system. The subsystem provides administrative tools for managing users, apartments, notifications, complaints, gift cards, and generating reports.

## Database Structure

The system uses the following database tables:

- `Users`: Stores information about all system users with usertype to differentiate between:
  - Students
  - Fixers (with Fixertype: Hand Man, Plumber, Electrician, Cleaner)
  - ShopOwners
  - ApartmentOwners
- `Apartment`: Contains apartment listings with approval status
- `Complins`: Tracks user-submitted complaints
- `Shop`: Stores information about shops/markets owned by ShopOwners
- `GiftCard`: Manages gift cards issued to users
- `Offer`: Contains promotional offers from shops
- `Admin`: Stores administrator account details
- `Notifications`: System messages sent by admins to users
- `Chat`: Direct messages between users
- `Booked_Appart`: Records of apartment bookings
- `Fav_Apartment`: Users' favorite apartments
- `Requests`: System requests between users

## Admin Subsystem Features

### 1. Dashboard Statistics
- Real-time count display of:
  - Total registered users (students)
  - Total registered fixers
  - Total apartment owners
  - Total market owners
- Visual representation using charts/graphs
- Auto-refresh capability

### 2. Notification Management
- Create and send notifications to:
  - All users
  - Specific user types (Student, Fixer, ShopOwner, ApartmentOwner)
  - Individual users
- Delete notifications
- Set notification priority
- View notification history

### 3. Complaint Management
- View all complaints from the `Complins` table with filtering options:
  - By priority level
  - By problem type
  - By description keywords
- Generate complaint statistics
- View complaint submitter information

### 4. User Management
- View active users information
  - Personal details
  - Booking history
  - Payment status
  - Activity metrics
- Search users by ID, name, or other parameters
- Copy user information
- Temporarily suspend or reactivate user accounts
- View user recommendations data

### 5. Gift Card System
- Generate gift cards for users based on activity and preferences
- Use the `recommendations` table to identify user preferences
- Gift card generation form with fields:
  - User ID (dropdown or search)
  - Shop/Market ID (based on recommendations)
  - Start date (date picker)
  - End date (date picker)
  - Balance amount
- View and manage existing gift cards
- Track gift card usage and redemption

### 6. Apartment Request Management
- View pending apartment listing requests from owners
- Approve or reject apartment listings
  - Set `show` value in `Apartment` table:
    - 0: Rejected (disappears from admin UI after decision)
    - 1: Pending (default, visible in admin UI)
    - 2: Approved (disappears from admin UI after decision, visible to users)
- Search for specific apartment requests
- Filter requests by date, owner, or location
- Automatic notification to owners upon decision

### 7. Reporting System
- Generate comprehensive PDF reports including:
  - System usage statistics
  - User registration trends
  - Most booked apartments (using BFS algorithm for level-by-level display)
  - Least booked apartments
  - Revenue analysis
  - Complaint resolution metrics
- Interactive graphs for data visualization
- Scheduled automatic report generation
- Export options (PDF, Excel, CSV)

## Technical Implementation

### Database Connection
```java
public class DatabaseConnection {
    private static final String CONNECTION_URL = "jdbc:sqlserver://localhost;databaseName=StudentApartmentBookingDB;integratedSecurity=true;trustServerCertificate=true";
    private static Connection connection = null;
    
    /**
     * Gets a connection to the database using Windows Authentication
     * with trusted server certificate
     */
    public static Connection getConnection() {
        if (connection == null) {
            try {
                // Register the SQL Server JDBC driver
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                
                // Establish connection using Windows Authentication
                // and trusting the server certificate
                connection = DriverManager.getConnection(CONNECTION_URL);
                
                System.out.println("Database connection established successfully.");
            } catch (ClassNotFoundException e) {
                System.err.println("SQL Server JDBC Driver not found: " + e.getMessage());
                e.printStackTrace();
            } catch (SQLException e) {
                System.err.println("Failed to connect to database: " + e.getMessage());
                e.printStackTrace();
            }
        }
        return connection;
    }
    
    /**
     * Closes the database connection
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("Database connection closed.");
            } catch (SQLException e) {
                System.err.println("Error closing database connection: " + e.getMessage());
            }
        }
    }
    
    /**
     * Executes a query and returns a ResultSet
     */
    public static ResultSet executeQuery(String query) throws SQLException {
        Connection conn = getConnection();
        Statement statement = conn.createStatement();
        return statement.executeQuery(query);
    }
    
    /**
     * Executes an update query (INSERT, UPDATE, DELETE)
     */
    public static int executeUpdate(String query) throws SQLException {
        Connection conn = getConnection();
        Statement statement = conn.createStatement();
        return statement.executeUpdate(query);
    }
}
```

### JavaFX Framework
- JavaFX with FXML for UI components
- Separate FXML files for each major functional area
- CSS styling for consistent UI
- Scene Builder compatible design
- Responsive layout accommodating different screen sizes

### Backend
- JavaFX application framework
- MVC architecture
- Data access through repository pattern
- Database connection using JDBC
- Business logic separated into service classes
- Event-driven communication between components

## UI Components
1. **Navigation Sidebar**
   - Dashboard
   - User Management
   - Apartment Requests
   - Notifications
   - Complaints
   - Gift Cards
   - Reports

2. **Dashboard Panel**
   - Statistics widgets showing:
     - Total count of each usertype (Student, Fixer, ShopOwner, ApartmentOwner)
     - Count of each Fixertype (Hand Man, Plumber, Electrician, Cleaner)
   - Quick action buttons
   - System alerts
   - Recent activity feed

3. **User Management Panel**
   - Search by user_id
   - User data grid showing all users
   - Detailed user view with their bookings and favorites
   - Active users filter
   - Copy user information button

4. **Apartment Request Panel**
   - Request queue showing apartments with show = 1
   - Detail view showing apartment information
   - Approve button (sets show = 2)
   - Reject button (sets show = 0)
   - After approval/rejection, apartment disappears from UI

5. **Notification Panel**
   - Notification composer
   - Recipient selector (by usertype)
   - Priority selector
   - Delete notification button

6. **Complaint Management Panel**
   - Complaint list showing all entries from Complins table
   - Filter by priority and problem type
   - Detail view showing full description
   - User information of submitter
   
7. **Gift Card Panel**
   - User recommendation data (from Recommendations table)
   - Gift card generator form with:
     - User ID selector
     - Shop ID selector (filtered by recommendations)
     - Start date picker
     - End date picker
     - Balance input
   - Active gift cards list

8. **Reporting Panel**
   - Most booked apartments report (using BFS algorithm)
   - Least booked apartments report
   - PDF generation option
   - Data visualization graphs

## Database Schema Details

### New Table: recommendations
```sql
CREATE TABLE Recommendations (
    recommendation_id INT IDENTITY(1,1) PRIMARY KEY,
    user_id INT NOT NULL,
    shopID INT NOT NULL,
    frequency INT DEFAULT 1,
    last_visit DATETIME,
    FOREIGN KEY (user_id) REFERENCES Users(user_id),
    FOREIGN KEY (shopID) REFERENCES Shop(shopID)
);
```

### Apartment table details
```sql
-- Already in schema with the show column
-- show INT DEFAULT 1
```
Where:
- show = 0: Rejected (disappears from admin UI after decision)
- show = 1: Pending review (visible in admin UI)
- show = 2: Approved (disappears from admin UI after decision, visible to users)

## Key Functions and Algorithms

### BFS Algorithm for Apartment Booking Display
```java
public List<ApartmentStatistics> generateBookingStatisticsByLevel() {
    List<ApartmentStatistics> result = new ArrayList<>();
    Queue<Apartment> queue = new LinkedList<>();
    
    // Initialize with all root apartments (e.g., those with highest booking counts)
    List<Apartment> rootApartments = apartmentRepository.findTopBookedApartments(10);
    queue.addAll(rootApartments);
    
    // Process level by level
    while (!queue.isEmpty()) {
        int levelSize = queue.size();
        List<ApartmentStatistics> levelStats = new ArrayList<>();
        
        for (int i = 0; i < levelSize; i++) {
            Apartment apartment = queue.poll();
            
            // Get booking count from Booked_Appart table
            int bookingCount = bookedAppartRepository.countByApartmentId(apartment.getApartment_id());
            
            // Create statistics for this apartment
            ApartmentStatistics stats = new ApartmentStatistics(
                apartment.getApartment_id(),
                apartment.getDescription(),
                bookingCount,
                userRepository.findOwnerNameById(apartment.getUsers_id()),
                rateRepository.getAverageRateForApartment(apartment.getApartment_id())
            );
            
            levelStats.add(stats);
            
            // Add next level apartments (e.g., apartments with lower booking counts)
            List<Apartment> nextLevelApartments = apartmentRepository.findRelatedApartments(apartment.getApartment_id());
            queue.addAll(nextLevelApartments);
        }
        
        // Sort level by booking count (descending)
        levelStats.sort((a, b) -> Integer.compare(b.getBookingCount(), a.getBookingCount()));
        result.addAll(levelStats);
    }
    
    return result;
}
```

### Gift Card Generation Logic
```java
public GiftCard generateGiftCard(int userId, int shopId, LocalDate startDate, LocalDate endDate, int balance) {
    // Validate user exists and is active
    Users user = userRepository.findById(userId);
    if (user == null) {
        throw new IllegalArgumentException("User not found");
    }
    
    // Validate shop exists in recommendations
    Recommendation recommendation = recommendationRepository.findByUserAndShop(userId, shopId);
    if (recommendation == null) {
        throw new IllegalArgumentException("Shop is not in user's recommendations");
    }
    
    // Create gift card
    GiftCard giftCard = new GiftCard();
    giftCard.setUsers_id(userId);
    giftCard.setShopID(shopId);
    giftCard.setStart_date(startDate);
    giftCard.setEnd_date(endDate);
    giftCard.setBalance(balance);
    
    // Save to database
    giftCardRepository.save(giftCard);
    
    // Create notification for user
    Notifications notification = new Notifications();
    notification.setAdmin_id(getCurrentAdminId());
    notification.setUserType(user.getUsertype());
    notification.setPriority(1); // High priority
    notification.setMessage("You've received a gift card for " + 
                           shopRepository.findById(shopId).getShopName() + 
                           " with balance " + balance);
    notification.setCreated_at(LocalDateTime.now());
    notificationRepository.save(notification);
    
    return giftCard;
}
```

## Interface Mockups

1. **Dashboard View**
   - Statistics cards at top
   - Recent activity timeline
   - Quick navigation cards to major functions
   - System status indicators

2. **User Management View**
   - Search bar at top
   - Filter options (dropdown)
   - User list table with columns:
     - ID
     - Name
     - Email
     - Status
     - Registration Date
     - Actions
   - Detailed user panel appearing on selection

3. **Gift Card Generation View**
   - Form panel with:
     - User ID search/select
     - Shop recommendations dropdown (populated based on user)
     - Date pickers for validity period
     - Balance input
     - Generate button
   - Gift card preview
   - Recent gift cards list

4. **Apartment Request View**
   - Queue of pending requests
   - Request details panel with:
     - Apartment images
     - Owner information
     - Description
     - Pricing
     - Location
   - Approve/Reject buttons
   - History of processed requests

5. **Reports View**
   - Report type selection tabs
   - Parameter adjustment panel
   - Interactive graph display
   - Export options toolbar
   - Schedule report option

## Security Considerations

1. **Authentication**
   - Admin-specific login
   - Role-based access control
   - Session timeout
   - Activity logging

2. **Authorization**
   - Function-level permissions
   - Data access restrictions
   - Audit trails for sensitive operations

3. **Data Protection**
   - Encryption of sensitive user data
   - Secure storage of payment information
   - Compliance with data protection regulations
   - Privacy-focused design

## Implementation Plan

1. **Phase 1: Core Framework**
   - Basic UI setup
   - Database connection
   - Authentication system
   - Dashboard statistics

2. **Phase 2: User & Apartment Management**
   - User listing and details
   - Apartment approval workflow
   - Search and filter functionality

3. **Phase 3: Notifications & Complaints**
   - Notification system
   - Complaint management
   - Status tracking

4. **Phase 4: Gift Cards & Recommendations**
   - Recommendation data collection
   - Gift card generation
   - Usage tracking

5. **Phase 5: Reporting System**
   - Statistics gathering
   - Graph visualization
   - PDF export
   - BFS implementation for apartment ranking

## Dependencies

- JavaFX 17+
- Microsoft SQL Server JDBC Driver (mssql-jdbc-12.4.0.jre11.jar)
- JFreeChart for graphing capabilities
- Apache PDFBox for PDF generation
- FontAwesomeFX for icons
- ControlsFX for advanced UI controls
- iText for PDF manipulation

### Database Driver Configuration
To enable Windows Authentication:
1. Add the SQL Server JDBC driver to your project dependencies
2. Include the `mssql-jdbc_auth-12.4.0.x64.dll` in your project's library path (for 64-bit systems)
3. Configure VM options if necessary: `-Djava.library.path=./path/to/auth/dll`

The `trustServerCertificate=true` parameter in the connection string bypasses certificate validation, which is useful in development environments. For production, consider configuring proper SSL certificates.

## Additional Considerations

1. **Scalability**
   - Design to handle growing number of users
   - Performance optimization for large datasets
   - Pagination for large result sets

2. **Maintainability**
   - Well-documented code
   - Modular design
   - Unit tests for core functionality
   - Logging for debugging

3. **Extensibility**
   - Plugin architecture for future features
   - Configuration-driven behavior
   - API endpoints for potential integrations
