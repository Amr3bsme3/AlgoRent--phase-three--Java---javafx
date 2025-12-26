package com.example.demo3;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.net.Socket;

public class FixerApp extends Application {
    private Socket socket;
    private BufferedReader reader;
    private BufferedWriter writer;
    private static final long CHAT_DURATION = 900_000; // 15 minutes in milliseconds
    private VBox chatArea;
    private final int portNum;

    public FixerApp(int portNum) {
        this.portNum = portNum;
    }

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        // Validate port
        if (!isValidPort(portNum)) {
            Platform.runLater(() -> {
                new Alert(Alert.AlertType.ERROR, "Invalid port. Use a 4-digit number with digits 1-9.").show();
                primaryStage.close();
            });
            return;
        }

        // Connect to server and open chat window
        connectToServer("Fixer", portNum, primaryStage);
    }

    private boolean isValidPort(int port) {
        String portStr = String.valueOf(port);
        if (portStr.length() != 4) return false;
        for (char c : portStr.toCharArray()) {
            if (c < '1' || c > '9') return false;
        }
        return true;
    }

    private void connectToServer(String userType, int port, Stage chatStage) {
        new Thread(() -> {
            try {
                socket = new Socket("localhost", port);
                reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                writer = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
                openChatWindow(userType, chatStage);
            } catch (IOException e) {
                Platform.runLater(() -> {
                    new Alert(Alert.AlertType.ERROR, "Failed to connect to server on port " + port).show();
                    chatStage.close();
                });
            }
        }).start();
    }

    private void openChatWindow(String userType, Stage chatStage) {
        Platform.runLater(() -> {
            chatArea = new VBox(10);
            chatArea.setPadding(new Insets(10));
            chatArea.setStyle("-fx-background-color: #E3F2FD;");

            ScrollPane scrollPane = new ScrollPane(chatArea);
            scrollPane.setFitToWidth(true);
            scrollPane.setStyle("-fx-background: #E3F2FD; -fx-border-color: transparent;");
            scrollPane.vvalueProperty().bind(chatArea.heightProperty()); // Auto-scroll

            TextField inputField = new TextField();
            inputField.setPromptText("Type your message...");
            inputField.setStyle("-fx-background-color: white; -fx-border-color: #BBDEFB; -fx-border-radius: 20; -fx-padding: 10;");

            Button sendButton = new Button("Send");
            sendButton.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 8px 16px; -fx-background-radius: 20;");

            sendButton.setOnAction(e -> {
                try {
                    String message = inputField.getText().trim();
                    if (!message.isEmpty()) {
                        writer.write(userType + ": " + message + "\n");
                        writer.flush();
                        addMessage("Me: " + message, true);
                        inputField.clear();
                    }
                } catch (IOException ex) {
                    Platform.runLater(() -> new Alert(Alert.AlertType.ERROR, "Failed to send message.").show());
                }
            });

            inputField.setOnAction(e -> sendButton.fire()); // Allow sending with Enter key

            HBox inputBox = new HBox(10, inputField, sendButton);
            inputBox.setAlignment(Pos.CENTER);
            inputBox.setPadding(new Insets(10));
            inputBox.setStyle("-fx-background-color: #BBDEFB;");

            VBox chatRoot = new VBox(scrollPane, inputBox);
            VBox.setVgrow(scrollPane, Priority.ALWAYS);

            Scene chatScene = new Scene(chatRoot, 500, 600);
            chatStage.setScene(chatScene);
            chatStage.setTitle("Chat Room - " + userType + " (Port: " + portNum + ")");
            chatStage.show();

            // Reading messages
            new Thread(() -> {
                long startTime = System.currentTimeMillis();
                String msg;
                try {
                    while ((msg = reader.readLine()) != null) {
                        if (System.currentTimeMillis() - startTime > CHAT_DURATION) {
                            Platform.runLater(() -> {
                                addMessage("Chat session ended after 15 minutes.", false);
                                chatStage.close();
                            });
                            break;
                        }
                        if (msg.startsWith("PORT:")) {
                            continue;
                        }
                        String finalMsg = msg;
                        Platform.runLater(() -> addMessage(finalMsg, false));
                    }
                } catch (IOException e) {
                    Platform.runLater(() -> addMessage("Disconnected from server.", false));
                } finally {
                    try {
                        socket.close();
                    } catch (IOException e) {
                        // Ignore
                    }
                }
            }).start();
        });
    }

    private void addMessage(String message, boolean isSender) {
        Platform.runLater(() -> {
            HBox messageBox = new HBox();
            Text messageText = new Text(message);
            messageText.setStyle("-fx-font-size: 14px; -fx-fill: " + (isSender ? "white" : "#333"));
            messageText.setWrappingWidth(300);

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            if (isSender) {
                messageBox.getChildren().addAll(spacer, messageText);
            } else {
                messageBox.getChildren().addAll(messageText, spacer);
            }
            messageBox.setAlignment(isSender ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
            messageBox.setPadding(new Insets(5));
            messageBox.setStyle("-fx-background-color: " + (isSender ? "#2196F3" : "white") + "; -fx-background-radius: 15; -fx-padding: 10; -fx-margin: 5;");

            // Animations
            FadeTransition fade = new FadeTransition(Duration.millis(500), messageBox);
            fade.setFromValue(0);
            fade.setToValue(1);

            TranslateTransition slide = new TranslateTransition(Duration.millis(500), messageBox);
            slide.setFromX(isSender ? 100 : -100);
            slide.setToX(0);

            fade.play();
            slide.play();

            chatArea.getChildren().add(messageBox);
        });
    }
}