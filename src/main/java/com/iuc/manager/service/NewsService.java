package com.iuc.manager.service;

import com.iuc.manager.model.News;
import com.iuc.manager.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NewsService {
    public List<News> getAllNews() {
        List<News> newsList = new ArrayList<>();
        String sql = "SELECT n.news_id, n.title, n.content, n.published_date, u.full_name as author_name " +
                "FROM news n " +
                "LEFT JOIN users u ON n.author_id = u.user_id " +
                "ORDER BY n.published_date DESC";

        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("published_date");
                newsList.add(new News(
                        rs.getInt("news_id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        ts != null ? ts.toLocalDateTime() : java.time.LocalDateTime.now(),
                        rs.getString("author_name") != null ? rs.getString("author_name") : "Institutional Admin"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return newsList;
    }

    public boolean addNews(String title, String content, int authorId) {
        String sql = "INSERT INTO news (title, content, author_id) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, title);
            stmt.setString(2, content);
            stmt.setInt(3, authorId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}
