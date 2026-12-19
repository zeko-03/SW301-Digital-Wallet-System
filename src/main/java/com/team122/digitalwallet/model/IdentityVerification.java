package com.team122.digitalwallet.model;

public class IdentityVerification {

    private int verificationId;
    private int userId;
    private Integer reviewedByAdminId;
    private String documentType;
    private String documentReference;
    private String status;
    private String submittedAt;
    private String reviewedAt;
    private String reviewReason;

    public IdentityVerification() {
    }

    public IdentityVerification(int verificationId, int userId, Integer reviewedByAdminId,
                                String documentType, String documentReference, String status,
                                String submittedAt, String reviewedAt, String reviewReason) {
        this.verificationId = verificationId;
        this.userId = userId;
        this.reviewedByAdminId = reviewedByAdminId;
        this.documentType = documentType;
        this.documentReference = documentReference;
        this.status = status;
        this.submittedAt = submittedAt;
        this.reviewedAt = reviewedAt;
        this.reviewReason = reviewReason;
    }

    public int getVerificationId() {
        return verificationId;
    }

    public void setVerificationId(int verificationId) {
        this.verificationId = verificationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public Integer getReviewedByAdminId() {
        return reviewedByAdminId;
    }

    public void setReviewedByAdminId(Integer reviewedByAdminId) {
        this.reviewedByAdminId = reviewedByAdminId;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentReference() {
        return documentReference;
    }

    public void setDocumentReference(String documentReference) {
        this.documentReference = documentReference;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(String submittedAt) {
        this.submittedAt = submittedAt;
    }

    public String getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(String reviewedAt) {
        this.reviewedAt = reviewedAt;
    }

    public String getReviewReason() {
        return reviewReason;
    }

    public void setReviewReason(String reviewReason) {
        this.reviewReason = reviewReason;
    }
}