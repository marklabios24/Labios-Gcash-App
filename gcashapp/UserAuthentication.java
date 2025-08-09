package model;

import java.sql.*;
import java.util.regex.Pattern;
import java.util.Scanner;

public class UserAuthentication {
    private Connection conn;
    private int loggedInUserId = -1;

    public UserAuthentication(Connection conn) {
        this.conn = conn;
    }

    // 4. Register method
    public boolean register(String name, String email, String number, String pin) {
        if (!validateName(name) || !validateEmail(email) || !validateNumber(number) || !validatePin(pin)) {
            return false;
        }

        try {
            String sql = "INSERT INTO users (name, email, number, pin) VALUES (?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, number);
            pstmt.setString(4, pin);
            pstmt.executeUpdate();
            System.out.println("User registered successfully.");
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("Error: Email already exists.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 5. Validations
    private boolean validateName(String name) {
        return name != null && !name.trim().isEmpty();
    }

    private boolean validateEmail(String email) {
        String emailRegex = "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$";
        return Pattern.matches(emailRegex, email);
    }

    private boolean validateNumber(String number) {
        return number != null && number.matches("\\d{11}");
    }

    private boolean validatePin(String pin) {
        return pin != null && pin.matches("\\d{4}");
    }

    // 6. Login method
    public int login(String email, String pin) {
        try {
            String sql = "SELECT id FROM users WHERE email = ? AND pin = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);
            pstmt.setString(2, pin);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                loggedInUserId = rs.getInt("id");
                System.out.println("Login successful. Welcome!");
                return loggedInUserId;
            } else {
                System.out.println("Login failed: Incorrect email or PIN.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // 7. Login error handling scenarios are handled above

    // 8. Change PIN
    public boolean changePin(int userId, String oldPin, String newPin) {
        if (!validatePin(newPin)) {
            System.out.println("Invalid new PIN format.");
            return false;
        }

        try {
            String sql = "UPDATE users SET pin = ? WHERE id = ? AND pin = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, newPin);
            pstmt.setInt(2, userId);
            pstmt.setString(3, oldPin);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                System.out.println("PIN changed successfully.");
                return true;
            } else {
                System.out.println("Incorrect old PIN.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // 9. Logout method
    public void logout() {
        if (loggedInUserId != -1) {
            System.out.println("User with ID " + loggedInUserId + " logged out.");
            loggedInUserId = -1;
        } else {
            System.out.println("No user currently logged in.");
        }
    }
}
