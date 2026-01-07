package com.iuc.manager.service;

import com.iuc.manager.util.DatabaseUtil;
import com.iuc.manager.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import com.iuc.manager.model.Assignment;
import com.iuc.manager.model.Submission;
import java.util.List;

public class AcademicService {

    public List<String> getTimetable(User user) {
        List<String> schedule = new ArrayList<>();
        // Simple query to get course schedule for the user
        // This is a simplified version. In real app, we'd join student_enrollments or
        // course_assignments.
        String sql = "";

        if (user.getRole() == User.Role.STUDENT) {
            sql = "SELECT c.course_name, t.day_of_week, t.start_time, t.end_time, t.room " +
                    "FROM timetables t " +
                    "JOIN courses c ON t.course_id = c.course_id " +
                    "JOIN student_enrollments se ON c.course_id = se.course_id " +
                    "WHERE se.student_id = ? " +
                    "ORDER BY t.day_of_week, t.start_time";
        } else {
            sql = "SELECT c.course_name, t.day_of_week, t.start_time, t.end_time, t.room " +
                    "FROM timetables t " +
                    "JOIN courses c ON t.course_id = c.course_id " +
                    "JOIN course_assignments ca ON c.course_id = ca.course_id " +
                    "WHERE ca.lecturer_id = ? " +
                    "ORDER BY t.day_of_week, t.start_time";
        }

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, user.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String entry = String.format("%s: %s (%s - %s) in %s",
                            rs.getString("day_of_week"),
                            rs.getString("course_name"),
                            rs.getTime("start_time"),
                            rs.getTime("end_time"),
                            rs.getString("room"));
                    schedule.add(entry);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            schedule.add("Error loading timetable.");
        }

        if (schedule.isEmpty()) {
            schedule.add("No classes scheduled.");
        }
        return schedule;
    }

    public List<String> getUpcomingExams(User user) {
        List<String> exams = new ArrayList<>();
        if (user.getRole() == User.Role.STUDENT) {
            String sql = "SELECT c.course_name, a.title, a.due_date " +
                    "FROM assignments a " +
                    "JOIN courses c ON a.course_id = c.course_id " +
                    "JOIN student_enrollments se ON c.course_id = se.course_id " +
                    "WHERE se.student_id = ? AND a.assignment_type = 'EXAM' AND a.due_date > NOW() " +
                    "ORDER BY a.due_date ASC";

            try (Connection conn = DatabaseUtil.getConnection();
                    PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, user.getId());
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        exams.add(String.format("%s: %s (Scheduled: %s)",
                                rs.getString("course_name"),
                                rs.getString("title"),
                                rs.getTimestamp("due_date")));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (exams.isEmpty()) {
            exams.add("No upcoming exams found.");
        }
        return exams;
    }

    public List<String> getPendingAssignments(User user) {
        List<String> tasks = new ArrayList<>();
        // Similar logic for students
        if (user.getRole() == User.Role.STUDENT) {
            String sql = "SELECT c.course_name, a.title, a.due_date " +
                    "FROM assignments a " +
                    "JOIN courses c ON a.course_id = c.course_id " +
                    "JOIN student_enrollments se ON c.course_id = se.course_id " +
                    "WHERE se.student_id = ? AND a.due_date > NOW()";

            try (Connection conn = DatabaseUtil.getConnection();
                    PreparedStatement stmt = conn.prepareStatement(sql)) {

                stmt.setInt(1, user.getId());
                try (ResultSet rs = stmt.executeQuery()) {
                    while (rs.next()) {
                        tasks.add(String.format("[%s] %s (Due: %s)",
                                rs.getString("course_name"),
                                rs.getString("title"),
                                rs.getTimestamp("due_date")));
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        if (tasks.isEmpty()) {
            tasks.add("No pending assignments.");
        }
        return tasks;
    }

    public List<com.iuc.manager.model.ExamResult> getExamResults(User student) {
        List<com.iuc.manager.model.ExamResult> results = new ArrayList<>();
        String sql = "SELECT a.title, er.score FROM exam_results er " +
                "JOIN assignments a ON er.assignment_id = a.assignment_id " +
                "WHERE er.student_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(new com.iuc.manager.model.ExamResult(rs.getString("title"), rs.getDouble("score")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return results;
    }

    public List<com.iuc.manager.model.Course> getAllCourses(User viewer) {
        List<com.iuc.manager.model.Course> courses = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM courses ");

        // In a real system, courses might be linked to faculties or departments.
        // For now, we'll simulate this by filtering if the viewer is a Faculty Admin.
        // If the viewer has a faculty assigned (except 'Global'), we might want to
        // filter courses.
        // Since the current schema doesn't have a faculty_id for courses, we'll return
        // all for now
        // but prepare the method signature for filtering.

        try (Connection conn = DatabaseUtil.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql.toString())) {
            while (rs.next()) {
                courses.add(new com.iuc.manager.model.Course(
                        rs.getInt("course_id"),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        rs.getString("description")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    public List<User> getStudentsByLecturer(User lecturer) {
        List<User> students = new ArrayList<>();
        String sql = "SELECT DISTINCT u.user_id, u.username, u.full_name, u.email, u.phone, u.department, u.faculty, u.hourly_rate, r.name as role_name "
                +
                "FROM users u " +
                "JOIN student_enrollments se ON u.user_id = se.student_id " +
                "JOIN course_assignments ca ON se.course_id = ca.course_id " +
                "JOIN roles r ON u.role_id = r.role_id " +
                "WHERE ca.lecturer_id = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lecturer.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    students.add(new User(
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
        return students;
    }

    public List<com.iuc.manager.model.Course> getCoursesByLecturer(User lecturer) {
        List<com.iuc.manager.model.Course> courses = new ArrayList<>();
        String sql = "SELECT c.course_id, c.course_code, c.course_name, c.description " +
                "FROM courses c " +
                "JOIN course_assignments ca ON c.course_id = ca.course_id " +
                "WHERE ca.lecturer_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lecturer.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(new com.iuc.manager.model.Course(
                            rs.getInt("course_id"),
                            rs.getString("course_code"),
                            rs.getString("course_name"),
                            rs.getString("description")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    public List<com.iuc.manager.model.Course> getCoursesByStudent(User student) {
        List<com.iuc.manager.model.Course> courses = new ArrayList<>();
        String sql = "SELECT c.course_id, c.course_code, c.course_name, c.description " +
                "FROM courses c " +
                "JOIN student_enrollments se ON c.course_id = se.course_id " +
                "WHERE se.student_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(new com.iuc.manager.model.Course(
                            rs.getInt("course_id"),
                            rs.getString("course_code"),
                            rs.getString("course_name"),
                            rs.getString("description")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    public List<String> getLecturersForCourse(int courseId) {
        List<String> names = new ArrayList<>();
        String sql = "SELECT u.full_name FROM users u JOIN course_assignments ca ON u.user_id = ca.lecturer_id WHERE ca.course_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    names.add(rs.getString("full_name"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return names;
    }

    public boolean addCourse(String code, String name, String desc) {
        String sql = "INSERT INTO courses (course_code, course_name, description) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, code);
            stmt.setString(2, name);
            stmt.setString(3, desc);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<com.iuc.manager.model.Course> getCompletedCourses(User student) {
        List<com.iuc.manager.model.Course> courses = new ArrayList<>();
        String sql = "SELECT DISTINCT c.course_id, c.course_code, c.course_name, c.description " +
                "FROM courses c " +
                "JOIN exam_results er ON c.course_id = (SELECT course_id FROM assignments WHERE assignment_id = er.assignment_id) "
                +
                "WHERE er.student_id = ? AND er.score >= 50";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, student.getId());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(new com.iuc.manager.model.Course(
                            rs.getInt("course_id"),
                            rs.getString("course_code"),
                            rs.getString("course_name"),
                            rs.getString("description")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses;
    }

    public List<com.iuc.manager.model.Course> getAllCourses() {
        return getAllCourses(null);
    }

    public String getCoursesTaughtByLecturer(int lecturerId) {
        List<String> courses = new ArrayList<>();
        String sql = "SELECT course_code FROM courses c " +
                "JOIN course_assignments ca ON c.course_id = ca.course_id " +
                "WHERE ca.lecturer_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, lecturerId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    courses.add(rs.getString("course_code"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return courses.isEmpty() ? "None Assigned" : String.join(", ", courses);
    }

    public List<Assignment> getAssignmentsByCourse(int courseId) {
        List<Assignment> list = new ArrayList<>();
        String sql = "SELECT * FROM assignments WHERE course_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Assignment(
                            rs.getInt("assignment_id"),
                            rs.getInt("course_id"),
                            rs.getString("title"),
                            rs.getString("description"),
                            rs.getTimestamp("due_date").toLocalDateTime(),
                            rs.getString("assignment_type")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean createAssignment(int courseId, String title, String desc, LocalDateTime due, String type) {
        String sql = "INSERT INTO assignments (course_id, title, description, due_date, assignment_type) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            stmt.setString(2, title);
            stmt.setString(3, desc);
            stmt.setTimestamp(4, java.sql.Timestamp.valueOf(due));
            stmt.setString(5, type);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Submission> getSubmissionsByAssignment(int assignmentId) {
        List<Submission> list = new ArrayList<>();
        String sql = "SELECT s.*, u.full_name FROM student_submissions s JOIN users u ON s.student_id = u.user_id WHERE s.assignment_id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, assignmentId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Submission(
                            rs.getInt("submission_id"),
                            rs.getInt("assignment_id"),
                            rs.getInt("student_id"),
                            rs.getString("full_name"),
                            rs.getString("submission_text"),
                            rs.getTimestamp("submission_date").toLocalDateTime()));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean submitWork(int assignmentId, int studentId, String text) {
        String sql = "INSERT INTO student_submissions (assignment_id, student_id, submission_text) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, assignmentId);
            stmt.setInt(2, studentId);
            stmt.setString(3, text);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean recordMark(int assignmentId, int studentId, double score) {
        String checkSql = "SELECT result_id FROM exam_results WHERE assignment_id = ? AND student_id = ?";
        try (Connection conn = DatabaseUtil.getConnection()) {
            int resultId = -1;
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setInt(1, assignmentId);
                checkStmt.setInt(2, studentId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next())
                        resultId = rs.getInt(1);
                }
            }

            if (resultId != -1) {
                String updateSql = "UPDATE exam_results SET score = ? WHERE result_id = ?";
                try (PreparedStatement updateStmt = conn.prepareStatement(updateSql)) {
                    updateStmt.setDouble(1, score);
                    updateStmt.setInt(2, resultId);
                    return updateStmt.executeUpdate() > 0;
                }
            } else {
                String insertSql = "INSERT INTO exam_results (assignment_id, student_id, score) VALUES (?, ?, ?)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setInt(1, assignmentId);
                    insertStmt.setInt(2, studentId);
                    insertStmt.setDouble(3, score);
                    return insertStmt.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
