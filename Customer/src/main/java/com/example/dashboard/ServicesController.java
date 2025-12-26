package com.example.dashboard;

import javafx.application.Platform;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Platform;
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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Pair; // For Dialog result

import java.io.IOException;
import java.sql.*;
import java.util.Optional;



public class ServicesController {

    @FXML
    private Button settingsButton;
    @FXML
    private Button logoutButton;
    @FXML
    private Button saleListButton;
    @FXML
    private Button reportsButton;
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
    private ComboBox<String> locationComboBox;
    @FXML
    private TableView<Fixer> fixersTable;
    @FXML
    private TableColumn<Fixer, Number> idColumn;
    @FXML
    private TableColumn<Fixer, String> nameColumn;
    @FXML
    private TableColumn<Fixer, String> emailColumn;
    @FXML
    private TableColumn<Fixer, String> fixerTypeColumn;
    @FXML
    private TableColumn<Fixer, String> govColumn;
    @FXML
    private TableColumn<Fixer, String> makanColumn;
    @FXML
    private TableColumn<Fixer, Void> actionColumn;
    @FXML
    private Button showAcceptedButton;
    @FXML
    private Button Complain_button;
    @FXML
    private Button toprate_button;
    @FXML
    private Button urgentRequestButton;
    @FXML
    private Button runUserAppButton;

    @FXML
    private Button rec_button1;

    private final int userId = SessionManager.getInstance().getUserId();
    private ObservableList<Fixer> fixerList = FXCollections.observableArrayList();

    public void initialize() {
        // Initialize navigation buttons
        checkAndPromptForRating();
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


        // Initialize runUserAppButton
        runUserAppButton.setOnAction(event -> openUserApp());

        // Initialize TableView columns
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty());
        nameColumn.setCellValueFactory(cellData -> cellData.getValue().nameProperty());
        emailColumn.setCellValueFactory(cellData -> cellData.getValue().emailProperty());
        fixerTypeColumn.setCellValueFactory(cellData -> cellData.getValue().fixerTypeProperty());
        govColumn.setCellValueFactory(cellData -> cellData.getValue().govProperty());
        makanColumn.setCellValueFactory(cellData -> cellData.getValue().makanProperty());
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button sendButton = new Button("Send Request");
            private final DatePicker datePicker = new DatePicker();

            {
                sendButton.setStyle("-fx-background-color: #1E88E5; -fx-text-fill: white; -fx-font-family: 'Segoe UI'; -fx-font-size: 12px;");
                datePicker.setPromptText("Select Date");
                HBox hbox = new HBox(5, sendButton, datePicker);
                setGraphic(hbox);
                sendButton.setOnAction(event -> {
                    Fixer fixer = getTableView().getItems().get(getIndex());
                    LocalDate selectedDate = datePicker.getValue();
                    if (selectedDate != null) {
                        sendRequest(fixer.getId(), selectedDate, 1); // Priority 1 for normal request
                    } else {
                        showAlert(Alert.AlertType.WARNING, "Date Required", "Please select a date for the request.");
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : getGraphic());
            }
        });

        // Sort table by makan
        makanColumn.setSortType(TableColumn.SortType.ASCENDING);
        fixersTable.getSortOrder().add(makanColumn);

        // Load locations and fixers
        loadLocations();
        loadFixers(null);

        // ComboBox listener
        locationComboBox.setOnAction(event -> {
            String selectedLocation = locationComboBox.getValue();
            loadFixers(selectedLocation);
            fixersTable.refresh();
        });

        // Show accepted requests
        showAcceptedButton.setOnAction(event -> showAcceptedRequests());

        // Send urgent request
        urgentRequestButton.setOnAction(event -> sendUrgentRequest());
    }

    private void checkAndPromptForRating() {
        // It's important that 'currentUserId' here refers to the user who gives the rating (Sender).
        new Thread(() -> { // Perform database operations on a background thread to keep UI responsive
            String sql = "SELECT canRate, fixer_id FROM Users WHERE user_id = ?";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, userId); // The ID of the user logged in (Sender)
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    // Retrieve 'canRate' and 'fixer_id' from the Users table
                    boolean canRateValue = rs.getBoolean("canRate"); // True if user can rate (BIT 1)
                    int fixerToRateId = rs.getInt("fixer_id");       // The ID of the fixer to be rated

                    // If canRate is true and a valid fixer_id is present, show the rating dialog
                    if (canRateValue && fixerToRateId != 0 && !rs.wasNull()) { // Check fixer_id is not 0 and not SQL NULL
                        Platform.runLater(() -> showRatingDialog(fixerToRateId, userId));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
                Platform.runLater(() -> showAlertt("Database Error", "Could not check rating status: " + e.getMessage(), Alert.AlertType.ERROR));
            }
        }).start();
    }
    /*
    End part 1
    */

    /*
    Start part 2: Displaying the rating dialog
    This method creates and shows a pop-up dialog allowing the user (Sender)
    to provide a star rating (1-5) and an optional comment for the specified fixer.
    'fixerToRateId' is the ID of the fixer being rated.
    'senderUserId' is the ID of the user providing the rating.
    */
    private void showRatingDialog(int fixerToRateId, int senderUserId) {
        // Create a new custom dialog instance
        Dialog<Pair<Integer, String>> dialog = new Dialog<>();
        dialog.setTitle("Rate Fixer");
        dialog.setHeaderText("Please rate your experience with Fixer ID: " + fixerToRateId);

        // Get the DialogPane for customizing buttons and content
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL); // Add OK and Cancel buttons

        // Create a GridPane for layout within the dialog
        GridPane grid = new GridPane();
        grid.setHgap(10); // Horizontal spacing
        grid.setVgap(10); // Vertical spacing
        grid.setPadding(new Insets(20, 150, 10, 10)); // Padding around the grid

        // --- Star Rating UI ---
        HBox starsBox = new HBox(5); // HBox to hold star RadioButtons with 5px spacing
        starsBox.setAlignment(Pos.CENTER); // Center the stars
        ToggleGroup ratingGroup = new ToggleGroup(); // Ensures only one star can be selected
        RadioButton[] stars = new RadioButton[5]; // Array to hold 5 star RadioButtons
        for (int i = 0; i < 5; i++) {
            stars[i] = new RadioButton(String.valueOf(i + 1)); // Label star with its value (1-5)
            // Optionally, use star characters (e.g., "★") or images for RadioButton graphics
            stars[i].setToggleGroup(ratingGroup); // Add to the toggle group
            stars[i].setUserData(i + 1); // Store the integer rating value (1-5) with the RadioButton
            starsBox.getChildren().add(stars[i]); // Add star to the HBox
        }

        // --- Comment Area ---
        TextArea commentArea = new TextArea();
        commentArea.setPromptText("Enter your comment here (optional)");
        commentArea.setWrapText(true); // Allow text to wrap

        // Add components to the GridPane
        grid.add(new Label("Rating:"), 0, 0); // Row 0, Col 0
        grid.add(starsBox, 1, 0);             // Row 0, Col 1
        grid.add(new Label("Comment:"), 0, 1); // Row 1, Col 0
        grid.add(commentArea, 1, 1);          // Row 1, Col 1

        // Set the GridPane as the content of the dialog
        dialogPane.setContent(grid);

        // --- Dialog Logic ---
        // Disable the OK button initially; enable it only when a star rating is selected
        final Button okButton = (Button) dialogPane.lookupButton(ButtonType.OK);
        okButton.setDisable(true);
        ratingGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            okButton.setDisable(newToggle == null); // OK button enabled if a star is selected
        });

        // Define what happens when OK or Cancel is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                // Get the selected rating value and the comment text
                Integer rating = (Integer) ratingGroup.getSelectedToggle().getUserData();
                String comment = commentArea.getText().trim();
                return new Pair<>(rating, comment); // Return a Pair containing rating and comment
            }
            return null; // Return null if Cancel is clicked or dialog is closed
        });

        // Show the dialog and wait for user input
        Optional<Pair<Integer, String>> result = dialog.showAndWait();

        // If the user clicked OK and provided input, submit the rating
        result.ifPresent(ratingCommentPair -> {
            /*
            Start part 3: Submitting the rating to the database (called from showRatingDialog)
            */
            submitRatingToDatabase(fixerToRateId, ratingCommentPair.getKey(), ratingCommentPair.getValue(), senderUserId);
            /*
            End part 3
            */
        });
    }
    /*
    End part 2
    */


    /*
    Start part 3: Submitting the rating to the database
    This method handles the database operations for recording a fixer's rating.
    'fixerToRateId' is the ID of the fixer being rated.
    'ratingValue' is the star rating (1-5) given by the user.
    'comment' is the optional textual feedback.
    'senderUserId' is the ID of the user who submitted the rating.

    The process involves:
    1. Fetching the fixer's current average rate and total number of ratings.
    2. Calculating the new average rate using the formula:
       new_average = ((current_average * current_sum_customers) + new_rating_value) / (current_sum_customers + 1)
    3. Updating the fixer's record in the 'Rate' table with the new average, incremented customer count, and comment.
    4. Updating the sender's record in the 'Users' table to reset 'canRate' to 0 and clear 'fixer_id'.
    All these operations are performed within a database transaction.
    */
    private void submitRatingToDatabase(int fixerToRateId, int ratingValue, String comment, int senderUserId) {
        new Thread(() -> { // Database operations on a background thread
            Connection conn = null;
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false); // Start database transaction

                // --- Variables to hold data fetched from Rate table ---
                float currentAverageRateFromDB = 0.0f;  // Current average rating of the fixer
                int currentSumOfCustomersFromDB = 0; // Current total number of customers who rated this fixer

                // --- Step 1: Fetch current rating info for the fixer from the Rate table ---
                // The 'users_id' in the Rate table corresponds to the fixer's user_id.
                String selectRateSql = "SELECT rate, sum_of_customers FROM Rate WHERE users_id = ?";
                try (PreparedStatement selectStmt = conn.prepareStatement(selectRateSql)) {
                    selectStmt.setInt(1, fixerToRateId); // ID of the fixer being rated
                    ResultSet rs = selectStmt.executeQuery();
                    if (rs.next()) {
                        currentAverageRateFromDB = rs.getFloat("rate");
                        currentSumOfCustomersFromDB = rs.getInt("sum_of_customers");
                    } else {
                        // This scenario implies the fixer does not have an initial record in the Rate table.
                        // This should ideally be handled by ensuring RegisterController creates one for every fixer.
                        // If it can occur, the logic here might need to INSERT a new Rate row
                        // or this warning/error might be appropriate.
                        System.err.println("Warning: No existing Rate entry found for fixer ID: " + fixerToRateId +
                                ". If this is the first rating, initial values will be used.");
                        // If a Rate row must exist (e.g., created on fixer registration), this could be an error:
                        // throw new SQLException("Critical: Rate entry not found for fixer: " + fixerToRateId);
                        // For this calculation, we'll proceed as if current rate and sum are 0 if no record found.
                    }
                }

                // --- Step 2: Calculate new average rate and new sum of customers ---
                float newCalculatedAverageRate; // The new average rate to be stored
                int newTotalSumOfCustomers = currentSumOfCustomersFromDB + 1; // Increment customer count

                if (currentSumOfCustomersFromDB == 0) {
                    // If this is the first rating for the fixer
                    newCalculatedAverageRate = (float) ratingValue;
                } else {
                    // Calculate the sum of all points from previous ratings
                    float totalPreviousRatingPoints = currentAverageRateFromDB * currentSumOfCustomersFromDB;
                    // Add the new rating value to the total previous points
                    float newTotalRatingPoints = totalPreviousRatingPoints + ratingValue;
                    // Divide by the new total number of customers to get the new average
                    newCalculatedAverageRate = newTotalRatingPoints / newTotalSumOfCustomers;
                }

                // --- Step 3: Update the Rate table for the fixer ---
                // The 'apartment_id' is set to NULL here as its context isn't directly provided by this rating action.
                // If 'apartment_id' needs to be preserved or derived, this query needs modification.
                String updateRateSql = "UPDATE Rate SET rate = ?, sum_of_customers = ?, comment = ?, apartment_id = NULL WHERE users_id = ?";
                try (PreparedStatement updateRateStmt = conn.prepareStatement(updateRateSql)) {
                    updateRateStmt.setFloat(1, newCalculatedAverageRate);       // New average rate
                    updateRateStmt.setInt(2, newTotalSumOfCustomers);        // New sum of customers
                    if (comment != null && !comment.isEmpty()) {
                        updateRateStmt.setString(3, comment);               // User's comment
                    } else {
                        updateRateStmt.setNull(3, java.sql.Types.VARCHAR);  // Set comment to NULL if empty
                    }
                    updateRateStmt.setInt(4, fixerToRateId);                // Condition: fixer's ID
                    int rateRowsAffected = updateRateStmt.executeUpdate();
                    if (rateRowsAffected == 0) {
                        // This could happen if the fixer's Rate record didn't exist and wasn't created.
                        // (See warning in Step 1).
                        throw new SQLException("Failed to update rate for fixer. Fixer rate record might not exist or no change made. Fixer ID: " + fixerToRateId);
                    }
                }

                // --- Step 4: Update Users table for the SENDER (reset rating ability) ---
                // Set canRate to 0 (false) and clear fixer_id for the user who just submitted the rating.
                String updateUserSql = "UPDATE Users SET canRate = 0, fixer_id = NULL WHERE user_id = ?";
                try (PreparedStatement updateUserStmt = conn.prepareStatement(updateUserSql)) {
                    updateUserStmt.setInt(1, senderUserId); // ID of the user (Sender) who rated
                    int userRowsAffected = updateUserStmt.executeUpdate();
                    if (userRowsAffected == 0) {
                        throw new SQLException("Failed to update sender's rating status. User not found or no change made for User ID: " + senderUserId);
                    }
                }

                conn.commit(); // Commit all database changes in the transaction
                Platform.runLater(() -> showAlertt("Rating Submitted", "Thank you for your feedback!", Alert.AlertType.INFORMATION));

            } catch (SQLException e) {
                if (conn != null) {
                    try {
                        conn.rollback(); // Rollback transaction on any SQL error
                        System.err.println("Database transaction rolled back due to error.");
                    } catch (SQLException ex) {
                        ex.printStackTrace(); // Log rollback error
                    }
                }
                e.printStackTrace(); // Log the main SQL error
                Platform.runLater(() -> showAlertt("Database Error", "Failed to submit rating: " + e.getMessage(), Alert.AlertType.ERROR));
            } finally {
                if (conn != null) {
                    try {
                        conn.setAutoCommit(true); // Restore default auto-commit behavior
                        conn.close(); // Close the database connection
                    } catch (SQLException e) {
                        e.printStackTrace(); // Log error closing connection
                    }
                }
            }
        }).start();
    }
    /*
    End part 3
    */




    private void loadLocations() {
        List<String> locations = new ArrayList<>();
        locations.add("All"); // Add "All" option
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT DISTINCT makan FROM Users WHERE usertype = 'Fixer' AND makan IS NOT NULL")) {
            while (rs.next()) {
                locations.add(rs.getString("makan"));
            }
            locationComboBox.setItems(FXCollections.observableArrayList(locations));
        } catch (SQLException e) {
            e.printStackTrace();
            String errorDetails = "SQL Error: " + e.getMessage() + "\nSQL State: " + e.getSQLState() + "\nError Code: " + e.getErrorCode();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load locations.\n" + errorDetails);
        }
    }

    private void loadFixers(String location) {
        fixerList.clear();
        String query = "SELECT user_id, name, email, Fixertype, gov, makan FROM Users WHERE usertype = 'Fixer'";
        if (location != null && !location.isEmpty() && !location.equals("All")) {
            query += " AND makan = ?";
        }
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            if (location != null && !location.isEmpty() && !location.equals("All")) {
                pstmt.setString(1, location);
            }
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                fixerList.add(new Fixer(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("Fixertype"),
                        rs.getString("gov"),
                        rs.getString("makan")
                ));
            }
            fixersTable.setItems(fixerList);
        } catch (SQLException e) {
            e.printStackTrace();
            String errorDetails = "SQL Error: " + e.getMessage() + "\nSQL State: " + e.getSQLState() + "\nError Code: " + e.getErrorCode();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load fixers.\n" + errorDetails);
        }
    }

    private void sendRequest(int receiverId, LocalDate sentAt, int priority) {
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(
                     "SELECT COUNT(*) FROM Requests WHERE sender_id = ? AND receiver_id = ? AND RequestsStatis = 'pending'");
             PreparedStatement insertStmt = conn.prepareStatement(
                     "INSERT INTO Requests (sender_id, receiver_id, RequestsType, priority, RequestsStatis, message, sent_at) VALUES (?, ?, ?, ?, ?, ?, ?)")) {

            // Check for existing pending request to the same fixer
            checkStmt.setInt(1, userId);
            checkStmt.setInt(2, receiverId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                showAlert(Alert.AlertType.WARNING, "Duplicate Request", "You already have a pending request for this fixer.");
                return;
            }

            // Proceed with inserting the new request
            insertStmt.setInt(1, userId);
            insertStmt.setInt(2, receiverId);
            insertStmt.setString(3, "Fixer Request");
            insertStmt.setInt(4, priority); // Use the provided priority
            insertStmt.setString(5, "pending");
            insertStmt.setString(6, "Service request from user " + userId);
            insertStmt.setDate(7, java.sql.Date.valueOf(sentAt));
            insertStmt.executeUpdate();
            showAlert(Alert.AlertType.INFORMATION, "Request Sent", "Request sent successfully to fixer ID " + receiverId + " with priority " + priority);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to send request.\n" + e.getMessage());
        }
    }

    private void showAcceptedRequests() {
        String query = "SELECT receiver_id, RequestsStatis, sent_at FROM Requests WHERE sender_id = ?";
        StringBuilder message = new StringBuilder();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                int receiverId = rs.getInt("receiver_id");
                String status = rs.getString("RequestsStatis");
                Date sentAt = rs.getDate("sent_at");
                String statusText = status.equals("pending") ? "Request Pending" :
                        status.equals("Accepted") ? "Request Accepted" : "Request Rejected";
                message.append("Fixer ID: ").append(receiverId)
                        .append(", Status: ").append(statusText)
                        .append(", Sent At: ").append(sentAt)
                        .append("\n");
            }
            if (message.length() == 0) {
                message.append("No requests found.");
            }
            showAlert(Alert.AlertType.INFORMATION, "Request Status", message.toString());
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load requests.\n" + e.getMessage());
        }
    }

    private void sendUrgentRequest() {
        String selectedLocation = locationComboBox.getValue();
        if (selectedLocation == null || selectedLocation.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Location Required", "Please select a location to send urgent requests.");
            return;
        }
        String query = "SELECT user_id FROM Users WHERE usertype = 'Fixer' AND makan = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, selectedLocation);
            ResultSet rs = pstmt.executeQuery();
            int count = 0;
            while (rs.next()) {
                int receiverId = rs.getInt("user_id");
                sendRequest(receiverId, LocalDate.now(), 2); // Priority 2 for urgent request
                count++;
            }
            showAlert(Alert.AlertType.INFORMATION, "Urgent Requests Sent", "Sent urgent requests to " + count + " fixers in " + selectedLocation);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to send urgent requests.\n" + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Navigation methods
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
            System.out.println("Error loading Analytics View");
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
            userstage.setTitle("Reports Page   " + userId);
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
            userstage.setTitle("Services Page  " + userId);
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




    private void showAlertt(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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





    void openUserApp() {
        int portNum = getPortNumberForUser();
        if (portNum == -1) {
            showAlert(Alert.AlertType.ERROR, "Error", "No accepted request found with a port number.");
            return;
        }

        // Show port number and prompt for input
        TextInputDialog dialog = new TextInputDialog(String.valueOf(portNum));
        dialog.setTitle("Join Chat");
        dialog.setHeaderText("Enter the chat server port");
        dialog.setContentText("Port (shown: " + portNum + "):");
        dialog.showAndWait().ifPresent(input -> {
            try {
                int enteredPort = Integer.parseInt(input.trim());
                if (enteredPort == portNum && isValidPort(enteredPort)) {
                    try {
                        ChatServer.startServer(enteredPort);
                        Stage userAppStage = new Stage();
                        UserApp userApp = new UserApp(enteredPort);
                        userApp.start(userAppStage);
                    } catch (IOException e) {
                        showAlert(Alert.AlertType.ERROR, "Server Error", "Failed to start ChatServer on port " + enteredPort + ": " + e.getMessage());
                    } catch (Exception e) {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to open UserApp: " + e.getMessage());
                    }
                } else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Invalid or incorrect port number. Must match " + portNum);
                }
            } catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Invalid port format. Enter a 4-digit number.");
            }
        });
    }

    private int getPortNumberForUser() {
        String query = "SELECT TOP 1 ar.portNum " +
                "FROM [AlgoRent_oop].[dbo].[Requests] r " +
                "JOIN [AlgoRent_oop].[dbo].[Accepted_Requests] ar ON r.RequestsId = ar.RequestsId " +
                "WHERE r.sender_id = ? AND r.RequestsStatis = 'accepted'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("portNum");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to retrieve port number: " + e.getMessage());
        }
        return -1;
    }

    private boolean isValidPort(int port) {
        String portStr = String.valueOf(port);
        if (portStr.length() != 4) return false;
        for (char c : portStr.toCharArray()) {
            if (c < '1' || c > '9') return false;
        }
        return true;
    }

    // Fixer model class
    public static class Fixer {
        private final SimpleIntegerProperty id;
        private final SimpleStringProperty name;
        private final SimpleStringProperty email;
        private final SimpleStringProperty fixerType;
        private final SimpleStringProperty gov;
        private final SimpleStringProperty makan;

        public Fixer(int id, String name, String email, String fixerType, String gov, String makan) {
            this.id = new SimpleIntegerProperty(id);
            this.name = new SimpleStringProperty(name);
            this.email = new SimpleStringProperty(email);
            this.fixerType = new SimpleStringProperty(fixerType);
            this.gov = new SimpleStringProperty(gov);
            this.makan = new SimpleStringProperty(makan);
        }

        public SimpleIntegerProperty idProperty() { return id; }
        public SimpleStringProperty nameProperty() { return name; }
        public SimpleStringProperty emailProperty() { return email; }
        public SimpleStringProperty fixerTypeProperty() { return fixerType; }
        public SimpleStringProperty govProperty() { return gov; }
        public SimpleStringProperty makanProperty() { return makan; }
        public int getId() { return id.get(); }
    }
}