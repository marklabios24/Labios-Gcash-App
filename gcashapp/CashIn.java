// CashIn.java
package gcashapp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class CashIn {

    public void cashIn(int userId, double amount, String name) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            // 1. Get current balance
            double currentBalance = 0.0;
            String balanceQuery = "SELECT amount FROM balance WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(balanceQuery)) {
                pstmt.setInt(1, userId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        currentBalance = rs.getDouble("amount");
                    }
                }
            }

            // 2. Update balance
            String updateQuery = "UPDATE balance SET amount = ? WHERE user_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateQuery)) {
                pstmt.setDouble(1, currentBalance + amount);
                pstmt.setInt(2, userId);
                pstmt.executeUpdate();
            }

            // 3. Insert into transaction table
            String insertTransaction = "INSERT INTO transaction (amount, name, account_ID, date, transferToID, transferFromID) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(insertTransaction)) {
                pstmt.setDouble(1, amount);
                pstmt.setString(2, name);
                pstmt.setInt(3, userId);
                pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                pstmt.setInt(5, userId);
                pstmt.setInt(6, 0); // 0 = system or undefined
                pstmt.executeUpdate();
            }

            conn.commit();
            System.out.println("Cash in successful. Amount added: PHP " + amount);
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("Cash in failed.");
        }
    }
}
