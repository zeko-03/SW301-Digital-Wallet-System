package com.team122.digitalwallet.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.AuditLog;
import com.team122.digitalwallet.model.RefundRequest;
import com.team122.digitalwallet.model.Transaction;
import com.team122.digitalwallet.repository.RefundRequestRepository;

public class RefundService {

    private final RefundRequestRepository refundRequestRepository;
    private final AuditService auditService;
    private final TransactionService transactionService;

    public RefundService() {
        this(new AuditService());
    }

    public RefundService(AuditService auditService) {
        this.refundRequestRepository = new RefundRequestRepository();
        this.auditService = auditService;
        this.transactionService = new TransactionService(auditService);
    }

    // Submit a refund request
    public int submitRefundRequest(
            int userId,
            int transactionId,
            String reason
    ) throws SQLException {

        if (userId <= 0 || transactionId <= 0) {
            throw new IllegalArgumentException("Invalid user or transaction ID.");
        }

        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a refund reason.");
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                Transaction originalTransaction =
                        transactionService.findRefundableTransfer(
                                connection, transactionId, userId
                        );

                if (originalTransaction == null) {
                    throw new IllegalArgumentException(
                            "This transaction cannot be refunded. "
                            + "Check that it is a completed transfer owned by you."
                    );
                }

                Integer recipientUserId =
                        refundRequestRepository.findRecipientUserId(
                                connection, transactionId
                        );

                if (recipientUserId == null) {
                    throw new SQLException(
                            "Could not find the recipient of this transfer."
                    );
                }

                int requestId = refundRequestRepository.create(
                        connection,
                        userId,
                        transactionId,
                        reason.trim()
                );

                if (requestId == 0) {
                    throw new SQLException("Could not create the refund request.");
                }

                boolean auditSaved = auditService.recordUserAction(
                        connection,
                        userId,
                        recipientUserId,
                        transactionId,
                        requestId,
                        "REFUND_REQUEST_SUBMITTED",
                        reason.trim()
                );

                if (!auditSaved) {
                    throw new SQLException(
                            "Could not save the refund audit record."
                    );
                }

                connection.commit();
                return requestId;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Get all refund requests submitted by a user
    public List<RefundRequest> getUserRequests(int userId)
            throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return refundRequestRepository.findByUserId(connection, userId);
        }
    }

    // Get all pending refund requests for admin review
    public List<RefundRequest> getPendingRequests() throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return refundRequestRepository.findPendingRequests(connection);
        }
    }

    // Get all refund requests for admin review
    public List<RefundRequest> getAllRequests() throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return refundRequestRepository.findAllRequests(connection);
        }
    }

    // Get the audit history of a refund request
    public List<AuditLog> getAuditHistory(int refundRequestId)
            throws SQLException {

        return auditService.getRefundAuditHistory(refundRequestId);
    }

    // Get one refund request by its ID
    public RefundRequest getRequestById(int refundRequestId)
            throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return refundRequestRepository.findById(
                    connection, refundRequestId
            );
        }
    }

    // Approve a refund request and execute the financial refund
    public boolean approveRefundRequest(
            int refundRequestId,
            int adminId,
            String decisionNote
    ) throws SQLException {

        if (refundRequestId <= 0 || adminId <= 0) {
            throw new IllegalArgumentException("Invalid request or admin ID.");
        }

        String note = decisionNote == null || decisionNote.trim().isEmpty()
                ? null : decisionNote.trim();

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                RefundRequest request =
                        refundRequestRepository.findById(
                                connection, refundRequestId
                        );

                if (request == null ||
                        !"PENDING".equals(request.getStatus())) {

                    connection.rollback();
                    return false;
                }

                Transaction refundTransaction =
                        transactionService.executeRefund(
                                connection,
                                request.getTransactionId(),
                                request.getUserId()
                        );

                if (refundTransaction == null) {
                    connection.rollback();
                    return false;
                }

                boolean approved = refundRequestRepository.approve(
                        connection,
                        refundRequestId,
                        adminId,
                        refundTransaction.getTransactionId(),
                        note
                );

                if (!approved) {
                    connection.rollback();
                    return false;
                }

                String auditDetails =
                        "Refund approved. Refund transaction ID: "
                        + refundTransaction.getTransactionId();

                if (note != null) {
                    auditDetails += ". Note: " + note;
                }

                boolean auditSaved = auditService.recordAdminAction(
                        connection,
                        adminId,
                        request.getUserId(),
                        request.getTransactionId(),
                        refundRequestId,
                        "REFUND_REQUEST_APPROVED",
                        auditDetails
                );

                if (!auditSaved) {
                    throw new SQLException(
                            "Could not save the refund approval audit record."
                    );
                }

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    // Reject a pending refund request
    public boolean rejectRefundRequest(
            int refundRequestId,
            int adminId,
            String decisionNote
    ) throws SQLException {

        if (decisionNote == null || decisionNote.trim().isEmpty()) {
            return false;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                RefundRequest request =
                        refundRequestRepository.findById(
                                connection, refundRequestId
                        );

                if (request == null ||
                        !"PENDING".equals(request.getStatus())) {

                    connection.rollback();
                    return false;
                }

                boolean rejected = refundRequestRepository.reject(
                        connection,
                        refundRequestId,
                        adminId,
                        decisionNote.trim()
                );

                if (!rejected) {
                    connection.rollback();
                    return false;
                }

                boolean auditSaved = auditService.recordAdminAction(
                        connection,
                        adminId,
                        request.getUserId(),
                        request.getTransactionId(),
                        refundRequestId,
                        "REFUND_REQUEST_REJECTED",
                        decisionNote.trim()
                );

                if (!auditSaved) {
                    throw new SQLException(
                            "Could not save the refund rejection audit record."
                    );
                }

                connection.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}