package com.team122.digitalwallet.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.AuditLog;
import com.team122.digitalwallet.model.RefundRequest;
import com.team122.digitalwallet.repository.RefundRequestRepository;

public class RefundService {

    private final RefundRequestRepository refundRequestRepository;
    private final AuditService auditService;

    public RefundService() {
        refundRequestRepository = new RefundRequestRepository();
        auditService = new AuditService();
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
                    connection.rollback();
                    return false;
                }

                connection.commit();
                return true;

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}