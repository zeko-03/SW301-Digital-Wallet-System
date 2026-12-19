package com.team122.digitalwallet.service;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.BankAccount;
import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.model.Wallet;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class WithdrawalService {
    private final PaymentMethodService paymentMethodService;
    private final MockBankService mockBankService;
    private final WalletService walletService;
    private final TransactionService transactionService;
    public WithdrawalService(PaymentMethodService paymentMethodService,
                             MockBankService mockBankService,
                             WalletService walletService,
                             TransactionService transactionService) {
        this.paymentMethodService = paymentMethodService;
        this.mockBankService = mockBankService;
        this.walletService = walletService;
        this.transactionService = transactionService;
    }
    public Transaction withdrawToBankAccount(int bankAccountId, BigDecimal amount)
            throws SQLException {
        long minorUnits = PaymentMethodService.toMinorUnits(amount);
        BankAccount account = paymentMethodService.requireUsableBankAccount(bankAccountId);
        Wallet wallet = walletService.getWalletByUserId(
                paymentMethodService.requireCurrentUserId());
        if (wallet == null || !"ACTIVE".equals(wallet.getStatus())) {
            throw new IllegalStateException("You do not have an active wallet.");
        }
        MockBankService.Result bankResult =
                mockBankService.processWithdrawal(account.getPaymentToken(), minorUnits);
        if (!bankResult.isSuccess()) {
            throw new IllegalStateException(bankResult.getMessage());
        }
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!walletService.debit(wallet.getWalletId(), minorUnits, connection)) {
                    throw new IllegalArgumentException("Insufficient wallet balance.");
                }
                Transaction transaction = transactionService.createTransaction(
                        wallet.getWalletId(), null, bankAccountId, null,
                        minorUnits, "WITHDRAWAL", "COMPLETED", connection);

                connection.commit();
                return transaction;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}