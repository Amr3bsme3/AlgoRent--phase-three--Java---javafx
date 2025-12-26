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

public class NotificationOffersController extends BaseController {

    @FXML private Button shopDashboardButton;
    @FXML private Button addShopButton;
    @FXML private Button addOfferButton;
    @FXML private Button scanGiftCardButton;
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
        System.out.println("Initializing NotificationOffersController");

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
        if (shopDashboardButton != null) {
            shopDashboardButton.setOnAction(event -> openShopHomepageScene());
        } else {
            System.err.println("Error: shopDashboardButton is null!");
        }

        if (addShopButton != null) {
            addShopButton.setOnAction(event -> openAddShopScene());
        } else {
            System.err.println("Error: addShopButton is null!");
        }

        if (addOfferButton != null) {
            addOfferButton.setOnAction(event -> openAddOfferScene());
        } else {
            System.err.println("Error: addOfferButton is null!");
        }

        if (scanGiftCardButton != null) {
            scanGiftCardButton.setOnAction(event -> openScanGiftCardScene());
        } else {
            System.err.println("Error: scanGiftCardButton is null!");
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
        try (Connection connection = DatabaseConnection.getConnection()) {
            String sql = "SELECT notification_id, priority, admin_id, message, userType, created_at " +
                    "FROM [AlgoRent_oop].[dbo].[Notifications] " +
                    "WHERE userType = 'ShopOwner'";
            PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet resultSet = statement.executeQuery();
            while (resultSet.next()) {
                String createdAt = resultSet.getTimestamp("created_at") != null ?
                        resultSet.getTimestamp("created_at").toLocalDateTime().format(DATE_FORMATTER) : "N/A";
                notificationsData.add(new Notification(
                        resultSet.getInt("notification_id"),
                        resultSet.getInt("priority"),
                        resultSet.getInt("admin_id"),
                        resultSet.getString("message"),
                        resultSet.getString("userType"),
                        createdAt
                ));
            }
            notificationsTable.setItems(notificationsData);
            System.out.println("Notifications loaded: " + notificationsData.size());
            if (notificationsData.isEmpty()) {
                showAlert("Info", "No notifications found for Shop Owners.", Alert.AlertType.INFORMATION);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to load notifications: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // Navigation methods (reused from ShopOwnerHomepageController)
    void openShopHomepageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("ShopOwnerHomepage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) shopDashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Shop Owner Homepage");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Shop Owner Homepage: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAddShopScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("AddShop.fxml"));
            Parent root = fxmlLoader.load();
            AddShopController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(null);
            Stage stage = (Stage) addShopButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Shop");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Add Shop: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openAddOfferScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("AddOffer.fxml"));
            Parent root = fxmlLoader.load();
            AddOfferController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(null);
            Stage stage = (Stage) addOfferButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Offer");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Add Offer: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openScanGiftCardScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("ScanGiftCard.fxml"));
            Parent root = fxmlLoader.load();
            ScanGiftCardController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(null);
            Stage stage = (Stage) scanGiftCardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Scan Gift Card");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Scan Gift Card: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    void openNotificationsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("notifications_offers.fxml"));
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
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("login.fxml"));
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