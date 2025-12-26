package com.example.dashboard;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ChatServer {
    private static final List<Socket> clients = Collections.synchronizedList(new ArrayList<>());
    private static final long CHAT_DURATION = 900_000; // 15 minutes in milliseconds

    public static void startServer(int port) throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Chat Server started on port " + port);

        new Thread(() -> {
            try {
                while (true) {
                    Socket clientSocket = serverSocket.accept();
                    synchronized (clients) {
                        clients.add(clientSocket);
                    }
                    System.out.println("New client connected.");
                    new Thread(() -> handleClient(clientSocket)).start();
                }
            } catch (IOException e) {
                System.out.println("Server error: " + e.getMessage());
            } finally {
                try {
                    serverSocket.close();
                } catch (IOException e) {
                    // Ignore
                }
            }
        }).start();
    }

    private static void handleClient(Socket clientSocket) {
        long startTime = System.currentTimeMillis();
        try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            String clientMessage;
            while ((clientMessage = reader.readLine()) != null) {
                if (System.currentTimeMillis() - startTime > CHAT_DURATION) {
                    System.out.println("Client session ended after 15 minutes.");
                    break;
                }
                synchronized (clients) {
                    for (Socket client : clients) {
                        if (client != clientSocket && !client.isClosed()) {
                            try {
                                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()));
                                writer.write(clientMessage + "\n");
                                writer.flush();
                            } catch (IOException e) {
                                System.out.println("Error sending message to client: " + e.getMessage());
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Client error: " + e.getMessage());
        } finally {
            synchronized (clients) {
                clients.remove(clientSocket);
            }
            try {
                clientSocket.close();
            } catch (IOException e) {
                // Ignore
            }
        }
    }
}