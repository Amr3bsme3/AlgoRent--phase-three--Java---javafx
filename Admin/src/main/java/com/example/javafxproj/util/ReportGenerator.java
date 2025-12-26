package com.example.javafxproj.util;

import com.example.javafxproj.model.BookingStatistics;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Utility class for generating report files
 */
public class ReportGenerator {
    
    // Reports directory in user's home directory
    private static final String REPORTS_DIR = System.getProperty("user.home") + File.separator + "StudentApartmentReports";
    
    // Ensure reports directory exists
    static {
        try {
            Path reportsPath = Paths.get(REPORTS_DIR);
            if (!Files.exists(reportsPath)) {
                Files.createDirectories(reportsPath);
            }
        } catch (IOException e) {
            System.err.println("Error creating reports directory: " + e.getMessage());
        }
    }
    
    /**
     * Create a registration trends CSV file
     */
    public static File createRegistrationTrendsChart(List<Map<String, Object>> trends, LocalDate startDate, LocalDate endDate) {
        try {
            return saveCSVFile("registration_trends", trends);
        } catch (Exception e) {
            System.err.println("Error creating registration trends chart: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Create a booking count CSV file
     */
    public static File createBookingCountChart(List<BookingStatistics> statistics, String title) {
        try {
            return saveCSVFile("booking_counts", statistics);
        } catch (Exception e) {
            System.err.println("Error creating booking count chart: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Create a revenue CSV file
     */
    public static File createRevenueChart(List<Map<String, Object>> statistics, LocalDate startDate, LocalDate endDate) {
        try {
            return saveCSVFile("revenue_trend", statistics);
        } catch (Exception e) {
            System.err.println("Error creating revenue chart: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Create a complaint status CSV file
     */
    public static File createComplaintStatusChart(Map<String, Integer> statusCounts) {
        try {
            return saveCSVFile("complaint_status", statusCounts);
        } catch (Exception e) {
            System.err.println("Error creating complaint status chart: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Create a complaint priority CSV file
     */
    public static File createComplaintPriorityChart(Map<String, Integer> priorityCounts) {
        try {
            return saveCSVFile("complaint_priority", priorityCounts);
        } catch (Exception e) {
            System.err.println("Error creating complaint priority chart: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Create a complaint trends CSV file
     */
    public static File createComplaintTrendsChart(List<Map<String, Object>> trends, LocalDate startDate, LocalDate endDate) {
        try {
            return saveCSVFile("complaint_trends", trends);
        } catch (Exception e) {
            System.err.println("Error creating complaint trends chart: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * Saves data to a CSV file in the reports directory
     */
    private static File saveCSVFile(String baseFilename, Object data) {
        FileWriter fileWriter = null;
        PrintWriter writer = null;
        
        try {
            // Generate timestamp for unique filename
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
            String timestamp = LocalDateTime.now().format(formatter);
            
            // Create output file
            String filename = baseFilename + "_" + timestamp + ".csv";
            File outputFile = new File(REPORTS_DIR, filename);
            
            // Create CSV file
            fileWriter = new FileWriter(outputFile);
            writer = new PrintWriter(fileWriter);
            
            writer.println("# Generated Report: " + baseFilename);
            writer.println("# Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            writer.println("# ");
            
            if (data instanceof List) {
                handleListData(writer, data);
            } else if (data instanceof Map) {
                handleMapData(writer, data);
            }
            
            return outputFile;
        } catch (Exception e) {
            System.err.println("Error saving CSV file: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(writer, fileWriter);
        }
    }
    
    private static void handleListData(PrintWriter writer, Object data) {
        List<?> listData = (List<?>) data;
        if (listData.isEmpty()) {
            return;
        }
        
        Object firstItem = listData.get(0);
        if (firstItem instanceof Map) {
            handleMapListData(writer, listData);
        } else if (firstItem instanceof BookingStatistics) {
            handleBookingStatistics(writer, listData);
        }
    }
    
    private static void handleMapListData(PrintWriter writer, List<?> listData) {
        Map<?, ?> firstMap = (Map<?, ?>) listData.get(0);
        
        // Write header
        StringBuilder headerBuilder = new StringBuilder();
        boolean firstCol = true;
        for (Object key : firstMap.keySet()) {
            if (!firstCol) {
                headerBuilder.append(",");
            }
            headerBuilder.append(key.toString());
            firstCol = false;
        }
        writer.println(headerBuilder.toString());
        
        // Write data rows
        for (int i = 0; i < listData.size(); i++) {
            Map<?, ?> map = (Map<?, ?>) listData.get(i);
            StringBuilder rowBuilder = new StringBuilder();
            firstCol = true;
            for (Object key : firstMap.keySet()) {
                if (!firstCol) {
                    rowBuilder.append(",");
                }
                Object value = map.get(key);
                rowBuilder.append(value != null ? value.toString() : "");
                firstCol = false;
            }
            writer.println(rowBuilder.toString());
        }
    }
    
    private static void handleBookingStatistics(PrintWriter writer, List<?> listData) {
        writer.println("ApartmentID,Description,Location,OwnerID,OwnerName,BookingCount,Revenue");
        
        for (int i = 0; i < listData.size(); i++) {
            BookingStatistics stat = (BookingStatistics) listData.get(i);
            
            String description = stat.getDescription();
            String location = stat.getLocation();
            String ownerName = stat.getOwnerName();
            
            // Replace commas with spaces to maintain CSV format
            if (description != null) {
                description = description.replaceAll(",", " ");
            } else {
                description = "";
            }
            
            if (location != null) {
                location = location.replaceAll(",", " ");
            } else {
                location = "";
            }
            
            if (ownerName != null) {
                ownerName = ownerName.replaceAll(",", " ");
            } else {
                ownerName = "";
            }
            
            writer.println(stat.getApartmentId() + "," + 
                           description + "," + 
                           location + "," + 
                           stat.getOwnerId() + "," + 
                           ownerName + "," + 
                           stat.getBookingCount() + "," + 
                           stat.getRevenue());
        }
    }
    
    private static void handleMapData(PrintWriter writer, Object data) {
        Map<?, ?> mapData = (Map<?, ?>) data;
        writer.println("Key,Value");
        
        for (Object key : mapData.keySet()) {
            Object value = mapData.get(key);
            writer.println(key + "," + value);
        }
    }
    
    /**
     * Gets the reports directory path
     */
    public static String getReportsDirectory() {
        return REPORTS_DIR;
    }
    
    /**
     * Converts data to an Excel file (HTML format)
     */
    public static File convertToExcel(Object data, String filename, String reportTitle) {
        FileWriter fileWriter = null;
        PrintWriter writer = null;
        File htmlFile = null;
        
        try {
            // Create HTML filename directly (skip .xlsx extension)
            String htmlFilename = filename;
            if (filename.endsWith(".xlsx")) {
                htmlFilename = filename.substring(0, filename.length() - 5) + ".html";
            } else if (!filename.endsWith(".html")) {
                htmlFilename = filename + ".html";
            }
            
            // Create output file in reports directory
            htmlFile = new File(REPORTS_DIR, htmlFilename);
            
            // Ensure reports directory exists
            File parentDir = htmlFile.getParentFile();
            if (!parentDir.exists()) {
                parentDir.mkdirs();
            }
            
            fileWriter = new FileWriter(htmlFile);
            writer = new PrintWriter(fileWriter);
            
            // Create HTML for Excel - use proper Office namespace for better Excel compatibility
            writer.println("<!DOCTYPE html>");
            writer.println("<html xmlns:o='urn:schemas-microsoft-com:office:office' xmlns:x='urn:schemas-microsoft-com:office:excel'>");
            writer.println("<head>");
            writer.println("<meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\">");
            writer.println("<meta name=\"ProgId\" content=\"Excel.Sheet\">");
            writer.println("<meta name=\"Generator\" content=\"Microsoft Excel 15\">");
            writer.println("<title>" + reportTitle + "</title>");
            writer.println("<style>");
            writer.println("<!--table");
            writer.println("{mso-displayed-decimal-separator:\"\\.\";");
            writer.println("mso-displayed-thousand-separator:\"\\,\";}");
            writer.println("table {border-collapse: collapse; width: 100%;}");
            writer.println("th, td {border: 1px solid black; padding: 5px; mso-number-format:\"\\@\";}");
            writer.println("th {background-color: #4472C4; color: white; font-weight: bold;}");
            writer.println("tr:nth-child(even) {background-color: #E6F2F5;}");
            writer.println(".number {mso-number-format:General;}");
            writer.println(".text {mso-number-format:\"\\@\";}");
            writer.println("-->");
            writer.println("</style>");
            writer.println("</head>");
            writer.println("<body>");
            writer.println("<h1>" + reportTitle + "</h1>");
            writer.println("<p>Generated on: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "</p>");
            
            writer.println("<table border=1>");
            
            if (data instanceof List) {
                handleExcelListData(writer, data);
            } else if (data instanceof Map) {
                handleExcelMapData(writer, data);
            }
            
            writer.println("</table>");
            writer.println("</body>");
            writer.println("</html>");
            
            // Flush and close resources before returning
            writer.flush();
            
            return htmlFile;
        } catch (Exception e) {
            System.err.println("Error converting to Excel: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            closeResources(writer, fileWriter);
        }
    }
    
    private static void handleExcelListData(PrintWriter writer, Object data) {
        List<?> listData = (List<?>) data;
        if (listData.isEmpty()) {
            return;
        }
        
        Object firstItem = listData.get(0);
        if (firstItem instanceof Map) {
            handleExcelMapListData(writer, listData);
        } else if (firstItem instanceof BookingStatistics) {
            handleExcelBookingStats(writer, listData);
        }
    }
    
    private static void handleExcelMapListData(PrintWriter writer, List<?> listData) {
        Map<?, ?> firstMap = (Map<?, ?>) listData.get(0);
        
        // Write header row
        writer.println("<tr>");
        for (Object key : firstMap.keySet()) {
            writer.println("<th>" + key + "</th>");
        }
        writer.println("</tr>");
        
        // Write data rows
        for (int i = 0; i < listData.size(); i++) {
            Map<?, ?> map = (Map<?, ?>) listData.get(i);
            writer.println("<tr>");
            for (Object key : firstMap.keySet()) {
                Object value = map.get(key);
                writer.println("<td>" + (value != null ? value : "") + "</td>");
            }
            writer.println("</tr>");
        }
    }
    
    private static void handleExcelBookingStats(PrintWriter writer, List<?> listData) {
        // Write header row
        writer.println("<tr>");
        writer.println("<th>ApartmentID</th>");
        writer.println("<th>Description</th>");
        writer.println("<th>Location</th>");
        writer.println("<th>OwnerID</th>");
        writer.println("<th>OwnerName</th>");
        writer.println("<th>BookingCount</th>");
        writer.println("<th>Revenue</th>");
        writer.println("</tr>");
        
        for (int i = 0; i < listData.size(); i++) {
            BookingStatistics stat = (BookingStatistics) listData.get(i);
            writer.println("<tr>");
            writer.println("<td>" + stat.getApartmentId() + "</td>");
            writer.println("<td>" + escapeHtml(stat.getDescription()) + "</td>");
            writer.println("<td>" + escapeHtml(stat.getLocation()) + "</td>");
            writer.println("<td>" + stat.getOwnerId() + "</td>");
            writer.println("<td>" + escapeHtml(stat.getOwnerName()) + "</td>");
            writer.println("<td>" + stat.getBookingCount() + "</td>");
            writer.println("<td>$" + stat.getRevenue() + "</td>");
            writer.println("</tr>");
        }
    }
    
    private static void handleExcelMapData(PrintWriter writer, Object data) {
        Map<?, ?> mapData = (Map<?, ?>) data;
        
        // Write header row
        writer.println("<tr>");
        writer.println("<th>Key</th>");
        writer.println("<th>Value</th>");
        writer.println("</tr>");
        
        // Write data rows
        for (Object key : mapData.keySet()) {
            writer.println("<tr>");
            writer.println("<td>" + key + "</td>");
            writer.println("<td>" + mapData.get(key) + "</td>");
            writer.println("</tr>");
        }
    }
    
    /**
     * Escape HTML special characters for safe output
     */
    private static String escapeHtml(String input) {
        if (input == null) {
            return "";
        }
        
        String result = input;
        result = result.replaceAll("&", "&amp;");
        result = result.replaceAll("<", "&lt;");
        result = result.replaceAll(">", "&gt;");
        result = result.replaceAll("\"", "&quot;");
        result = result.replaceAll("'", "&#39;");
        return result;
    }
    
    /**
     * Close resources safely
     */
    private static void closeResources(PrintWriter writer, FileWriter fileWriter) {
        try {
            if (writer != null) {
                writer.close();
            }
            if (fileWriter != null) {
                fileWriter.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing resources: " + e.getMessage());
        }
    }

    /**
     * Opens the specified file's location in explorer
     */
    public static void openFileLocation(File file) {
        if (file != null && file.exists()) {
            try {
                String command = "explorer.exe /select," + file.getAbsolutePath();
                Runtime.getRuntime().exec(command);
            } catch (IOException e) {
                System.err.println("Error opening file location: " + e.getMessage());
            }
        }
    }
} 