package com.team122.digitalwallet.service;

import java.sql.Connection;
import java.sql.SQLException;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.model.Wallet;
import com.team122.digitalwallet.repository.WalletRepository;

public class TransferService {

    private final WalletService walletService;
    private final TransactionService transactionService;
    private final BalanceLimitService balanceLimitService;
    private final AuditService auditService;

    public TransferService(WalletService walletService, TransactionService transactionService,
                           BalanceLimitService balanceLimitService, AuditService auditService) {
        this.walletService = walletService;
        this.transactionService = transactionService;
        this.balanceLimitService = balanceLimitService;
        this.auditService = auditService;
    }

    public Transaction transfer(int senderUserId, String recipientEmailOrPhone, String amountText)
            throws SQLException {

        if (recipientEmailOrPhone == null || recipientEmailOrPhone.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter the recipient's email or phone number.");
        }
        String recipient = recipientEmailOrPhone.trim();
        long amount = balanceLimitService.parseAmountToMinorUnits(amountText);
        balanceLimitService.validateTransferAmount(amount);

        Transaction completedTransfer;

        try (Connection connection = DatabaseConnection.getConnection()) {

            Wallet senderWallet = WalletRepository.getWalletFromUserID(senderUserId, connection);
            if (senderWallet == null) {
                throw new IllegalStateException("You do not have a wallet yet. "
                        + "It is created after your identity is verified.");
            }
            if (!"ACTIVE".equals(senderWallet.getStatus())) {
                throw new IllegalStateException("Your wallet is " + senderWallet.getStatus() + ".");
            }

            Wallet recipientWallet = WalletRepository.getWalletOfVerifiedUser(recipient, connection);
            if (recipientWallet == null) {
                throw new IllegalArgumentException("No verified user with an active account was found for \""
                        + recipient + "\".");
            }
            if (recipientWallet.getWalletId().equals(senderWallet.getWalletId())) {
                throw new IllegalArgumentException("You cannot transfer money to yourself.");
            }
            if (!"ACTIVE".equals(recipientWallet.getStatus())) {
                throw new IllegalArgumentException("The recipient's wallet cannot receive money right now.");
            }

            balanceLimitService.validateSufficientBalance(senderWallet, amount);
            balanceLimitService.validateDailyLimit(senderWallet.getWalletId(), amount, connection);

            connection.setAutoCommit(false);
            try {
                if (!walletService.debit(senderWallet.getWalletId(), amount, connection)) {
                    throw new IllegalStateException("Insufficient balance or your wallet is not active.");
                }
                if (!walletService.credit(recipientWallet.getWalletId(), amount, connection)) {
                    throw new IllegalStateException("The recipient's wallet could not receive the money.");
                }

                completedTransfer = transactionService.createTransaction(senderWallet.getWalletId(),
                        recipientWallet.getWalletId(), null, null, amount, "TRANSFER", "COMPLETED", connection);

                boolean auditSaved = auditService.recordUserAction(connection, senderUserId,
                        recipientWallet.getUserId(), completedTransfer.getTransactionId(), null,
                        "TRANSFER_COMPLETED", "Transferred " + balanceLimitService.formatMinorUnits(amount)
                                + " EGP, reference " + completedTransfer.getReferenceNumber());
                if (!auditSaved) {
                    throw new SQLException("The audit record could not be saved.");
                }

                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }

        try {
            transactionService.checkAndFlagSuspicious(completedTransfer);
        } catch (SQLException | RuntimeException e) {
            System.err.println("Suspicious-transaction check failed: " + e.getMessage());
        }

        return completedTransfer;
    }
}
