package com.example.demo3;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainController extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/com/example/demo3/register.fxml"));
            primaryStage.setTitle("Register - AlgoRent");
            primaryStage.setScene(new Scene(root));
            primaryStage.setResizable(false); // اختياري لو عايز تمنع تغيير الحجم
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
