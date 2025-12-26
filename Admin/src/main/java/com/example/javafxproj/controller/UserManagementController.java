package com.example.javafxproj.controller;

import com.example.javafxproj.model.User;
import com.example.javafxproj.model.UserRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

/**
 * Controller for the User Management view.
 * Handles user listing, searching, filtering, and status management.
 */
public class UserManagementController implements Initializable {

    @FXML
    private TextField searchField;

    @FXML
    private ComboBox<String> userTypeFilter;

    @FXML
    private Button searchButton;

    @FXML
    private Button resetButton;

    @FXML
    private TableView<User> userTable;

    @FXML
    private TableColumn<User, Integer> idColumn;

    @FXML
    private TableColumn<User, String> nameColumn;

    @FXML
    private TableColumn<User, String> emailColumn;

    @FXML
    private TableColumn<User, String> phoneColumn;

    @FXML
    private TableColumn<User, String> userTypeColumn;

    @FXML
    private TableColumn<User, String> fixerTypeColumn;

    @FXML
    private TableColumn<User, String> registrationDateColumn;

    @FXML
    private Button viewDetailsButton;

    @FXML
    private Button importButton;

    private UserRepository userRepository;
    private ObservableList<User> userList;
    private DateTimeFormatter dateFormatter;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        userRepository = new UserRepository();
        userList = FXCollections.observableArrayList();
        dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        // Initialize table columns
        initializeTableColumns();

        // Load user types for filter
        loadUserTypes();

        // Load all users initially
        loadAllUsers();

        // Set up listeners
        setupListeners();

        // Configure buttons initial state
        configureButtons();
    }

    /**
     * Initialize table columns with cell value factories
     */
    private void initializeTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        
        // Phone was removed from model, show empty values
        phoneColumn.setCellValueFactory(cellData -> new SimpleStringProperty(""));
        
        userTypeColumn.setCellValueFactory(new PropertyValueFactory<>("userType"));
        fixerTypeColumn.setCellValueFactory(new PropertyValueFactory<>("fixerType"));
        
        // Format the creation date (renamed from registration date)
        registrationDateColumn.setCellValueFactory(cellData -> {
            LocalDateTime date = cellData.getValue().getCreatedAt();
            return new SimpleStringProperty(date != null ? date.format(dateFormatter) : "");
        });
    }

    /**
     * Load all user types for the filter dropdown
     */
    private void loadUserTypes() {
        List<String> userTypes = userRepository.getUserTypes();
        userTypeFilter.getItems().add("All Types"); // Add "All Types" option
        userTypeFilter.getItems().addAll(userTypes);
        userTypeFilter.setValue("All Types");
    }

    /**
     * Load all users from the database
     */
    private void loadAllUsers() {
        try {
            userList.clear();
            userList.addAll(userRepository.findAll());
            userTable.setItems(userList);
        } catch (Exception e) {
            System.err.println("Error loading users: " + e.getMessage());
            showErrorAlert("Database Error", "Could not load user data", e.getMessage());
        }
    }

    /**
     * Set up event listeners
     */
    private void setupListeners() {
        // Add listener for user type filter changes
        userTypeFilter.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.equals("All Types")) {
                filterUsersByType(newValue);
            } else {
                loadAllUsers();
            }
        });
    }

    /**
     * Configure initial button states
     */
    private void configureButtons() {
        // Disable button initially until a user is selected
        viewDetailsButton.setDisable(true);
        
        // Enable button when a user is selected
        userTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                boolean disabled = (newValue == null);
                viewDetailsButton.setDisable(disabled);
            }
        );
    }

    /**
     * Filter users by user type
     */
    private void filterUsersByType(String userType) {
        try {
            userList.clear();
            userList.addAll(userRepository.findByUserType(userType));
            userTable.setItems(userList);
        } catch (Exception e) {
            System.err.println("Error filtering users: " + e.getMessage());
            showErrorAlert("Filter Error", "Could not filter users by type", e.getMessage());
        }
    }

    /**
     * Handle search button click
     */
    @FXML
    private void handleSearch() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadAllUsers();
        } else {
            try {
                userList.clear();
                userList.addAll(userRepository.search(searchTerm));
                userTable.setItems(userList);
            } catch (Exception e) {
                System.err.println("Error searching users: " + e.getMessage());
                showErrorAlert("Search Error", "Could not search users", e.getMessage());
            }
        }
    }

    /**
     * Handle reset button click
     */
    @FXML
    private void handleReset() {
        searchField.clear();
        userTypeFilter.setValue("All Types");
        loadAllUsers();
    }

    /**
     * Handle view details button click
     */
    @FXML
    private void handleViewDetails() {
        User selectedUser = userTable.getSelectionModel().getSelectedItem();
        if (selectedUser != null) {
            // Show user details in a dialog
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("User Details");
            alert.setHeaderText("Details for " + selectedUser.getName());
            
            // Create content for the dialog
            StringBuilder content = new StringBuilder();
            content.append("ID: ").append(selectedUser.getUserId()).append("\n");
            content.append("Name: ").append(selectedUser.getName()).append("\n");
            content.append("Email: ").append(selectedUser.getEmail()).append("\n");
            content.append("User Type: ").append(selectedUser.getUserType()).append("\n");
            
            if (selectedUser.getFixerType() != null && !selectedUser.getFixerType().isEmpty()) {
                content.append("Fixer Type: ").append(selectedUser.getFixerType()).append("\n");
            }
            
            if (selectedUser.getApGovId() != null) {
                content.append("Gov ID: ").append(selectedUser.getApGovId()).append("\n");
            }
            
            if (selectedUser.getGov() != null && !selectedUser.getGov().isEmpty()) {
                content.append("Gov: ").append(selectedUser.getGov()).append("\n");
            }
            
            if (selectedUser.getMakan() != null && !selectedUser.getMakan().isEmpty()) {
                content.append("Makan: ").append(selectedUser.getMakan()).append("\n");
            }
            
            content.append("Created Date: ")
                   .append(selectedUser.getCreatedAt().format(dateFormatter))
                   .append("\n");
            content.append("Status: ").append(selectedUser.getStatusText());
            
            alert.setContentText(content.toString());
            alert.showAndWait();
        }
    }
    
    /**
     * Handle import users from CSV file
     */
    @FXML
    private void handleImportUsers() {
        // Create file chooser for CSV files
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select CSV File");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV Files", "*.csv")
        );
        
        // Show file dialog
        File selectedFile = fileChooser.showOpenDialog(importButton.getScene().getWindow());
        
        if (selectedFile != null) {
            try {
                List<User> importedUsers = importUsersFromCSV(selectedFile);
                
                if (importedUsers.isEmpty()) {
                    showAlert(Alert.AlertType.WARNING, "Import Warning", 
                            "No users found", 
                            "The CSV file doesn't contain valid user data or is empty.");
                    return;
                }
                
                // Confirm import
                Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                confirmAlert.setTitle("Confirm Import");
                confirmAlert.setHeaderText("Import " + importedUsers.size() + " users?");
                confirmAlert.setContentText("Are you sure you want to import " + importedUsers.size() + 
                                           " users from the CSV file? This will add new users to the system.");
                
                Optional<ButtonType> result = confirmAlert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    // Import users to database
                    int importedCount = addUsersToDatabase(importedUsers);
                    
                    // Show success message
                    showAlert(Alert.AlertType.INFORMATION, "Import Successful", 
                            "Users imported", 
                            importedCount + " users were successfully imported.");
                    
                    // Reload user list
                    loadAllUsers();
                }
            } catch (Exception e) {
                System.err.println("Error importing users: " + e.getMessage());
                e.printStackTrace();
                showErrorAlert("Import Error", "Could not import users", e.getMessage());
            }
        }
    }
    
    /**
     * Import users from a CSV file
     */
    private List<User> importUsersFromCSV(File csvFile) throws IOException {
        List<User> users = new ArrayList<>();
        List<String> validUserTypes = List.of("ApartmentOwner", "ShopOwner", "Fixer", "Studend");
        
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            boolean isFirstLine = true;
            
            while ((line = br.readLine()) != null) {
                // Skip header line
                if (isFirstLine) {
                    isFirstLine = false;
                    continue;
                }
                
                // Parse CSV line
                String[] values = line.split(",");
                
                // Ensure the line has enough values
                if (values.length >= 3) {
                    try {
                        // Extract values from CSV
                        String name = values[0].trim();
                        String email = values[1].trim();
                        String userType = values[2].trim();
                        
                        // Validate user type
                        if (!validUserTypes.contains(userType)) {
                            System.err.println("Invalid user type '" + userType + "' for user: " + name + ". Skipping.");
                            continue;
                        }
                        
                        // Create User object
                        User user = new User();
                        user.setName(name);
                        user.setEmail(email);
                        user.setUserType(userType);
                        
                        // Set optional fields if available
                        if (values.length > 3 && !values[3].trim().isEmpty()) {
                            String fixerType = values[3].trim();
                            // Validate fixer type if user is a fixer
                            if (userType.equals("Fixer")) {
                                List<String> validFixerTypes = List.of("Cleaner", "Electrician", "Plumber", "Hand Man");
                                if (!validFixerTypes.contains(fixerType)) {
                                    System.err.println("Invalid fixer type '" + fixerType + "' for fixer: " + name + ". Skipping.");
                                    continue;
                                }
                            }
                            user.setFixerType(fixerType);
                        }
                        
                        if (values.length > 4 && !values[4].trim().isEmpty()) {
                            try {
                                user.setApGovId(Integer.parseInt(values[4].trim()));
                            } catch (NumberFormatException e) {
                                System.err.println("Invalid Gov ID format for user: " + name);
                            }
                        }
                        
                        if (values.length > 5 && !values[5].trim().isEmpty()) {
                            user.setGov(values[5].trim());
                        }
                        
                        if (values.length > 6 && !values[6].trim().isEmpty()) {
                            user.setMakan(values[6].trim());
                        }
                        
                        // Set current date as creation date
                        user.setCreatedAt(LocalDateTime.now());
                        
                        // Add user to list
                        users.add(user);
                    } catch (Exception e) {
                        System.err.println("Error parsing user data: " + e.getMessage());
                    }
                }
            }
        }
        
        return users;
    }
    
    /**
     * Add imported users to database
     */
    private int addUsersToDatabase(List<User> users) {
        int successCount = 0;
        
        for (User user : users) {
            try {
                // Generate a default password
                String defaultPasswordHash = generateDefaultPasswordHash(user.getEmail());
                
                // Add user to database
                if (userRepository.createUser(user, defaultPasswordHash)) {
                    successCount++;
                }
            } catch (Exception e) {
                System.err.println("Error adding user to database: " + e.getMessage());
            }
        }
        
        return successCount;
    }
    
    /**
     * Generate a simple password hash for imported users
     * In a real application, this should use proper password hashing
     */
    private String generateDefaultPasswordHash(String email) {
        // Simple hash for demo purposes - in production use a proper password hashing library
        return "default_" + email.hashCode();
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
    
    /**
     * Show an error alert dialog with the given details
     */
    private void showErrorAlert(String title, String header, String content) {
        showAlert(Alert.AlertType.ERROR, title, header, content);
    }
} 