package com.team122.digitalwallet.repository;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.Notification;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificationRepository {

    public int createNotification(Notification notification) {
        String sql = """
                INSERT INTO notifications
                (user_id, transaction_id, channel, message)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notification.getUserId());

            if (notification.getTransactionId() == null) {
                statement.setNull(2, java.sql.Types.INTEGER);
            } else {
                statement.setInt(2, notification.getTransactionId());
            }

            statement.setString(3, notification.getChannel());
            statement.setString(4, notification.getMessage());

            if (statement.executeUpdate() > 0) {
                try (PreparedStatement idStatement = connection.prepareStatement(
                        "SELECT last_insert_rowid()");
                     ResultSet result = idStatement.executeQuery()) {

                    if (result.next()) {
                        return result.getInt(1);
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1;
    }

    public Notification findById(int notificationId) {
        String sql = """
                SELECT * FROM notifications
                WHERE notification_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, notificationId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return mapNotification(result);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Notification> findByUserId(int userId) {
        List<Notification> notifications = new ArrayList<>();

        String sql = """
                SELECT * FROM notifications
                WHERE user_id = ?
                ORDER BY notification_id DESC
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    notifications.add(mapNotification(result));
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return notifications;
    }

    public boolean updateStatus(int notificationId, String status) {
        String sql = """
                UPDATE notifications
                SET status = ?,
                    sent_at = CASE
                        WHEN ? = 'SENT' THEN CURRENT_TIMESTAMP
                        ELSE sent_at
                    END
                WHERE notification_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, status);
            statement.setString(2, status);
            statement.setInt(3, notificationId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private Notification mapNotification(ResultSet result)
            throws SQLException {

        Notification notification = new Notification();

        notification.setNotificationId(result.getInt("notification_id"));
        notification.setUserId(result.getInt("user_id"));

        int transactionId = result.getInt("transaction_id");
        notification.setTransactionId(
                result.wasNull() ? null : transactionId
        );

        notification.setChannel(result.getString("channel"));
        notification.setMessage(result.getString("message"));
        notification.setStatus(result.getString("status"));
        notification.setSentAt(result.getString("sent_at"));

        return notification;
    }
}