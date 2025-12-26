package com.example.javafxproj.controller;

import com.example.javafxproj.model.*;
import com.example.javafxproj.util.ReportGenerator;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * Controller for the Reports view.
 * Handles report generation and visualization.
 */
public class ReportsController implements Initializable {
    
    @FXML
    private TabPane reportTabPane;
    
    @FXML
    private DatePicker startDatePicker;
    
    @FXML
    private DatePicker endDatePicker;
    
    @FXML
    private Button generateReportButton;
    
    @FXML
    private Button exportExcelButton;
    
    @FXML
    private Text statusText;
    
    @FXML
    private ComboBox<String> reportTypeComboBox;
    
    @FXML
    private VBox chartContainer;
    
    @FXML
    private GridPane statsContainer;
    
    private BookedApartmentRepository bookedApartmentRepository;
    private UserStatisticsRepository userStatisticsRepository;
    private ComplaintStatisticsRepository complaintStatisticsRepository;
    
    // Store loaded data for export
    private List<BookingStatistics> mostBookedApartments;
    private List<BookingStatistics> leastBookedApartments;
    private List<Map<String, Object>> userRegistrationTrends;
    private List<Map<String, Object>> bookingStatisticsByDate;
    private List<Map<String, Object>> complaintTrends;
    private Map<String, Integer> userCountsByType;
    private Map<String, Integer> complaintCountsByStatus;
    private Map<String, Integer> complaintCountsByPriority;
    private Map<String, Integer> complaintCountsByProblemType;
    private Map<String, Object> complaintMetrics;
    private double totalRevenue;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Initialize repositories
        bookedApartmentRepository = new BookedApartmentRepository();
        userStatisticsRepository = new UserStatisticsRepository();
        complaintStatisticsRepository = new ComplaintStatisticsRepository();
        
        // Setup date pickers
        LocalDate today = LocalDate.now();
        LocalDate oneMonthAgo = today.minusMonths(1);
        
        startDatePicker.setValue(oneMonthAgo);
        endDatePicker.setValue(today);
        
        // Setup report type combo box
        ObservableList<String> reportTypes = FXCollections.observableArrayList(
            "System Usage Statistics",
            "User Registration Trends",
            "Most Booked Apartments (BFS)",
            "Least Booked Apartments",
            "Revenue Analysis",
            "Complaint Resolution Metrics"
        );
        reportTypeComboBox.setItems(reportTypes);
        reportTypeComboBox.getSelectionModel().selectFirst();
        
        // Add listeners
        reportTypeComboBox.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    chartContainer.getChildren().clear();
                    statsContainer.getChildren().clear();
                    exportExcelButton.setDisable(true);
                }
            }
        );
        
        // Register event handlers
        generateReportButton.setOnAction(event -> generateReport());
        exportExcelButton.setOnAction(event -> exportToExcel());
    }
    
    /**
     * Generates the selected report type
     */
    private void generateReport() {
        String reportType = reportTypeComboBox.getValue();
        LocalDate startDate = startDatePicker.getValue();
        LocalDate endDate = endDatePicker.getValue();
        
        if (startDate == null || endDate == null) {
            showStatus("Please select valid dates", true);
            return;
        }
        
        if (startDate.isAfter(endDate)) {
            showStatus("Start date must be before end date", true);
            return;
        }
        
        try {
            File savedFile = null;
            switch (reportType) {
                case "System Usage Statistics":
                    savedFile = generateSystemUsageReport(startDate, endDate);
                    break;
                case "User Registration Trends":
                    savedFile = generateUserRegistrationReport(startDate, endDate);
                    break;
                case "Most Booked Apartments (BFS)":
                    savedFile = generateMostBookedApartmentsReport(startDate, endDate);
                    break;
                case "Least Booked Apartments":
                    savedFile = generateLeastBookedApartmentsReport(startDate, endDate);
                    break;
                case "Revenue Analysis":
                    savedFile = generateRevenueReport(startDate, endDate);
                    break;
                case "Complaint Resolution Metrics":
                    savedFile = generateComplaintReport(startDate, endDate);
                    break;
            }
            
            if (savedFile != null) {
                showStatus("Report generated successfully and saved to: " + savedFile.getAbsolutePath(), false);
            } else {
                showStatus("Report generated successfully. Charts saved to: " + ReportGenerator.getReportsDirectory(), false);
            }
            
            // Enable Excel export button after successful report generation
            exportExcelButton.setDisable(false);
        } catch (Exception e) {
            e.printStackTrace();
            showStatus("Error generating report: " + e.getMessage(), true);
        }
    }
    
    /**
     * Shows a status message to the user
     * 
     * @param message The message to show
     * @param isError Whether the message is an error
     */
    private void showStatus(String message, boolean isError) {
        statusText.setText(message);
        statusText.setStyle(isError ? "-fx-fill: red;" : "-fx-fill: green;");
    }
    
    /**
     * Generates a system usage statistics report
     */
    private File generateSystemUsageReport(LocalDate startDate, LocalDate endDate) {
        // Clear previous content
        chartContainer.getChildren().clear();
        statsContainer.getChildren().clear();
        
        // Get data
        userCountsByType = userStatisticsRepository.getUserCountsByType();
        mostBookedApartments = bookedApartmentRepository.getMostBookedApartments(5);
        complaintMetrics = complaintStatisticsRepository.getResolutionMetrics();
        
        // Create user statistics chart
        PieChart userChart = new PieChart();
        userChart.setTitle("User Distribution");
        userChart.setLabelsVisible(true);
        
        PieChart.Data studentsData = new PieChart.Data("Students", userCountsByType.getOrDefault("student", 0));
        PieChart.Data fixersData = new PieChart.Data("Fixers", userCountsByType.getOrDefault("fixer", 0));
        PieChart.Data shopOwnersData = new PieChart.Data("Shop Owners", userCountsByType.getOrDefault("shopOwner", 0));
        PieChart.Data apartmentOwnersData = new PieChart.Data("Apt Owners", userCountsByType.getOrDefault("apartmentOwner", 0));
        
        userChart.getData().addAll(studentsData, fixersData, shopOwnersData, apartmentOwnersData);
        userChart.setPrefHeight(300);
        
        // Create booking statistics chart
        BarChart<String, Number> bookingChart = createBookingChart(mostBookedApartments, "Top 5 Most Booked Apartments");
        
        // Create system usage statistics table
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(10);
        statsGrid.setVgap(10);
        
        // Add statistics to grid
        int row = 0;
        
        addStatRow(statsGrid, "Total Users", String.valueOf(userCountsByType.getOrDefault("total", 0)), row++);
        addStatRow(statsGrid, "Student Users", String.valueOf(userCountsByType.getOrDefault("student", 0)), row++);
        addStatRow(statsGrid, "Fixer Users", String.valueOf(userCountsByType.getOrDefault("fixer", 0)), row++);
        addStatRow(statsGrid, "Shop Owner Users", String.valueOf(userCountsByType.getOrDefault("shopOwner", 0)), row++);
        addStatRow(statsGrid, "Apartment Owner Users", String.valueOf(userCountsByType.getOrDefault("apartmentOwner", 0)), row++);
        
        addStatRow(statsGrid, "Total Complaints", String.valueOf(complaintMetrics.getOrDefault("totalCount", 0)), row++);
        addStatRow(statsGrid, "Resolved Complaints", String.valueOf(complaintMetrics.getOrDefault("resolvedCount", 0)), row++);
        addStatRow(statsGrid, "Resolution Rate", 
                String.format("%.2f%%", complaintMetrics.getOrDefault("resolutionRate", 0.0)), row++);
        
        // Add charts and statistics to containers
        chartContainer.getChildren().addAll(userChart, bookingChart);
        statsContainer.getChildren().add(statsGrid);
        
        return null;
    }
    
    /**
     * Generates a user registration trends report
     */
    private File generateUserRegistrationReport(LocalDate startDate, LocalDate endDate) {
        // Clear previous content
        chartContainer.getChildren().clear();
        statsContainer.getChildren().clear();
        
        // Get data
        userRegistrationTrends = userStatisticsRepository.getRegistrationTrends(startDate, endDate);
        
        if (userRegistrationTrends.isEmpty()) {
            showStatus("No user registration data found for the selected period", true);
            return null;
        }
        
        // Create registration trends chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        
        StackedBarChart<String, Number> trendsChart = new StackedBarChart<>(xAxis, yAxis);
        trendsChart.setTitle("User Registrations by Type");
        xAxis.setLabel("Date");
        yAxis.setLabel("Number of Registrations");
        
        // Create series for each user type
        XYChart.Series<String, Number> studentSeries = new XYChart.Series<>();
        studentSeries.setName("Students");
        
        XYChart.Series<String, Number> fixerSeries = new XYChart.Series<>();
        fixerSeries.setName("Fixers");
        
        XYChart.Series<String, Number> ownerSeries = new XYChart.Series<>();
        ownerSeries.setName("Owners");
        
        // Format date for x-axis
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");
        
        // Add data to series
        for (Map<String, Object> trend : userRegistrationTrends) {
            LocalDate date = (LocalDate) trend.get("date");
            String dateStr = date.format(formatter);
            
            studentSeries.getData().add(new XYChart.Data<>(dateStr, (Number)trend.get("studentCount")));
            fixerSeries.getData().add(new XYChart.Data<>(dateStr, (Number)trend.get("fixerCount")));
            
            // Combine shop owners and apartment owners
            int shopOwners = (int) trend.get("shopOwnerCount");
            int apartmentOwners = (int) trend.get("apartmentOwnerCount");
            ownerSeries.getData().add(new XYChart.Data<>(dateStr, (Number)(shopOwners + apartmentOwners)));
        }
        
        trendsChart.getData().addAll(studentSeries, fixerSeries, ownerSeries);
        trendsChart.setPrefHeight(400);
        
        // Add chart to container
        chartContainer.getChildren().add(trendsChart);
        
        // Add statistics table
        TableView<Map<String, Object>> table = new TableView<>();
        table.setPrefHeight(300);
        
        // Create columns
        TableColumn<Map<String, Object>, String> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(data -> {
            LocalDate date = (LocalDate) data.getValue().get("date");
            return new javafx.beans.property.SimpleStringProperty(date.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        });
        
        TableColumn<Map<String, Object>, Number> totalColumn = new TableColumn<>("Total");
        totalColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                (int) data.getValue().getOrDefault("totalCount", 0)));
        
        TableColumn<Map<String, Object>, Number> studentColumn = new TableColumn<>("Students");
        studentColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                (int) data.getValue().getOrDefault("studentCount", 0)));
        
        TableColumn<Map<String, Object>, Number> fixerColumn = new TableColumn<>("Fixers");
        fixerColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                (int) data.getValue().getOrDefault("fixerCount", 0)));
        
        TableColumn<Map<String, Object>, Number> ownerColumn = new TableColumn<>("Owners");
        ownerColumn.setCellValueFactory(data -> {
            int shopOwners = (int) data.getValue().getOrDefault("shopOwnerCount", 0);
            int apartmentOwners = (int) data.getValue().getOrDefault("apartmentOwnerCount", 0);
            return new javafx.beans.property.SimpleIntegerProperty(shopOwners + apartmentOwners);
        });
        
        table.getColumns().addAll(dateColumn, totalColumn, studentColumn, fixerColumn, ownerColumn);
        
        // Set data
        table.setItems(FXCollections.observableArrayList(userRegistrationTrends));
        
        // Add table to container
        VBox tableContainer = new VBox(new Label("Registration Data"), table);
        tableContainer.setSpacing(5);
        chartContainer.getChildren().add(tableContainer);
        
        return null;
    }
    
    /**
     * Generates a most booked apartments report
     */
    private File generateMostBookedApartmentsReport(LocalDate startDate, LocalDate endDate) {
        // Clear previous content
        chartContainer.getChildren().clear();
        statsContainer.getChildren().clear();
        
        // Get data
        mostBookedApartments = bookedApartmentRepository.getMostBookedApartments(10);
        
        if (mostBookedApartments.isEmpty()) {
            showStatus("No booking data found for the selected period", true);
            return null;
        }
        
        // Create chart
        BarChart<String, Number> bookingChart = createBookingChart(mostBookedApartments, "Most Booked Apartments");
        bookingChart.setPrefHeight(400);
        
        // Add chart to container
        chartContainer.getChildren().add(bookingChart);
        
        // Add apartment details table
        TableView<BookingStatistics> table = new TableView<>();
        table.setPrefHeight(300);
        
        // Create columns
        TableColumn<BookingStatistics, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getApartmentId()));
        
        TableColumn<BookingStatistics, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDescription()));
        descriptionColumn.setPrefWidth(200);
        
        TableColumn<BookingStatistics, String> locationColumn = new TableColumn<>("Location");
        locationColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getLocation()));
        locationColumn.setPrefWidth(150);
        
        TableColumn<BookingStatistics, String> ownerColumn = new TableColumn<>("Owner");
        ownerColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getOwnerName()));
        
        TableColumn<BookingStatistics, Number> bookingsColumn = new TableColumn<>("Bookings");
        bookingsColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getBookingCount()));
        
        TableColumn<BookingStatistics, Number> revenueColumn = new TableColumn<>("Revenue");
        revenueColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(data.getValue().getRevenue()));
        revenueColumn.setCellFactory(column -> new TableCell<BookingStatistics, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", item.doubleValue()));
                }
            }
        });
        
        table.getColumns().addAll(idColumn, descriptionColumn, locationColumn, ownerColumn, bookingsColumn, revenueColumn);
        
        // Set data
        table.setItems(FXCollections.observableArrayList(mostBookedApartments));
        
        // Add table to container
        VBox tableContainer = new VBox(new Label("Apartment Booking Details"), table);
        tableContainer.setSpacing(5);
        chartContainer.getChildren().add(tableContainer);
        
        return null;
    }
    
    /**
     * Generates a least booked apartments report
     */
    private File generateLeastBookedApartmentsReport(LocalDate startDate, LocalDate endDate) {
        // Clear previous content
        chartContainer.getChildren().clear();
        statsContainer.getChildren().clear();
        
        // Get data
        leastBookedApartments = bookedApartmentRepository.getLeastBookedApartments(10);
        
        if (leastBookedApartments.isEmpty()) {
            showStatus("No booking data found for the selected period", true);
            return null;
        }
        
        // Create chart
        BarChart<String, Number> bookingChart = createBookingChart(leastBookedApartments, "Least Booked Apartments");
        bookingChart.setPrefHeight(400);
        
        // Add chart to container
        chartContainer.getChildren().add(bookingChart);
        
        // Add apartment details table
        TableView<BookingStatistics> table = new TableView<>();
        table.setPrefHeight(300);
        
        // Create columns
        TableColumn<BookingStatistics, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getApartmentId()));
        
        TableColumn<BookingStatistics, String> descriptionColumn = new TableColumn<>("Description");
        descriptionColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDescription()));
        descriptionColumn.setPrefWidth(200);
        
        TableColumn<BookingStatistics, String> locationColumn = new TableColumn<>("Location");
        locationColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getLocation()));
        locationColumn.setPrefWidth(150);
        
        TableColumn<BookingStatistics, String> ownerColumn = new TableColumn<>("Owner");
        ownerColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getOwnerName()));
        
        TableColumn<BookingStatistics, Number> bookingsColumn = new TableColumn<>("Bookings");
        bookingsColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(data.getValue().getBookingCount()));
        
        TableColumn<BookingStatistics, Number> revenueColumn = new TableColumn<>("Revenue");
        revenueColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(data.getValue().getRevenue()));
        revenueColumn.setCellFactory(column -> new TableCell<BookingStatistics, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", item.doubleValue()));
                }
            }
        });
        
        table.getColumns().addAll(idColumn, descriptionColumn, locationColumn, ownerColumn, bookingsColumn, revenueColumn);
        
        // Set data
        table.setItems(FXCollections.observableArrayList(leastBookedApartments));
        
        // Add table to container
        VBox tableContainer = new VBox(new Label("Apartment Booking Details"), table);
        tableContainer.setSpacing(5);
        chartContainer.getChildren().add(tableContainer);
        
        return null;
    }
    
    /**
     * Generates a revenue analysis report
     */
    private File generateRevenueReport(LocalDate startDate, LocalDate endDate) {
        // Clear previous content
        chartContainer.getChildren().clear();
        statsContainer.getChildren().clear();
        
        // Get data
        bookingStatisticsByDate = bookedApartmentRepository.getBookingStatisticsByDateRange(startDate, endDate);
        totalRevenue = bookedApartmentRepository.getTotalRevenue(startDate, endDate);
        
        if (bookingStatisticsByDate.isEmpty()) {
            showStatus("No revenue data found for the selected period", true);
            return null;
        }
        
        // Create revenue chart
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        
        AreaChart<String, Number> revenueChart = new AreaChart<>(xAxis, yAxis);
        revenueChart.setTitle("Revenue Trend");
        xAxis.setLabel("Date");
        yAxis.setLabel("Revenue (USD)");
        
        XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();
        revenueSeries.setName("Revenue");
        
        // Format date for x-axis
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");
        
        // Add data to series
        for (Map<String, Object> stat : bookingStatisticsByDate) {
            LocalDate date = (LocalDate) stat.get("date");
            String dateStr = date.format(formatter);
            revenueSeries.getData().add(new XYChart.Data<>(dateStr, (Number)stat.get("revenue")));
        }
        
        revenueChart.getData().add(revenueSeries);
        revenueChart.setPrefHeight(300);
        
        // Create booking count chart
        BarChart<String, Number> bookingChart = new BarChart<>(new CategoryAxis(), new NumberAxis());
        bookingChart.setTitle("Bookings by Date");
        bookingChart.getXAxis().setLabel("Date");
        bookingChart.getYAxis().setLabel("Number of Bookings");
        
        XYChart.Series<String, Number> bookingSeries = new XYChart.Series<>();
        bookingSeries.setName("Bookings");
        
        // Add data to series
        for (Map<String, Object> stat : bookingStatisticsByDate) {
            LocalDate date = (LocalDate) stat.get("date");
            String dateStr = date.format(formatter);
            bookingSeries.getData().add(new XYChart.Data<>(dateStr, (Number)stat.get("bookingCount")));
        }
        
        bookingChart.getData().add(bookingSeries);
        bookingChart.setPrefHeight(300);
        
        // Add summary
        Label summaryLabel = new Label(String.format("Total Revenue: $%.2f", totalRevenue));
        summaryLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");
        
        // Add charts and summary to container
        chartContainer.getChildren().addAll(summaryLabel, revenueChart, bookingChart);
        
        // Add revenue details table
        TableView<Map<String, Object>> table = new TableView<>();
        table.setPrefHeight(250);
        
        // Create columns
        TableColumn<Map<String, Object>, String> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(data -> {
            LocalDate date = (LocalDate) data.getValue().get("date");
            return new javafx.beans.property.SimpleStringProperty(date.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
        });
        
        TableColumn<Map<String, Object>, Number> bookingsColumn = new TableColumn<>("Bookings");
        bookingsColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleIntegerProperty(
                (int) data.getValue().getOrDefault("bookingCount", 0)));
        
        TableColumn<Map<String, Object>, Number> revenueColumn = new TableColumn<>("Revenue");
        revenueColumn.setCellValueFactory(data -> new javafx.beans.property.SimpleDoubleProperty(
                (double) data.getValue().getOrDefault("revenue", 0.0)));
        revenueColumn.setCellFactory(column -> new TableCell<Map<String, Object>, Number>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(String.format("$%.2f", item.doubleValue()));
                }
            }
        });
        
        table.getColumns().addAll(dateColumn, bookingsColumn, revenueColumn);
        
        // Set data
        table.setItems(FXCollections.observableArrayList(bookingStatisticsByDate));
        
        // Add table to container
        VBox tableContainer = new VBox(new Label("Revenue Details by Date"), table);
        tableContainer.setSpacing(5);
        chartContainer.getChildren().add(tableContainer);
        
        return null;
    }
    
    /**
     * Generates a complaint resolution metrics report
     */
    private File generateComplaintReport(LocalDate startDate, LocalDate endDate) {
        // Clear previous content
        chartContainer.getChildren().clear();
        statsContainer.getChildren().clear();
        
        // Get data
        complaintMetrics = complaintStatisticsRepository.getResolutionMetrics();
        complaintCountsByStatus = complaintStatisticsRepository.getComplaintCountsByStatus();
        complaintCountsByPriority = complaintStatisticsRepository.getComplaintCountsByPriority();
        complaintCountsByProblemType = complaintStatisticsRepository.getComplaintCountsByProblemType();
        complaintTrends = complaintStatisticsRepository.getComplaintTrends(startDate, endDate);
        
        // Create status distribution chart
        PieChart statusChart = new PieChart();
        statusChart.setTitle("Complaints by Status");
        
        for (Map.Entry<String, Integer> entry : complaintCountsByStatus.entrySet()) {
            statusChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
        statusChart.setPrefHeight(300);
        
        // Create priority distribution chart
        PieChart priorityChart = new PieChart();
        priorityChart.setTitle("Complaints by Priority");
        
        for (Map.Entry<String, Integer> entry : complaintCountsByPriority.entrySet()) {
            priorityChart.getData().add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }
        priorityChart.setPrefHeight(300);
        
        // Create problem type chart
        BarChart<String, Number> problemTypeChart = new BarChart<>(new CategoryAxis(), new NumberAxis());
        problemTypeChart.setTitle("Complaints by Problem Type");
        problemTypeChart.getXAxis().setLabel("Problem Type");
        problemTypeChart.getYAxis().setLabel("Count");
        
        XYChart.Series<String, Number> problemTypeSeries = new XYChart.Series<>();
        problemTypeSeries.setName("Counts");
        
        for (Map.Entry<String, Integer> entry : complaintCountsByProblemType.entrySet()) {
            problemTypeSeries.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        
        problemTypeChart.getData().add(problemTypeSeries);
        problemTypeChart.setPrefHeight(300);
        problemTypeChart.setCategoryGap(50);
        
        // Create complaint trends chart if data is available
        if (!complaintTrends.isEmpty()) {
            CategoryAxis xAxis = new CategoryAxis();
            NumberAxis yAxis = new NumberAxis();
            
            LineChart<String, Number> trendsChart = new LineChart<>(xAxis, yAxis);
            trendsChart.setTitle("Complaint Trends");
            xAxis.setLabel("Date");
            yAxis.setLabel("Count");
            
            XYChart.Series<String, Number> totalSeries = new XYChart.Series<>();
            totalSeries.setName("Total");
            
            XYChart.Series<String, Number> resolvedSeries = new XYChart.Series<>();
            resolvedSeries.setName("Resolved");
            
            XYChart.Series<String, Number> highPrioritySeries = new XYChart.Series<>();
            highPrioritySeries.setName("High Priority");
            
            // Format date for x-axis
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/dd");
            
            // Add data to series
            for (Map<String, Object> trend : complaintTrends) {
                LocalDate date = (LocalDate) trend.get("date");
                String dateStr = date.format(formatter);
                
                totalSeries.getData().add(new XYChart.Data<>(dateStr, (Number)trend.get("totalCount")));
                resolvedSeries.getData().add(new XYChart.Data<>(dateStr, (Number)trend.get("resolvedCount")));
                highPrioritySeries.getData().add(new XYChart.Data<>(dateStr, (Number)trend.get("highPriorityCount")));
            }
            
            trendsChart.getData().addAll(totalSeries, resolvedSeries, highPrioritySeries);
            trendsChart.setPrefHeight(300);
            
            chartContainer.getChildren().add(trendsChart);
        }
        
        // Add summary statistics
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(10);
        statsGrid.setVgap(10);
        
        int row = 0;
        
        addStatRow(statsGrid, "Total Complaints", String.valueOf(complaintMetrics.getOrDefault("totalCount", 0)), row++);
        addStatRow(statsGrid, "Resolved Complaints", String.valueOf(complaintMetrics.getOrDefault("resolvedCount", 0)), row++);
        addStatRow(statsGrid, "Open Complaints", String.valueOf(complaintMetrics.getOrDefault("openCount", 0)), row++);
        addStatRow(statsGrid, "In Progress Complaints", String.valueOf(complaintMetrics.getOrDefault("inProgressCount", 0)), row++);
        addStatRow(statsGrid, "Resolution Rate", 
                String.format("%.2f%%", complaintMetrics.getOrDefault("resolutionRate", 0.0)), row++);
        
        Double avgDays = (Double) complaintMetrics.getOrDefault("averageResolutionDays", 0.0);
        addStatRow(statsGrid, "Average Resolution Time", String.format("%.1f days", avgDays), row++);
        
        // Add charts and statistics to containers
        chartContainer.getChildren().addAll(statsGrid, statusChart, priorityChart, problemTypeChart);
        
        return null;
    }
    
    /**
     * Exports the current report as PDF
     */
    private void exportReport() {
        // PDF export was removed as requested
    }
    
    /**
     * Exports current report data to Excel format
     */
    private void exportToExcel() {
        try {
            String reportType = reportTypeComboBox.getValue();
            LocalDate startDate = startDatePicker.getValue();
            LocalDate endDate = endDatePicker.getValue();
            
            // Create filename based on report type and date range
            String filename = reportType.replaceAll("\\s+", "_").toLowerCase() + "_" + 
                startDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "_" +
                endDate.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".xlsx";
            
            // Get data for the report
            Object data = null;
            switch (reportType) {
                case "System Usage Statistics":
                    data = userCountsByType;
                    break;
                case "User Registration Trends":
                    data = userRegistrationTrends;
                    break;
                case "Most Booked Apartments (BFS)":
                    data = mostBookedApartments;
                    break;
                case "Least Booked Apartments":
                    data = leastBookedApartments;
                    break;
                case "Revenue Analysis":
                    data = bookingStatisticsByDate;
                    break;
                case "Complaint Resolution Metrics":
                    data = complaintMetrics;
                    break;
            }
            
            if (data == null) {
                showStatus("No data available to export", true);
                return;
            }
            
            // Convert the file to Excel
            File excelFile = ReportGenerator.convertToExcel(data, filename, reportType);
            
            if (excelFile != null && excelFile.exists()) {
                showStatus("Excel file exported successfully to: " + excelFile.getAbsolutePath(), false);
                
                // Open containing folder for user convenience
                ReportGenerator.openFileLocation(excelFile);
            } else {
                showStatus("Error exporting Excel file - please check the reports directory", true);
                
                // Show the reports directory even if the file creation failed
                try {
                    File reportsDir = new File(ReportGenerator.getReportsDirectory());
                    if (reportsDir.exists()) {
                        Runtime.getRuntime().exec("explorer.exe " + reportsDir.getAbsolutePath());
                    }
                } catch (Exception e) {
                    // Log error but don't show to user
                    System.err.println("Failed to open reports directory: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            showStatus("Error exporting to Excel: " + e.getMessage(), true);
        }
    }
    
    // Helper methods
    
    /**
     * Creates a booking chart
     */
    private BarChart<String, Number> createBookingChart(List<BookingStatistics> statistics, String title) {
        CategoryAxis xAxis = new CategoryAxis();
        NumberAxis yAxis = new NumberAxis();
        
        BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle(title);
        xAxis.setLabel("Apartment");
        yAxis.setLabel("Count");
        
        XYChart.Series<String, Number> bookingSeries = new XYChart.Series<>();
        bookingSeries.setName("Bookings");
        
        XYChart.Series<String, Number> revenueSeries = new XYChart.Series<>();
        revenueSeries.setName("Revenue (hundreds)");
        
        // Add data to series (limit to top 10)
        int count = Math.min(statistics.size(), 10);
        for (int i = 0; i < count; i++) {
            BookingStatistics stat = statistics.get(i);
            String label = "Apt #" + stat.getApartmentId();
            
            bookingSeries.getData().add(new XYChart.Data<>(label, stat.getBookingCount()));
            revenueSeries.getData().add(new XYChart.Data<>(label, stat.getRevenue() / 100)); // Scale revenue
        }
        
        barChart.getData().addAll(bookingSeries, revenueSeries);
        return barChart;
    }
    
    /**
     * Adds a statistic row to the grid
     */
    private void addStatRow(GridPane grid, String label, String value, int row) {
        Label nameLabel = new Label(label + ":");
        nameLabel.setStyle("-fx-font-weight: bold;");
        
        Label valueLabel = new Label(value);
        
        grid.add(nameLabel, 0, row);
        grid.add(valueLabel, 1, row);
    }
} 