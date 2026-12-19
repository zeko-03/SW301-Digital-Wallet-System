package com.team122.digitalwallet.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.team122.digitalwallet.model.Wallet;

public class WalletRepository {

    private static Wallet makeRowIntoWallet(ResultSet resultSet) throws SQLException {
        
        int walletId = resultSet.getInt("wallet_id");
        int userId = resultSet.getInt("user_id");
        long balanceInMinorUnits = resultSet.getLong("balance_minor_units");
        String status = resultSet.getString("status");
        String currency = resultSet.getString("currency");
        String createdAt = resultSet.getString("created_at");

        Wallet wallet = new Wallet(walletId, userId, balanceInMinorUnits, currency, status, createdAt);

        return wallet;
    }

    public static Wallet getWalletFromUserID(int userId, Connection connection) throws SQLException {
        String sqlQuery = "SELECT * FROM wallets WHERE user_id = ?";
        
        try(PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return makeRowIntoWallet(resultSet);
                }
            }
        }
        return null;
    }

    public static Wallet getWalletFromWalletID(int walletId, Connection connection) throws SQLException {
        String sqlQuery = "SELECT * FROM wallets WHERE wallet_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, walletId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return makeRowIntoWallet(resultSet);
                }
            }
            
        }
        return null;
    }

    public static Wallet insertWallet(int userId, Connection connection) throws SQLException {

        String sqlQuery = "INSERT INTO wallets (user_id) VALUES (?)";
        try(PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setInt(1, userId);
            statement.executeUpdate();
        }
        return getWalletFromUserID(userId, connection);
     
    }

    public static int conditionalDebitWallet(int walletId, long amountInMinorUnits, Connection connection) throws SQLException {
        
        String sqlQuery = "UPDATE wallets SET balance_minor_units = balance_minor_units - ? "
                    + "WHERE wallet_id = ? AND status = 'ACTIVE' AND balance_minor_units >= ?";

        try(PreparedStatement statement = connection.prepareStatement(sqlQuery)) {

            statement.setLong(1, amountInMinorUnits);
            statement.setInt(2, walletId);
            statement.setLong(3, amountInMinorUnits);
            
            return statement.executeUpdate();   
           
        } 
        
    }

    public static int creditWallet(int walletId, long amountInMinorUnits, Connection connection) throws SQLException {
        String sqlQuery = "UPDATE wallets SET balance_minor_units = balance_minor_units + ? WHERE wallet_id = ? AND status = 'ACTIVE'";
        try(PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setLong(1, amountInMinorUnits);
            statement.setInt(2, walletId);
            
            return statement.executeUpdate();
            
        }
       
    }

    public static Wallet getWalletOfVerifiedUser(String emailOrPhone, Connection connection) throws SQLException {
        String sqlQuery = "SELECT w.* FROM wallets w JOIN users u ON u.user_id = w.user_id "
                + "WHERE (u.email = ? OR u.phone_number = ?) "
                + "AND u.account_status = 'ACTIVE' AND u.verification_status = 'APPROVED'";
        try (PreparedStatement statement = connection.prepareStatement(sqlQuery)) {
            statement.setString(1, emailOrPhone);
            statement.setString(2, emailOrPhone);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return makeRowIntoWallet(resultSet);
                }
            }
        }
        return null;
    }
}
    