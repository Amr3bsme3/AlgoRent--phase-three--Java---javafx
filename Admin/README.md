# College Student Apartment Booking System - Admin Subsystem

This JavaFX application is the admin interface for managing the College Student Apartment Booking System. It provides administrators with tools to manage users, gift cards, apartments, and monitor system activity.

## Prerequisites

- Java Development Kit (JDK) 11 or newer
- Microsoft SQL Server (with Windows Authentication)
- Maven for dependency management
- Git (optional, for version control)

## Database Setup

1. Set up a SQL Server instance with Windows Authentication
2. Create a database named `AlgoRent_oop` (updated from previous `CollegeApartmentBooking`)
3. Run the SQL scripts located in the `sql/` directory to create the necessary tables

### Migration from CollegeApartmentBooking

If you're migrating from the previous database system:

1. Run the migration script to create the new database:
   ```
   migrate_to_algorent.bat
   ```

2. This will create the new database structure with all required tables and constraints

## Application Setup

1. Clone the repository (or download and extract the ZIP file)
   ```
   git clone <repository-url>
   ```

2. Navigate to the project directory
   ```
   cd javafxproj
   ```

3. Build the project using Maven
   ```
   mvn clean install
   ```

4. Run the application
   ```
   mvn javafx:run
   ```

## Database Configuration

The application is configured to connect to a SQL Server database using Windows Authentication. If you need to modify the connection settings, update the following information in `DatabaseConnection.java`:

```java
private static final String CONNECTION_URL = "jdbc:sqlserver://localhost;databaseName=AlgoRent_oop;integratedSecurity=true;trustServerCertificate=true";
```

## Default Admin Login

The application generates a default admin account with the following credentials:
- Username: admin
- Password: admin

The password hash is generated in the `AdminApplication.main()` method. You can modify this to create different admin accounts.

## Application Features

### Dashboard
- View statistics about users, apartments, and system activity
- Monitor key metrics with visual charts

### Admin Authentication and Action Tracking
- Dynamic admin ID system for proper attribution of all admin actions
- Login authenticates admin credentials and retrieves the specific admin ID from the database
- All admin actions (notifications, approvals, finalizing bookings, etc.) are properly attributed to the logged-in admin
- Session management maintains admin identity across all operations

### User Management
- View and manage system users (students, fixers, apartment owners, shop owners)
- Activate/deactivate user accounts
- View user details

### Apartment Requests
- Review and manage apartment booking requests
- Approve/reject apartment requests
- View apartment details

### Apartment Finalization
- Finalize all bookings for an apartment at once
- Visual indicators highlight apartments that have reached full capacity
- Confirmation dialog provides capacity information before finalizing
- Update apartment availability and status for all students who booked the apartment
- Automatically send notifications to all students with apartment owner contact information
- Track capacity status of apartment bookings

### Gift Card Management
- Generate gift cards for students based on recommendations
- Track gift card usage and expiration
- Filter and view gift cards by status

### Notifications
- Manage system notifications
- Send notifications to users
- View notification history

### Complaints
- Review and respond to user complaints
- Track complaint status
- Assign complaints to fixers

### Reports
- Generate system reports
- Export data for analysis
- View statistics and trends

## Troubleshooting

### Database Connection Issues
- Ensure SQL Server is running and accepting connections
- Verify Windows Authentication is enabled
### Database Connection Issues
- The application will fall back to mock data if the database is unavailable

### Application Not Starting
- Check Java version with `java -version`
- Ensure Maven is installed and working with `mvn -version`
- Verify all dependencies are available

## License

This project is proprietary and confidential. All rights reserved.

## Contact

For support or questions, contact the system administrator. 