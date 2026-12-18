package com.team122.digitalwallet.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.team122.digitalwallet.model.RefundRequest;

public class RefundRequestRepository {

    public int create(Connection connection, int userId,
                      int transactionId, String reason) throws SQLException {

        String sql = """
                INSERT INTO refund_requests
                (user_id, transaction_id, reason, status)
                VALUES (?, ?, ?, 'PENDING')
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            statement.setInt(2, transactionId);
            statement.setString(3, reason);

            if (statement.executeUpdate() != 1) {
                return 0;
            }
        }

        String idSql = "SELECT last_insert_rowid()";

        try (PreparedStatement statement = connection.prepareStatement(idSql);
             ResultSet result = statement.executeQuery()) {

            if (result.next()) {
                return result.getInt(1);
            }
        }

        return 0;
    }

    public RefundRequest findById(Connection connection,
                                  int refundRequestId) throws SQLException {

        String sql = """
                SELECT *
                FROM refund_requests
                WHERE refund_request_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, refundRequestId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return mapRefundRequest(result);
                }
            }
        }

        return null;
    }

    public List<RefundRequest> findByUserId(Connection connection,
                                            int userId) throws SQLException {

        String sql = """
                SELECT *
                FROM refund_requests
                WHERE user_id = ?
                ORDER BY created_at DESC
                """;

        List<RefundRequest> requests = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    requests.add(mapRefundRequest(result));
                }
            }
        }

        return requests;
    }

    public List<RefundRequest> findAllRequests(Connection connection)
            throws SQLException {

        String sql = """
                SELECT *
                FROM refund_requests
                ORDER BY created_at DESC
                """;

        List<RefundRequest> requests = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
            ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                requests.add(mapRefundRequest(result));
            }
        }

        return requests;
    }

    public List<RefundRequest> findPendingRequests(Connection connection)
            throws SQLException {

        String sql = """
                SELECT *
                FROM refund_requests
                WHERE status = 'PENDING'
                ORDER BY created_at ASC
                """;

        List<RefundRequest> requests = new ArrayList<>();

        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                requests.add(mapRefundRequest(result));
            }
        }

        return requests;
    }

    public boolean approve(Connection connection, int refundRequestId,
                           int adminId, int refundTransactionId,
                           String decisionNote) throws SQLException {

        String sql = """
                UPDATE refund_requests
                SET status = 'APPROVED',
                    reviewed_by_admin_id = ?,
                    refund_transaction_id = ?,
                    decision_at = CURRENT_TIMESTAMP,
                    decision_note = ?
                WHERE refund_request_id = ?
                  AND status = 'PENDING'
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, adminId);
            statement.setInt(2, refundTransactionId);
            statement.setString(3, decisionNote);
            statement.setInt(4, refundRequestId);

            return statement.executeUpdate() == 1;
        }
    }

    public boolean reject(Connection connection, int refundRequestId,
                          int adminId, String decisionNote) throws SQLException {

        String sql = """
                UPDATE refund_requests
                SET status = 'REJECTED',
                    reviewed_by_admin_id = ?,
                    decision_at = CURRENT_TIMESTAMP,
                    decision_note = ?
                WHERE refund_request_id = ?
                  AND status = 'PENDING'
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, adminId);
            statement.setString(2, decisionNote);
            statement.setInt(3, refundRequestId);

            return statement.executeUpdate() == 1;
        }
    }

    public Integer findRecipientUserId(Connection connection,
                                    int transactionId) throws SQLException {

        String sql = """
                SELECT w.user_id
                FROM transactions t
                JOIN wallets w
                ON w.wallet_id = t.destination_wallet_id
                WHERE t.transaction_id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, transactionId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return result.getInt("user_id");
                }
            }
        }

        return null;
    }

    private RefundRequest mapRefundRequest(ResultSet result)
            throws SQLException {

        RefundRequest request = new RefundRequest();

        request.setRefundRequestId(result.getInt("refund_request_id"));
        request.setUserId(result.getInt("user_id"));
        request.setTransactionId(result.getInt("transaction_id"));

        int refundTransactionId = result.getInt("refund_transaction_id");
        request.setRefundTransactionId(
                result.wasNull() ? null : refundTransactionId
        );

        int adminId = result.getInt("reviewed_by_admin_id");
        request.setReviewedByAdminId(
                result.wasNull() ? null : adminId
        );

        request.setReason(result.getString("reason"));
        request.setStatus(result.getString("status"));
        request.setCreatedAt(result.getString("created_at"));
        request.setDecisionAt(result.getString("decision_at"));
        request.setDecisionNote(result.getString("decision_note"));

        return request;
    }
}