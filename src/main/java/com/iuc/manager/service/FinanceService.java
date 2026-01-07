package com.iuc.manager.service;

import com.iuc.manager.util.DatabaseUtil;
import com.iuc.manager.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public class FinanceService {

    public double calculateWeeklyEarnings(User user) {
        // Calculate hours worked in the last 7 days from DB
        // For simplicity, we fetch all completed logs and sum duration

        String sql = "SELECT SUM(TIMESTAMPDIFF(SECOND, check_in_time, COALESCE(check_out_time, NOW()))) as total_seconds "
                +
                "FROM biometric_logs " +
                "WHERE user_id = ? AND check_in_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, user.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long seconds = rs.getLong("total_seconds");
                    double hours = seconds / 3600.0;
                    // Cap daily hours to 8 (simplified for weekly sum)
                    // In a production app, we would cap per-log or per-day.
                    return hours * 4000.0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    public Map<String, Double> getDailyEarningsForWeek(User user) {
        Map<String, Double> dailyEarnings = new java.util.LinkedHashMap<>();
        String sql = "SELECT DATE(check_in_time) as log_date, " +
                "SUM(TIMESTAMPDIFF(SECOND, check_in_time, COALESCE(check_out_time, NOW()))) as seconds " +
                "FROM biometric_logs " +
                "WHERE user_id = ? AND check_in_time >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
                "GROUP BY DATE(check_in_time) ORDER BY log_date ASC";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, user.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String date = rs.getString("log_date");
                    double hours = rs.getLong("seconds") / 3600.0;
                    if (hours > 8.0)
                        hours = 8.0; // Enforce 8hr limit
                    dailyEarnings.put(date, hours * 4000.0);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return dailyEarnings;
    }
}
