package com.example.javafxproj.controller;

import com.example.javafxproj.model.Apartment;
import com.example.javafxproj.model.ApartmentRepository;
import com.example.javafxproj.model.Notification;
import com.example.javafxproj.model.NotificationRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.net.URL;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * Controller for the Apartment Request Management view.
 * Handles apartment request listing, approval, and rejection.
 */
public class ApartmentRequestController implements Initializable {

    @FXML
    private TextField searchField;
    
    @FXML
    private DatePicker startDatePicker;
    
    @FXML
    private DatePicker endDatePicker;

    @FXML
    private TableView<Apartment> apartmentTable;

    @FXML
    private TableColumn<Apartment, Integer> idColumn;

    @FXML
    private TableColumn<Apartment, String> ownerColumn;

    @FXML
    private TableColumn<Apartment, String> locationColumn;

    @FXML
    private TableColumn<Apartment, String> dateColumn;
    
    @FXML
    private TableColumn<Apartment, Void> actionColumn;

    @FXML
    private Label requestCountLabel;

    @FXML
    private VBox detailsContainer;

    @FXML
    private Label titleLabel;

    @FXML
    private Label ownerLabel;

    @FXML
    private Label priceLabel;

    @FXML
    private Label bedroomsLabel;

    @FXML
    private Label bathroomsLabel;

    @FXML
    private Label locationLabel;

    @FXML
    private Label descriptionLabel;

    @FXML
    private Label dateLabel;

    @FXML
    private Button approveButton;

    @FXML
    private Button rejectButton;

    private ApartmentRepository apartmentRepository;
    private NotificationRepository notificationRepository;
    private ObservableList<Apartment> apartmentList;
    private List<Apartment> allPendingApartments; // Store all pending apartments for filtering
    private DateTimeFormatter dateFormatter;
    private NumberFormat currencyFormatter;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("ApartmentRequestController initialized");
        System.out.println("Loading pending apartment requests (show = 1 only)...");
        
        apartmentRepository = new ApartmentRepository();
        notificationRepository = new NotificationRepository();
        apartmentList = FXCollections.observableArrayList();
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        currencyFormatter = NumberFormat.getCurrencyInstance(Locale.US);

        initializeTableColumns();
        configureSelectionListener();
        configureButtons();
        setupDatePickers();
        detailsContainer.setVisible(false);

        loadPendingRequests();
    }
    
    /**
     * Configure date pickers with proper formatting
     */
    private void setupDatePickers() {
        // Set today as the default end date
        endDatePicker.setValue(LocalDate.now());
        
        // Set date 30 days ago as the default start date
        startDatePicker.setValue(LocalDate.now().minusDays(30));
    }

    /**
     * Initialize table columns with cell value factories
     */
    private void initializeTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("apartmentId"));
        ownerColumn.setCellValueFactory(new PropertyValueFactory<>("ownerName"));
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        
        // Format the submission date (now using created_at)
        dateColumn.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getSubmissionDate();
            return new SimpleStringProperty(date != null ? date.format(dateFormatter) : "");
        });
        
        // Create action buttons for each row
        setupActionColumn();
    }
    
    /**
     * Set up action column with approve and reject buttons
     */
    private void setupActionColumn() {
        Callback<TableColumn<Apartment, Void>, TableCell<Apartment, Void>> cellFactory = 
            new Callback<TableColumn<Apartment, Void>, TableCell<Apartment, Void>>() {
            @Override
            public TableCell<Apartment, Void> call(final TableColumn<Apartment, Void> param) {
                return new TableCell<Apartment, Void>() {
                    private final Button approveBtn = new Button("✓");
                    private final Button rejectBtn = new Button("✗");
                    private final HBox pane = new HBox(4);
                    {
                        // Style approve button
                        approveBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
                        approveBtn.setMinWidth(40);
                        approveBtn.setTooltip(new Tooltip("Approve request"));
                        
                        // Style reject button
                        rejectBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white;");
                        rejectBtn.setMinWidth(40);
                        rejectBtn.setTooltip(new Tooltip("Reject request"));
                        
                        // Add buttons to HBox
                        pane.getChildren().addAll(approveBtn, rejectBtn);
                        pane.setAlignment(Pos.CENTER);
                        pane.setPadding(new Insets(2, 0, 2, 0));
                        
                        // Set button click events
                        approveBtn.setOnAction(event -> {
                            Apartment apartment = getTableView().getItems().get(getIndex());
                            approveApartment(apartment);
                        });
                        
                        rejectBtn.setOnAction(event -> {
                            Apartment apartment = getTableView().getItems().get(getIndex());
                            rejectApartment(apartment);
                        });
                    }

                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(pane);
                        }
                    }
                };
            }
        };
        
        actionColumn.setCellFactory(cellFactory);
    }

    /**
     * Load all pending apartment requests (show = 1)
     * Approved (show = 2) and rejected (show = 0) requests are not shown in the admin UI
     */
    private void loadPendingRequests() {
        try {
            apartmentList.clear();
            // This only returns apartments with show = 1 (pending requests)
            allPendingApartments = apartmentRepository.findAllPendingRequests();
            apartmentList.addAll(allPendingApartments);
        } catch (Exception e) {
            System.err.println("Error loading pending requests: " + e.getMessage());
            e.printStackTrace();
            allPendingApartments = apartmentRepository.getMockData();
            apartmentList.addAll(allPendingApartments);
            showAlert(Alert.AlertType.WARNING, "Database Connection Error", "Using sample data", "Could not connect to the database. Showing sample data instead.");
        }
        apartmentTable.setItems(apartmentList);
        updateRequestCountLabel();
    }

    /**
     * Configure table selection listener
     */
    private void configureSelectionListener() {
        apartmentTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    displayApartmentDetails(newValue);
                } else {
                    detailsContainer.setVisible(false);
                }
            }
        );
    }

    /**
     * Configure initial button states
     */
    private void configureButtons() {
        // Disable buttons initially until an apartment is selected
        approveButton.setDisable(true);
        rejectButton.setDisable(true);
        
        // Add tooltips to explain what happens after approval/rejection
        approveButton.setTooltip(new Tooltip(
            "Approve this apartment request (sets show = 2)\n" +
            "Approved apartments will disappear from this view and become visible to users"
        ));
        
        rejectButton.setTooltip(new Tooltip(
            "Reject this apartment request (sets show = 0)\n" +
            "Rejected apartments will disappear from this view and will not be visible to users"
        ));
        
        // Enable buttons when an apartment is selected
        apartmentTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                boolean disabled = (newValue == null);
                approveButton.setDisable(disabled);
                rejectButton.setDisable(disabled);
            }
        );
    }

    /**
     * Display apartment details in the right panel
     */
    private void displayApartmentDetails(Apartment apartment) {
        titleLabel.setText(apartment.getDescription());
        ownerLabel.setText(apartment.getOwnerName());
        priceLabel.setText(currencyFormatter.format(apartment.getPrice()));
        bedroomsLabel.setText(String.valueOf(apartment.getBedrooms()));
        bathroomsLabel.setText(String.valueOf(apartment.getBathrooms()));
        locationLabel.setText(apartment.getLocation());
        descriptionLabel.setText(apartment.getDescription());
        dateLabel.setText(apartment.getSubmissionDate().format(dateFormatter));
        
        detailsContainer.setVisible(true);
    }

    /**
     * Handle search button click
     */
    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadPendingRequests();
        } else {
            apartmentList.clear();
            try {
                apartmentList.addAll(apartmentRepository.search(searchTerm));
            } catch (Exception e) {
                System.err.println("Error searching apartments: " + e.getMessage());
                showAlert(Alert.AlertType.ERROR, "Search Error", 
                        "Could not perform search", 
                        "An error occurred while searching apartments.");
            }
            apartmentTable.setItems(apartmentList);
            
            // Update request count label
            updateRequestCountLabel();
        }
    }

    /**
     * Handle reset button click
     */
    @FXML
    private void handleReset() {
        searchField.clear();
        loadPendingRequests();
    }
    
    /**
     * Handle date filter button click
     */
    @FXML
    private void handleDateFilter() {
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        
        if (startDate == null || endDate == null) {
            showAlert(Alert.AlertType.WARNING, "Date Filter Error", "Missing Dates", 
                    "Please select both start and end dates.");
            return;
        }
        
        if (startDate.isAfter(endDate)) {
            showAlert(Alert.AlertType.WARNING, "Date Filter Error", "Invalid Date Range", 
                    "Start date cannot be after end date.");
            return;
        }
        
        // Convert LocalDate to LocalDateTime for comparison
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.atTime(LocalTime.MAX);
        
        try {
            // Filter apartments by date range
            List<Apartment> filteredApartments = allPendingApartments.stream()
                .filter(apartment -> {
                    LocalDateTime submissionDate = apartment.getSubmissionDate();
                    return submissionDate != null && 
                           !submissionDate.isBefore(startDateTime) && 
                           !submissionDate.isAfter(endDateTime);
                })
                .collect(Collectors.toList());
            
            apartmentList.clear();
            apartmentList.addAll(filteredApartments);
            apartmentTable.setItems(apartmentList);
            
            updateRequestCountLabel();
        } catch (Exception e) {
            System.err.println("Error filtering by date: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Filter Error", null, 
                    "Failed to filter apartments by date.");
        }
    }

    /**
     * Process apartment approval from table button
     */
    private void approveApartment(Apartment apartment) {
        // Show confirmation dialog explaining that the request will disappear
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Approve Request");
        confirmDialog.setHeaderText("Confirm Approval");
        confirmDialog.setContentText(
            "Are you sure you want to approve this apartment request?\n\n" +
            "Apartment ID: " + apartment.getApartmentId() + "\n" +
            "Location: " + apartment.getLocation() + "\n\n" +
            "Once approved, the request will be removed from this view and the apartment will be visible to users."
        );
        
        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                apartmentRepository.approveRequest(apartment.getApartmentId());
                
                // Create notification for apartment owner
                notificationRepository.create(new Notification(
                    0,  // notification_id (will be auto-generated)
                    1,  // admin_id
                    "ApartmentOwner",  // userType
                    1,  // priority
                    "Your apartment request has been approved! ID: " + apartment.getApartmentId(),  // message
                    LocalDateTime.now()  // created_at
                ));
                
                // Remove from the UI
                apartmentList.remove(apartment);
                allPendingApartments.remove(apartment);
                showAlert(Alert.AlertType.INFORMATION, "Request Approved", null, "The apartment request has been approved and removed from the pending list.");
            } catch (Exception e) {
                System.err.println("Error approving request: " + e.getMessage());
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Approval Error", null, "Failed to approve the apartment request.");
            }
        }
    }
    
    /**
     * Process apartment rejection from table button
     */
    private void rejectApartment(Apartment apartment) {
        // Show confirmation dialog explaining that the request will disappear
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Reject Request");
        confirmDialog.setHeaderText("Confirm Rejection");
        confirmDialog.setContentText(
            "Are you sure you want to reject this apartment request?\n\n" +
            "Apartment ID: " + apartment.getApartmentId() + "\n" +
            "Location: " + apartment.getLocation() + "\n\n" +
            "Once rejected, the request will be removed from this view and will not be visible to users."
        );
        
        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                apartmentRepository.rejectRequest(apartment.getApartmentId());
                
                // Create notification for apartment owner
                notificationRepository.create(new Notification(
                    0,  // notification_id (will be auto-generated)
                    1,  // admin_id
                    "ApartmentOwner",  // userType
                    1,  // priority
                    "Your apartment request has been rejected. ID: " + apartment.getApartmentId(),  // message
                    LocalDateTime.now()  // created_at
                ));
                
                // Remove from the UI
                apartmentList.remove(apartment);
                allPendingApartments.remove(apartment);
                showAlert(Alert.AlertType.INFORMATION, "Request Rejected", null, "The apartment request has been rejected and removed from the pending list.");
            } catch (Exception e) {
                System.err.println("Error rejecting request: " + e.getMessage());
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Rejection Error", null, "Failed to reject the apartment request.");
            }
        }
    }

    /**
     * Handle approve button click
     */
    @FXML
    private void handleApprove() {
        Apartment selectedApartment = apartmentTable.getSelectionModel().getSelectedItem();
        if (selectedApartment != null) {
            approveApartment(selectedApartment);
        }
    }

    /**
     * Handle reject button click
     */
    @FXML
    private void handleReject() {
        Apartment selectedApartment = apartmentTable.getSelectionModel().getSelectedItem();
        if (selectedApartment != null) {
            rejectApartment(selectedApartment);
        }
    }

    /**
     * Update the request count label
     */
    private void updateRequestCountLabel() {
        int count = apartmentList.size();
        requestCountLabel.setText("Showing " + count + " pending request" + (count != 1 ? "s" : ""));
    }
    
    /**
     * Show an alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
} 