package com.team122.digitalwallet.model;
public class BankAccount {
    private final int bankAccountId;
    private final int userId;
    private final String bankName;
    private final String accountNumberMasked;
    private final String paymentToken;
    private final String status;
    public BankAccount(int bankAccountId, int userId, String bankName,
                       String accountNumberMasked, String paymentToken,
                       String status) {
        this.bankAccountId = bankAccountId;
        this.userId = userId;
        this.bankName = bankName;
        this.accountNumberMasked = accountNumberMasked;
        this.paymentToken = paymentToken;
        this.status = status;
    }
    public int getBankAccountId() { return bankAccountId; }
    public int getUserId() { return userId; }
    public String getBankName() { return bankName; }
    public String getAccountNumberMasked() { return accountNumberMasked; }
    public String getPaymentToken() { return paymentToken; }
    public String getStatus() { return status; }
    public boolean isActive() { return "ACTIVE".equals(status); }
    @Override
    public String toString() {
        return bankName + " " + accountNumberMasked;
    }
}