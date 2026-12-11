package org.example.services;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class JdbcService {

    private static final String URL = "jdbc:mysql://localhost:3307/veterinaria";
    private static final String USER = "user";
    private static final String PASSWORD = "pwd";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
