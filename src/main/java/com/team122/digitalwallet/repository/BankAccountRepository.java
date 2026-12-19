package com.team122.digitalwallet.repository;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.BankAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BankAccountRepository {
    private static final String COLUMNS =
            "bank_account_id, user_id, bank_name, account_number_masked, "
            + "payment_token, status";
    public int insert(int userId, String bankName,
                      String accountNumberMasked, String paymentToken)
            throws SQLException {
        String sql = "INSERT INTO bank_accounts "
                + "(user_id, bank_name, account_number_masked, payment_token, status) "
                + "VALUES (?, ?, ?, ?, 'ACTIVE')";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setString(2, bankName);
            statement.setString(3, accountNumberMasked);
            statement.setString(4, paymentToken);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }
    public BankAccount findById(int bankAccountId) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM bank_accounts WHERE bank_account_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, bankAccountId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }
    public List<BankAccount> findByUserId(int userId) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM bank_accounts WHERE user_id = ? ORDER BY bank_account_id";
        List<BankAccount> result = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }
    public boolean updateStatus(int bankAccountId, int userId, String status)
            throws SQLException {
        String sql = "UPDATE bank_accounts SET status = ? "
                + "WHERE bank_account_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, bankAccountId);
            statement.setInt(3, userId);
            return statement.executeUpdate() == 1;
        }
    }
    private BankAccount map(ResultSet rs) throws SQLException {
        return new BankAccount(
                rs.getInt("bank_account_id"),
                rs.getInt("user_id"),
                rs.getString("bank_name"),
                rs.getString("account_number_masked"),
                rs.getString("payment_token"),
                rs.getString("status"));
    }
}