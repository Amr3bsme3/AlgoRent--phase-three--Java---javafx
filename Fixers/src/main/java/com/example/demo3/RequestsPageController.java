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
import javafx.stage.Stage;

import java.io.IOException;
import java.net.ServerSocket;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Random;

public class RequestsPageController extends BaseController {

    @FXML private TableView<RequestData> requestsTable;
    @FXML private TableColumn<RequestData, Integer> requestsIdColumn;
    @FXML private TableColumn<RequestData, Integer> senderIdColumn;
    @FXML private TableColumn<RequestData, String> requestsTypeColumn;
    @FXML private TableColumn<RequestData, String> priorityColumn;
    @FXML private TableColumn<RequestData, String> statusColumn;
    @FXML private TableColumn<RequestData, String> messageColumn;
    @FXML private TableColumn<RequestData, String> sentAtColumn;
    @FXML private TableColumn<RequestData, Void> actionColumn;
    @FXML private Button dashboardButton;
    @FXML private Button acceptedRequestsButton;
    @FXML private Button requestsButton1;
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
        requestsTypeColumn.setCellValueFactory(new PropertyValueFactory<>("requestsType"));
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        messageColumn.setCellValueFactory(new PropertyValueFactory<>("message"));
        sentAtColumn.setCellValueFactory(new PropertyValueFactory<>("sentAt"));

        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button acceptButton = new Button("Accept");
            private final Button rejectButton = new Button("Reject");

            {
                acceptButton.setStyle("-fx-background-color: #2ECC71; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand;");
                rejectButton.setStyle("-fx-background-color: #E74C3C; -fx-text-fill: white; -fx-font-size: 12px; -fx-cursor: hand;");
                acceptButton.setOnAction(event -> {
                    RequestData request = getTableView().getItems().get(getIndex());
                    handleAccept(request.getRequestsId());
                });
                rejectButton.setOnAction(event -> {
                    RequestData request = getTableView().getItems().get(getIndex());
                    handleReject(request.getRequestsId());
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    RequestData request = getTableView().getItems().get(getIndex());
                    if ("pending".equalsIgnoreCase(request.getStatus())) {
                        HBox hbox = new HBox(10, acceptButton, rejectButton);
                        setGraphic(hbox);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        setButtonStyles(requestsButton1);

        dashboardButton.setOnAction(event -> openHomePageScene());
        acceptedRequestsButton.setOnAction(event -> openAcceptedRequestsScene());
        requestsButton1.setOnAction(event -> openRequestsPageScene());
        rateButton1.setOnAction(event -> openratePageScene());
        notificationsButton.setOnAction(event -> openNotificationsScene());
        complaintsButton.setOnAction(event -> openComplaintsScene());
        logoutButton.setOnAction(event -> logout());

        if (currentUserId != 0) {
            loadRequests();
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        loadRequests();
    }

    private void setButtonStyles(Button activeButton) {
        dashboardButton.setStyle(INACTIVE_STYLE);
        acceptedRequestsButton.setStyle(INACTIVE_STYLE);
        requestsButton1.setStyle(INACTIVE_STYLE);
        logoutButton.setStyle("-fx-background-color: transparent; -fx-font-family: 'System'; -fx-font-size: 14px; -fx-padding: 0 25; -fx-text-fill: #EF4444; -fx-alignment: center-left; -fx-background-radius: 8; -fx-cursor: hand;");

        activeButton.setStyle(ACTIVE_STYLE);
    }

    private void loadRequests() {
        ObservableList<RequestData> requestData = FXCollections.observableArrayList();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT [RequestsId], [sender_id], [receiver_id], [RequestsType], [priority], [RequestsStatis], [message], [sent_at] " +
                    "FROM [AlgoRent_oop].[dbo].[Requests] WHERE receiver_id = ? AND RequestsStatis = 'pending'";
            PreparedStatement stmt = conn.prepareStatement(sql);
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
            showAlert("Database Error", "Failed to load requests: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private int generateRandomPort(Connection conn) throws SQLException {
        Random random = new Random();
        int port;
        boolean portAvailable;
        do {
            StringBuilder portStr = new StringBuilder();
            for (int i = 0; i < 4; i++) {
                portStr.append(random.nextInt(9) + 1);
            }
            port = Integer.parseInt(portStr.toString());

            // Check if port is already in Accepted_Requests
            String checkSql = "SELECT 1 FROM [dbo].[Accepted_Requests] WHERE portNum = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, port);
                portAvailable = !checkStmt.executeQuery().next();
            }

            // Check if port is available on the system
            if (portAvailable) {
                try (ServerSocket socket = new ServerSocket(port)) {
                    // Port is free
                } catch (IOException e) {
                    portAvailable = false;
                }
            }
        } while (!portAvailable);
        return port;
    }

    private void handleAccept(int requestsId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Generate random port
            int portNum = generateRandomPort(conn);

            // Insert into Accepted_Requests with portNum
            String sql = "INSERT INTO [dbo].[Accepted_Requests] (RequestsId, user_id, portNum) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, requestsId);
                stmt.setInt(2, currentUserId);
                stmt.setInt(3, portNum);
                stmt.executeUpdate();
            }

            // Update request status to 'accepted'
            String updateSql = "UPDATE [dbo].[Requests] SET RequestsStatis = 'accepted' WHERE RequestsId = ?";
            try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                updateStmt.setInt(1, requestsId);
                updateStmt.executeUpdate();
            }

            conn.commit();

            // Notify user
            showAlert("Success", "Request accepted successfully. Port reserved: " + portNum, Alert.AlertType.INFORMATION);

            // Refresh table
            loadRequests();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to accept request: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void handleReject(int requestsId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "UPDATE [dbo].[Requests] SET RequestsStatis = 'rejected' WHERE RequestsId = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, requestsId);
            stmt.executeUpdate();

            loadRequests();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to reject request: " + e.getMessage(), Alert.AlertType.ERROR);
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


    void openRequestsPageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/RequestsPage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) requestsButton1.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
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