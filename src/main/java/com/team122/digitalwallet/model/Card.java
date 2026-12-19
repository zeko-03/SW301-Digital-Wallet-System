package com.team122.digitalwallet.model;
public class Card {
    private final int cardId;
    private final int userId;
    private final String cardType;
    private final String cardNumberMasked;
    private final String expiryDate;
    private final String paymentToken;
    private final String status;
    public Card(int cardId, int userId, String cardType,
                String cardNumberMasked, String expiryDate,
                String paymentToken, String status) {
        this.cardId = cardId;
        this.userId = userId;
        this.cardType = cardType;
        this.cardNumberMasked = cardNumberMasked;
        this.expiryDate = expiryDate;
        this.paymentToken = paymentToken;
        this.status = status;
    }
    public int getCardId() { return cardId; }
    public int getUserId() { return userId; }
    public String getCardType() { return cardType; }
    public String getCardNumberMasked() { return cardNumberMasked; }
    public String getExpiryDate() { return expiryDate; }
    public String getPaymentToken() { return paymentToken; }
    public String getStatus() { return status; }
    public boolean isActive() { return "ACTIVE".equals(status); }
    @Override
    public String toString() {
        return cardType + " " + cardNumberMasked + " (exp " + expiryDate + ")";
    }
}