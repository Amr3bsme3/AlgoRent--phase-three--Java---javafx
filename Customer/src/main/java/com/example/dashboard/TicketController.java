package com.example.dashboard;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.*;

public class TicketController {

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
    private Button saleListButton;
    @FXML
    private Button reportsButton;
    @FXML
    private Button settingsButton;
    @FXML
    private Button newLoginButton;
    @FXML
    private Button logoutButton;

    @FXML
    private Button services_button;


    @FXML
    private Button toprate_button;


    @FXML
    private Button rec_button1;


    @FXML
    private Button find_job_btn;
    @FXML
    private Button Chat_bot_btn;




    @FXML
    private ComboBox<String> combo_1;
    @FXML
    private Button button_1;
    @FXML
    private TableView<TaskResult> table_1;
    @FXML
    private TableColumn<TaskResult, String> taskColumn;
    @FXML
    private TableColumn<TaskResult, String> statusColumn;

    @FXML
    private Button Complain_button;

    private TaskManager taskManager;
    private ObservableList<TaskResult> tableData;
    private int userId = SessionManager.getInstance().getUserId();

    // Data model for table rows
    public static class TaskResult {
        private final SimpleStringProperty task;
        private final SimpleStringProperty status;

        public TaskResult(String task, String status) {
            this.task = new SimpleStringProperty(task);
            this.status = new SimpleStringProperty(status);
        }

        public String getTask() {
            return task.get();
        }

        public SimpleStringProperty taskProperty() {
            return task;
        }

        public String getStatus() {
            return status.get();
        }

        public SimpleStringProperty statusProperty() {
            return status;
        }
    }

    public void initialize() {
        // Initialize TaskManager and populate tasks
        taskManager = new TaskManager();
        initializeTasks();
        populateComboBox();

        // Set up table columns
        taskColumn.setCellValueFactory(cellData -> cellData.getValue().taskProperty());
        statusColumn.setCellValueFactory(cellData -> cellData.getValue().statusProperty());
        tableData = FXCollections.observableArrayList();
        table_1.setItems(tableData);

        // Set button action
        button_1.setOnAction(event -> handleResolveDependencies());

        // Navigation button actions
        dashboardButton.setOnAction(event -> openHomePageScene());
        usersButton.setOnAction(event -> openUserScene());
        historyButton.setOnAction(event -> openHistoryScene());
        analyticsButton.setOnAction(event -> openAnalyticsScene());
        ticketsButton.setOnAction(event -> openTicketScene());
        saleListButton.setOnAction(event -> openSaleListScene());
        reportsButton.setOnAction(event -> openReportsScene());
        settingsButton.setOnAction(event -> openSettingsScene());
        services_button.setOnAction(event -> openServicesScene());
        toprate_button.setOnAction(event -> openChatBotScene());
        Complain_button.setOnAction(actionEvent -> openComplainScene());
// In the initialize method, add this line to set the action for find_job_btn
        find_job_btn.setOnAction(event -> runMainClass());
        Chat_bot_btn.setOnAction(event -> runChatClass());
        rec_button1.setOnAction(actionEvent -> openRecScene());



        if (newLoginButton != null) {
            newLoginButton.setOnAction(event -> openNewLoginScene());
        }
        logoutButton.setOnAction(event -> openLogoutScene());
    }

    private void initializeTasks() {
        // Define tasks and their dependencies
        taskManager.addTask("Housing Contract", List.of());
        taskManager.addTask("National ID", List.of("Housing Contract"));
        taskManager.addTask("Bank Account", List.of("National ID"));
        taskManager.addTask("Phone Line", List.of("National ID"));
        taskManager.addTask("Internet", List.of("Phone Line"));
        taskManager.addTask("Residence Permit", List.of("Housing Contract", "National ID"));
        taskManager.addTask("University Enrollment", List.of("Residence Permit"));
        taskManager.addTask("Work Permit", List.of("Residence Permit"));
        taskManager.addTask("Tax Number", List.of("Residence Permit"));
        taskManager.addTask("Health Insurance", List.of("Bank Account", "Residence Permit"));
        taskManager.addTask("Driver’s License", List.of("National ID", "Residence Permit"));
        taskManager.addTask("Job Application", List.of("Work Permit", "Bank Account"));
        taskManager.addTask("Open Business", List.of("Work Permit", "Bank Account", "Tax Number"));
        taskManager.addTask("Medical Checkup", List.of("Health Insurance"));
        taskManager.addTask("SIM Registration", List.of("Phone Line", "National ID"));
        taskManager.addTask("Public Transport Card", List.of("Residence Permit"));
        taskManager.addTask("School Enrollment", List.of("Residence Permit", "Housing Contract"));
        taskManager.addTask("Emergency Services", List.of("National ID", "Health Insurance"));
        taskManager.addTask("Citizenship Application", List.of("Work Permit", "Residence Permit", "Tax Number"));
        taskManager.addTask("Family Visa Sponsorship", List.of("Residence Permit", "Tax Number", "Housing Contract"));
    }

    private void populateComboBox() {
        ObservableList<String> tasks = FXCollections.observableArrayList(taskManager.getTaskGraph().keySet());
        combo_1.setItems(tasks);
        combo_1.setPromptText("Choose a task");
    }

    private void handleResolveDependencies() {
        String selectedTask = combo_1.getSelectionModel().getSelectedItem();
        if (selectedTask == null) {
            showAlert("No Task Selected", "Please select a task from the dropdown.");
            return;
        }

        tableData.clear();

        if (taskManager.detectCycle()) {
            showAlert("Error", "Circular dependency detected. Please fix the task dependencies.");
            return;
        }

        ConsoleOutputCapture capture = new ConsoleOutputCapture();
        capture.start();
        taskManager.resolveTask(selectedTask);
        String output = capture.stop();
        parseAndDisplayOutput(output, selectedTask);
    }

    private void parseAndDisplayOutput(String output, String selectedTask) {
        String[] lines = output.split("\n");
        for (String line : lines) {
            if (line.startsWith("✓ Task completed: ")) {
                String task = line.replace("✓ Task completed: ", "").trim();
                tableData.add(new TaskResult(task, "Completed"));
            } else if (line.contains("No requirements")) {
                tableData.add(new TaskResult(selectedTask, "No requirements"));
            } else if (line.contains("⚠ Task")) {
                tableData.add(new TaskResult(selectedTask, "Not defined"));
            }
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Helper class to capture console output
    private static class ConsoleOutputCapture {
        private java.io.ByteArrayOutputStream baos;
        private java.io.PrintStream previous;

        public void start() {
            baos = new java.io.ByteArrayOutputStream();
            previous = System.out;
            System.setOut(new java.io.PrintStream(baos));
        }

        public String stop() {
            System.setOut(previous);
            return baos.toString();
        }
    }

    // Navigation methods
    void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("HomePage.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) dashboardButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Home Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Home Page");
        }
    }

    void openUserScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("user-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) usersButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Apartments View");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading User View");
        }
    }

    void openHistoryScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("History.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) historyButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("History");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading History View");
        }
    }

    void openAnalyticsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("hello-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) analyticsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Analytics");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Analytics View");
        }
    }

    void openTicketScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Ticket.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) ticketsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Ticket Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Ticket View");
        }
    }

    void openSaleListScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("SaleList.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) saleListButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Sale List Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Sale List View");
        }
    }

    void openReportsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("map-view.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) reportsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Reports Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Reports View");
        }
    }

    void openSettingsScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Settings.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) settingsButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Settings Page");
            stage.show();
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






    void openNewLoginScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("NewLogin.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) newLoginButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("New Login Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading New Login View");
        }
    }

    void openLogoutScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Logout.fxml"));
            Parent root = fxmlLoader.load();
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Logout Page");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error loading Logout View");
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


    private void runMainClass() {
        try {
            // Load the Main.fxml file
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("Main.fxml"));
            Parent root = fxmlLoader.load();

            // Create a new stage (or reuse the current stage if preferred)
            Stage stage = new Stage();
            stage.setScene(new Scene(root, 600, 500));
            stage.setTitle("البحث عن وظائف"); // Set the same title as in Main.java
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load Main.fxml: " + e.getMessage());
        }
    }


    //Chat_bot_btn


    private void runChatClass() {
        Stage userAppStage = new Stage();
        ChatBotApp userApp = new ChatBotApp();
        userApp.start(userAppStage);




    }
















    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Map<String, List<String>> getTaskGraph() {
        return taskManager.getTaskGraph();
    }
}
