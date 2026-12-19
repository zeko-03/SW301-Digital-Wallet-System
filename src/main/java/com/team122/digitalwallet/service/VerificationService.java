package com.team122.digitalwallet.service;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.IdentityVerification;
import com.team122.digitalwallet.repository.IdentityVerificationRepository;
import com.team122.digitalwallet.repository.UserRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class VerificationService {

    private final IdentityVerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final WalletService walletService;

    public VerificationService() {
        this.verificationRepository = new IdentityVerificationRepository();
        this.userRepository = new UserRepository();
        this.walletService = new WalletService();
    }

    public int submitVerification(
            int userId,
            String documentType,
            String documentReference) {

        if (documentType == null || documentType.isBlank()
                || documentReference == null || documentReference.isBlank()) {
            return -1;
        }

        IdentityVerification verification = new IdentityVerification();
        verification.setUserId(userId);
        verification.setDocumentType(documentType);
        verification.setDocumentReference(documentReference);

        return verificationRepository.createVerification(verification);
    }

    public List<IdentityVerification> getUserVerifications(int userId) {
        return verificationRepository.findByUserId(userId);
    }

    public List<IdentityVerification> getPendingVerifications() {
        return verificationRepository.findByStatus("PENDING");
    }

    public IdentityVerification getVerification(int verificationId) {
        return verificationRepository.findById(verificationId);
    }

    public boolean approveVerification(int verificationId, int adminId) {
        IdentityVerification verification =
                verificationRepository.findById(verificationId);

        if (verification == null || !"PENDING".equals(verification.getStatus())) {
            return false;
        }

        boolean reviewed = verificationRepository.reviewVerification(
                verificationId, adminId, "APPROVED", null
        );

        if (!reviewed) {
            return false;
        }

        try {
            boolean verificationUpdated =
                    userRepository.updateVerificationStatus(
                            verification.getUserId(), "APPROVED"
                    );

            boolean accountUpdated =
                    userRepository.updateAccountStatus(
                            verification.getUserId(), "ACTIVE"
                    );

            if (!verificationUpdated || !accountUpdated) {
                return false;
            }

            try (Connection connection = DatabaseConnection.getConnection()) {
                connection.setAutoCommit(false);

                if (walletService.getWalletByUserId(verification.getUserId()) == null) {
                    walletService.createWallet(verification.getUserId(), connection);
                }

                connection.commit();
            }

            return true;

        } catch (SQLException | RuntimeException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean rejectVerification(
            int verificationId,
            int adminId,
            String reason) {

        if (reason == null || reason.isBlank()) {
            return false;
        }

        IdentityVerification verification =
                verificationRepository.findById(verificationId);

        if (verification == null || !"PENDING".equals(verification.getStatus())) {
            return false;
        }

        boolean reviewed = verificationRepository.reviewVerification(
                verificationId, adminId, "REJECTED", reason
        );

        if (!reviewed) {
            return false;
        }

        try {
            return userRepository.updateVerificationStatus(
                    verification.getUserId(), "REJECTED"
            );
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
