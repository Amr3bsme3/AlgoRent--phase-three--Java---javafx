package com.example.dashboard;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class HomePageController {
    @FXML private Label welcomeLabel;
    @FXML private Button analyticsButton;
    @FXML private Button dashboardButton;
    @FXML private Button usersButton;
    @FXML private Button historyButton;
    @FXML private Button ticketsButton;
    @FXML private Button saleListButton;
    @FXML private Button reportsButton;
    @FXML private Button settingsButton;
    @FXML private Button Complain_button;
    @FXML private Button services_button;
    @FXML private Button toprate_button;
    @FXML private Button rec_button1;
    @FXML private Button notificationButton;

    public void initialize() {
        System.out.println("Initializing HomePageController with userId: " + getUserId());
        usersButton.setOnAction(event -> openUserScene());
        historyButton.setOnAction(event -> openhistoryScene());
        dashboardButton.setOnAction(event -> openHomePageScene());
        analyticsButton.setOnAction(event -> openAnalyticsScene());
        ticketsButton.setOnAction(event -> openTicketScene());
        saleListButton.setOnAction(event -> openSaleListScene());
        reportsButton.setOnAction(event -> openReportsScene());
        settingsButton.setOnAction(event -> openSettingsScene());
        services_button.setOnAction(event -> openServicesScene());
        toprate_button.setOnAction(event -> openChatBotScene());
        Complain_button.setOnAction(event -> openComplainScene());
        rec_button1.setOnAction(event -> openRecScene());
        notificationButton.setOnAction(event -> showNotificationOptions());
    }

    // Get userId dynamically from SessionManager
    private int getUserId() {
        return SessionManager.getInstance().getUserId();
    }

    private void showNotificationOptions() {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem personalNotifications = new MenuItem("My Notifications");
        MenuItem allNotifications = new MenuItem("All Student Notifications");

        personalNotifications.setOnAction(e -> showPersonalNotifications());
        allNotifications.setOnAction(e -> showAllStudentNotifications());

        contextMenu.getItems().addAll(personalNotifications, allNotifications);
        contextMenu.show(notificationButton, notificationButton.getScene().getWindow().getX() + notificationButton.getLayoutX(),
                notificationButton.getScene().getWindow().getY() + notificationButton.getLayoutY() + notificationButton.getHeight());
    }

    private void showPersonalNotifications() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            int userId = getUserId(); // Get userId dynamically
            System.out.println("Fetching personal notifications for userId: " + userId);
            String query = "SELECT notification_id, priority, admin_id, user_id, message, created_at " +
                    "FROM Notifications_Users WHERE user_id = ?";
            System.out.println("Executing query: " + query + " with userId = " + userId);

            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("My Notifications");
            dialog.setHeaderText("Your Personal Notifications");

            ListView<String> listView = new ListView<>();
            int notificationCount = 0;
            while (rs.next()) {
                notificationCount++;
                String notification = String.format("ID: %d | Priority: %s | From Admin ID: %d | Message: %s | Date: %s",
                        rs.getInt("notification_id"),
                        rs.getString("priority"),
                        rs.getInt("admin_id"),
                        rs.getString("message"),
                        rs.getTimestamp("created_at").toString());
                listView.getItems().add(notification);
                System.out.println("Notification found: " + notification);
            }

            System.out.println("Found " + notificationCount + " notifications for userId: " + userId);

            if (notificationCount == 0) {
                listView.getItems().add("There isn't any notification in your account.");
            }

            dialog.getDialogPane().setContent(listView);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
            dialog.showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("SQLException: " + e.getMessage());
            showAlert("Error", "Failed to load personal notifications: " + e.getMessage());
        }
    }

    private void showAllStudentNotifications() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT notification_id, priority, admin_id, message, userType, created_at " +
                    "FROM Notifications WHERE userType = 'Student'";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();

            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("All Student Notifications");
            dialog.setHeaderText("Notifications for Students");

            ListView<String> listView = new ListView<>();
            int notificationCount = 0;
            while (rs.next()) {
                notificationCount++;
                String notification = String.format("ID: %d | Priority: %s | Message: %s | Date: %s",
                        rs.getInt("notification_id"),
                        rs.getString("priority"),
                        rs.getString("message"),
                        rs.getTimestamp("created_at").toString());
                listView.getItems().add(notification);
            }

            if (notificationCount == 0) {
                listView.getItems().add("No notifications found for students.");
            }

            dialog.getDialogPane().setContent(listView);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.OK);
            dialog.showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load student notifications: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Update all navigation methods to use getUserId()
    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) usersButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Apartments View " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading User View");
        }
    }

    void openhistoryScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("History.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) historyButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("History " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading History View");
        }
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("HomePage.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) dashboardButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Home Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading Home Page View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) analyticsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Analytics " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading Analytics View");
        }
    }

    void openTicketScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Ticket.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) ticketsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Ticket Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading Ticket View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) saleListButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("SaleList Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading SaleList View");
        }
    }

    void openReportsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("map-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) reportsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Reports Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading Reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) settingsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Settings Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading Settings View");
        }
    }

    void openServicesScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("services.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) services_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Services Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading Services View");
        }
    }

    void openChatBotScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("ChatBot.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) toprate_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("ChatBot Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading ChatBot View");
        }
    }

    void openComplainScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Complain.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) Complain_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Complain Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading Complain View");
        }
    }

    void openRecScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Recomendation.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) rec_button1.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Recommendation Page " + getUserId());
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Error loading Recommendation View");
        }
    }
}