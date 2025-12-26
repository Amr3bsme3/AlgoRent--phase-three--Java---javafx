package com.example.demo3;

import javafx.application.HostServices;
import javafx.beans.property.SimpleFloatProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;

public class AddOfferController extends BaseController {

    @FXML private Button shopDashboardButton;
    @FXML private Button addShopButton;
    @FXML private Button addOfferButton;
    @FXML private Button scanGiftCardButton;
    @FXML private Button notificationsButton;
    @FXML private Button logoutButton;

    // Form fields
    @FXML private TextField shopNameField;
    @FXML private ComboBox<String> govComboBox;
    @FXML private TextField makanField;
    @FXML private TextField discountField;
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private Button submitButton;
    @FXML private Label greetingLabel;
    @FXML private Label userIdLabel;

    // Fields for viewing offers
    @FXML private Button viewOffersButton;
    @FXML private TableView<Offer> offersTable;
    @FXML private TableColumn<Offer, Integer> offerIdColumn;
    @FXML private TableColumn<Offer, String> shopNameColumn;
    @FXML private TableColumn<Offer, String> govColumn;
    @FXML private TableColumn<Offer, String> makanColumn;
    @FXML private TableColumn<Offer, Float> discountColumn;
    @FXML private TableColumn<Offer, LocalDate> startDateColumn;
    @FXML private TableColumn<Offer, LocalDate> endDateColumn;

    private int editOfferId = -1;
    private HostServices hostServices;

    // Offer class for TableView
    public static class Offer {
        private final SimpleIntegerProperty offerId;
        private final SimpleStringProperty shopName;
        private final SimpleStringProperty gov;
        private final SimpleStringProperty makan;
        private final SimpleFloatProperty discount;
        private final SimpleObjectProperty<LocalDate> startDate;
        private final SimpleObjectProperty<LocalDate> endDate;

        public Offer(int offerId, String shopName, String gov, String makan, float discount, LocalDate startDate, LocalDate endDate) {
            this.offerId = new SimpleIntegerProperty(offerId);
            this.shopName = new SimpleStringProperty(shopName);
            this.gov = new SimpleStringProperty(gov);
            this.makan = new SimpleStringProperty(makan);
            this.discount = new SimpleFloatProperty(discount);
            this.startDate = new SimpleObjectProperty<>(startDate);
            this.endDate = new SimpleObjectProperty<>(endDate);
        }

        public int getOfferId() { return offerId.get(); }
        public String getShopName() { return shopName.get(); }
        public String getGov() { return gov.get(); }
        public String getMakan() { return makan.get(); }
        public float getDiscount() { return discount.get(); }
        public LocalDate getStartDate() { return startDate.get(); }
        public LocalDate getEndDate() { return endDate.get(); }

        public SimpleIntegerProperty offerIdProperty() { return offerId; }
        public SimpleStringProperty shopNameProperty() { return shopName; }
        public SimpleStringProperty govProperty() { return gov; }
        public SimpleStringProperty makanProperty() { return makan; }
        public SimpleFloatProperty discountProperty() { return discount; }
        public SimpleObjectProperty<LocalDate> startDateProperty() { return startDate; }
        public SimpleObjectProperty<LocalDate> endDateProperty() { return endDate; }
    }

    public void setHostServices(HostServices hostServices) {
        this.hostServices = hostServices;
    }

    public void initialize() {
        // Initialize navigation buttons with null checks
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

        // Initialize form components
        initializeForm();

        // Set up submit button action
        if (submitButton != null) {
            submitButton.setOnAction(event -> addOrUpdateOffer());
        }

        // Initialize view offers button and table
        if (viewOffersButton != null) {
            viewOffersButton.setOnAction(event -> viewOffers());
        } else {
            System.err.println("Error: viewOffersButton is null!");
        }

        if (offersTable != null) {
            // Set up table columns
            offerIdColumn.setCellValueFactory(cellData -> cellData.getValue().offerIdProperty().asObject());
            shopNameColumn.setCellValueFactory(cellData -> cellData.getValue().shopNameProperty());
            govColumn.setCellValueFactory(cellData -> cellData.getValue().govProperty());
            makanColumn.setCellValueFactory(cellData -> cellData.getValue().makanProperty());
            discountColumn.setCellValueFactory(cellData -> cellData.getValue().discountProperty().asObject());
            discountColumn.setCellFactory(column -> new TableCell<Offer, Float>() {
                @Override
                protected void updateItem(Float item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(String.format("%.1f%%", item));
                    }
                }
            });
            startDateColumn.setCellValueFactory(cellData -> cellData.getValue().startDateProperty());
            endDateColumn.setCellValueFactory(cellData -> cellData.getValue().endDateProperty());

            // Add double-click handler for editing
            offersTable.setRowFactory(tv -> {
                TableRow<Offer> row = new TableRow<>();
                row.setOnMouseClicked(event -> {
                    if (event.getClickCount() == 2 && !row.isEmpty()) {
                        Offer selectedOffer = row.getItem();
                        preFillForm(
                                selectedOffer.getShopName(),
                                selectedOffer.getGov(),
                                selectedOffer.getMakan(),
                                selectedOffer.getDiscount(),
                                selectedOffer.getStartDate(),
                                selectedOffer.getEndDate(),
                                selectedOffer.getOfferId()
                        );
                    }
                });
                return row;
            });

            // Show table by default
            viewOffers();
        } else {
            System.err.println("Error: offersTable is null!");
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
        if (govComboBox != null) {
            govComboBox.getItems().addAll(
                    "Cairo", "Giza", "Alexandria", "Dakahlia", "Red Sea",
                    "Beheira", "Fayoum", "Gharbiya", "Ismailia", "Menofia",
                    "Minya", "Qaliubiya", "New Valley", "Suez", "Aswan",
                    "Assiut", "Beni Suef", "Port Said", "Damietta", "Sharkia",
                    "South Sinai", "Kafr Al sheikh", "Matrouh", "Luxor", "Qena", "North Sinai"
            );
        }
    }

    public void preFillForm(String shopName, String gov, String makan, float discount, LocalDate startDate, LocalDate endDate, int offerId) {
        if (shopNameField != null) shopNameField.setText(shopName);
        if (govComboBox != null) govComboBox.setValue(gov);
        if (makanField != null) makanField.setText(makan);
        if (discountField != null) discountField.setText(String.valueOf(discount));
        if (startDatePicker != null) startDatePicker.setValue(startDate);
        if (endDatePicker != null) endDatePicker.setValue(endDate);
        editOfferId = offerId;
        if (submitButton != null) submitButton.setText("Update Offer");
    }

    private void addOrUpdateOffer() {
        // Validate inputs
        if (shopNameField == null || govComboBox == null || makanField == null || discountField == null ||
                startDatePicker == null || endDatePicker == null) {
            showAlert("Error", "Form fields are not properly initialized", Alert.AlertType.ERROR);
            return;
        }

        if (shopNameField.getText().isEmpty() || govComboBox.getValue() == null || makanField.getText().isEmpty() ||
                discountField.getText().isEmpty() || startDatePicker.getValue() == null || endDatePicker.getValue() == null) {
            showAlert("Error", "Please fill all required fields", Alert.AlertType.ERROR);
            return;
        }

        try {
            float discountPercentage = Float.parseFloat(discountField.getText());
            if (discountPercentage < 0 || discountPercentage > 100) {
                showAlert("Error", "Discount percentage must be between 0 and 100", Alert.AlertType.ERROR);
                return;
            }

            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            if (endDate.isBefore(startDate)) {
                showAlert("Error", "End date must be after start date", Alert.AlertType.ERROR);
                return;
            }

            int userId = getCurrentUserId();
            int shopId = getShopId(shopNameField.getText(), govComboBox.getValue(), makanField.getText(), userId);

            if (shopId == -1) {
                showAlert("Error", "No shop found with the provided name, governorate, and makan. Please add the shop first.", Alert.AlertType.ERROR);
                return;
            }

            try (Connection connection = DatabaseConnection.getConnection()) {
                if (editOfferId == -1) {
                    String sql = "INSERT INTO Offer (Discount_percentage, start_date, end_date, shopID) VALUES (?, ?, ?, ?)";
                    PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                    statement.setFloat(1, discountPercentage);
                    statement.setDate(2, java.sql.Date.valueOf(startDate));
                    statement.setDate(3, java.sql.Date.valueOf(endDate));
                    statement.setInt(4, shopId);

                    int rowsInserted = statement.executeUpdate();
                    if (rowsInserted > 0) {
                        showAlert("Success", "Offer added successfully!", Alert.AlertType.INFORMATION);
                        clearForm();
                        viewOffers(); // Refresh table
                    }
                } else {
                    String sql = "UPDATE Offer SET Discount_percentage = ?, start_date = ?, end_date = ?, shopID = ? WHERE offerID = ?";
                    PreparedStatement statement = connection.prepareStatement(sql);
                    statement.setFloat(1, discountPercentage);
                    statement.setDate(2, java.sql.Date.valueOf(startDate));
                    statement.setDate(3, java.sql.Date.valueOf(endDate));
                    statement.setInt(4, shopId);
                    statement.setInt(5, editOfferId);

                    int rowsUpdated = statement.executeUpdate();
                    if (rowsUpdated > 0) {
                        showAlert("Success", "Offer updated successfully!", Alert.AlertType.INFORMATION);
                        clearForm();
                        viewOffers(); // Refresh table
                    } else {
                        showAlert("Error", "Failed to update offer.", Alert.AlertType.ERROR);
                    }
                }
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid discount percentage format", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save offer: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void viewOffers() {
        if (offersTable == null) {
            showAlert("Error", "Offers table is not initialized", Alert.AlertType.ERROR);
            return;
        }

        offersTable.setVisible(true);
        viewOffersButton.setText("Hide Offers");
        offersTable.getItems().clear();
        try (Connection connection = DatabaseConnection.getConnection()) {
            String sql = "SELECT o.offerID, s.shopName, s.gov, s.makan, o.Discount_percentage, o.start_date, o.end_date " +
                    "FROM Offer o JOIN Shop s ON o.shopID = s.shopID WHERE s.users_id = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, currentUserId);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                Offer offer = new Offer(
                        resultSet.getInt("offerID"),
                        resultSet.getString("shopName"),
                        resultSet.getString("gov"),
                        resultSet.getString("makan"),
                        resultSet.getFloat("Discount_percentage"),
                        resultSet.getDate("start_date") != null ? resultSet.getDate("start_date").toLocalDate() : null,
                        resultSet.getDate("end_date") != null ? resultSet.getDate("end_date").toLocalDate() : null
                );
                offersTable.getItems().add(offer);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to load offers: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private int getShopId(String shopName, String gov, String makan, int userId) throws SQLException {
        int shopId = -1;
        try (Connection connection = DatabaseConnection.getConnection()) {
            String selectSql = "SELECT shopID FROM Shop WHERE shopName = ? AND gov = ? AND makan = ? AND users_id = ?";
            PreparedStatement selectStatement = connection.prepareStatement(selectSql);
            selectStatement.setString(1, shopName);
            selectStatement.setString(2, gov);
            selectStatement.setString(3, makan);
            selectStatement.setInt(4, userId);
            ResultSet resultSet = selectStatement.executeQuery();

            if (resultSet.next()) {
                shopId = resultSet.getInt("shopID");
            }
        }
        return shopId;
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
        if (shopNameField != null) shopNameField.clear();
        if (govComboBox != null) govComboBox.getSelectionModel().clearSelection();
        if (makanField != null) makanField.clear();
        if (discountField != null) discountField.clear();
        if (startDatePicker != null) startDatePicker.setValue(null);
        if (endDatePicker != null) endDatePicker.setValue(null);
        editOfferId = -1;
        if (submitButton != null) submitButton.setText("Add Offer");
    }

    void openShopHomepageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/ShopOwnerHomepage.fxml"));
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
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddShop.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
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
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/AddOffer.fxml"));
            Parent root = fxmlLoader.load();
            AddOfferController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(hostServices);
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
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/ScanGiftCard.fxml"));
            Parent root = fxmlLoader.load();
            ScanGiftCardController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            controller.setHostServices(hostServices);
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
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/notifications_offers.fxml"));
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
            FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("/com/example/demo3/login.fxml"));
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
}