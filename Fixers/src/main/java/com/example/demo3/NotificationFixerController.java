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

public class NotificationFixerController extends BaseController {

    @FXML private Button dashboardButton;
    @FXML private Button acceptedRequestsButton;
    @FXML private Button requestsButton;
    @FXML private Button notificationsButton;
    @FXML private Button rateButton1;
    @FXML private Button logoutButton;
    @FXML private Button complaintsButton;

    @FXML private TableView<Notification> notificationsTable;
    @FXML private TableColumn<Notification, Number> notificationIdColumn;
    @FXML private TableColumn<Notification, Number> priorityColumn;
    @FXML private TableColumn<Notification, Number> adminIdColumn;
    @FXML private TableColumn<Notification, String> messageColumn;
    @FXML private TableColumn<Notification, String> userTypeColumn;
    @FXML private TableColumn<Notification, String> createdAtColumn;


    private ObservableList<Notification> notificationsData = FXCollections.observableArrayList();

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final String ACTIVE_STYLE = "-fx-background-color: #3B82F6; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: white; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String INACTIVE_STYLE = "-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #D1D5DB; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;";

    @FXML
    public void initialize() {
        setButtonStyles(notificationsButton);

        // Setup button actions
        dashboardButton.setOnAction(event -> openHomePageScene());
        acceptedRequestsButton.setOnAction(event -> openAcceptedRequestsScene());
        requestsButton.setOnAction(event -> openRequestsPageScene());
        rateButton1.setOnAction(event -> openratePageScene());
        complaintsButton.setOnAction(event -> openComplaintsScene());
        notificationsButton.setOnAction(event -> openNotificationsScene());
        logoutButton.setOnAction(event -> logout());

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

    private void setButtonStyles(Button activeButton) {
        dashboardButton.setStyle(INACTIVE_STYLE);
        acceptedRequestsButton.setStyle(INACTIVE_STYLE);
        requestsButton.setStyle(INACTIVE_STYLE);
        notificationsButton.setStyle(INACTIVE_STYLE);
        logoutButton.setStyle("-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #EF4444; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;");

        activeButton.setStyle(ACTIVE_STYLE);
    }

    private void loadNotifications() {
        notificationsData.clear();
        System.out.println("Loading notifications for userId: " + currentUserId);
        try (Connection connection = DatabaseConnection.getConnection()) {
            if (connection != null) {
                System.out.println("Database connection successful");
            } else {
                System.err.println("Database connection is null");
                showAlert("Database Error", "Failed to connect to the database.", Alert.AlertType.ERROR);
                return;
            }

            String sql = "SELECT notification_id, priority, admin_id, message, userType, created_at " +
                    "FROM [AlgoRent_oop].[dbo].[Notifications] " +
                    "WHERE userType = 'Fixer'";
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
            notificationsTable.refresh();
            System.out.println("Notifications loaded into table: " + notificationsData.size());

            if (notificationsData.isEmpty()) {
                showAlert("Info", "No notifications found for Fixers.", Alert.AlertType.INFORMATION);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("SQLException occurred: " + e.getMessage());
            showAlert("Database Error", "Failed to load notifications: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/FixerHomepage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) dashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Fixer Homepage");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Fixer Homepage: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAcceptedRequestsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AcceptedRequests.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) acceptedRequestsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Accepted Requests");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Accepted Requests: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openRequestsPageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/RequestsPage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) requestsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Requests");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Requests Page: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }
    void openratePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/FixerRatingView.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) rateButton1.getScene().getWindow();
            stage.setScene(new Scene(root, 400, 500));
            stage.setTitle("Requests");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Requests Page: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }




    void openNotificationsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/NotificationFixer.fxml"));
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


    void openComplaintsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/FixerComplaints.fxml"));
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