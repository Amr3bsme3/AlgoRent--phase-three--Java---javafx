# AlgoRent

AlgoRent is a comprehensive Java & JavaFX-based platform designed to streamline the student housing and living experience. It creates a unified ecosystem connecting students (Customers) with apartment owners, shop owners, and maintenance professionals (Fixers).

## Project Demo & Explanation

[![AlgoRent Project Explanation](https://img.youtube.com/vi/9Bij6fYCDgM/0.jpg)](https://youtu.be/9Bij6fYCDgM?si=AVrupsxSzltJb4fh)

**▶️ [Watch the Full Project Explanation on YouTube](https://youtu.be/9Bij6fYCDgM?si=AVrupsxSzltJb4fh)**

---

## Project Structure

The solution is architected as three distinct, interconnected applications:

### 1. Admin Subsystem (`/Admin`)

The central command center for platform administrators to oversee and manage the entire ecosystem.

* **User Management**: Administration of all user types (Students, Fixers, Shop Owners, Apartment Owners).
* **Booking Management**: Finalization of apartment bookings and capacity tracking.
* **Incentives**: Generation and management of promotional Gift Cards and Recommendations.
* **Analytics**: Dashboard for tracking system statistics and user distribution.
* **Complaints**: Centralized handling of user complaints and tickets.

### 2. Customer Subsystem (`/Customer`)

The tenant-facing application designed for students.

* **Accommodation**: Search and book apartments.
* **Smart Assistant**: Integrated **ChatBot** for instant support and queries.
* **Essential Services**:
  * **Health Facility Finder**: Locate nearby medical services.
  * **Job Search**: Features for finding student jobs.
* **Maintenance**: Report issues and request repair services.
* **Maps Integration**: Interactive maps for locating apartments and facilities.
* **Social**: View recommendations and offers.

### 3. Partner Subsystem (`/Fixers`)

*Note: While named 'Fixers', this module serves as the **Partner Application** for all service providers and owners.*

This application adapts its interface based on the logged-in user role:

* **Apartment Owners**:
  * Add and manage apartment listings.
  * Receive notifications for new bookings.
* **Shop Owners**:
  * Register and manage shops.
  * Create and broadcast offers.
  * **Scan Gift Cards**: Validate and redeem student gift cards.
* **Fixers (Maintenance Workers)**:
  * Receive and accept maintenance job requests.
  * Manage job status and complaints.
  * View ratings and history.

---

## Technical Highlights

* **Architecture**: Follows the **Model-View-Controller (MVC)** design pattern for clean separation of concerns.
* **User Interface**: Built with **JavaFX**, utilizing libraries like `ControlsFX` and `BootstrapFX` for a modern, responsive feel.
* **Security**:
  * **Multi-Layer Encryption**: Custom security implementations for data protection.
  * **Polynomial Obfuscator**: Advanced logic for securing sensitive operations.
* **Data Persistence**: Robust SQL database integration via Repository patterns.

---

## Getting Started

Each subsystem is a separate Maven project. To run the applications:

1. Open the project in your IDE (IntelliJ IDEA or Eclipse).
2. Navigate to the specific module (e.g., `Admin`, `Customer`, or `Fixers`).
3. Locate the main Application class in the `src` folder (e.g., `AdminApplication.java`, `HelloApplication.java`).
4. Run the main class to launch that specific subsystem.
