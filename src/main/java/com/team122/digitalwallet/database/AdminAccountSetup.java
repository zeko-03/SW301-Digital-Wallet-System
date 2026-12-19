package com.team122.digitalwallet.database;

import com.team122.digitalwallet.service.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class AdminAccountSetup {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.print("Admin full name: ");
            String fullName = scanner.nextLine().trim();

            System.out.print("Admin email: ");
            String email = scanner.nextLine().trim();

            System.out.print("Admin password: ");
            String password = scanner.nextLine();

            if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
                System.out.println("All fields are required.");
                return;
            }

            String passwordHash = PasswordUtil.hashPassword(password);

            String sql = """
                    INSERT INTO admins (full_name, email, password_hash)
                    VALUES (?, ?, ?)
                    """;

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, fullName);
                statement.setString(2, email);
                statement.setString(3, passwordHash);

                statement.executeUpdate();

                System.out.println("Admin account created successfully.");
                System.out.println("You can now use Admin Login.");
            }

        } catch (SQLException e) {
            System.out.println("Could not create admin: " + e.getMessage());
        }
    }
}
