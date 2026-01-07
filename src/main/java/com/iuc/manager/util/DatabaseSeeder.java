package com.iuc.manager.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Random;

public class DatabaseSeeder {
    private static final String[] FACULTIES = { "Engineering", "Sciences", "Business", "Arts", "Health Sciences" };
    private static final String[] DEPTS = { "Software Eng", "Mathematics", "Finance", "Communication", "Nursing" };

    public static void seedLargeDataset() {
        System.out.println("Seeding deep data for 1000+ Students and 100+ Staff...");
        try (Connection conn = DatabaseUtil.getConnection()) {
            conn.setAutoCommit(false);
            Random random = new Random();

            // 0. Seed More Courses (Total 20)
            String courseSql = "INSERT IGNORE INTO courses (course_code, course_name, description) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(courseSql)) {
                String[] codes = { "AI400", "NET200", "SEC300", "CLOUD101", "MOBILE202", "WEB105", "SYS505", "DS101",
                        "IOT303", "GRAPH404", "OS202", "COMP303", "ALG101", "ROB404", "GIS202" };
                String[] names = { "Artificial Intelligence", "Networking Basics", "Cyber Security", "Cloud Computing",
                        "Mobile Dev", "Web Technologies", "Embedded Systems", "Data Science", "Internet of Things",
                        "Computer Graphics", "Operating Systems", "Compilers", "Advanced Algorithms", "Robotics",
                        "Geographical Systems" };
                for (int i = 0; i < codes.length; i++) {
                    stmt.setString(1, codes[i]);
                    stmt.setString(2, names[i]);
                    stmt.setString(3, "Institutional academic unit for " + names[i] + " study.");
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            // 1. Seed Students
            String studentSql = "INSERT INTO users (username, password_hash, full_name, email, phone, department, faculty, role_id) VALUES (?, ?, ?, ?, ?, ?, ?, 4)";
            try (PreparedStatement stmt = conn.prepareStatement(studentSql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                for (int i = 1; i <= 1000; i++) {
                    String username = "student" + i;
                    stmt.setString(1, username);
                    stmt.setString(2, username);
                    stmt.setString(3, "Student Name " + i);
                    stmt.setString(4, username + "@iuc.edu");
                    stmt.setString(5, "+237 600000" + i);
                    int idx = random.nextInt(FACULTIES.length);
                    stmt.setString(6, DEPTS[idx]);
                    stmt.setString(7, FACULTIES[idx]);
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            // 2. Seed Staff (Lecturers)
            String staffSql = "INSERT INTO users (username, password_hash, full_name, email, phone, department, faculty, role_id, hourly_rate) VALUES (?, ?, ?, ?, ?, ?, ?, 3, 4000.00)";
            try (PreparedStatement stmt = conn.prepareStatement(staffSql, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                for (int i = 1; i <= 100; i++) {
                    String username = "lecturer" + i;
                    stmt.setString(1, username);
                    stmt.setString(2, username);
                    stmt.setString(3, "Prof. Researcher " + i);
                    stmt.setString(4, username + "@iuc.edu");
                    stmt.setString(5, "+237 670000" + i);
                    int idx = random.nextInt(FACULTIES.length);
                    stmt.setString(6, DEPTS[idx]);
                    stmt.setString(7, FACULTIES[idx]);
                    stmt.addBatch();
                }
                stmt.executeBatch();
            }

            // 3. Connect Lecturers to Courses (Distribution)
            String assignSql = "INSERT INTO course_assignments (course_id, lecturer_id) " +
                    "SELECT c.course_id, u.user_id FROM courses c, users u " +
                    "WHERE u.username LIKE 'lecturer%' AND ((u.user_id % 20) + 1) = c.course_id";
            try (java.sql.Statement stmt = conn.createStatement()) {
                stmt.execute(assignSql);
            }

            // 4. Enroll Students in Courses (2 courses each)
            String enrollSql = "INSERT INTO student_enrollments (course_id, student_id) " +
                    "SELECT (u.user_id % 20) + 1, u.user_id FROM users u WHERE u.username LIKE 'student%'" +
                    " UNION " +
                    "SELECT ((u.user_id + 7) % 20) + 1, u.user_id FROM users u WHERE u.username LIKE 'student%'";
            try (java.sql.Statement stmt = conn.createStatement()) {
                stmt.execute(enrollSql);
            }

            // 5. Seed Timetables for all 20 courses
            String timeSql = "INSERT INTO timetables (course_id, day_of_week, start_time, end_time, room) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(timeSql)) {
                String[] days = { "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY" };
                for (int c = 1; c <= 20; c++) {
                    // Each course gets 2 sessions a week
                    for (int session = 0; session < 2; session++) {
                        stmt.setInt(1, c);
                        stmt.setString(2, days[(c + session) % 5]);
                        stmt.setString(3, (8 + (c % 8)) + ":00:00");
                        stmt.setString(4, (10 + (c % 8)) + ":00:00");
                        stmt.setString(5, "Amphi " + (100 + c));
                        stmt.addBatch();
                    }
                }
                stmt.executeBatch();
            }

            // 6. Create assignments and mock grades for students (Completed vs Enrolled)
            // Past Exams (Historical)
            String pastAssignSql = "INSERT INTO assignments (course_id, title, due_date, assignment_type) " +
                    "SELECT course_id, CONCAT(course_name, ' Final Exam'), DATE_SUB(NOW(), INTERVAL 30 DAY), 'EXAM' FROM courses";
            try (java.sql.Statement stmt = conn.createStatement()) {
                stmt.execute(pastAssignSql);
            }

            String historySql = "INSERT INTO exam_results (assignment_id, student_id, score) " +
                    "SELECT (u.user_id % 20) + 1, u.user_id, 50 + (u.user_id % 50) FROM users u " +
                    "WHERE u.username LIKE 'student%'";
            try (java.sql.Statement stmt = conn.createStatement()) {
                stmt.execute(historySql);
            }

            // Current Active Project
            String curAssignSql = "INSERT INTO assignments (course_id, title, due_date, assignment_type) " +
                    "SELECT course_id, 'Semester Project', DATE_ADD(NOW(), INTERVAL 14 DAY), 'PROJECT' FROM courses WHERE course_id <= 10";
            try (java.sql.Statement stmt = conn.createStatement()) {
                stmt.execute(curAssignSql);
            }

            // 6. Seed Finance History for Lecturers (Last 7 Days)
            String logSql = "INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus) VALUES (?, ?, ?, FALSE)";
            try (PreparedStatement stmt = conn.prepareStatement(logSql)) {
                // For lecturers 1-5 only to save time, but ensuring data exists
                for (int i = 1; i <= 20; i++) {
                    String user = "lecturer" + i;
                    java.sql.ResultSet rs = conn.createStatement()
                            .executeQuery("SELECT user_id FROM users WHERE username = '" + user + "'");
                    if (rs.next()) {
                        int uid = rs.getInt(1);
                        for (int day = 0; day < 7; day++) {
                            stmt.setInt(1, uid);
                            stmt.setTimestamp(2, java.sql.Timestamp
                                    .valueOf(java.time.LocalDateTime.now().minusDays(day).withHour(8).withMinute(0)));
                            stmt.setTimestamp(3, java.sql.Timestamp
                                    .valueOf(java.time.LocalDateTime.now().minusDays(day).withHour(16).withMinute(0)));
                            stmt.addBatch();
                        }
                    }
                }
                stmt.executeBatch();
            }

            // 7. Seed News & Institutional Events
            String newsSql = "INSERT INTO news (title, content, author_id) VALUES (?, ?, (SELECT user_id FROM users WHERE username='superadmin'))";
            try (PreparedStatement stmt = conn.prepareStatement(newsSql)) {
                stmt.setString(1, "Phase 6: Institutional Scaling Complete");
                stmt.setString(2,
                        "Faculty isolation protocols have been enabled across the student and staff registries for enhanced data security.");
                stmt.addBatch();

                stmt.setString(1, "Institutional Gala Excellence Awards");
                stmt.setString(2,
                        "All staff and students are invited to the Amphi 101 this Friday at 4 PM for our annual achievement recognition ceremony.");
                stmt.addBatch();

                stmt.setString(1, "Upcoming: Semester Exam Briefing");
                stmt.setString(2,
                        "Academic season finals scheduled for Jan 20th. Proctors must finalize faculty registries by end of week.");
                stmt.addBatch();

                stmt.setString(1, "Network Maintenance Notice");
                stmt.setString(2,
                        "Institutional student portal will be offline on Sunday between 02:00 AM and 04:00 AM for database optimization.");
                stmt.addBatch();

                stmt.setString(1, "New Library Resources Available");
                stmt.setString(2,
                        "The central library has acquired 500+ new digital journals in the fields of AI, Finance, and Sustainable Engineering.");
                stmt.addBatch();

                stmt.setString(1, "Sports Meet 2026: Team Registrations");
                stmt.setString(2,
                        "Departmental football and basketball teams can now register at the Student Affairs office. Matches start next Monday.");
                stmt.addBatch();

                stmt.executeBatch();
            }

            conn.commit();
            System.out.println("Comprehensive Seeding Complete!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
