package com.example.dashboard;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SettingsController {

    @FXML
    private Button saleListButton;
    @FXML
    private Button reportsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button analyticsButton;
    @FXML
    private Button ticketsButton;
    @FXML
    private Button dashboardButton;
    @FXML
    private Button usersButton;
    @FXML
    private Button historyButton;

    @FXML
    private Button services_button;

    @FXML
    private Label giftCardTitle;
    @FXML
    private Label giftCardBalance;
    @FXML
    private Label giftCardPercentage;
    @FXML
    private Label giftCardIdLabel;
    @FXML
    private Label giftCardStartDate;
    @FXML
    private Label giftCardEndDate;
    @FXML
    private Label giftCardShopId;
    @FXML
    private Label giftCardDetails;
    @FXML
    private Button Complain_button;

    @FXML
    private Button toprate_button;

    @FXML
    private Button rec_button1;

    private int userId = SessionManager.getInstance().getUserId();

    public void initialize() {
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
        Complain_button.setOnAction(actionEvent -> openComplainScene());
        rec_button1.setOnAction(actionEvent -> openRecScene());


        // Load gift card data
        loadGiftCardData();
    }

    private void loadGiftCardData() {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT TOP 1000 g.[GiftCardId], g.[balance], g.[start_date], g.[end_date], s.[shopName] " +
                             "FROM [AlgoRent_oop].[dbo].[GiftCard] g " +
                             "LEFT JOIN [AlgoRent_oop].[dbo].[Shop] s ON g.[shopID] = s.[shopID] " +
                             "WHERE g.[users_id] = ?")) {

            // Validate userId
            if (userId <= 0) {
                System.err.println("Invalid userId: " + userId);
                setDefaultGiftCardValues();
                return;
            }

            // Set parameter to prevent SQL injection
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int giftCardId = rs.getInt("GiftCardId");
                double balance = rs.getDouble("balance");
                String startDate = rs.getString("start_date");
                String endDate = rs.getString("end_date");
                String shopName = rs.getString("shopName");

                giftCardBalance.setText(String.format("Balance: $%.2f", balance));
                giftCardIdLabel.setText("ID: " + giftCardId);
                giftCardStartDate.setText("Start Date: " + (startDate != null ? startDate : "N/A"));
                giftCardEndDate.setText("End Date: " + (endDate != null ? endDate : "N/A"));
                giftCardShopId.setText("Shop: " + (shopName != null ? shopName : "N/A"));
                giftCardPercentage.setText("+60.0%"); // Replace with actual logic
            } else {
                System.out.println("No gift card found for userId: " + userId);
                setDefaultGiftCardValues();
            }
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            setDefaultGiftCardValues();
        }
    }

    private void setDefaultGiftCardValues() {
        giftCardBalance.setText("Balance: $0.00");
        giftCardIdLabel.setText("ID: N/A");
        giftCardStartDate.setText("Start Date: N/A");
        giftCardEndDate.setText("End Date: N/A");
        giftCardShopId.setText("Shop: N/A");
        giftCardPercentage.setText("+0.0%");
    }

    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage)usersButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Apartments View");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading User View");
        }
    }

    void openhistoryScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("History.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage)historyButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("History");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading History View");
        }
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("HomePage.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage)dashboardButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Home Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading History View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage)analyticsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Analytics");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Analytics View");
        }
    }

    void openTicketScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Ticket.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage)ticketsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Ticket Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Analytics View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage)saleListButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("SaleList Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading SaleList View");
        }
    }

    void openReportsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("map-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage)reportsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("reports Page   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage)settingsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Settings Page");
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Settings View");
        }
    }


    void openServicesScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("services.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) services_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("services Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading services View");
        }
    }


    void openChatBotScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("ChatBot.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) toprate_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("services Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading services View");
        }
    }



    void openComplainScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Complain.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) Complain_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Complain Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Complain View");
        }
    }


    void openRecScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Recomendation.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) rec_button1.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Complain Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Complain View");
        }
    }





}