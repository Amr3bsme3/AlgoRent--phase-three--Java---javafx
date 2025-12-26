package com.example.demo3;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class NotificationApartmentController extends BaseController {

    @FXML private Button dashboardButton;
    @FXML private Button usersButton;
    @FXML private Button showApartmentButton;
    @FXML private Button complaintsButton;
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;

    @FXML private TableView<Notification> notificationsTable;
    @FXML private TableColumn<Notification, Number> notificationIdColumn;
    @FXML private TableColumn<Notification, Number> priorityColumn;
    @FXML private TableColumn<Notification, Number> adminIdColumn;
    @FXML private TableColumn<Notification, String> messageColumn;
    @FXML private TableColumn<Notification, String> userTypeColumn;
    @FXML private TableColumn<Notification, String> createdAtColumn;

    private ObservableList<Notification> notificationsData = FXCollections.observableArrayList();

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @FXML
    public void initialize() {
        System.out.println("Initializing NotificationApartmentController");

        // Initialize sidebar buttons
        setupSidebarButtons();

        // Setup Notifications Table Columns
        notificationIdColumn.setCellValueFactory(cellData -> cellData.getValue().notificationIdProperty());
        priorityColumn.setCellValueFactory(cellData -> cellData.getValue().priorityProperty());
        adminIdColumn.setCellValueFactory(cellData -> cellData.getValue().adminIdProperty());
        messageColumn.setCellValueFactory(cellData -> cellData.getValue().messageProperty());
        userTypeColumn.setCellValueFactory(cellData -> cellData.getValue().userTypeProperty());
        createdAtColumn.setCellValueFactory(cellData -> cellData.getValue().createdAtProperty());

        // Load data if userId is set
        if (currentUserId != 0) {
            System.out.println("User ID set, loading data: " + currentUserId);
            loadNotifications();
        } else {
            System.out.println("User ID not set");
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        System.out.println("initializeAfterUserIdSet called with userId: " + currentUserId);
        loadNotifications();
    }

    private void setupSidebarButtons() {
        if (dashboardButton != null) {
            dashboardButton.setOnAction(event -> openHomePageScene());
        } else {
            System.err.println("Error: dashboardButton is null!");
        }

        if (usersButton != null) {
            usersButton.setOnAction(event -> openAddApartmentScene());
        } else {
            System.err.println("Error: usersButton is null!");
        }

        if (showApartmentButton != null) {
            showApartmentButton.setOnAction(event -> openShowApartmentScene());
        } else {
            System.err.println("Error: showApartmentButton is null!");
        }

        if (complaintsButton != null) {
            complaintsButton.setOnAction(event -> openComplaintsScene());
        } else {
            System.err.println("Error: complaintsButton is null!");
        }

        if (notificationsButton != null) {
            notificationsButton.setOnAction(event -> openNotificationsScene());
        } else {
            System.err.println("Error: notificationsButton is null!");
        }

        if (logoutButton != null) {
            logoutButton.setOnAction(event -> logout());
        } else {
            System.err.println("Error: logoutButton is null!");
        }
    }

    private void loadNotifications() {
        notificationsData.clear();
        System.out.println("Loading notifications for userId: " + currentUserId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            // Test database connection
            if (connection != null) {
                System.out.println("Database connection successful");
            } else {
                System.err.println("Database connection is null");
                showAlert("Database Error", "Failed to connect to the database.", Alert.AlertType.ERROR);
                return;
            }

            String sql = "SELECT notification_id, priority, admin_id, message, userType, created_at " +
                    "FROM [AlgoRent_oop].[dbo].[Notifications] " +
                    "WHERE userType = 'ApartmentOwner'";
            System.out.println("Executing query: " + sql);
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();

            int rowCount = 0;
            while (resultSet.next()) {
                rowCount++;
                String createdAt = resultSet.getTimestamp("created_at") != null ?
                        resultSet.getTimestamp("created_at").toLocalDateTime().format(DATE_FORMATTER) : "N/A";
                Notification notification = new Notification(
                        resultSet.getInt("notification_id"),
                        resultSet.getInt("priority"),
                        resultSet.getInt("admin_id"),
                        resultSet.getString("message"),
                        resultSet.getString("userType"),
                        createdAt
                );
                notificationsData.add(notification);
                System.out.println("Added notification: ID=" + notification.notificationIdProperty().get() + ", Message=" + notification.messageProperty().get());
            }
            System.out.println("Total notifications retrieved: " + rowCount);

            notificationsTable.setItems(notificationsData);
            notificationsTable.refresh(); // Force table refresh
            System.out.println("Notifications loaded into table: " + notificationsData.size());

            if (notificationsData.isEmpty()) {
                showAlert("Info", "No notifications found for Apartment Owners.", Alert.AlertType.INFORMATION);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQLException occurred: " + e.getMessage());
            showAlert("Database Error", "Failed to load notifications: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/HomePage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) dashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Home Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Home Page: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAddApartmentScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddApartment.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) usersButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Apartment");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Add Apartment: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openShowApartmentScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/DisplayApartments.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) showApartmentButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Display Apartments");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Display Apartments: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openComplaintsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/Complaints.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) complaintsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Complaints");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Complaints: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openNotificationsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/NotificationApartment.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) notificationsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Notifications");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Notifications: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void logout() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/login.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 450, 580));
            stage.setTitle("Login");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Login: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Model class for Notification
    public static class Notification {
        private final SimpleIntegerProperty notificationId;
        private final SimpleIntegerProperty priority;
        private final SimpleIntegerProperty adminId;
        private final SimpleStringProperty message;
        private final SimpleStringProperty userType;
        private final SimpleStringProperty createdAt;

        public Notification(int notificationId, int priority, int adminId, String message, String userType, String createdAt) {
            this.notificationId = new SimpleIntegerProperty(notificationId);
            this.priority = new SimpleIntegerProperty(priority);
            this.adminId = new SimpleIntegerProperty(adminId);
            this.message = new SimpleStringProperty(message != null ? message : "N/A");
            this.userType = new SimpleStringProperty(userType != null ? userType : "N/A");
            this.createdAt = new SimpleStringProperty(createdAt);
        }

        public SimpleIntegerProperty notificationIdProperty() {
            return notificationId;
        }

        public SimpleIntegerProperty priorityProperty() {
            return priority;
        }

        public SimpleIntegerProperty adminIdProperty() {
            return adminId;
        }

        public SimpleStringProperty messageProperty() {
            return message;
        }

        public SimpleStringProperty userTypeProperty() {
            return userType;
        }

        public SimpleStringProperty createdAtProperty() {
            return createdAt;
        }
    }
}