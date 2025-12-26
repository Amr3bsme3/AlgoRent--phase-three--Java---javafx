package com.example.dashboard;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HistoryController {

    @FXML
    private Button dashboardButton;
    @FXML
    private Button usersButton;
    @FXML
    private Button historyButton;
    @FXML
    private Button analyticsButton;
    @FXML
    private Button ticketsButton;
    @FXML
    private Button saleListButton;
    @FXML
    private Button reportsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button sortByEndDateButton;
    @FXML
    private Button sortByDiscountButton;
    @FXML
    private FlowPane offerCardsContainer;
    @FXML
    private Button toprate_button;
    @FXML
    private Button Complain_button;
    @FXML
    private Button services_button;

    @FXML
    private Button rec_button1;

    private List<Offer> offers;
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
        sortByEndDateButton.setOnAction(event -> sortOffersByEndDate());
        sortByDiscountButton.setOnAction(event -> sortOffersByDiscount());
        services_button.setOnAction(event -> openServicesScene());
        toprate_button.setOnAction(event -> openChatBotScene());
        Complain_button.setOnAction(actionEvent -> openComplainScene());
        rec_button1.setOnAction(actionEvent -> openRecScene());

        loadOffers();
    }

    private void loadOffers() {
        offers = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT o.Discount_percentage, o.start_date, o.end_date, o.shopID, s.shopName " +
                    "FROM [AlgoRent_oop].[dbo].[Offer] o " +
                    "JOIN [AlgoRent_oop].[dbo].[Shop] s ON o.shopID = s.shopID";
            PreparedStatement stmt = conn.prepareStatement(query);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                LocalDate startDate = rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null;
                LocalDate endDate = rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null;

                if (startDate == null || endDate == null) {
                    System.out.println("Skipping offer with null dates for shopID: " + rs.getInt("shopID"));
                    continue;
                }

                Offer offer = new Offer(
                        rs.getDouble("Discount_percentage"),
                        startDate,
                        endDate,
                        rs.getInt("shopID"),
                        rs.getString("shopName")
                );
                offers.add(offer);
            }
            displayOffers();
        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert("Error loading offers from database");
        }
    }

    private void displayOffers() {
        offerCardsContainer.getChildren().clear();
        for (Offer offer : offers) {
            VBox card = createOfferCard(offer);
            offerCardsContainer.getChildren().add(card);
        }
    }

    private VBox createOfferCard(Offer offer) {
        VBox card = new VBox(5);
        card.setPrefSize(210, 179);
        card.setStyle("-fx-background-color: #FFFFFF; -fx-padding: 15; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 3, 3);");

        Label offerLabel = new Label("Offer");
        offerLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #555555; -fx-font-family: 'Segoe UI';");

        Label shopNameLabel = new Label(offer.getShopName());
        shopNameLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI';");

        HBox percentageBox = new HBox(10);
        percentageBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Region circle = new Region();
        circle.setStyle("-fx-border-color: #2196F3; -fx-border-width: 5; -fx-border-radius: 30; -fx-min-width: 60; -fx-min-height: 60; -fx-max-width: 60; -fx-max-height: 60;");
        Label percentageLabel = new Label("+" + offer.getDiscountPercentage() + "%");
        percentageLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #2196F3; -fx-font-weight: bold; -fx-font-family: 'Segoe UI';");
        percentageBox.getChildren().addAll(circle, percentageLabel);

        HBox actionBox = new HBox(10);
        actionBox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label detailsLabel = new Label("Details");
        detailsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #2196F3; -fx-font-family: 'Segoe UI'; -fx-cursor: hand;");
        detailsLabel.setPrefSize(97, 18);
        detailsLabel.setOnMouseClicked(event -> showOfferDetails(offer));

        // Favorite Button
        boolean isFavorited = isShopFavorited(offer.getShopID());
        Label favoriteLabel = new Label(isFavorited ? "★" : "☆");
        favoriteLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: " + (isFavorited ? "#FFD700" : "#555555") + "; -fx-font-family: 'Segoe UI'; -fx-cursor: hand;");
        favoriteLabel.setOnMouseClicked(event -> toggleFavorite(offer, favoriteLabel));

        actionBox.getChildren().addAll(detailsLabel, favoriteLabel);

        card.getChildren().addAll(offerLabel, shopNameLabel, percentageBox, actionBox);
        return card;
    }

    private boolean isShopFavorited(int shopID) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT COUNT(*) FROM [AlgoRent_oop].[dbo].[Recommendations] WHERE user_id = ? AND shopID = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setInt(1, userId);
            stmt.setInt(2, shopID);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert("Error checking favorite status");
        }
        return false;
    }

    private void toggleFavorite(Offer offer, Label favoriteLabel) {
        boolean isFavorited = isShopFavorited(offer.getShopID());
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (isFavorited) {
                // Remove from favorites
                String query = "DELETE FROM [AlgoRent_oop].[dbo].[Recommendations] WHERE user_id = ? AND shopID = ?";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, userId);
                stmt.setInt(2, offer.getShopID());
                stmt.executeUpdate();
                favoriteLabel.setText("☆");
                favoriteLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #555555; -fx-font-family: 'Segoe UI'; -fx-cursor: hand;");
                showInfoAlert("Shop removed from favorites");
            } else {
                // Add to favorites
                String query = "INSERT INTO [AlgoRent_oop].[dbo].[Recommendations] (user_id, shopID) VALUES (?, ?)";
                PreparedStatement stmt = conn.prepareStatement(query);
                stmt.setInt(1, userId);
                stmt.setInt(2, offer.getShopID());
                stmt.executeUpdate();
                favoriteLabel.setText("★");
                favoriteLabel.setStyle("-fx-font-size: 18px; -fx-text-fill: #FFD700; -fx-font-family: 'Segoe UI'; -fx-cursor: hand;");
                showInfoAlert("Shop added to favorites");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert("Error updating favorite status");
        }
    }

    private void showOfferDetails(Offer offer) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Offer Details");
        alert.setHeaderText("Details for Offer from " + offer.getShopName());
        String content = String.format(
                "Shop Name: %s\nDiscount: %.2f%%\nStart Date: %s\nEnd Date: %s\nShop ID: %d",
                offer.getShopName(),
                offer.getDiscountPercentage(),
                offer.getStartDate() != null ? offer.getStartDate() : "N/A",
                offer.getEndDate() != null ? offer.getEndDate() : "N/A",
                offer.getShopID()
        );
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void sortOffersByEndDate() {
        offers.sort(Comparator.comparing(Offer::getEndDate, Comparator.nullsLast(Comparator.naturalOrder())));
        displayOffers();
    }

    private void sortOffersByDiscount() {
        offers.sort(Comparator.comparingDouble(Offer::getDiscountPercentage).reversed());
        displayOffers();
    }

    private void showInfoAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private class Offer {
        private double discountPercentage;
        private LocalDate startDate;
        private LocalDate endDate;
        private int shopID;
        private String shopName;

        public Offer(double discountPercentage, LocalDate startDate, LocalDate endDate, int shopID, String shopName) {
            this.discountPercentage = discountPercentage;
            this.startDate = startDate;
            this.endDate = endDate;
            this.shopID = shopID;
            this.shopName = shopName;
        }

        public double getDiscountPercentage() {
            return discountPercentage;
        }

        public LocalDate getStartDate() {
            return startDate;
        }

        public LocalDate getEndDate() {
            return endDate;
        }

        public int getShopID() {
            return shopID;
        }

        public String getShopName() {
            return shopName;
        }
    }

    // Navigation methods (unchanged)
    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) usersButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Apartments View   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading User View");
        }
    }

    void openhistoryScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("History.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) historyButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("History   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading History View");
        }
    }

    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("HomePage.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) dashboardButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Home Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading Home Page View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) analyticsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Analytics   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading Analytics View");
        }
    }

    void openTicketScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Ticket.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) ticketsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Ticket Page   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading Ticket View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) saleListButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("SaleList Page   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading SaleList View");
        }
    }

    void openReportsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("map-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) reportsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Reports Page   " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading Reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) settingsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Settings Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading Settings View");
        }
    }

    void openServicesScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("services.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) services_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Services Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading Services View");
        }
    }

    void openChatBotScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("ChatBot.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) toprate_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("ChatBot Page  " + userId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showErrorAlert("Error loading ChatBot View");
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
            showErrorAlert("Error loading Complain View");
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