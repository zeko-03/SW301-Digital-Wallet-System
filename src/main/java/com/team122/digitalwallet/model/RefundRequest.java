package com.team122.digitalwallet.model;

public class RefundRequest {

    private int refundRequestId;
    private int userId;
    private int transactionId;
    private Integer refundTransactionId;
    private Integer reviewedByAdminId;

    private String reason;
    private String status;
    private String createdAt;
    private String decisionAt;
    private String decisionNote;

    public RefundRequest() {
    }

    public RefundRequest(int refundRequestId, int userId, int transactionId,
                         Integer refundTransactionId, Integer reviewedByAdminId,
                         String reason, String status, String createdAt,
                         String decisionAt, String decisionNote) {

        this.refundRequestId = refundRequestId;
        this.userId = userId;
        this.transactionId = transactionId;
        this.refundTransactionId = refundTransactionId;
        this.reviewedByAdminId = reviewedByAdminId;
        this.reason = reason;
        this.status = status;
        this.createdAt = createdAt;
        this.decisionAt = decisionAt;
        this.decisionNote = decisionNote;
    }

    public int getRefundRequestId() {
        return refundRequestId;
    }

    public void setRefundRequestId(int refundRequestId) {
        this.refundRequestId = refundRequestId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(int transactionId) {
        this.transactionId = transactionId;
    }

    public Integer getRefundTransactionId() {
        return refundTransactionId;
    }

    public void setRefundTransactionId(Integer refundTransactionId) {
        this.refundTransactionId = refundTransactionId;
    }

    public Integer getReviewedByAdminId() {
        return reviewedByAdminId;
    }

    public void setReviewedByAdminId(Integer reviewedByAdminId) {
        this.reviewedByAdminId = reviewedByAdminId;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getDecisionAt() {
        return decisionAt;
    }

    public void setDecisionAt(String decisionAt) {
        this.decisionAt = decisionAt;
    }

    public String getDecisionNote() {
        return decisionNote;
    }

    public void setDecisionNote(String decisionNote) {
        this.decisionNote = decisionNote;
    }
}