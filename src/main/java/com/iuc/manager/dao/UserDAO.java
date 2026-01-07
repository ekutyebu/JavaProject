package com.iuc.manager.dao;

import com.iuc.manager.model.User;
import com.iuc.manager.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserDAO {

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT u.user_id, u.username, u.full_name, u.email, u.phone, u.department, u.faculty, u.hourly_rate, r.name as role_name " +
                     "FROM users u " +
                     "JOIN roles r ON u.role_id = r.role_id " +
                     "WHERE u.username = ?";

        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("department"),
                            rs.getString("faculty"),
                            User.Role.valueOf(rs.getString("role_name")),
                            rs.getDouble("hourly_rate")
                    );
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    public boolean validatePassword(String username, String password) {
        // In a real app, retrieve the hash and verify using BCrypt.
        // For this prototype, we check exact match (per schema notes for speed).
        String sql = "SELECT password_hash FROM users WHERE username = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    return storedHash.equals(password); 
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
