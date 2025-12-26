package com.example.demo3;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.ServerSocket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class AcceptedRequestsController extends BaseController {

    @FXML private TableView<RequestData> requestsTable;
    @FXML private TableColumn<RequestData, Integer> requestsIdColumn;
    @FXML private TableColumn<RequestData, Integer> senderIdColumn;
    @FXML private TableColumn<RequestData, Integer> receiverIdColumn;
    @FXML private TableColumn<RequestData, String> requestsTypeColumn;
    @FXML private TableColumn<RequestData, String> priorityColumn;
    @FXML private TableColumn<RequestData, String> statusColumn;
    @FXML private TableColumn<RequestData, String> messageColumn;
    @FXML private TableColumn<RequestData, String> sentAtColumn;
    @FXML private TableColumn<RequestData, Void> actionColumn;
    @FXML private Button doneButton;
    @FXML private Button dashboardButton;
    @FXML private Button acceptedRequestsButton;
    @FXML private Button requestsButton;
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;
    @FXML private Button rateButton1;
    @FXML private Button complaintsButton;


    private static final String ACTIVE_STYLE = "-fx-background-color: #3B82F6; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: white; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;";
    private static final String INACTIVE_STYLE = "-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #D1D5DB; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;";

    @FXML
    public void initialize() {
        requestsIdColumn.setCellValueFactory(new PropertyValueFactory<>("requestsId"));
        senderIdColumn.setCellValueFactory(new PropertyValueFactory<>("senderId"));
        receiverIdColumn.setCellValueFactory(new PropertyValueFactory<>("receiverId"));
        requestsTypeColumn.setCellValueFactory(new PropertyValueFactory<>("requestsType"));
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
        sentAtColumn.setCellValueFactory(new PropertyValueFactory<>("sentAt"));

        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button openChatButton = new Button("Open Chat");

            {
                openChatButton.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand;");
                openChatButton.setOnAction(event -> {
                    RequestData request = getTableView().getItems().get(getIndex());
                    handleOpenChat(request.getRequestsId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox hbox = new HBox(openChatButton);
                    setGraphic(hbox);
                }
            }
        });

        setButtonStyles(acceptedRequestsButton);

        dashboardButton.setOnAction(event -> openHomePageScene());
        acceptedRequestsButton.setOnAction(event -> openAcceptedRequestsScene());
        requestsButton.setOnAction(event -> openRequestsPageScene());
        rateButton1.setOnAction(event -> openratePageScene());
        notificationsButton.setOnAction(event -> openNotificationsScene());
        complaintsButton.setOnAction(event -> openComplaintsScene());
        logoutButton.setOnAction(event -> logout());
        doneButton.setOnAction(event -> handleDone());

        if (currentUserId != 0) {
            loadAcceptedRequests();
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        loadAcceptedRequests();
    }

    private void setButtonStyles(Button activeButton) {
        dashboardButton.setStyle(INACTIVE_STYLE);
        acceptedRequestsButton.setStyle(INACTIVE_STYLE);
        requestsButton.setStyle(INACTIVE_STYLE);
        logoutButton.setStyle("-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #EF4444; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;");
        activeButton.setStyle(ACTIVE_STYLE);
    }

    private void loadAcceptedRequests() {
        ObservableList<RequestData> requestData = FXCollections.observableArrayList();
        String sql = "SELECT r.RequestsId, r.sender_id, r.receiver_id, r.RequestsType, r.priority, r.RequestsStatis, r.message, r.sent_at " +
                "FROM [dbo].[Requests] r " +
                "JOIN [dbo].[Accepted_Requests] ar ON r.RequestsId = ar.RequestsId " +
                "WHERE ar.user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, currentUserId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                requestData.add(new RequestData(
                        rs.getInt("RequestsId"),
                        rs.getInt("sender_id"),
                        rs.getInt("receiver_id"),
                        rs.getString("RequestsType"),
                        rs.getString("priority"),
                        rs.getString("RequestsStatis"),
                        rs.getString("message"),
                        rs.getString("sent_at")
                ));
            }
            requestsTable.setItems(requestData);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to load accepted requests: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void handleOpenChat(int requestsId) {
        // Query portNum
        String sql = "SELECT ar.portNum " +
                "FROM [dbo].[Accepted_Requests] ar " +
                "JOIN [dbo].[Requests] r ON ar.RequestsId = r.RequestsId " +
                "WHERE ar.RequestsId = ? AND ar.user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, requestsId);
            stmt.setInt(2, currentUserId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                int portNum = rs.getInt("portNum");
                if (rs.wasNull()) {
                    showAlert("Error", "No port number assigned for Request ID " + requestsId, Alert.AlertType.ERROR);
                    return;
                }

                // Show port number
                showAlert("Chat Server Port", "Port for Request ID " + requestsId + ": " + portNum, Alert.AlertType.INFORMATION);

                // Prompt for port input
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Join Chat");
                dialog.setHeaderText("Enter the chat server port");
                dialog.setContentText("Port:");
                Optional<String> result = dialog.showAndWait();

                if (result.isPresent()) {
                    String inputPort = result.get().trim();
                    try {
                        int enteredPort = Integer.parseInt(inputPort);
                        if (enteredPort != portNum || !isValidPort(enteredPort)) {
                            showAlert("Error", "Invalid or incorrect port number. Must match " + portNum, Alert.AlertType.ERROR);
                            return;
                        }

                        // Check if port is in use
                        if (isPortInUse(enteredPort)) {
                            Alert conflictAlert = new Alert(Alert.AlertType.WARNING);
                            conflictAlert.setTitle("Port Conflict");
                            conflictAlert.setHeaderText(null);
                            conflictAlert.setContentText("Port " + enteredPort + " is already in use. Would you like to proceed anyway (existing server) or cancel?");
                            conflictAlert.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
                            Optional<ButtonType> conflictResult = conflictAlert.showAndWait();
                            if (conflictResult.isPresent() && conflictResult.get() == ButtonType.NO) {
                                return;
                            }
                            // Proceed with existing server if YES
                        } else {
                            // Start ChatServer if port is free
                            try {
                                ChatServer.startServer(enteredPort);
                            } catch (IOException e) {
                                showAlert("Server Error", "Failed to start ChatServer on port " + enteredPort + ": " + e.getMessage(), Alert.AlertType.ERROR);
                                return;
                            }
                        }

                        // Launch FixerApp
                        try {
                            Stage fixerStage = new Stage();
                            FixerApp fixerApp = new FixerApp(enteredPort);
                            fixerApp.start(fixerStage);
                        } catch (Exception e) {
                            e.printStackTrace();
                            showAlert("Error", "Failed to open FixerApp: " + e.getMessage(), Alert.AlertType.ERROR);
                        }
                    } catch (NumberFormatException e) {
                        showAlert("Error", "Invalid port format. Enter a 4-digit number.", Alert.AlertType.ERROR);
                    }
                }
            } else {
                showAlert("Error", "No Accepted_Requests record found for Request ID " + requestsId, Alert.AlertType.ERROR);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to retrieve chat server port: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private boolean isValidPort(int port) {
        String portStr = String.valueOf(port);
        if (portStr.length() != 4) return false;
        for (char c : portStr.toCharArray()) {
            if (c < '1' || c > '9') return false;
        }
        return true;
    }

    private boolean isPortInUse(int port) {
        try (ServerSocket socket = new ServerSocket(port)) {
            return false; // Port is free
        } catch (IOException e) {
            return true; // Port is in use
        }
    }

    @FXML
    private void handleDone() {
        RequestData selectedRequest = requestsTable.getSelectionModel().getSelectedItem();

        if (selectedRequest == null) {
            showAlert("No Selection", "Please select a request to mark as done.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle("Confirm Action");
        confirmationAlert.setHeaderText("Complete and Remove Request?");
        confirmationAlert.setContentText("Are you sure you want to mark request ID " + selectedRequest.getRequestsId() +
                " as done for sender ID " + selectedRequest.getSenderId() +
                " and remove it from your accepted list?");

        Optional<ButtonType> result = confirmationAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            int requestsId = selectedRequest.getRequestsId();
            int senderUserIdToUpdate = selectedRequest.getSenderId();
            int fixerIdForSender = currentUserId;

            Connection conn = null;
            try {
                conn = DatabaseConnection.getConnection();
                conn.setAutoCommit(false);

                String updateUserSql = "UPDATE Users SET canRate = ISNULL(canRate, 0) + 1, fixer_id = ? WHERE user_id = ?";
                try (PreparedStatement updateUserStmt = conn.prepareStatement(updateUserSql)) {
                    updateUserStmt.setInt(1, fixerIdForSender);
                    updateUserStmt.setInt(2, senderUserIdToUpdate);
                    int userRowsAffected = updateUserStmt.executeUpdate();
                    if (userRowsAffected == 0) {
                        throw new SQLException("Failed to update user details for sender ID: " + senderUserIdToUpdate);
                    }
                }

                String deleteAcceptedRequestSql = "DELETE FROM Accepted_Requests WHERE RequestsId = ? AND user_id = ?";
                try (PreparedStatement deleteStmt = conn.prepareStatement(deleteAcceptedRequestSql)) {
                    deleteStmt.setInt(1, requestsId);
                    deleteStmt.setInt(2, currentUserId);
                    int deleteRowsAffected = deleteStmt.executeUpdate();
                    if (deleteRowsAffected == 0) {
                        System.out.println("Warning: No row found in Accepted_Requests for RequestsId=" + requestsId);
                    }
                }

                conn.commit();
                showAlert("Success", "Request processed for sender ID " + senderUserIdToUpdate + ". Request ID " + requestsId + " removed from your accepted list.", Alert.AlertType.INFORMATION);
                loadAcceptedRequests();

            } catch (SQLException e) {
                if (conn != null) {
                    try {
                        conn.rollback();
                    } catch (SQLException ex) {
                        System.err.println("Error during transaction rollback: " + ex.getMessage());
                    }
                }
                e.printStackTrace();
                showAlert("Database Error", "Failed to process request: " + e.getMessage(), Alert.AlertType.ERROR);
            } finally {
                if (conn != null) {
                    try {
                        conn.setAutoCommit(true);
                        conn.close();
                    } catch (SQLException e) {
                        System.err.println("Error closing connection: " + e.getMessage());
                    }
                }
            }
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
        } catch (NullPointerException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Logout button or its scene is null!", Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static class RequestData {
        private final int requestsId;
        private final int senderId;
        private final int receiverId;
        private final String requestsType;
        private final String priority;
        private final String status;
        private final String message;
        private final String sentAt;

        public RequestData(int requestsId, int senderId, int receiverId, String requestsType, String priority, String status, String message, String sentAt) {
            this.requestsId = requestsId;
            this.senderId = senderId;
            this.receiverId = receiverId;
            this.requestsType = requestsType;
            this.priority = priority;
            this.status = status;
            this.message = message;
            this.sentAt = sentAt;
        }

        public int getRequestsId() { return requestsId; }
        public int getSenderId() { return senderId; }
        public int getReceiverId() { return receiverId; }
        public String getRequestsType() { return requestsType; }
        public String getPriority() { return priority; }
        public String getStatus() { return status; }
        public String getMessage() { return message; }
        public String getSentAt() { return sentAt; }
    }
}