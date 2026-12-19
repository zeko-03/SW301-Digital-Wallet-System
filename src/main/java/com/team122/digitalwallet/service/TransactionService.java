package com.team122.digitalwallet.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.model.Wallet;
import com.team122.digitalwallet.repository.TransactionRepository;
import com.team122.digitalwallet.repository.WalletRepository;

public class TransactionService {

    public static final long LARGE_TRANSFER_MINOR_UNITS = 2_000_000L;
    public static final int RAPID_TRANSFER_COUNT = 5;
    public static final int RAPID_TRANSFER_MINUTES = 10;
    public static final long NEW_WALLET_AMOUNT_MINOR_UNITS = 500_000L;
    public static final int NEW_WALLET_HOURS = 24;

    private static final DateTimeFormatter REFERENCE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final DateTimeFormatter DATABASE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final AuditService auditService;
    private final Random random;

    public TransactionService(AuditService auditService) {
        this.auditService = auditService;
        this.random = new Random();
    }

    public String generateReferenceNumber(Connection connection) throws SQLException {
        for (int attempt = 0; attempt < 10; attempt++) {
            String time = LocalDateTime.now().format(REFERENCE_TIME_FORMAT);
            int randomPart = 1000 + random.nextInt(9000);
            String reference = "TXN" + time + "-" + randomPart;

            if (!TransactionRepository.doesReferenceNumberExist(reference, connection)) {
                return reference;
            }
        }
        throw new SQLException("Could not generate a unique reference number.");
    }

    public Transaction createTransaction(Integer sourceWalletId, Integer destinationWalletId,
                                         Integer bankAccountId, Integer cardId, long amountMinorUnits,
                                         String type, String status, Connection connection) throws SQLException {

        String reference = generateReferenceNumber(connection);

        Transaction newTransaction = new Transaction(null, sourceWalletId, destinationWalletId,
                bankAccountId, cardId, amountMinorUnits, type, status, null, reference,
                false, null, null, null);

        return TransactionRepository.insertTransaction(newTransaction, connection);
    }

    public List<Transaction> getHistory(int userId, int limit) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            Wallet wallet = WalletRepository.getWalletFromUserID(userId, connection);
            if (wallet == null) {
                return new ArrayList<>();
            }
            return TransactionRepository.findTransactionsByWallet(wallet.getWalletId(), limit, connection);
        }
    }

    public List<Transaction> getFilteredHistory(int userId, String direction, String type, String status,
                                                LocalDate fromDate, LocalDate toDate) throws SQLException {

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)) {
            throw new IllegalArgumentException("The 'from' date must be before the 'to' date.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            Wallet wallet = WalletRepository.getWalletFromUserID(userId, connection);
            if (wallet == null) {
                return new ArrayList<>();
            }

            String from = (fromDate == null) ? null : fromDate.toString();
            String to = (toDate == null) ? null : toDate.toString();

            return TransactionRepository.findWithFilters(wallet.getWalletId(), direction, type, status,
                    from, to, connection);
        }
    }

    public String checkAndFlagSuspicious(Transaction transfer) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {

            String reason = findSuspiciousReason(transfer, connection);
            if (reason == null) {
                return null;
            }

            connection.setAutoCommit(false);
            try {
                TransactionRepository.flagTransaction(transfer.getTransactionId(), reason, null, connection);

                Wallet sourceWallet = WalletRepository.getWalletFromWalletID(transfer.getSourceWalletId(), connection);
                boolean saved = auditService.recordSystemAction(connection, sourceWallet.getUserId(),
                        transfer.getTransactionId(), null, "TRANSACTION_FLAGGED", reason);
                if (!saved) {
                    connection.rollback();
                    return null;
                }

                connection.commit();
                return reason;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    private String findSuspiciousReason(Transaction transfer, Connection connection) throws SQLException {
        long amount = transfer.getAmountMinorUnits();
        int sourceWalletId = transfer.getSourceWalletId();

        if (amount >= LARGE_TRANSFER_MINOR_UNITS) {
            return "Large transfer amount";
        }

        int recentCount = TransactionRepository.countRecentTransfers(sourceWalletId, RAPID_TRANSFER_MINUTES, connection);
        if (recentCount >= RAPID_TRANSFER_COUNT) {
            return recentCount + " transfers within " + RAPID_TRANSFER_MINUTES + " minutes";
        }

        if (amount >= NEW_WALLET_AMOUNT_MINOR_UNITS) {
            Wallet sourceWallet = WalletRepository.getWalletFromWalletID(sourceWalletId, connection);
            LocalDateTime createdAt = LocalDateTime.parse(sourceWallet.getCreatedAt(), DATABASE_TIME_FORMAT);
            LocalDateTime nowUtc = LocalDateTime.now(ZoneOffset.UTC);
            if (createdAt.isAfter(nowUtc.minusHours(NEW_WALLET_HOURS))) {
                return "Large transfer from a wallet created less than " + NEW_WALLET_HOURS + " hours ago";
            }
        }

        return null;
    }

    public List<Transaction> getSuspiciousTransactions() throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return TransactionRepository.findSuspiciousTransactions(connection);
        }
    }

    public List<Transaction> getRecentTransactions(int limit) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return TransactionRepository.findRecentTransactions(limit, connection);
        }
    }

    public void flagTransactionByAdmin(int transactionId, String reason, int adminId) throws SQLException {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a reason for flagging.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Transaction transaction = TransactionRepository.getTransactionById(transactionId, connection);
                if (transaction == null) {
                    throw new IllegalArgumentException("Transaction " + transactionId + " does not exist.");
                }

                TransactionRepository.flagTransaction(transactionId, reason.trim(), adminId, connection);

                boolean saved = auditService.recordAdminAction(connection, adminId, null, transactionId, null,
                        "TRANSACTION_FLAGGED", reason.trim());
                if (!saved) {
                    throw new SQLException("The audit record could not be saved.");
                }

                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public void unflagTransactionByAdmin(int transactionId, int adminId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int changed = TransactionRepository.unflagTransaction(transactionId, connection);
                if (changed == 0) {
                    throw new IllegalArgumentException("Transaction " + transactionId + " is not flagged.");
                }

                boolean saved = auditService.recordAdminAction(connection, adminId, null, transactionId, null,
                        "TRANSACTION_UNFLAGGED", "Reviewed and cleared by admin");
                if (!saved) {
                    throw new SQLException("The audit record could not be saved.");
                }

                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public Transaction findRefundableTransfer(Connection connection, int transactionId, int requesterUserId)
            throws SQLException {

        Transaction transaction = TransactionRepository.getTransactionById(transactionId, connection);
        if (transaction == null) {
            return null;
        }
        if (!"TRANSFER".equals(transaction.getType()) || !"COMPLETED".equals(transaction.getStatus())) {
            return null;
        }

        Wallet sourceWallet = WalletRepository.getWalletFromWalletID(transaction.getSourceWalletId(), connection);
        if (sourceWallet == null || sourceWallet.getUserId() != requesterUserId) {
            return null;
        }

        return transaction;
    }

    public Transaction executeRefund(Connection connection, int originalTransactionId, int requesterUserId)
            throws SQLException {

        Transaction original = findRefundableTransfer(connection, originalTransactionId, requesterUserId);
        if (original == null) {
            return null;
        }

        Wallet originalRecipient = WalletRepository.getWalletFromWalletID(original.getDestinationWalletId(), connection);
        Wallet originalSender = WalletRepository.getWalletFromWalletID(original.getSourceWalletId(), connection);
        long amount = original.getAmountMinorUnits();

        if (originalRecipient == null || originalSender == null) {
            return null;
        }
        if (!"ACTIVE".equals(originalRecipient.getStatus()) || !"ACTIVE".equals(originalSender.getStatus())) {
            return null;
        }
        if (originalRecipient.getBalanceInMinorUnits() < amount) {
            return null;
        }

        int debited = WalletRepository.conditionalDebitWallet(originalRecipient.getWalletId(), amount, connection);
        if (debited == 0) {
            return null;
        }

        int credited = WalletRepository.creditWallet(originalSender.getWalletId(), amount, connection);
        if (credited == 0) {
            throw new SQLException("Refund failed: the sender's wallet could not be credited.");
        }

        Transaction refund = createTransaction(originalRecipient.getWalletId(), originalSender.getWalletId(),
                null, null, amount, "REFUND", "COMPLETED", connection);

        int reversed = TransactionRepository.updateTransactionStatus(originalTransactionId, "COMPLETED", "REVERSED", connection);
        if (reversed == 0) {
            throw new SQLException("Refund failed: the original transfer was already changed.");
        }

        return refund;
    }
}
