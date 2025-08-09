// CashTransfer.java
package gcashapp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class CashTransfer {
    public boolean transfer(int fromUserId, int toUserId, double amount) {
        if (amount <= 0) {
            System.out.println("Transfer amount must be positive.");
            return false;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Check if both accounts exist
            if (!accountExists(conn, fromUserId) || !accountExists(conn, toUserId)) {
                System.out.println("One or both accounts do not exist.");
                return false;
            }

            // Check sender's balance
            double senderBalance = getBalance(conn, fromUserId);
            if (senderBalance < amount) {
                System.out.println("Insufficient funds.");
                return false;
            }

            // Deduct from sender
            updateBalance(conn, fromUserId, senderBalance - amount);

            // Add to recipient
            double recipientBalance = getBalance(conn, toUserId);
            updateBalance(conn, toUserId, recipientBalance + amount);

            // Record transaction
            String sql = "INSERT INTO transactions (amount, name, account_ID, date, transferToID, transferFromID) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setDouble(1, amount);
                ps.setString(2, "Transfer");
                ps.setInt(3, fromUserId);
                ps.setString(4, LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                ps.setInt(5, toUserId);
                ps.setInt(6, fromUserId);
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("Transfer successful.");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Transaction failed. Rolled back.");
            return false;
        }
    }

    private boolean accountExists(Connection conn, int userId) throws SQLException {
        String sql = "SELECT id FROM users WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private double getBalance(Connection conn, int userId) throws SQLException {
        String sql = "SELECT amount FROM balance WHERE user_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("amount");
                } else {
                    return 0;
                }
            }
        }
    }

    private void updateBalance(Connection conn, int userId, double newAmount) throws SQLException {
        String sql = "UPDATE balance SET amount = ? WHERE user_ID = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, newAmount);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }
}
