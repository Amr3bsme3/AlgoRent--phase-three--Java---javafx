package com.example.dashboard;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Apartments_manager {

    public Button show_app;
    public Button show_stat;
    @FXML
    private TableView<Apartment> apartmentTable;
    @FXML
    private TableColumn<Apartment, Integer> idColumn;
    @FXML
    private TableColumn<Apartment, String> locationColumn;
    @FXML
    private TableColumn<Apartment, String> descriptionColumn;
    @FXML
    private TableColumn<Apartment, Double> priceColumn;
    @FXML
    private TableColumn<Apartment, String> capacityColumn;
    @FXML
    private TableColumn<Apartment, String> genderColumn;
    @FXML
    private TableColumn<Apartment, Void> actionsColumn;
    @FXML
    private Button analyticsButton;
    @FXML
    private Button dashboardButton;
    @FXML
    private Button usersButton;
    @FXML
    private Button historyButton;
    @FXML
    private Button ticketsButton;
    @FXML
    private Button saleListButton;
    @FXML
    private Button reportsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button services_button;
    @FXML
    private Button toprate_button;

    @FXML
    private Button Complain_button;
    @FXML
    private Button rec_button1;



    @FXML
    private TextField searchField; // TextField for search

    private ObservableList<Apartment> allApartments; // Store all apartments for searching
    private int userId = SessionManager.getInstance().getUserId();
    private Dialog<Void> currentDialog = null;

    public void initialize() {
        System.out.println("Initializing UserViewController...");

        // Set up button actions
        usersButton.setOnAction(event -> openUserScene());
        historyButton.setOnAction(event -> openhistoryScene());
        dashboardButton.setOnAction(event -> openHomePageScene());
        analyticsButton.setOnAction(event -> openAnalyticsScene());
        ticketsButton.setOnAction(event -> openTicketScene());
        saleListButton.setOnAction(event -> openSaleListScene());
        reportsButton.setOnAction(event -> openReportsScene());
        settingsButton.setOnAction(event -> openSettingsScene());
        services_button.setOnAction(event -> openServicesScene());
        toprate_button.setOnAction(actionEvent ->openChatBotScene() );
        Complain_button.setOnAction(actionEvent -> openComplainScene());
        rec_button1.setOnAction(actionEvent -> openRecScene());


        show_stat.setOnAction(event -> showStatusPopup());
        show_app.setOnAction(event -> show_app2()); // Keep show_app button functional if needed

        // Configure TableColumns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(price + " EGP");
                }
            }
        });
        capacityColumn.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));

        // Configure Actions column with Favourite and Book buttons
        actionsColumn.setCellFactory(column -> new TableCell<>() {
            private final Button favouriteButton = new Button();
            private final Button bookButton = new Button("Book");

            {
                // Style the buttons
                favouriteButton.setStyle(
                        "-fx-background-color: transparent; " +
                                "-fx-border-color: #ff4d4d; " +
                                "-fx-border-radius: 5; " +
                                "-fx-padding: 5;"
                );
                favouriteButton.setText("♥");
                bookButton.setStyle(
                        "-fx-background-color: #333333; " +
                                "-fx-text-fill: white; " +
                                "-fx-background-radius: 5; " +
                                "-fx-padding: 5 10;"
                );

                // Action for Favourite button
                favouriteButton.setOnAction(event -> {
                    Apartment apartment = getTableView().getItems().get(getIndex());
                    int apartmentId = apartment.getId();
                    int studentId = userId;

                    try (Connection conn = DatabaseConnection.getConnection()) {
                        String checkQuery = "SELECT fav_apartmentId FROM Fav_Apartment WHERE user_id = ? AND apartment_id = ?";
                        try (PreparedStatement stmt = conn.prepareStatement(checkQuery)) {
                            stmt.setInt(1, studentId);
                            stmt.setInt(2, apartmentId);
                            ResultSet rs = stmt.executeQuery();
                            if (rs.next()) {
                                showAlert(Alert.AlertType.INFORMATION, "Info", "This apartment is already in your favorites!");
                                return;
                            }
                        }

                        String insertQuery = "INSERT INTO Fav_Apartment (apartment_id, user_id) VALUES (?, ?)";
                        try (PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
                            stmt.setInt(1, apartmentId);
                            stmt.setInt(2, studentId);
                            int rowsAffected = stmt.executeUpdate();
                            if (rowsAffected > 0) {
                                showAlert(Alert.AlertType.INFORMATION, "Success", "Apartment added to favorites!");
                            } else {
                                showAlert(Alert.AlertType.ERROR, "Error", "Failed to add apartment to favorites!");
                            }
                        }
                    } catch (SQLException e) {
                        e.printStackTrace();
                        showAlert(Alert.AlertType.ERROR, "Error", "Database error: " + e.getMessage());
                    }
                });

                bookButton.setOnAction(event -> {
                    Apartment apartment = getTableView().getItems().get(getIndex());
                    bookApartment(apartment);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(10, favouriteButton, bookButton);
                    hbox.setAlignment(Pos.CENTER);
                    setGraphic(hbox);
                }
            }
        });

        // Style the table
        apartmentTable.setStyle(
                "-fx-background-color: white; " +
                        "-fx-border-color: #e0e0e0; " +
                        "-fx-border-radius: 5;"
        );
        apartmentTable.getColumns().forEach(column -> {
            column.setStyle("-fx-alignment: CENTER; -fx-font-size: 14px;");
        });

        // Add listener for real-time search
        searchField.textProperty().addListener((observable, oldValue, newValue) -> searchApartmentsByLocation(newValue));

        // Automatically load apartments on initialization
        show_app2();
    }

    void show_app2() {
        System.out.println("show_app2 called.");
        allApartments = FXCollections.observableArrayList();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT a.apartment_id, a.description, a.location, a.capacity, a.price, a.ap_gov_id, a.gov, a.makan, a.gender, " +
                             "a.time_of_availability, a.date_of_insert, a.[show], a.availability, a.users_id " +
                             "FROM [dbo].[Apartment] a " +
                             "JOIN [dbo].[Users] u ON a.gender = u.gender " +
                             "WHERE a.availability = 1 AND a.[show] = 2 AND u.user_id = ?")) {

            // Set the user ID parameter
            stmt.setInt(1, userId);

            ResultSet rs = stmt.executeQuery();
            System.out.println("Database query executed successfully.");

            int count = 0;
            while (rs.next()) {
                Apartment apartment = new Apartment(
                        rs.getInt("apartment_id"),
                        rs.getString("description"),
                        rs.getString("location"),
                        rs.getString("capacity"),
                        rs.getDouble("price"),
                        rs.getInt("ap_gov_id"),
                        rs.getString("gov"),
                        rs.getString("makan"),
                        rs.getString("gender"),
                        rs.getString("time_of_availability"),
                        rs.getString("date_of_insert"),
                        rs.getBoolean("show"),
                        rs.getBoolean("availability"),
                        rs.getInt("users_id")
                );
                allApartments.add(apartment);
                System.out.println("Added apartment ID: " + apartment.getId());
                count++;
            }

            if (count == 0) {
                System.out.println("No apartments found matching the user's gender.");
                showAlert(Alert.AlertType.INFORMATION, "Info", "No apartments available matching your gender.");
                return;
            }

            // Set the items in the TableView
            apartmentTable.setItems(allApartments);
            System.out.println("TableView updated with " + allApartments.size() + " apartments.");

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Error fetching apartment data: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Database error: " + e.getMessage());
        }
    }
    private void searchApartmentsByLocation(String searchText) {
        if (allApartments == null) {
            return;
        }

        ObservableList<Apartment> searchResults = FXCollections.observableArrayList();
        searchText = searchText.trim().toLowerCase();

        if (searchText.isEmpty()) {
            apartmentTable.setItems(allApartments);
            return;
        }

        // Perform case-insensitive partial match search
        for (Apartment apartment : allApartments) {
            if (apartment.getLocation() != null && apartment.getLocation().toLowerCase().contains(searchText)) {
                searchResults.add(apartment);
            }
        }

        if (searchResults.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No Results", "No apartments found for location: " + searchText);
            apartmentTable.setItems(FXCollections.observableArrayList());
        } else {
            apartmentTable.setItems(searchResults);
        }
    }

    private void showStatusPopup() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT a.apartment_id, a.description, a.location " +
                    "FROM Apartment a " +
                    "JOIN Booked_Appart b ON a.apartment_id = b.apartment_id " +
                    "WHERE b.user_id = ?";
            ObservableList<Apartment> bookedApartments = FXCollections.observableArrayList();

            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                while (rs.next()) {
                    Apartment apartment = new Apartment(
                            rs.getInt("apartment_id"),
                            rs.getString("description"),
                            rs.getString("location"),
                            null,
                            0.0,
                            0,
                            null,
                            null,
                            null,
                            null,
                            null,
                            false,
                            false,
                            0
                    );
                    bookedApartments.add(apartment);
                }
            }

            if (currentDialog != null) {
                currentDialog.close();
            }
            currentDialog = new Dialog<>();
            currentDialog.setTitle("Your Booked Apartments");
            currentDialog.setHeaderText("List of apartments you have booked");

            VBox content = new VBox(10);
            content.setPadding(new Insets(10));
            content.setAlignment(Pos.CENTER_LEFT);

            if (bookedApartments.isEmpty()) {
                content.getChildren().add(new Label("You have not booked any apartments."));
            } else {
                for (Apartment apt : bookedApartments) {
                    HBox row = new HBox(10);
                    row.setAlignment(Pos.CENTER_LEFT);
                    Label aptLabel = new Label(String.format("ID: %d, Location: %s, Description: %s",
                            apt.getId(), apt.getLocation(), apt.getDescription()));
                    Button statusButton = new Button("Check Status");
                    statusButton.setStyle(
                            "-fx-background-color: #4CAF50; " +
                                    "-fx-text-fill: white; " +
                                    "-fx-background-radius: 5; " +
                                    "-fx-padding: 5 10;"
                    );
                    statusButton.setOnAction(event -> checkApartmentStatus());

                    Button removeButton = new Button("Remove Booking");
                    removeButton.setStyle(
                            "-fx-background-color: #FF4444; " +
                                    "-fx-text-fill: white; " +
                                    "-fx-background-radius: 5; " +
                                    "-fx-padding: 5 10;"
                    );
                    removeButton.setOnAction(event -> removeBooking(apt.getId()));

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);
                    row.getChildren().addAll(aptLabel, spacer, statusButton, removeButton);
                    content.getChildren().add(row);
                }
            }

            currentDialog.getDialogPane().setContent(content);
            currentDialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            currentDialog.showAndWait();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Database error: " + e.getMessage());
        }
    }

    private void removeBooking(int apartmentId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String deleteQuery = "DELETE FROM Booked_Appart WHERE user_id = ? AND apartment_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(deleteQuery)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, apartmentId);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Booking removed successfully!");
                    showStatusPopup();
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to remove booking!");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Database error: " + e.getMessage());
        }
    }

    private void checkApartmentStatus() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String query = "SELECT done FROM Users WHERE user_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, userId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    boolean done = rs.getBoolean("done");
                    if (done) {
                        showAlert(Alert.AlertType.INFORMATION, "Status", "You are confirmed in this apartment.");
                    } else {
                        showAlert(Alert.AlertType.INFORMATION, "Status", "Your booking is pending.");
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "User not found!");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Database error: " + e.getMessage());
        }
    }

    private void bookApartment(Apartment apartment) {
        int apartmentId = apartment.getId();
        int studentId = userId;

        try (Connection conn = DatabaseConnection.getConnection()) {
            String checkQuery = "SELECT booked_appartId FROM Booked_Appart WHERE user_id = ? AND apartment_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(checkQuery)) {
                stmt.setInt(1, studentId);
                stmt.setInt(2, apartmentId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    showAlert(Alert.AlertType.ERROR, "Error", "You have already booked this apartment!");
                    return;
                }
            }

            String insertQuery = "INSERT INTO Booked_Appart (apartment_id, user_id, NumOfbookedSlots, price) " +
                    "SELECT ?, ?, 1, ap.price " +
                    "FROM Apartment ap " +
                    "WHERE ap.apartment_id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(insertQuery)) {
                stmt.setInt(1, apartmentId);
                stmt.setInt(2, studentId);
                stmt.setInt(3, apartmentId);
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Apartment booked successfully!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Booking failed!");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Database error: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }








    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage userstage = (Stage) usersButton.getScene().getWindow();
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
            Stage userstage = (Stage) historyButton.getScene().getWindow();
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
            Stage userstage = (Stage) dashboardButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Home page");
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
            Stage userstage = (Stage) ticketsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Ticket Page");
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
            Stage userstage = (Stage) reportsButton.getScene().getWindow();
            userstage.setScene(new Scene(root, 1200, 750));
            userstage.setTitle("Reports Page");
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