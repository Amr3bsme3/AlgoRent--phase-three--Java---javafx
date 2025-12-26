package com.example.demo3;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static String URL =  "jdbc:sqlserver://localhost:1433;databaseName=AlgoRent_oop;encrypt=true;trustServerCertificate=true;integratedSecurity=true;";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }
}
