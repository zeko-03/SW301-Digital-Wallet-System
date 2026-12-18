package com.team122.digitalwallet.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.AuditLog;
import com.team122.digitalwallet.repository.AuditLogRepository;

public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public AuditService() {
        auditLogRepository = new AuditLogRepository();
    }

    // Record an action performed by a user
    public boolean recordUserAction(
            int userId,
            Integer targetUserId,
            Integer transactionId,
            Integer refundRequestId,
            String action,
            String details
    ) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return recordUserAction(
                    connection, userId, targetUserId,
                    transactionId, refundRequestId, action, details
            );
        }
    }

    // Record a user action using an existing connection
    public boolean recordUserAction(
            Connection connection,
            int userId,
            Integer targetUserId,
            Integer transactionId,
            Integer refundRequestId,
            String action,
            String details
    ) throws SQLException {

        return saveAction(
                connection, userId, null, targetUserId,
                transactionId, refundRequestId,
                action, "USER", details
        );
    }

    // Record an action performed by an admin
    public boolean recordAdminAction(
            int adminId,
            Integer targetUserId,
            Integer transactionId,
            Integer refundRequestId,
            String action,
            String details
    ) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return recordAdminAction(
                    connection, adminId, targetUserId,
                    transactionId, refundRequestId, action, details
            );
        }
    }

    // Record an admin action using an existing connection
    public boolean recordAdminAction(
            Connection connection,
            int adminId,
            Integer targetUserId,
            Integer transactionId,
            Integer refundRequestId,
            String action,
            String details
    ) throws SQLException {

        return saveAction(
                connection, null, adminId, targetUserId,
                transactionId, refundRequestId,
                action, "ADMIN", details
        );
    }

    // Record an action performed by the system
    public boolean recordSystemAction(
            Integer targetUserId,
            Integer transactionId,
            Integer refundRequestId,
            String action,
            String details
    ) throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return recordSystemAction(
                    connection, targetUserId,
                    transactionId, refundRequestId, action, details
            );
        }
    }

    // Record a system action using an existing connection
    public boolean recordSystemAction(
            Connection connection,
            Integer targetUserId,
            Integer transactionId,
            Integer refundRequestId,
            String action,
            String details
    ) throws SQLException {

        return saveAction(
                connection, null, null, targetUserId,
                transactionId, refundRequestId,
                action, "SYSTEM", details
        );
    }

    // Get audit history for a refund request
    public List<AuditLog> getRefundAuditHistory(int refundRequestId)
            throws SQLException {

        try (Connection connection = DatabaseConnection.getConnection()) {
            return auditLogRepository.findByRefundRequestId(
                    connection, refundRequestId
            );
        }
    }

    // Create and save the audit log
    private boolean saveAction(
            Connection connection,
            Integer userId,
            Integer adminId,
            Integer targetUserId,
            Integer transactionId,
            Integer refundRequestId,
            String action,
            String actorType,
            String details
    ) throws SQLException {

        AuditLog log = new AuditLog();

        log.setUserId(userId);
        log.setAdminId(adminId);
        log.setTargetUserId(targetUserId);
        log.setTransactionId(transactionId);
        log.setRefundRequestId(refundRequestId);
        log.setAction(action);
        log.setActorType(actorType);
        log.setDetails(details);

        return auditLogRepository.insert(connection, log);
    }
}