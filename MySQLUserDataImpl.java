package com.foodorder.common.data;

import com.foodorder.common.models.User;
import com.foodorder.utils.DBConnection;
import java.sql.*;

public class MySQLUserDataImpl implements UserData {

    @Override
    public boolean registerUser(User user) {
        if (user == null) throw new IllegalArgumentException("User cannot be null.");
        String sql = "INSERT INTO users (name, email, phone, password_hash) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPhone());
            ps.setString(4, user.getPasswordHash());
            int rows = ps.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            System.err.println("Error in registerUser: " + e.getMessage());
            return false;
        }
    }

    // NOTE: For best practice, do NOT pass hash from UI, instead fetch user by phone and verify hash in service.
    @Override
    public User loginUser(String phone, String passwordHash) {
        String sql = "SELECT * FROM users WHERE phone = ? AND password_hash = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, phone);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return getUserFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in loginUser: " + e.getMessage());
        }
        return null;
    }

    @Override
    public User getUserById(int userId) {
        if (userId <= 0) return null;
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return getUserFromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in getUserById: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean isEmailOrPhoneTaken(String email, String phone) {
        String sql = "SELECT user_id FROM users WHERE email = ? OR phone = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            ps.setString(2, phone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("Error in isEmailOrPhoneTaken: " + e.getMessage());
            // For safety, if error, treat as blocked
            return true;
        }
    }

    private User getUserFromResultSet(ResultSet rs) throws SQLException {
        return new User(
            rs.getInt("user_id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("password_hash"),
            rs.getTimestamp("created_at")
        );
    }
    @Override
    public User getUserByPhone(String phone) {
        String sql = "SELECT * FROM users WHERE phone = ?";
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, phone);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("password_hash"),
                        rs.getTimestamp("created_at")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error in getUserByPhone: " + e.getMessage());
        }
        return null;
    }
    
    

}
