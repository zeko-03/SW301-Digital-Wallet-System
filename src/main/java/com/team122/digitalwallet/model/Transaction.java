package com.team122.digitalwallet.model;

public class Transaction {
    private Integer transactionId;
    private Integer sourceWalletId;
    private Integer destinationWalletId;
    private Integer bankAccountId;
    private Integer cardId;
    private long amountMinorUnits;
    private String type;
    private String status;
    private String createdAt;
    private String referenceNumber;
    private boolean isSuspicious;
    private String flagReason;
    private String flaggedAt;
    private Integer flaggedByAdminId;

    public Transaction(Integer transactionId, Integer sourceWalletId, Integer destinationWalletId, Integer bankAccountId, Integer cardId, long amountMinorUnits, String type, String status, String createdAt, String referenceNumber, boolean isSuspicious, String flagReason, String flaggedAt, Integer flaggedByAdminId) {
        this.transactionId = transactionId;
        this.sourceWalletId = sourceWalletId;
        this.destinationWalletId = destinationWalletId;
        this.bankAccountId = bankAccountId;
        this.cardId = cardId;
        this.amountMinorUnits = amountMinorUnits;   
        this.type = type;
        this.status = status;
        this.createdAt = createdAt;
        this.referenceNumber = referenceNumber;
        this.isSuspicious = isSuspicious;
        this.flagReason = flagReason;
        this.flaggedAt = flaggedAt;
        this.flaggedByAdminId = flaggedByAdminId;
    }

    public void setTransactionId(Integer transactionId) {
        this.transactionId = transactionId;
    }

    public void setSourceWalletId(Integer sourceWalletId) {
        this.sourceWalletId = sourceWalletId;
    }

    public void setDestinationWalletId(Integer destinationWalletId) {
        this.destinationWalletId = destinationWalletId;
    }

    public void setBankAccountId(Integer bankAccountId) {
        this.bankAccountId = bankAccountId;
    }

    public void setCardId(Integer cardId) {
        this.cardId = cardId;
    }

    public void setAmountMinorUnits(long amountMinorUnits) {
        this.amountMinorUnits = amountMinorUnits;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public void setSuspicious(boolean suspicious) {
        isSuspicious = suspicious;
    }

    public void setFlagReason(String flagReason) {
        this.flagReason = flagReason;
    }

    public void setFlaggedAt(String flaggedAt) {
        this.flaggedAt = flaggedAt;
    }

    public void setFlaggedByAdminId(Integer flaggedByAdminId) {
        this.flaggedByAdminId = flaggedByAdminId;
    }

    public Integer getTransactionId() {
        return transactionId;
    }

    public Integer getSourceWalletId() {
        return sourceWalletId;
    }

    public Integer getDestinationWalletId() {
        return destinationWalletId;
    }

    public Integer getBankAccountId() {
        return bankAccountId;
    }

    public Integer getCardId() {
        return cardId;
    }

    public long getAmountMinorUnits() {
        return amountMinorUnits;
    }

    public String getType() {
        return type;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public boolean isSuspicious() {
        return isSuspicious;
    }

    public String getFlagReason() {
        return flagReason;
    }

    public String getFlaggedAt() {
        return flaggedAt;
    }

    public Integer getFlaggedByAdminId() {
        return flaggedByAdminId;
    }

}