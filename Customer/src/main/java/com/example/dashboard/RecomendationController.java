package com.example.dashboard;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Set;

public class RecomendationController {

    // Sidebar buttons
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

    // UI Elements for favorite locations
    @FXML private Label infoLabel;
    @FXML private ListView<String> favoriteApartmentLocationsListView;
    @FXML private ListView<String> favoriteShopLocationsListView;
    @FXML private VBox commonLocationsDetailsVBox;
    @FXML private Label noCommonLocationsLabel;

    // Data models
    private ObservableList<String> favApartmentLocations = FXCollections.observableArrayList();
    private ObservableList<String> favShopLocations = FXCollections.observableArrayList();
    private int currentUserId = SessionManager.getInstance().getUserId();

    @FXML
    public void initialize() {
        // Set up sidebar button actions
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

        // Initialize favorite locations UI
        favoriteApartmentLocationsListView.setItems(favApartmentLocations);
        favoriteShopLocationsListView.setItems(favShopLocations);
        noCommonLocationsLabel.setVisible(false);
        infoLabel.setText("Loading favorite locations...");

        // Load favorite locations data
        if (currentUserId != 0) {
            loadUserFavoritesAndCommonData(currentUserId);
        } else {
            infoLabel.setText("User ID not available. Cannot load favorites.");
            showAlert("Error", "User ID not set.", Alert.AlertType.ERROR);
        }
    }

    // Sidebar navigation methods (unchanged)
    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) usersButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Apartments View " + currentUserId);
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
            Stage userstage = (Stage) historyButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("History " + currentUserId);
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
            Stage userstage = (Stage) dashboardButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Home Page " + currentUserId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Home Page View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) analyticsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Analytics " + currentUserId);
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
            Stage userstage = (Stage) ticketsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Ticket Page " + currentUserId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Ticket View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) saleListButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("SaleList Page " + currentUserId);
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
            Stage userstage = (Stage) reportsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Reports Page " + currentUserId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) settingsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Settings Page " + currentUserId);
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
            userstage.setTitle("Services Page " + currentUserId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Services View");
        }
    }

    void openChatBotScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("ChatBot.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) toprate_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("ChatBot Page " + currentUserId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading ChatBot View");
        }
    }

    void openComplainScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("Complain.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) Complain_button.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Complain Page " + currentUserId);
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
            userstage.setTitle("Recommendation Page " + currentUserId);
            userstage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Recommendation View");
        }
    }

    // Favorite locations functionality
    private void loadUserFavoritesAndCommonData(int userId) {
        new Thread(() -> {
            Set<String> apartmentLocations = new HashSet<>();
            Set<String> shopLocations = new HashSet<>();

            // Get Favorite Apartment Locations
            String favAptSql = "SELECT DISTINCT a.gov " +
                    "FROM Fav_Apartment fa " +
                    "JOIN Apartment a ON fa.apartment_id = a.apartment_id " +
                    "WHERE fa.user_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(favAptSql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String gov = rs.getString("gov");
                    if (gov != null && !gov.trim().isEmpty()) {
                        apartmentLocations.add(gov.trim());
                    }
                }
                Platform.runLater(() -> favApartmentLocations.setAll(apartmentLocations));
            } catch (SQLException e) {
                e.printStackTrace();
                Platform.runLater(() -> showAlert("DB Error", "Failed to load favorite apartment locations: " + e.getMessage(), Alert.AlertType.ERROR));
            }

            // Get Favorite Shop Locations
            String favShopSql = "SELECT DISTINCT s.gov " +
                    "FROM Recommendations r " +
                    "JOIN Shop s ON r.shopID = s.shopID " +
                    "WHERE r.user_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(favShopSql)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    String gov = rs.getString("gov");
                    if (gov != null && !gov.trim().isEmpty()) {
                        shopLocations.add(gov.trim());
                    }
                }
                Platform.runLater(() -> favShopLocations.setAll(shopLocations));
            } catch (SQLException e) {
                e.printStackTrace();
                Platform.runLater(() -> showAlert("DB Error", "Failed to load favorite shop locations: " + e.getMessage(), Alert.AlertType.ERROR));
            }

            // Find Common Locations
            Set<String> commonLocations = new HashSet<>(apartmentLocations);
            commonLocations.retainAll(shopLocations);

            Platform.runLater(() -> {
                if (commonLocations.isEmpty()) {
                    infoLabel.setText("No common favorite locations found.");
                    noCommonLocationsLabel.setVisible(true);
                    commonLocationsDetailsVBox.getChildren().clear();
                } else {
                    infoLabel.setText("Displaying details for common favorite locations:");
                    noCommonLocationsLabel.setVisible(false);
                    displayDetailsForCommonLocations(commonLocations);
                }
            });
        }).start();
    }

    private void displayDetailsForCommonLocations(Set<String> commonLocations) {
        commonLocationsDetailsVBox.getChildren().clear();

        for (String gov : commonLocations) {
            VBox locationVBox = new VBox(10);
            locationVBox.setStyle("-fx-padding: 10; -fx-border-color: #E0E0E0; -fx-border-width: 1; -fx-border-radius: 8; -fx-background-color: #FFFFFF; -fx-background-radius: 8;");

            Label locationHeader = new Label("Details for Location: " + gov);
            locationHeader.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-text-fill: #333333;");
            locationVBox.getChildren().add(locationHeader);

            // Display Apartments
            Label apartmentsHeader = new Label("Apartments in " + gov + ":");
            apartmentsHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-text-fill: #333333; -fx-padding: 5 0 0 0;");
            locationVBox.getChildren().add(apartmentsHeader);

            TableView<ApartmentData> apartmentsTable = createApartmentsTableView();
            ObservableList<ApartmentData> apartmentsInLocation = FXCollections.observableArrayList();
            String aptInLocSql = "SELECT apartment_id, description, price, capacity, gender " +
                    "FROM Apartment WHERE gov = ? AND show = 1 AND availability = 1";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(aptInLocSql)) {
                stmt.setString(1, gov);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    apartmentsInLocation.add(new ApartmentData(
                            rs.getInt("apartment_id"),
                            rs.getString("description"),
                            gov,
                            rs.getInt("capacity"),
                            rs.getDouble("price"),
                            rs.getString("gender")
                    ));
                }
            } catch (SQLException e) {
                e.printStackTrace();
                Label errorLabel = new Label("Error loading apartments for " + gov + ": " + e.getMessage());
                errorLabel.setStyle("-fx-text-fill: #D32F2F; -fx-font-family: 'Segoe UI';");
                locationVBox.getChildren().add(errorLabel);
            }
            if (apartmentsInLocation.isEmpty()) {
                Label noAptsLabel = new Label("No available apartments found in this location.");
                noAptsLabel.setStyle("-fx-font-family: 'Segoe UI'; -fx-text-fill: #555555;");
                locationVBox.getChildren().add(noAptsLabel);
            } else {
                apartmentsTable.setItems(apartmentsInLocation);
                apartmentsTable.setPrefHeight(150);
                locationVBox.getChildren().add(apartmentsTable);
            }

            // Display Shops
            Label shopsHeader = new Label("Shops in " + gov + ":");
            shopsHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-font-family: 'Segoe UI'; -fx-text-fill: #333333; -fx-padding: 10 0 0 0;");
            locationVBox.getChildren().add(shopsHeader);

            TableView<ShopData> shopsTable = createShopsTableView();
            ObservableList<ShopData> shopsInLocation = FXCollections.observableArrayList();
            String shopInLocSql = "SELECT shopID, shopName FROM Shop WHERE gov = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(shopInLocSql)) {
                stmt.setString(1, gov);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    shopsInLocation.add(new ShopData(
                            rs.getInt("shopID"),
                            rs.getString("shopName"),
                            gov
                    ));
                }
            } catch (SQLException e) {
                e.printStackTrace();
                Label errorLabel = new Label("Error loading shops for " + gov + ": " + e.getMessage());
                errorLabel.setStyle("-fx-text-fill: #D32F2F; -fx-font-family: 'Segoe UI';");
                locationVBox.getChildren().add(errorLabel);
            }

            if (shopsInLocation.isEmpty()) {
                Label noShopsLabel = new Label("No shops found in this location.");
                noShopsLabel.setStyle("-fx-font-family: 'Segoe UI'; -fx-text-fill: #555555;");
                locationVBox.getChildren().add(noShopsLabel);
            } else {
                shopsTable.setItems(shopsInLocation);
                shopsTable.setPrefHeight(150);
                locationVBox.getChildren().add(shopsTable);
            }

            commonLocationsDetailsVBox.getChildren().add(locationVBox);
        }
    }

    private TableView<ApartmentData> createApartmentsTableView() {
        TableView<ApartmentData> table = new TableView<>();
        table.setStyle("-fx-font-family: 'Segoe UI'; -fx-background-color: #FFFFFF; -fx-border-color: #E0E0E0; -fx-border-radius: 8;");
        TableColumn<ApartmentData, String> descCol = new TableColumn<>("Description");
        descCol.setCellValueFactory(new PropertyValueFactory<>("description"));
        descCol.setPrefWidth(200);

        TableColumn<ApartmentData, Double> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("price"));

        TableColumn<ApartmentData, Integer> capacityCol = new TableColumn<>("Capacity");
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));

        TableColumn<ApartmentData, String> genderCol = new TableColumn<>("Gender");
        genderCol.setCellValueFactory(new PropertyValueFactory<>("gender"));

        table.getColumns().addAll(descCol, priceCol, capacityCol, genderCol);
        return table;
    }

    private TableView<ShopData> createShopsTableView() {
        TableView<ShopData> table = new TableView<>();
        table.setStyle("-fx-font-family: 'Segoe UI'; -fx-background-color: #FFFFFF; -fx-border-color: #E0E0E0; -fx-border-radius: 8;");
        TableColumn<ShopData, String> nameCol = new TableColumn<>("Shop Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("shopName"));
        nameCol.setPrefWidth(400); // Increased width to fill space previously occupied by description

        table.getColumns().addAll(nameCol);
        return table;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Data Model Classes
    public static class ApartmentData {
        private final int apartmentId;
        private final String description;
        private final String gov;
        private final int capacity;
        private final double price;
        private final String gender;

        public ApartmentData(int apartmentId, String description, String gov, int capacity, double price, String gender) {
            this.apartmentId = apartmentId;
            this.description = description;
            this.gov = gov;
            this.capacity = capacity;
            this.price = price;
            this.gender = gender;
        }

        public int getApartmentId() { return apartmentId; }
        public String getDescription() { return description; }
        public String getGov() { return gov; }
        public int getCapacity() { return capacity; }
        public double getPrice() { return price; }
        public String getGender() { return gender; }
    }

    public static class ShopData {
        private final int shopId;
        private final String shopName;
        private final String gov;

        public ShopData(int shopId, String shopName, String gov) {
            this.shopId = shopId;
            this.shopName = shopName;
            this.gov = gov;
        }

        public int getShopId() { return shopId; }
        public String getShopName() { return shopName; }
        public String getGov() { return gov; }
    }
}