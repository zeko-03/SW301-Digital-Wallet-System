package com.team122.digitalwallet.model;

public class AuditLog {

    private int logId;

    private Integer userId;
    private Integer adminId;
    private Integer targetUserId;
    private Integer transactionId;
    private Integer refundRequestId;

    private String action;
    private String actorType;
    private String details;
    private String createdAt;

    public AuditLog() {
    }

    public AuditLog(int logId, Integer userId, Integer adminId,
                    Integer targetUserId, Integer transactionId,
                    Integer refundRequestId, String action,
                    String actorType, String details, String createdAt) {

        this.logId = logId;
        this.userId = userId;
        this.adminId = adminId;
        this.targetUserId = targetUserId;
        this.transactionId = transactionId;
        this.refundRequestId = refundRequestId;
        this.action = action;
        this.actorType = actorType;
        this.details = details;
        this.createdAt = createdAt;
    }

    public int getLogId() {
        return logId;
    }

    public void setLogId(int logId) {
        this.logId = logId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getAdminId() {
        return adminId;
    }

    public void setAdminId(Integer adminId) {
        this.adminId = adminId;
    }

    public Integer getTargetUserId() {
        return targetUserId;
    }

    public void setTargetUserId(Integer targetUserId) {
        this.targetUserId = targetUserId;
    }

    public Integer getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(Integer transactionId) {
        this.transactionId = transactionId;
    }

    public Integer getRefundRequestId() {
        return refundRequestId;
    }

    public void setRefundRequestId(Integer refundRequestId) {
        this.refundRequestId = refundRequestId;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getActorType() {
        return actorType;
    }

    public void setActorType(String actorType) {
        this.actorType = actorType;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}