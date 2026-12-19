package com.team122.digitalwallet.model;

public class Notification {

    private int notificationId;
    private int userId;
    private Integer transactionId;
    private String channel;
    private String message;
    private String status;
    private String sentAt;

    public Notification() {
    }

    public Notification(int notificationId, int userId, Integer transactionId,
                        String channel, String message, String status, String sentAt) {
        this.notificationId = notificationId;
        this.userId = userId;
        this.transactionId = transactionId;
        this.channel = channel;
        this.message = message;
        this.status = status;
        this.sentAt = sentAt;
    }

    public int getNotificationId() {
        return notificationId;
    }

    public void setNotificationId(int notificationId) {
        this.notificationId = notificationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Integer transactionId) {
        this.transactionId = transactionId;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSentAt() {
        return sentAt;
    }

    public void setSentAt(String sentAt) {
        this.sentAt = sentAt;
    }
}