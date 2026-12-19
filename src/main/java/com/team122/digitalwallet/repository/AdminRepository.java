package com.team122.digitalwallet.repository;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AdminRepository {

    public Admin findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM admins WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapAdmin(result);
                }
            }
        }

        return null;
    }

    public Admin findById(int adminId) throws SQLException {
        String sql = "SELECT * FROM admins WHERE admin_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, adminId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapAdmin(result);
                }
            }
        }

        return null;
    }

    public boolean updateFailedLoginAttempts(int adminId, int attempts) throws SQLException {
        String sql = "UPDATE admins SET failed_login_attempts = ? WHERE admin_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, attempts);
            statement.setInt(2, adminId);

            return statement.executeUpdate() > 0;
        }
    }

    public boolean updateLockedUntil(int adminId, String lockedUntil) throws SQLException {
        String sql = "UPDATE admins SET locked_until = ? WHERE admin_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, lockedUntil);
            statement.setInt(2, adminId);

            return statement.executeUpdate() > 0;
        }
    }

    private Admin mapAdmin(ResultSet result) throws SQLException {
        Admin admin = new Admin();

        admin.setAdminId(result.getInt("admin_id"));
        admin.setFullName(result.getString("full_name"));
        admin.setEmail(result.getString("email"));
        admin.setPasswordHash(result.getString("password_hash"));
        admin.setFailedLoginAttempts(result.getInt("failed_login_attempts"));
        admin.setLockedUntil(result.getString("locked_until"));

        return admin;
    }
}