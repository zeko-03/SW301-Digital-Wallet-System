package com.team122.digitalwallet.service;

import com.team122.digitalwallet.model.BankAccount;
import com.team122.digitalwallet.model.Card;
import com.team122.digitalwallet.repository.BankAccountRepository;
import com.team122.digitalwallet.repository.CardRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class PaymentMethodService {
    private static final DateTimeFormatter EXPIRY_FORMAT =
            DateTimeFormatter.ofPattern("MM/yy");
    private final BankAccountRepository bankAccountRepository =
            new BankAccountRepository();
    private final CardRepository cardRepository = new CardRepository();
    private final Supplier<Integer> currentUserIdSupplier;
    public PaymentMethodService(Supplier<Integer> currentUserIdSupplier) {
        this.currentUserIdSupplier = currentUserIdSupplier;
    }
    public BankAccount addBankAccount(String bankName, String accountNumber)
            throws SQLException {
        int userId = requireCurrentUserId();
        if (bankName == null || bankName.isBlank()) {
            throw new IllegalArgumentException("Bank name is required.");
        }
        String digits = digitsOnly(accountNumber);
        if (digits.length() < 8 || digits.length() > 20) {
            throw new IllegalArgumentException(
                    "Account number must contain 8 to 20 digits.");
        }
        String masked = "****" + digits.substring(digits.length() - 4);
        String token = "BANK-" + UUID.randomUUID();
        int id = bankAccountRepository.insert(userId, bankName.trim(), masked, token);
        return bankAccountRepository.findById(id);
    }
    public Card addCard(String cardType, String cardNumber, String expiryDate)
            throws SQLException {
        int userId = requireCurrentUserId();
        if (!"DEBIT".equals(cardType) && !"CREDIT".equals(cardType)) {
            throw new IllegalArgumentException("Card type must be DEBIT or CREDIT.");
        }
        String digits = digitsOnly(cardNumber);
        if (digits.length() < 13 || digits.length() > 19) {
            throw new IllegalArgumentException(
                    "Card number must contain 13 to 19 digits.");
        }
        if (isExpired(expiryDate)) {
            throw new IllegalArgumentException(
                    "Expiry date must be a future date in MM/yy format.");
        }
        String masked = "**** **** **** " + digits.substring(digits.length() - 4);
        String token = "CARD-" + UUID.randomUUID();
        int id = cardRepository.insert(userId, cardType, masked,
                expiryDate.trim(), token);
        return cardRepository.findById(id);
    }
    public List<BankAccount> getMyBankAccounts() throws SQLException {
        return bankAccountRepository.findByUserId(requireCurrentUserId());
    }
    public List<Card> getMyCards() throws SQLException {
        return cardRepository.findByUserId(requireCurrentUserId());
    }
    public List<BankAccount> getMyActiveBankAccounts() throws SQLException {
        return getMyBankAccounts().stream().filter(BankAccount::isActive).toList();
    }
    public List<Card> getMyActiveCards() throws SQLException {
        return getMyCards().stream()
                .filter(c -> c.isActive() && !isExpired(c.getExpiryDate()))
                .toList();
    }
    public void setBankAccountActive(int bankAccountId, boolean active)
            throws SQLException {
        int userId = requireCurrentUserId();
        String status = active ? "ACTIVE" : "INACTIVE";
        if (!bankAccountRepository.updateStatus(bankAccountId, userId, status)) {
            throw new IllegalArgumentException("Bank account not found.");
        }
    }
    public void setCardActive(int cardId, boolean active) throws SQLException {
        int userId = requireCurrentUserId();
        String status = active ? "ACTIVE" : "INACTIVE";
        if (!cardRepository.updateStatus(cardId, userId, status)) {
            throw new IllegalArgumentException("Card not found.");
        }
    }
    public BankAccount requireUsableBankAccount(int bankAccountId)
            throws SQLException {
        int userId = requireCurrentUserId();
        BankAccount account = bankAccountRepository.findById(bankAccountId);
        if (account == null || account.getUserId() != userId) {
            throw new IllegalArgumentException("Bank account not found.");
        }
        if (!account.isActive()) {
            throw new IllegalArgumentException("Bank account is inactive.");
        }
        return account;
    }
    public Card requireUsableCard(int cardId) throws SQLException {
        int userId = requireCurrentUserId();
        Card card = cardRepository.findById(cardId);
        if (card == null || card.getUserId() != userId) {
            throw new IllegalArgumentException("Card not found.");
        }
        if (!card.isActive()) {
            throw new IllegalArgumentException("Card is inactive.");
        }
        if (isExpired(card.getExpiryDate())) {
            throw new IllegalArgumentException("Card is expired.");
        }
        return card;
    }
    public static long toMinorUnits(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount can have at most 2 decimal places.");
        }
        try {
            return amount.movePointRight(2).longValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("Amount is too large.");
        }
    }
    public int requireCurrentUserId() {
        Integer userId = currentUserIdSupplier.get();
        if (userId == null) {
            throw new IllegalStateException("No user is logged in.");
        }
        return userId;
    }
    private static String digitsOnly(String value) {
        if (value == null) {
            return "";
        }
        String cleaned = value.replaceAll("[\\s-]", "");
        return cleaned.matches("[0-9]+") ? cleaned : "";
    }
    private static boolean isExpired(String expiryDate) {
        if (expiryDate == null) {
            return true;
        }
        try {
            YearMonth expiry = YearMonth.parse(expiryDate.trim(), EXPIRY_FORMAT);
            return expiry.isBefore(YearMonth.now());
        } catch (DateTimeParseException e) {
            return true;
        }
    }
}