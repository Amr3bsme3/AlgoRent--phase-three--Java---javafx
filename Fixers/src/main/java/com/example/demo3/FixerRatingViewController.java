package com.example.demo3;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.io.IOException;

public class FixerRatingViewController extends BaseController {

    @FXML private Label fixerNameLabel;
    @FXML private Label averageRateLabel;
    @FXML private HBox starRatingBox;
    @FXML private Label customerCountLabel;
    @FXML private Label latestCommentLabel;
    @FXML private Label noRatingDataLabel;
    @FXML private Button backToHomeButton; // New button for navigation

    private static final DecimalFormat df = new DecimalFormat("0.0");

    @FXML
    public void initialize() {
        fixerNameLabel.setText("Loading...");
        averageRateLabel.setText("-/5");
        customerCountLabel.setText("-");
        latestCommentLabel.setText("No comments yet.");
        noRatingDataLabel.setVisible(false);
        initializeStarRating();
    }

    private void initializeStarRating() {
        starRatingBox.getChildren().clear();
        for (int i = 0; i < 5; i++) {
            Label star = new Label("☆");
            star.setStyle("-fx-font-size: 20px; -fx-text-fill: #ccc;");
            starRatingBox.getChildren().add(star);
        }
    }

    @Override
    protected void initializeAfterUserIdSet() {
        if (currentUserId != 0) {
            loadFixerRatingData(currentUserId);
        } else {
            Platform.runLater(() -> {
                clearRatingDisplay();
                fixerNameLabel.setText("Error: Fixer ID not provided.");
                noRatingDataLabel.setText("Cannot load rating: Fixer ID missing.");
                noRatingDataLabel.setVisible(true);
                showAlert("Error", "Fixer ID was not provided to the rating view.", Alert.AlertType.ERROR);
            });
        }
    }

    private void loadFixerRatingData(int fixerId) {
        new Thread(() -> {
            String fixerName = "";
            boolean hasRateData = false;

            String userSql = "SELECT name FROM Users WHERE user_id = ? AND usertype = 'Fixer'";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement userStmt = conn.prepareStatement(userSql)) {
                userStmt.setInt(1, fixerId);
                ResultSet rsUser = userStmt.executeQuery();
                if (rsUser.next()) {
                    fixerName = rsUser.getString("name");
                } else {
                    Platform.runLater(() -> {
                        clearRatingDisplay();
                        fixerNameLabel.setText("Fixer not found");
                        noRatingDataLabel.setText("Fixer with ID " + fixerId + " not found or is not a Fixer.");
                        noRatingDataLabel.setVisible(true);
                    });
                    return;
                }
            } catch (SQLException e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    clearRatingDisplay();
                    fixerNameLabel.setText("Error loading name");
                    noRatingDataLabel.setText("Database error fetching fixer name.");
                    noRatingDataLabel.setVisible(true);
                    showAlert("Database Error", "Failed to load fixer's name: " + e.getMessage(), Alert.AlertType.ERROR);
                });
                return;
            }

            final String finalFixerName = fixerName;

            String rateSql = "SELECT rate, sum_of_customers, comment " +
                    "FROM Rate " +
                    "WHERE users_id = ? " +
                    "ORDER BY rate_id DESC";

            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement rateStmt = conn.prepareStatement(rateSql)) {

                rateStmt.setInt(1, fixerId);
                ResultSet rsRate = rateStmt.executeQuery();

                if (rsRate.next()) {
                    hasRateData = true;
                    float averageRate = rsRate.getFloat("rate");
                    int sumOfCustomers = rsRate.getInt("sum_of_customers");
                    String latestComment = rsRate.getString("comment");

                    Platform.runLater(() -> {
                        fixerNameLabel.setText(finalFixerName);
                        averageRateLabel.setText(df.format(averageRate) + "/5");
                        updateStarRating(averageRate);
                        customerCountLabel.setText(String.valueOf(sumOfCustomers) + (sumOfCustomers == 1 ? " rating" : " ratings"));
                        if (latestComment != null && !latestComment.trim().isEmpty()) {
                            latestCommentLabel.setText("\"" + latestComment + "\"");
                        } else {
                            latestCommentLabel.setText("No recent comments.");
                        }
                        noRatingDataLabel.setVisible(false);
                    });
                } else {
                    Platform.runLater(() -> {
                        fixerNameLabel.setText(finalFixerName);
                        averageRateLabel.setText("Not Rated");
                        updateStarRating(0);
                        customerCountLabel.setText("0 ratings");
                        latestCommentLabel.setText("No ratings or comments yet.");
                        noRatingDataLabel.setText("This fixer has not been rated yet.");
                        noRatingDataLabel.setVisible(true);
                    });
                }
            } catch (SQLException e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    clearRatingDisplay();
                    fixerNameLabel.setText(finalFixerName);
                    noRatingDataLabel.setText("Database error fetching rating data.");
                    noRatingDataLabel.setVisible(true);
                    showAlert("Database Error", "Failed to load fixer's rating: " + e.getMessage(), Alert.AlertType.ERROR);
                });
            }
        }).start();
    }

    private void updateStarRating(float rating) {
        starRatingBox.getChildren().clear();
        int fullStars = (int) Math.floor(rating);
        boolean halfStar = rating - fullStars >= 0.5;

        for (int i = 0; i < 5; i++) {
            Label star = new Label();
            if (i < fullStars) {
                star.setText("★");
                star.setStyle("-fx-font-size: 20px; -fx-text-fill: #FFD700;");
            } else if (i == fullStars && halfStar) {
                star.setText("★");
                star.setStyle("-fx-font-size: 20px; -fx-text-fill: #FFD700; -fx-opacity: 0.5;");
            } else {
                star.setText("☆");
                star.setStyle("-fx-font-size: 20px; -fx-text-fill: #ccc;");
            }
            starRatingBox.getChildren().add(star);
        }
    }

    private void clearRatingDisplay() {
        fixerNameLabel.setText("");
        averageRateLabel.setText("-/5");
        updateStarRating(0);
        customerCountLabel.setText("-");
        latestCommentLabel.setText("");
        noRatingDataLabel.setVisible(false);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void openHomePageScene() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/example/demo3/FixerHomepage.fxml"));
            Parent root = fxmlLoader.load();
            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);
            Stage stage = (Stage) backToHomeButton.getScene().getWindow();
            stage.setScene(new Scene(root, 1200, 750));
            stage.setTitle("Fixer Homepage");
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Navigation Error", "Failed to load Fixer Homepage: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }













}




