package com.team122.digitalwallet.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.team122.digitalwallet.model.Transaction;

public class TransactionRepository {

    private static Integer getNullableInt(ResultSet resultSet, String columnName) throws SQLException {
        int value = resultSet.getInt(columnName);
        if (resultSet.wasNull()) {
            return null;
        }
        return value;
    }

    private static Transaction makeRowIntoTransaction(ResultSet resultSet) throws SQLException {

        int transactionId = resultSet.getInt("transaction_id");
        Integer sourceWalletId = getNullableInt(resultSet, "source_wallet_id");
        Integer destinationWalletId = getNullableInt(resultSet, "destination_wallet_id");
        Integer bankAccountId = getNullableInt(resultSet, "bank_account_id");
        Integer cardId = getNullableInt(resultSet, "card_id");
        long amountMinorUnits = resultSet.getLong("amount_minor_units");
        String type = resultSet.getString("type");
        String status = resultSet.getString("status");
        String createdAt = resultSet.getString("created_at");
        String referenceNumber = resultSet.getString("reference_number");
        boolean isSuspicious = resultSet.getInt("is_suspicious") == 1;
        String flagReason = resultSet.getString("flag_reason");
        String flaggedAt = resultSet.getString("flagged_at");
        Integer flaggedByAdminId = getNullableInt(resultSet, "flagged_by_admin_id");

        return new Transaction(transactionId, sourceWalletId, destinationWalletId, bankAccountId,
                cardId, amountMinorUnits, type, status, createdAt, referenceNumber,
                isSuspicious, flagReason, flaggedAt, flaggedByAdminId);
    }

    private static List<Transaction> makeRowsIntoList(ResultSet resultSet) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        while (resultSet.next()) {
            transactions.add(makeRowIntoTransaction(resultSet));
        }
        return transactions;
    }

    public static Transaction insertTransaction(Transaction transaction, Connection connection) throws SQLException {
        String sqlQuery = "INSERT INTO transactions (source_wallet_id, destination_wallet_id, bank_account_id, "
                + "card_id, amount_minor_units, type, status, reference_number) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sqlQuery, Statement.RETURN_GENERATED_KEYS)) {
            statement.setObject(1, transaction.getSourceWalletId(), Types.INTEGER);
            statement.setObject(2, transaction.getDestinationWalletId(), Types.INTEGER);
            statement.setObject(3, transaction.getBankAccountId(), Types.INTEGER);
            statement.setObject(4, transaction.getCardId(), Types.INTEGER);
            statement.setLong(5, transaction.getAmountMinorUnits());
            statement.setString(6, transaction.getType());
            statement.setString(7, transaction.getStatus());
            statement.setString(8, transaction.getReferenceNumber());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return getTransactionById(generatedKeys.getInt(1), connection);
                }
                throw new SQLException("Creating transaction failed, no ID obtained.");
            }
        }
    }

    public static Transaction getTransactionById(int transactionId, Connection connection) throws SQLException {
        String sqlQuery = "SELECT * FROM transactions WHERE transaction_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, transactionId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return makeRowIntoTransaction(resultSet);
                }
            }
        }
        return null;
    }

    public static int updateTransactionStatus(int transactionId, String expectedCurrentStatus,
                                              String newStatus, Connection connection) throws SQLException {
        String sqlQuery = "UPDATE transactions SET status = ? WHERE transaction_id = ? AND status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setString(1, newStatus);
            statement.setInt(2, transactionId);
            statement.setString(3, expectedCurrentStatus);
            return statement.executeUpdate();
        }
    }

    public static boolean doesReferenceNumberExist(String referenceNumber, Connection connection) throws SQLException {
        String sqlQuery = "SELECT COUNT(*) FROM transactions WHERE reference_number = ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setString(1, referenceNumber);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    public static List<Transaction> findTransactionsByWallet(int walletId, int limit, Connection connection) throws SQLException {
        String sqlQuery = "SELECT * FROM transactions WHERE source_wallet_id = ? OR destination_wallet_id = ? "
                + "ORDER BY created_at DESC, transaction_id DESC LIMIT ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, walletId);
            statement.setInt(2, walletId);
            statement.setInt(3, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                return makeRowsIntoList(resultSet);
            }
        }
    }

    public static List<Transaction> findWithFilters(int walletId, String direction, String type, String status,
                                                    String fromDate, String toDate, Connection connection) throws SQLException {

        StringBuilder sqlQuery = new StringBuilder(
                "SELECT * FROM transactions WHERE (source_wallet_id = ? OR destination_wallet_id = ?)");

        if ("SENT".equals(direction)) {
            sqlQuery.append(" AND source_wallet_id = ?");
        } else if ("RECEIVED".equals(direction)) {
            sqlQuery.append(" AND destination_wallet_id = ?");
        }
        if (type != null) {
            sqlQuery.append(" AND type = ?");
        }
        if (status != null) {
            sqlQuery.append(" AND status = ?");
        }
        if (fromDate != null) {
            sqlQuery.append(" AND DATE(created_at) >= ?");
        }
        if (toDate != null) {
            sqlQuery.append(" AND DATE(created_at) <= ?");
        }
        sqlQuery.append(" ORDER BY created_at DESC, transaction_id DESC");

        try (PreparedStatement statement = connection.prepareStatement(sqlQuery.toString())) {
            int paramIndex = 1;
            statement.setInt(paramIndex++, walletId);
            statement.setInt(paramIndex++, walletId);

            if ("SENT".equals(direction) || "RECEIVED".equals(direction)) {
                statement.setInt(paramIndex++, walletId);
            }
            if (type != null) {
                statement.setString(paramIndex++, type);
            }
            if (status != null) {
                statement.setString(paramIndex++, status);
            }
            if (fromDate != null) {
                statement.setString(paramIndex++, fromDate);
            }
            if (toDate != null) {
                statement.setString(paramIndex++, toDate);
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                return makeRowsIntoList(resultSet);
            }
        }
    }

    public static long totalSentToday(int walletId, Connection connection) throws SQLException {
        String sqlQuery = "SELECT COALESCE(SUM(amount_minor_units), 0) FROM transactions "
                + "WHERE source_wallet_id = ? AND type = 'TRANSFER' AND status = 'COMPLETED' "
                + "AND DATE(created_at) = DATE('now')";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, walletId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getLong(1) : 0;
            }
        }
    }

    public static int countRecentTransfers(int walletId, int minutes, Connection connection) throws SQLException {
        String sqlQuery = "SELECT COUNT(*) FROM transactions "
                + "WHERE source_wallet_id = ? AND type = 'TRANSFER' AND status = 'COMPLETED' "
                + "AND created_at >= datetime('now', ?)";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, walletId);
            statement.setString(2, "-" + minutes + " minutes");
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? resultSet.getInt(1) : 0;
            }
        }
    }

    public static List<Transaction> findSuspiciousTransactions(Connection connection) throws SQLException {
        String sqlQuery = "SELECT * FROM transactions WHERE is_suspicious = 1 "
                + "ORDER BY flagged_at DESC, transaction_id DESC";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery);
             ResultSet resultSet = statement.executeQuery()) {
            return makeRowsIntoList(resultSet);
        }
    }

    public static List<Transaction> findRecentTransactions(int limit, Connection connection) throws SQLException {
        String sqlQuery = "SELECT * FROM transactions ORDER BY created_at DESC, transaction_id DESC LIMIT ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, limit);
            try (ResultSet resultSet = statement.executeQuery()) {
                return makeRowsIntoList(resultSet);
            }
        }
    }

    public static int flagTransaction(int transactionId, String reason, Integer adminId, Connection connection) throws SQLException {
        String sqlQuery = "UPDATE transactions SET is_suspicious = 1, flag_reason = ?, "
                + "flagged_at = CURRENT_TIMESTAMP, flagged_by_admin_id = ? WHERE transaction_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setString(1, reason);
            statement.setObject(2, adminId, Types.INTEGER);
            statement.setInt(3, transactionId);
            return statement.executeUpdate();
        }
    }

    public static int unflagTransaction(int transactionId, Connection connection) throws SQLException {
        String sqlQuery = "UPDATE transactions SET is_suspicious = 0, flag_reason = NULL, flagged_at = NULL, "
                + "flagged_by_admin_id = NULL WHERE transaction_id = ? AND is_suspicious = 1";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, transactionId);
            return statement.executeUpdate();
        }
    }
}
