package com.team122.digitalwallet.repository;

import com.team122.digitalwallet.database.DatabaseConnection;
import com.team122.digitalwallet.model.Card;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CardRepository {
    private static final String COLUMNS =
            "card_id, user_id, card_type, card_number_masked, expiry_date, "
            + "payment_token, status";
    public int insert(int userId, String cardType, String cardNumberMasked,
                      String expiryDate, String paymentToken)
            throws SQLException {
        String sql = "INSERT INTO cards "
                + "(user_id, card_type, card_number_masked, expiry_date, "
                + "payment_token, status) VALUES (?, ?, ?, ?, ?, 'ACTIVE')";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, userId);
            statement.setString(2, cardType);
            statement.setString(3, cardNumberMasked);
            statement.setString(4, expiryDate);
            statement.setString(5, paymentToken);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }
    public Card findById(int cardId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM cards WHERE card_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, cardId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }
    public List<Card> findByUserId(int userId) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM cards WHERE user_id = ? ORDER BY card_id";
        List<Card> result = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    result.add(map(rs));
                }
            }
        }
        return result;
    }
    public boolean updateStatus(int cardId, int userId, String status)
            throws SQLException {
        String sql = "UPDATE cards SET status = ? "
                + "WHERE card_id = ? AND user_id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status);
            statement.setInt(2, cardId);
            statement.setInt(3, userId);
            return statement.executeUpdate() == 1;
        }
    }
    private Card map(ResultSet rs) throws SQLException {
        return new Card(
                rs.getInt("card_id"),
                rs.getInt("user_id"),
                rs.getString("card_type"),
                rs.getString("card_number_masked"),
                rs.getString("expiry_date"),
                rs.getString("payment_token"),
                rs.getString("status"));
    }
}