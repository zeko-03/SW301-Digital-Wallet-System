package com.team122.digitalwallet.database;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {

    private static final String DATABASE_URL =
            "jdbc:sqlite:data/digital_wallet.db";

    public static Connection getConnection() throws SQLException {

        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            throw new SQLException("Could not create database folder.", e);
        }

        Connection connection =
                DriverManager.getConnection(DATABASE_URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }
}