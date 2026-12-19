package com.team122.digitalwallet.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

import com.team122.digitalwallet.model.Wallet;
import com.team122.digitalwallet.repository.TransactionRepository;

public class BalanceLimitService {

    public static final long MAX_TRANSFER_MINOR_UNITS = 5_000_000L;
    public static final long DAILY_LIMIT_MINOR_UNITS = 10_000_000L;

    public long parseAmountToMinorUnits(String amountText) {
        if (amountText == null || amountText.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter an amount.");
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("The amount must be a number.");
        }

        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("The amount must be greater than zero.");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("The amount can have at most 2 decimal places.");
        }

        try {
            return amount.movePointRight(2).longValueExact();
        } catch (ArithmeticException e) {
            throw new IllegalArgumentException("The amount is too large.");
        }
    }

    public String formatMinorUnits(long minorUnits) {
        return BigDecimal.valueOf(minorUnits, 2).toPlainString();
    }

    public void validateTransferAmount(long amountMinorUnits) {
        if (amountMinorUnits <= 0) {
            throw new IllegalArgumentException("The amount must be greater than zero.");
        }
        if (amountMinorUnits > MAX_TRANSFER_MINOR_UNITS) {
            throw new IllegalArgumentException("A single transfer cannot exceed "
                    + formatMinorUnits(MAX_TRANSFER_MINOR_UNITS) + " EGP.");
        }
    }

    public void validateSufficientBalance(Wallet wallet, long amountMinorUnits) {
        if (wallet.getBalanceInMinorUnits() < amountMinorUnits) {
            throw new IllegalArgumentException("Insufficient balance. Your balance is "
                    + formatMinorUnits(wallet.getBalanceInMinorUnits()) + " EGP.");
        }
    }

    public void validateDailyLimit(int walletId, long amountMinorUnits, Connection connection) throws SQLException {
        long sentToday = TransactionRepository.totalSentToday(walletId, connection);
        if (sentToday + amountMinorUnits > DAILY_LIMIT_MINOR_UNITS) {
            long remaining = Math.max(0, DAILY_LIMIT_MINOR_UNITS - sentToday);
            throw new IllegalArgumentException("This transfer exceeds your daily limit. You can still send "
                    + formatMinorUnits(remaining) + " EGP today.");
        }
    }
}
