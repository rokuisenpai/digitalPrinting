package com.joysistvi.printingapp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbConnection {
    // Local XAMPP development settings only.
    private static final String URL = "jdbc:mysql://localhost:3306/printing_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
