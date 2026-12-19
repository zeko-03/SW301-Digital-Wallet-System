package com.team122.digitalwallet.repository;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserRepository {

    public int createUser(User user) throws SQLException {
        String sql = "INSERT INTO users (full_name, email, phone_number, password_hash) VALUES (?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPhoneNumber());
            statement.setString(4, user.getPasswordHash());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }

        return -1;
    }

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapUser(result);
                }
            }
        }

        return null;
    }

    public User findById(int userId) throws SQLException {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapUser(result);
                }
            }
        }

        return null;
    }

    public boolean updateProfile(int userId, String fullName, String email, String phoneNumber) throws SQLException {
        String sql = "UPDATE users SET full_name = ?, email = ?, phone_number = ? WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, phoneNumber);
            statement.setInt(4, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int userId, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, passwordHash);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateAccountStatus(int userId, String status) throws SQLException {
        String sql = "UPDATE users SET account_status = ? WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateVerificationStatus(int userId, String status) throws SQLException {
        String sql = "UPDATE users SET verification_status = ? WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateFailedLoginAttempts(int userId, int attempts) throws SQLException {
        String sql = "UPDATE users SET failed_login_attempts = ? WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attempts);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateLockedUntil(int userId, String lockedUntil) throws SQLException {
        String sql = "UPDATE users SET locked_until = ? WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, lockedUntil);
            statement.setInt(2, userId);

            return statement.executeUpdate() > 0;
        }
    }

    private User mapUser(ResultSet result) throws SQLException {
        User user = new User();

        user.setUserId(result.getInt("user_id"));
        user.setFullName(result.getString("full_name"));
        user.setEmail(result.getString("email"));
        user.setPhoneNumber(result.getString("phone_number"));
        user.setPasswordHash(result.getString("password_hash"));
        user.setAccountStatus(result.getString("account_status"));
        user.setVerificationStatus(result.getString("verification_status"));
        user.setFailedLoginAttempts(result.getInt("failed_login_attempts"));
        user.setLockedUntil(result.getString("locked_until"));
        user.setCreatedAt(result.getString("created_at"));

        return user;
    }
}