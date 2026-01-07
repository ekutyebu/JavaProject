package com.iuc.manager.service;

import com.iuc.manager.model.User;
import com.iuc.manager.util.DatabaseUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserService {

    public List<User> getUsersForRegistry(User viewer) {
        List<User> users = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT u.user_id, u.username, u.full_name, u.email, u.phone, u.department, u.faculty, u.hourly_rate, r.name as role_name "
                        +
                        "FROM users u " +
                        "JOIN roles r ON u.role_id = r.role_id ");

        boolean filterByFaculty = viewer.getRole() != User.Role.SUPER_ADMIN && !"Global".equals(viewer.getFaculty());
        if (filterByFaculty) {
            sql.append("WHERE u.faculty = ?");
        }

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql.toString())) {

            if (filterByFaculty) {
                stmt.setString(1, viewer.getFaculty());
            }

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    users.add(new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("department"),
                            rs.getString("faculty"),
                            User.Role.valueOf(rs.getString("role_name")),
                            rs.getDouble("hourly_rate")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public List<User> getAllUsers() {
        return getUsersForRegistry(new User(0, "", "", "", "", "", "Global", User.Role.SUPER_ADMIN, 0));
    }

    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE user_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
