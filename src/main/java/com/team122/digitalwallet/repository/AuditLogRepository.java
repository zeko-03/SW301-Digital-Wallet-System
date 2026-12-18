package com.team122.digitalwallet.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import com.team122.digitalwallet.model.AuditLog;

public class AuditLogRepository {

    public boolean insert(Connection connection, AuditLog log)
            throws SQLException {

        String sql = """
                INSERT INTO audit_logs
                (user_id, admin_id, target_user_id, transaction_id,
                 refund_request_id, action, actor_type, details)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            setNullableInt(statement, 1, log.getUserId());
            setNullableInt(statement, 2, log.getAdminId());
            setNullableInt(statement, 3, log.getTargetUserId());
            setNullableInt(statement, 4, log.getTransactionId());
            setNullableInt(statement, 5, log.getRefundRequestId());

            statement.setString(6, log.getAction());
            statement.setString(7, log.getActorType());
            statement.setString(8, log.getDetails());

            return statement.executeUpdate() == 1;
        }
    }

    public List<AuditLog> findByRefundRequestId(
            Connection connection, int refundRequestId) throws SQLException {

        String sql = """
                SELECT *
                FROM audit_logs
                WHERE refund_request_id = ?
                ORDER BY created_at ASC
                """;

        List<AuditLog> logs = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, refundRequestId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    logs.add(mapAuditLog(result));
                }
            }
        }

        return logs;
    }

    private void setNullableInt(PreparedStatement statement,
                                int index, Integer value) throws SQLException {

        if (value == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setInt(index, value);
        }
    }

    private AuditLog mapAuditLog(ResultSet result) throws SQLException {

        AuditLog log = new AuditLog();

        log.setLogId(result.getInt("log_id"));

        int userId = result.getInt("user_id");
        log.setUserId(result.wasNull() ? null : userId);

        int adminId = result.getInt("admin_id");
        log.setAdminId(result.wasNull() ? null : adminId);

        int targetUserId = result.getInt("target_user_id");
        log.setTargetUserId(result.wasNull() ? null : targetUserId);

        int transactionId = result.getInt("transaction_id");
        log.setTransactionId(result.wasNull() ? null : transactionId);

        int refundRequestId = result.getInt("refund_request_id");
        log.setRefundRequestId(result.wasNull() ? null : refundRequestId);

        log.setAction(result.getString("action"));
        log.setActorType(result.getString("actor_type"));
        log.setDetails(result.getString("details"));
        log.setCreatedAt(result.getString("created_at"));

        return log;
    }
}