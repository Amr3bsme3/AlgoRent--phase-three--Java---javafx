package com.example.javafxproj.controller;

import com.example.javafxproj.model.Complaint;
import com.example.javafxproj.model.ComplaintRepository;
import com.example.javafxproj.model.Notification;
import com.example.javafxproj.model.NotificationUserRepository;
import com.example.javafxproj.util.SessionManager;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the Complaints Management view.
 * Handles complaint listing, filtering, statistics, and user information display.
 */
public class ComplaintsController implements Initializable {

    @FXML
    private ComboBox<String> priorityFilterComboBox;
    
    @FXML
    private ComboBox<String> problemTypeFilterComboBox;
    
    @FXML
    private TextField descriptionSearchField;
    
    @FXML
    private Button searchButton;
    
    @FXML
    private Button resetButton;
    
    @FXML
    private TableView<Complaint> complaintTable;
    
    @FXML
    private TableColumn<Complaint, Integer> idColumn;
    
    @FXML
    private TableColumn<Complaint, String> priorityColumn;
    
    @FXML
    private TableColumn<Complaint, String> problemTypeColumn;
    
    @FXML
    private TableColumn<Complaint, String> descriptionColumn;
    
    @FXML
    private TableColumn<Complaint, String> userColumn;
    
    @FXML
    private TableColumn<Complaint, String> dateColumn;
    
    @FXML
    private TableColumn<Complaint, String> statusColumn;
    
    @FXML
    private Button viewDetailsButton;
    
    @FXML
    private Button updateStatusButton;
    
    @FXML
    private Label totalComplaintsLabel;
    
    @FXML
    private Label highPriorityLabel;
    
    @FXML
    private Label mediumPriorityLabel;
    
    @FXML
    private Label lowPriorityLabel;
    
    @FXML
    private PieChart statisticsPieChart;
    
    private ComplaintRepository complaintRepository;
    private ObservableList<Complaint> complaintList;
    private DateTimeFormatter dateFormatter;
    private NotificationUserRepository notificationUserRepository;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        complaintRepository = new ComplaintRepository();
        notificationUserRepository = new NotificationUserRepository();
        complaintList = FXCollections.observableArrayList();
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        
        // Initialize UI components
        initializeFilters();
        initializeTableColumns();
        
        // Set up button handlers
        configureButtons();
        
        // Load data
        loadAllComplaints();
        
        // Load statistics
        loadStatistics();
    }
    
    /**
     * Initialize filter ComboBoxes
     */
    private void initializeFilters() {
        // Initialize priority filter
        priorityFilterComboBox.getItems().addAll(
            "All Priorities",
            "High",
            "Medium",
            "Low"
        );
        priorityFilterComboBox.setValue("All Priorities");
        
        // Load problem types from database
        try {
            List<String> problemTypes = complaintRepository.getProblemTypes();
            problemTypeFilterComboBox.getItems().add("All Types");
            problemTypeFilterComboBox.getItems().addAll(problemTypes);
            problemTypeFilterComboBox.setValue("All Types");
        } catch (SQLException e) {
            System.err.println("Error loading problem types: " + e.getMessage());
            e.printStackTrace();
            
            // Add default values if database fails
            problemTypeFilterComboBox.getItems().addAll(
                "All Types",
                "Plumbing",
                "Electrical",
                "Maintenance"
            );
            problemTypeFilterComboBox.setValue("All Types");
        }
    }
    
    /**
     * Initialize table columns
     */
    private void initializeTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("complaintId"));
        
        priorityColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getPriorityText()));
        
        // Set color based on priority
        priorityColumn.setCellFactory(column -> new TableCell<Complaint, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("High".equals(item)) {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    } else if ("Medium".equals(item)) {
                        setStyle("-fx-text-fill: orange;");
                    } else {
                        setStyle("-fx-text-fill: green;");
                    }
                }
            }
        });
        
        problemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("problemType"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        
        userColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getUserName() + 
                " (" + cellData.getValue().getUserType() + ")"));
        
        dateColumn.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getCreatedAt();
            return new SimpleStringProperty(date != null ? date.format(dateFormatter) : "");
        });
        
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Style status column
        statusColumn.setCellFactory(column -> new TableCell<Complaint, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    switch (item) {
                        case "Open":
                            setStyle("-fx-text-fill: #1e90ff;"); // Blue
                            break;
                        case "In Progress":
                            setStyle("-fx-text-fill: #ff8c00;"); // Dark Orange
                            break;
                        case "Resolved":
                            setStyle("-fx-text-fill: #3cb371;"); // Medium Sea Green
                            break;
                        default:
                            setStyle(""); // Default style
                    }
                }
            }
        });
    }
    
    /**
     * Configure button event handlers and initial state
     */
    private void configureButtons() {
        // Disable detail/update buttons until a complaint is selected
        viewDetailsButton.setDisable(true);
        updateStatusButton.setDisable(true);
        
        // Enable buttons when a complaint is selected
        complaintTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                boolean disabled = (newValue == null);
                viewDetailsButton.setDisable(disabled);
                updateStatusButton.setDisable(disabled);
            }
        );
        
        // Set up search button
        searchButton.setOnAction(event -> handleSearch());
        
        // Set up reset button
        resetButton.setOnAction(event -> handleReset());
        
        // Set up view details button
        viewDetailsButton.setOnAction(event -> handleViewDetails());
        
        // Set up update status button
        updateStatusButton.setOnAction(event -> handleUpdateStatus());
    }
    
    /**
     * Load all complaints from the database
     */
    private void loadAllComplaints() {
        try {
            complaintList.clear();
            complaintList.addAll(complaintRepository.findAll());
            complaintTable.setItems(complaintList);
        } catch (SQLException e) {
            System.err.println("Error loading complaints: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", 
                "Could not load complaints", 
                "An error occurred while loading complaints from the database.");
        }
    }
    
    /**
     * Load complaint statistics and update UI
     */
    private void loadStatistics() {
        try {
            Map<String, Integer> stats = complaintRepository.getStatistics();
            
            // Update summary labels
            int totalComplaints = stats.getOrDefault("total", 0);
            int highPriority = stats.getOrDefault("priority1", 0);  // Priority 1 = High
            int mediumPriority = stats.getOrDefault("priority2", 0);  // Priority 2 = Medium
            int lowPriority = stats.getOrDefault("priority3", 0);  // Priority 3 = Low
            
            totalComplaintsLabel.setText(String.valueOf(totalComplaints));
            highPriorityLabel.setText(String.valueOf(highPriority));
            mediumPriorityLabel.setText(String.valueOf(mediumPriority));
            lowPriorityLabel.setText(String.valueOf(lowPriority));
            
            // Update pie chart
            ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("High", highPriority),
                new PieChart.Data("Medium", mediumPriority),
                new PieChart.Data("Low", lowPriority)
            );
            
            statisticsPieChart.setData(pieChartData);
            statisticsPieChart.setTitle("Complaints by Priority");
            
            // Add labels to pie chart slices
            pieChartData.forEach(data -> {
                data.getNode().setOnMouseEntered(event -> {
                    data.getNode().setStyle("-fx-pie-color: derive(" + data.getNode().getStyle() + ", 20%);");
                });
                data.getNode().setOnMouseExited(event -> {
                    data.getNode().setStyle("");
                });
            });
            
        } catch (SQLException e) {
            System.err.println("Error loading statistics: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", 
                "Could not load complaint statistics", 
                "An error occurred while loading complaint statistics from the database.");
        }
    }
    
    /**
     * Handle search button click
     */
    @FXML
    private void handleSearch() {
        try {
            complaintList.clear();
            List<Complaint> filteredComplaints = null;
            
            String priorityFilter = priorityFilterComboBox.getValue();
            String problemTypeFilter = problemTypeFilterComboBox.getValue();
            String descriptionSearch = descriptionSearchField.getText().trim();
            
            // Apply filters based on selection
            if (!"All Priorities".equals(priorityFilter)) {
                // Convert priority text to priority number
                int priorityValue = 0;
                switch (priorityFilter) {
                    case "High": priorityValue = 1; break;
                    case "Medium": priorityValue = 2; break;
                    case "Low": priorityValue = 3; break;
                }
                
                if (priorityValue > 0) {
                    filteredComplaints = complaintRepository.findByPriority(priorityValue);
                }
            } else if (!"All Types".equals(problemTypeFilter)) {
                filteredComplaints = complaintRepository.findByProblemType(problemTypeFilter);
            } else if (!descriptionSearch.isEmpty()) {
                filteredComplaints = complaintRepository.searchByDescription(descriptionSearch);
            } else {
                // No filters applied, load all
                filteredComplaints = complaintRepository.findAll();
            }
            
            if (filteredComplaints != null) {
                complaintList.addAll(filteredComplaints);
                complaintTable.setItems(complaintList);
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching complaints: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Search Error", 
                "Could not search complaints", 
                "An error occurred while searching complaints.");
        }
    }
    
    /**
     * Handle reset button click
     */
    @FXML
    private void handleReset() {
        priorityFilterComboBox.setValue("All Priorities");
        problemTypeFilterComboBox.setValue("All Types");
        descriptionSearchField.clear();
        loadAllComplaints();
    }
    
    /**
     * Handle view details button click
     */
    @FXML
    private void handleViewDetails() {
        Complaint selectedComplaint = complaintTable.getSelectionModel().getSelectedItem();
        if (selectedComplaint != null) {
            // Create a custom dialog
            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("Complaint Details");
            dialog.setHeaderText("Details for Complaint #" + selectedComplaint.getComplaintId());
            
            // Set the button types
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK);
            
            // Create content
            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(20, 150, 10, 10));
            
            // Complaint details
            addDetailRow(grid, 0, "ID:", String.valueOf(selectedComplaint.getComplaintId()));
            addDetailRow(grid, 1, "Priority:", selectedComplaint.getPriorityText());
            addDetailRow(grid, 2, "Problem Type:", selectedComplaint.getProblemType());
            addDetailRow(grid, 3, "Status:", selectedComplaint.getStatus());
            
            // Format date
            String dateStr = selectedComplaint.getCreatedAt() != null ? 
                selectedComplaint.getCreatedAt().format(dateFormatter) : "Unknown";
            addDetailRow(grid, 4, "Date:", dateStr);
            
            // Description with more space
            Text descriptionLabel = new Text("Description:");
            descriptionLabel.setFont(Font.font("System", FontWeight.BOLD, 12));
            grid.add(descriptionLabel, 0, 5);
            
            TextArea descriptionText = new TextArea(selectedComplaint.getDescription());
            descriptionText.setEditable(false);
            descriptionText.setWrapText(true);
            descriptionText.setPrefRowCount(3);
            descriptionText.setPrefWidth(300);
            grid.add(descriptionText, 1, 5);
            
            // User information section
            Text userSectionLabel = new Text("Submitter Information");
            userSectionLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            grid.add(userSectionLabel, 0, 7, 2, 1);
            
            addDetailRow(grid, 8, "User ID:", String.valueOf(selectedComplaint.getUserId()));
            addDetailRow(grid, 9, "Name:", selectedComplaint.getUserName());
            addDetailRow(grid, 10, "Email:", selectedComplaint.getUserEmail());
            addDetailRow(grid, 11, "User Type:", selectedComplaint.getUserType());
            
            dialog.getDialogPane().setContent(grid);
            
            // Show the dialog
            dialog.showAndWait();
        }
    }
    
    /**
     * Helper method to add a detail row to the grid
     */
    private void addDetailRow(GridPane grid, int row, String labelText, String value) {
        Text label = new Text(labelText);
        label.setFont(Font.font("System", FontWeight.BOLD, 12));
        grid.add(label, 0, row);
        
        Text valueText = new Text(value);
        grid.add(valueText, 1, row);
    }
    
    /**
     * Handle update status button click
     */
    @FXML
    private void handleUpdateStatus() {
        Complaint selectedComplaint = complaintTable.getSelectionModel().getSelectedItem();
        if (selectedComplaint != null) {
            // Create a dialog to select new status
            Dialog<String> dialog = new Dialog<>();
            dialog.setTitle("Update Status");
            dialog.setHeaderText("Update status for Complaint #" + selectedComplaint.getComplaintId());
            
            // Set the button types
            ButtonType updateButtonType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(updateButtonType, ButtonType.CANCEL);
            
            // Create the status choice box
            ComboBox<String> statusChoiceBox = new ComboBox<>();
            statusChoiceBox.getItems().addAll("Open", "In Progress", "Resolved");
            statusChoiceBox.setValue(selectedComplaint.getStatus());
            
            // Add the choice box to the dialog
            GridPane grid = new GridPane();
            grid.add(new Label("New Status:"), 0, 0);
            grid.add(statusChoiceBox, 1, 0);
            dialog.getDialogPane().setContent(grid);
            
            // Convert the result to a string when the update button is clicked
            dialog.setResultConverter(dialogButton -> {
                if (dialogButton == updateButtonType) {
                    return statusChoiceBox.getValue();
                }
                return null;
            });
            
            Optional<String> result = dialog.showAndWait();
            
            result.ifPresent(newStatus -> {
                try {
                    boolean success = complaintRepository.updateStatus(selectedComplaint.getComplaintId(), newStatus);
                    
                    if (success) {
                        // Update complaint in memory and refresh table
                        selectedComplaint.setStatus(newStatus);
                        complaintTable.refresh();
                        
                        // Refresh statistics
                        loadStatistics();
                        
                        // Create and send notification to the user
                        Notification notification = new Notification();
                        notification.setAdminId(SessionManager.getCurrentAdminId());
                        notification.setUserId(selectedComplaint.getUserId());
                        notification.setPriority(1); // High priority for status updates
                        notification.setMessage("Your complaint #" + selectedComplaint.getComplaintId() + 
                            " has been " + newStatus.toLowerCase() + ". Problem: " + selectedComplaint.getProblemType());
                        notification.setCreatedAt(LocalDateTime.now());
                        
                        boolean notificationSent = notificationUserRepository.create(notification);
                        
                        if (notificationSent) {
                            showAlert(Alert.AlertType.INFORMATION, "Status Updated", 
                                "Complaint status updated and notification sent", 
                                "Complaint #" + selectedComplaint.getComplaintId() + " status is now " + newStatus);
                        } else {
                            showAlert(Alert.AlertType.WARNING, "Status Updated", 
                                "Complaint status updated but notification failed", 
                                "Complaint #" + selectedComplaint.getComplaintId() + " status is now " + newStatus + 
                                ", but the notification could not be sent.");
                        }
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Update Failed", 
                            "Failed to update complaint status", 
                            "There was an error updating the status. Please try again.");
                    }
                } catch (SQLException e) {
                    System.err.println("Error updating status: " + e.getMessage());
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Update Error", 
                        "Could not update complaint status", 
                        "An error occurred while updating the complaint status: " + e.getMessage());
                }
            });
        }
    }
    
    /**
     * Show an alert dialog
     */
    private void showAlert(Alert.AlertType alertType, String title, String header, String content) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
} 