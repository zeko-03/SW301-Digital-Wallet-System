package com.team122.digitalwallet.service;

import java.sql.Connection;
import java.sql.SQLException;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.Wallet;
import com.team122.digitalwallet.repository.WalletRepository;

public class WalletService {

    public Wallet createWallet(int userId, Connection connection) throws SQLException {
        if (WalletRepository.getWalletFromUserID(userId, connection) != null) {
            throw new IllegalStateException("This user already has a wallet.");
        }
        return WalletRepository.insertWallet(userId, connection);
    }

    public Wallet getWalletByUserId(int userId) throws SQLException {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return WalletRepository.getWalletFromUserID(userId, connection);
        }
    }

    public Wallet getWalletById(int walletId, Connection connection) throws SQLException {
        return WalletRepository.getWalletFromWalletID(walletId, connection);
    }

    public long getBalance(int userId) throws SQLException {
        Wallet wallet = getWalletByUserId(userId);
        if (wallet == null) {
            throw new IllegalStateException("You do not have a wallet yet. "
                    + "It is created after your identity is verified.");
        }
        return wallet.getBalanceInMinorUnits();
    }

    public boolean debit(int walletId, long amountMinorUnits, Connection connection) throws SQLException {
        if (amountMinorUnits <= 0) {
            throw new IllegalArgumentException("The amount must be greater than zero.");
        }
        return WalletRepository.conditionalDebitWallet(walletId, amountMinorUnits, connection) == 1;
    }

    public boolean credit(int walletId, long amountMinorUnits, Connection connection) throws SQLException {
        if (amountMinorUnits <= 0) {
            throw new IllegalArgumentException("The amount must be greater than zero.");
        }
        return WalletRepository.creditWallet(walletId, amountMinorUnits, connection) == 1;
    }
}
