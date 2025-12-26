package com.example.demo3;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BaseController {
    protected int currentUserId;

    public void setUserId(int userId) {
        this.currentUserId = userId;
        initializeAfterUserIdSet();
    }

    public int getUserId() {
        return this.currentUserId;
    }

    protected void initializeAfterUserIdSet() {
        // Can be overridden by subclasses to perform actions after user ID is set
    }

    protected void changeScene(String fxmlPath, String title, Stage currentStage) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = fxmlLoader.load();

            BaseController controller = fxmlLoader.getController();
            controller.setUserId(currentUserId);

            currentStage.setScene(new Scene(root, 1200, 750));
            currentStage.setTitle(title);
            currentStage.show();
        } catch (IOException e) {
            System.err.println("Failed to load view: " + fxmlPath);
            e.printStackTrace();
        }
    }

    protected int getApartmentCountForUser(int userId) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            String sql = "SELECT COUNT(*) AS apartment_count FROM Apartment WHERE users_id = ?";
            PreparedStatement statement = connection.prepareStatement(sql);
            statement.setInt(1, userId);

            ResultSet resultSet = statement.executeQuery();
            if (resultSet.next()) {
                return resultSet.getInt("apartment_count");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}