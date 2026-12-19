package com.team122.digitalwallet.model;

public class Wallet {
    private Integer walletId;
    private int userId;
    private long balanceInMinorUnits;
    private String currency;
    private String status;
    private String createdAt;

    public Wallet(Integer walletId, int userId, long balanceInMinorUnits, String currency, String status, String createdAt) {
        this.walletId = walletId;
        this.userId = userId;
        this.balanceInMinorUnits = balanceInMinorUnits;
        this.currency = currency;
        this.status = status;
        this.createdAt = createdAt;
    }

    public void setWalletId(Integer walletId) {
        this.walletId = walletId;
        
    }

    public void setUserId(int userId) {
        this.userId = userId;
        
    }

    public void setCurrency(String currency) {
        this.currency = currency;
        
    }
    
    public void setBalanceInMinorUnits(long balanceInMinorUnits) {
        this.balanceInMinorUnits = balanceInMinorUnits;
        
    }

    public void setStatus(String status) {
        this.status = status;
        
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
        
    }

    public Integer getWalletId() {
        return walletId;
    }

    public int getUserId() {
        return userId;
    }

    public long getBalanceInMinorUnits() {
        return balanceInMinorUnits;
    }

    public String getCurrency() {
        return currency;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

}