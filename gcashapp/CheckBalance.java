// CheckBalance.java
package gcashapp;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CheckBalance {
    public double checkBalance(int userId) {
        double balance = -1;

        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT amount FROM balance WHERE user_id = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                balance = rs.getDouble("amount");
            } else {
                System.out.println("No balance record found for user.");
            }

        } catch (SQLException e) {
            System.out.println("Error checking balance: " + e.getMessage());
        }

        return balance;
    }
}