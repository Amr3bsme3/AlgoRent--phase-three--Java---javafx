package com.example.dashboard;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    static String url = "jdbc:sqlserver://localhost:1433;databaseName=AlgoRent_oop;encrypt=true;trustServerCertificate=true;integratedSecurity=true;";
 //getConnection
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url);
    }
}
