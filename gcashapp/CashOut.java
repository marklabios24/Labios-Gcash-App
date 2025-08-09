// CashOut.java
package gcashapp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class CashOut {

    public boolean cashOut(int userId, double amount) {
        if (amount <= 0) {
            System.out.println("Invalid cash out amount.");
            return false;
        }

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            // Get current balance
            double currentBalance = 0;
            String getBalanceQuery = "SELECT amount FROM balance WHERE user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(getBalanceQuery)) {
                ps.setInt(1, userId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    currentBalance = rs.getDouble("amount");
                } else {
                    System.out.println("User balance not found.");
                    return false;
                }
            }

            if (currentBalance < amount) {
                System.out.println("Insufficient funds to cash out.");
                return false;
            }

            // Deduct the amount
            String updateBalanceQuery = "UPDATE balance SET amount = amount - ? WHERE user_id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updateBalanceQuery)) {
                ps.setDouble(1, amount);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }

            // Log the transaction
            String insertTransaction = "INSERT INTO transaction (amount, name, account_id, date, transferToID, transferFromID) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertTransaction)) {
                ps.setDouble(1, amount);
                ps.setString(2, "Cash Out");
                ps.setInt(3, userId);
                ps.setTimestamp(4, new Timestamp(System.currentTimeMillis()));
                ps.setNull(5, java.sql.Types.INTEGER);  // No recipient
                ps.setInt(6, userId);  // Origin is user
                ps.executeUpdate();
            }

            conn.commit();
            System.out.println("Cash out successful. Amount: " + amount);
            return true;

        } catch (SQLException e) {
            System.out.println("Cash out failed: " + e.getMessage());
            return false;
        }
    }
}
