package com.team122.digitalwallet.service;

import com.team122.digitalwallet.repository.NotificationRepository;

import java.sql.SQLException;

public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService() {
        this.notificationRepository = new NotificationRepository();
    }

    public boolean sendNotification(
            int userId,
            Integer transactionId,
            String channel,
            String message
    ) throws SQLException {

        if (!"SMS".equals(channel) && !"EMAIL".equals(channel)) {
            return false;
        }

        if (message == null || message.isBlank()) {
            return false;
        }

        com.team122.digitalwallet.model.Notification notification =
                new com.team122.digitalwallet.model.Notification();

        notification.setUserId(userId);
        notification.setTransactionId(transactionId);
        notification.setChannel(channel);
        notification.setMessage(message);
        notification.setStatus("PENDING");

        int notificationId =
                notificationRepository.createNotification(notification);

        if (notificationId == -1) {
            return false;
        }

        return notificationRepository.updateStatus(notificationId, "SENT");
    }
}