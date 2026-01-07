package com.iuc.manager.dao;

import com.iuc.manager.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;

public class AttendanceDAO {

    public void logCheckIn(int userId) {
        String sql = "INSERT INTO biometric_logs (user_id, check_in_time, on_campus) VALUES (?, ?, TRUE)";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void logCheckOut(int userId) {
        // Find the latest open session
        String findSql = "SELECT log_id FROM biometric_logs WHERE user_id = ? AND check_out_time IS NULL ORDER BY check_in_time DESC LIMIT 1";
        String updateSql = "UPDATE biometric_logs SET check_out_time = ?, on_campus = FALSE WHERE log_id = ?";

        try (Connection conn = DatabaseUtil.getConnection()) {

            int logId = -1;
            try (PreparedStatement findStmt = conn.prepareStatement(findSql)) {
                findStmt.setInt(1, userId);
                try (ResultSet rs = findStmt.executeQuery()) {
                    if (rs.next()) {
                        logId = rs.getInt("log_id");
                    }
                }
            }

            if (logId != -1) {
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                    updateStmt.setInt(2, logId);
                    updateStmt.executeUpdate();
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public boolean isOnCampus(int userId) {
        String sql = "SELECT on_campus FROM biometric_logs WHERE user_id = ? ORDER BY check_in_time DESC LIMIT 1";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("on_campus");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
