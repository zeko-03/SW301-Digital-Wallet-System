package com.team122.digitalwallet.service;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.BankAccount;
import com.team122.digitalwallet.model.Card;
import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.model.Wallet;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;

public class TopUpService {
    private final PaymentMethodService paymentMethodService;
    private final MockBankService mockBankService;
    private final WalletService walletService;
    private final TransactionService transactionService;
    public TopUpService(PaymentMethodService paymentMethodService,
                        MockBankService mockBankService,
                        WalletService walletService,
                        TransactionService transactionService) {
        this.paymentMethodService = paymentMethodService;
        this.mockBankService = mockBankService;
        this.walletService = walletService;
        this.transactionService = transactionService;
    }
    public Transaction topUpFromBankAccount(int bankAccountId, BigDecimal amount)
            throws SQLException {
        long minorUnits = PaymentMethodService.toMinorUnits(amount);
        BankAccount account = paymentMethodService.requireUsableBankAccount(bankAccountId);
        return topUp(account.getPaymentToken(), bankAccountId, null, minorUnits);
    }
    public Transaction topUpFromCard(int cardId, BigDecimal amount)
            throws SQLException {
        long minorUnits = PaymentMethodService.toMinorUnits(amount);
        Card card = paymentMethodService.requireUsableCard(cardId);

        return topUp(card.getPaymentToken(), null, cardId, minorUnits);
    }
    private Transaction topUp(String paymentToken, Integer bankAccountId,
                              Integer cardId, long minorUnits)
            throws SQLException {
        Wallet wallet = walletService.getWalletByUserId(
                paymentMethodService.requireCurrentUserId());
        if (wallet == null || !"ACTIVE".equals(wallet.getStatus())) {
            throw new IllegalStateException("You do not have an active wallet.");
        }
        MockBankService.Result bankResult =
                mockBankService.processTopUp(paymentToken, minorUnits);
        if (!bankResult.isSuccess()) {
            throw new IllegalStateException(bankResult.getMessage());
        }
        try (Connection connection = DatabaseConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!walletService.credit(wallet.getWalletId(), minorUnits, connection)) {
                    throw new IllegalStateException("The wallet could not be credited.");
                }
                Transaction transaction = transactionService.createTransaction(
                        null, wallet.getWalletId(), bankAccountId, cardId,
                        minorUnits, "TOP_UP", "COMPLETED", connection);
                connection.commit();
                return transaction;
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}