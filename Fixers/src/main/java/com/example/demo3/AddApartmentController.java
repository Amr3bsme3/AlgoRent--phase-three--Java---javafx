package com.example.demo3;

import javafx.application.HostServices;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class AddApartmentController extends BaseController {

    @FXML
    private Button dashboardButton;
    @FXML
    private Button addApartmentButton;
    @FXML
    private Button showApartmentButton;
    @FXML
    private Button chatButton;
    @FXML
    private Button complaintsButton;
    @FXML
    private Button notificationsButton;
    @FXML
    private Button logoutButton;

    // Form fields
    @FXML
    private TextField nameField;
    @FXML
    private TextField locationField;
    @FXML
    private TextField priceField;
    @FXML
    private TextField capacityField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private ComboBox<String> govComboBox;
    @FXML
    private TextField makanField;
    @FXML
    private ComboBox<String> genderComboBox;
    @FXML
    private TextField availabilityTimeField;
    @FXML
    private Button submitButton;
    @FXML
    private Label greetingLabel;
    @FXML
    private Label userIdLabel;
    @FXML
    private Hyperlink urlLink; // Hyperlink field for the URL

    private int editApartmentId = -1; // To track if editing an existing apartment
    private final String defaultUrl = "https://yousef7akeem.github.io/Algo/";
    private HostServices hostServices; // HostServices for opening URLs

    // Setter for HostServices
    public void setHostServices(HostServices hostServices) {
        this.hostServices = hostServices;
    }

    public void initialize() {
        // Initialize navigation buttons with null checks
        if (dashboardButton != null) {
            dashboardButton.setOnAction(event -> openHomePageScene());
        } else {
            System.err.println("Error: dashboardButton is null!");
        }

        if (addApartmentButton != null) {
            addApartmentButton.setOnAction(event -> openAddApartmentScene());
        } else {
            System.err.println("Error: addApartmentButton is null!");
        }

        if (showApartmentButton != null) {
            showApartmentButton.setOnAction(event -> openShowApartmentScene());
        } else {
            System.err.println("Error: showApartmentButton is null!");
        }

        if (chatButton != null) {
            chatButton.setOnAction(event -> openChatScene());
        } else {
            System.err.println("Error: chatButton is null!");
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

        // Initialize form components
        initializeForm();

        // Set up submit button action
        if (submitButton != null) {
            submitButton.setOnAction(event -> addOrUpdateApartment());
        }

        // Initialize URL hyperlink
        if (urlLink != null) {
            urlLink.setText(defaultUrl);
            // Set click action to copy URL
            urlLink.setOnAction(event -> copyUrlToClipboard());
            // Add context menu with copy and open options
            ContextMenu contextMenu = new ContextMenu();
            MenuItem copyItem = new MenuItem("Copy URL");
            copyItem.setOnAction(e -> copyUrlToClipboard());
            MenuItem openItem = new MenuItem("Open URL");
            openItem.setOnAction(e -> openUrl());
            contextMenu.getItems().addAll(copyItem, openItem);
            urlLink.setContextMenu(contextMenu);
        } else {
            System.err.println("Error: urlLink is null!");
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        if (greetingLabel != null && userIdLabel != null) {
            greetingLabel.setText("Welcome! ");
            userIdLabel.setText("User ID : " + currentUserId);
        } else {
            System.err.println("Error: greetingLabel or userIdLabel is null!");
        }
    }

    private void initializeForm() {
        // Initialize combo boxes
        if (govComboBox != null) {
            govComboBox.getItems().addAll(
                    "Cairo", "Giza", "Alexandria", "Dakahlia", "Red Sea",
                    "Beheira", "Fayoum", "Gharbiya", "Ismailia", "Menofia",
                    "Minya", "Qaliubiya", "New Valley", "Suez", "Aswan",
                    "Assiut", "Beni Suef", "Port Said", "Damietta", "Sharkia",
                    "South Sinai", "Kafr Al sheikh", "Matrouh", "Luxor", "Qena", "North Sinai"
            );
        }

        if (genderComboBox != null) {
            genderComboBox.getItems().addAll("Male", "Female", "Mixed");
        }
    }

    public void preFillForm(String description, String location, int capacity, float price, String gov, String makan, String gender, String availability, int apartmentId) {
        if (descriptionArea != null) descriptionArea.setText(description);
        if (locationField != null) locationField.setText(location);
        if (capacityField != null) capacityField.setText(String.valueOf(capacity));
        if (priceField != null) priceField.setText(String.valueOf(price));
        if (govComboBox != null) govComboBox.setValue(gov);
        if (makanField != null) makanField.setText(makan);
        if (genderComboBox != null) genderComboBox.setValue(gender);
        if (availabilityTimeField != null) availabilityTimeField.setText(availability);
        editApartmentId = apartmentId; // Set the ID for updating
        if (submitButton != null) submitButton.setText("Update Apartment"); // Change button text for clarity
        if (urlLink != null) urlLink.setText(defaultUrl); // Ensure URL is set when editing
    }

    private void addOrUpdateApartment() {
        // Validate inputs
        if (nameField == null || locationField == null || priceField == null || capacityField == null ||
                descriptionArea == null || govComboBox == null || genderComboBox == null || availabilityTimeField == null) {
            showAlert("Error", "Form fields are not properly initialized", Alert.AlertType.ERROR);
            return;
        }

        if (nameField.getText().isEmpty() || locationField.getText().isEmpty() ||
                priceField.getText().isEmpty() || capacityField.getText().isEmpty() ||
                descriptionArea.getText().isEmpty() || govComboBox.getValue() == null ||
                genderComboBox.getValue() == null || availabilityTimeField.getText().isEmpty()) {
            showAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        try {
            // Parse numeric values
            float price = Float.parseFloat(priceField.getText());
            int capacity = Integer.parseInt(capacityField.getText());

            // Get current user ID
            int userId = getCurrentUserId();

            try (Connection connection = DatabaseConnection.getConnection()) {
                if (editApartmentId == -1) {
                    // Insert new apartment with show = 1 (Pending)
                    String sql = "INSERT INTO Apartment (description, location, capacity, price, gov, makan, gender, " +
                            "time_of_availability, date_of_insert, users_id, show) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                    PreparedStatement statement = connection.prepareStatement(sql);
                    statement.setString(1, descriptionArea.getText());
                    statement.setString(2, locationField.getText());
                    statement.setInt(3, capacity);
                    statement.setFloat(4, price);
                    statement.setString(5, govComboBox.getValue());
                    statement.setString(6, makanField.getText());
                    statement.setString(7, genderComboBox.getValue());
                    statement.setString(8, availabilityTimeField.getText());
                    statement.setDate(9, Date.valueOf(LocalDate.now()));
                    statement.setInt(10, userId);
                    statement.setInt(11, 1); // Set show to 1 (Pending) by default

                    int rowsInserted = statement.executeUpdate();
                    if (rowsInserted > 0) {
                        showAlert("Success", "Apartment added successfully!", Alert.AlertType.INFORMATION);
                        clearForm();
                        openHomePageScene();
                    }
                } else {
                    // Update existing apartment
                    String sql = "UPDATE Apartment SET description = ?, location = ?, capacity = ?, price = ?, gov = ?, " +
                            "makan = ?, gender = ?, time_of_availability = ? WHERE id = ? AND users_id = ?";

                    PreparedStatement statement = connection.prepareStatement(sql);
                    statement.setString(1, descriptionArea.getText());
                    statement.setString(2, locationField.getText());
                    statement.setInt(3, capacity);
                    statement.setFloat(4, price);
                    statement.setString(5, govComboBox.getValue());
                    statement.setString(6, makanField.getText());
                    statement.setString(7, genderComboBox.getValue());
                    statement.setString(8, availabilityTimeField.getText());
                    statement.setInt(9, editApartmentId);
                    statement.setInt(10, userId);

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0) {
                        showAlert("Success", "Apartment updated successfully!", Alert.AlertType.INFORMATION);
                        clearForm();
                        openHomePageScene();
                    } else {
                        showAlert("Error", "Failed to update apartment.", Alert.AlertType.ERROR);
                    }
                }
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numbers for price and capacity", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save apartment: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void openUrl() {
        if (hostServices != null) {
            try {
                hostServices.showDocument(defaultUrl);
            } catch (Exception e) {
                showAlert("Error", "Failed to open URL: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        } else {
            showAlert("Error", "Host services not initialized. Cannot open URL.", Alert.AlertType.ERROR);
        }
    }

    private void copyUrlToClipboard() {
        Clipboard clipboard = Clipboard.getSystemClipboard();
        ClipboardContent content = new ClipboardContent();
        content.putString(defaultUrl);
        clipboard.setContent(content);
        showAlert("Success", "URL copied to clipboard!", Alert.AlertType.INFORMATION);
    }

    private int getCurrentUserId() {
        return currentUserId;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void clearForm() {
        if (nameField != null) nameField.clear();
        if (locationField != null) locationField.clear();
        if (priceField != null) priceField.clear();
        if (capacityField != null) capacityField.clear();
        if (descriptionArea != null) descriptionArea.clear();
        if (govComboBox != null) govComboBox.getSelectionModel().clearSelection();
        if (makanField != null) makanField.clear();
        if (genderComboBox != null) genderComboBox.getSelectionModel().clearSelection();
        if (availabilityTimeField != null) availabilityTimeField.clear();
        if (urlLink != null) urlLink.setText(defaultUrl); // Reset URL
        editApartmentId = -1; // Reset for new apartment
        if (submitButton != null) submitButton.setText("Add Apartment"); // Reset button text
    }

    void openAddApartmentScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddApartment.fxml"));
            Parent root = fxmlLoader.load();
            AddApartmentController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(hostServices); // Pass HostServices
            Stage stage = (Stage) addApartmentButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Add Apartment");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Add Apartment View");
        }
    }

    void openShowApartmentScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/demo3/DisplayApartments.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) showApartmentButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Display Apartments");
            stage.show();
            System.out.println("Display Apartments view loaded successfully");
        } catch (IOException e) {
            System.err.println("Failed to load Display Apartments view:");
            System.err.println("Error: " + e.getMessage());
            System.err.println("Tried to load: " + "/com/example/demo3/DisplayApartments.fxml");
            e.printStackTrace();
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
            System.out.println("Error loading Home Page");
        }
    }

    private void openChatScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/demo3/Chat.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) chatButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Chat");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Chat View");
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
            System.out.println("Error loading Complaints View");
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
            System.out.println("Error loading Notifications View");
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
            System.out.println("Error loading Login View");
        }
    }
}