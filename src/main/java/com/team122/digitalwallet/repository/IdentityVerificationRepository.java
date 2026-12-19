package com.team122.digitalwallet.repository;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.IdentityVerification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class IdentityVerificationRepository {

    public int createVerification(IdentityVerification verification) {
        String sql = """
                INSERT INTO identity_verifications
                (user_id, document_type, document_reference)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, verification.getUserId());
            statement.setString(2, verification.getDocumentType());
            statement.setString(3, verification.getDocumentReference());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                return -1;
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public IdentityVerification findById(int verificationId) {
        String sql = """
                SELECT * FROM identity_verifications
                WHERE verification_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, verificationId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapVerification(result);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<IdentityVerification> findByUserId(int userId) {
        List<IdentityVerification> verifications = new ArrayList<>();

        String sql = """
                SELECT * FROM identity_verifications
                WHERE user_id = ?
                ORDER BY submitted_at DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    verifications.add(mapVerification(result));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return verifications;
    }

    public List<IdentityVerification> findByStatus(String status) {
        List<IdentityVerification> verifications = new ArrayList<>();

        String sql = """
                SELECT * FROM identity_verifications
                WHERE status = ?
                ORDER BY submitted_at ASC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    verifications.add(mapVerification(result));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return verifications;
    }

    public boolean reviewVerification(
            int verificationId,
            int adminId,
            String status,
            String reason) {

        String sql = """
                UPDATE identity_verifications
                SET reviewed_by_admin_id = ?,
                    status = ?,
                    reviewed_at = CURRENT_TIMESTAMP,
                    review_reason = ?
                WHERE verification_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, adminId);
            statement.setString(2, status);
            statement.setString(3, reason);
            statement.setInt(4, verificationId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private IdentityVerification mapVerification(ResultSet result)
            throws SQLException {

        IdentityVerification verification = new IdentityVerification();

        verification.setVerificationId(result.getInt("verification_id"));
        verification.setUserId(result.getInt("user_id"));

        int adminId = result.getInt("reviewed_by_admin_id");
        verification.setReviewedByAdminId(
                result.wasNull() ? null : adminId
        );

        verification.setDocumentType(result.getString("document_type"));
        verification.setDocumentReference(result.getString("document_reference"));
        verification.setStatus(result.getString("status"));
        verification.setSubmittedAt(result.getString("submitted_at"));
        verification.setReviewedAt(result.getString("reviewed_at"));
        verification.setReviewReason(result.getString("review_reason"));

        return verification;
    }
}