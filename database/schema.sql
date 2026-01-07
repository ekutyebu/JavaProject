-- Role Enums: SUPER_ADMIN, ADMIN, LECTURER, STUDENT
CREATE TABLE roles (
    role_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(20) NOT NULL UNIQUE
);

INSERT INTO roles (name) VALUES ('SUPER_ADMIN'), ('ADMIN'), ('LECTURER'), ('STUDENT');

CREATE TABLE users (
    user_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    phone VARCHAR(20),
    department VARCHAR(50),
    faculty VARCHAR(50),
    role_id INT NOT NULL,
    hourly_rate DECIMAL(10, 2) DEFAULT 0.00,
    FOREIGN KEY (role_id) REFERENCES roles(role_id)
);

CREATE TABLE news (
    news_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    published_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    author_id INT,
    FOREIGN KEY (author_id) REFERENCES users(user_id)
);

CREATE TABLE biometric_logs (
    log_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    check_in_time DATETIME,
    check_out_time DATETIME,
    on_campus BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE courses (
    course_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    course_code VARCHAR(20) NOT NULL UNIQUE,
    course_name VARCHAR(100) NOT NULL,
    description TEXT
);

CREATE TABLE course_assignments (
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    course_id INT NOT NULL,
    lecturer_id INT NOT NULL,
    FOREIGN KEY (course_id) REFERENCES courses(course_id),
    FOREIGN KEY (lecturer_id) REFERENCES users(user_id)
);

CREATE TABLE student_enrollments (
    id INTEGER PRIMARY KEY AUTO_INCREMENT,
    course_id INT NOT NULL,
    student_id INT NOT NULL,
    FOREIGN KEY (course_id) REFERENCES courses(course_id),
    FOREIGN KEY (student_id) REFERENCES users(user_id)
);

CREATE TABLE timetables (
    schedule_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    course_id INT NOT NULL,
    day_of_week VARCHAR(10),
    start_time TIME,
    end_time TIME,
    room VARCHAR(20),
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

CREATE TABLE assignments (
    assignment_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    course_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    due_date DATETIME,
    assignment_type VARCHAR(20) DEFAULT 'ASSIGNMENT',
    FOREIGN KEY (course_id) REFERENCES courses(course_id)
);

CREATE TABLE exam_results (
    result_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    assignment_id INT,
    student_id INT NOT NULL,
    score DECIMAL(5, 2),
    FOREIGN KEY (assignment_id) REFERENCES assignments(assignment_id),
    FOREIGN KEY (student_id) REFERENCES users(user_id)
);

CREATE TABLE student_submissions (
    submission_id INTEGER PRIMARY KEY AUTO_INCREMENT,
    assignment_id INT NOT NULL,
    student_id INT NOT NULL,
    submission_text TEXT,
    submission_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (assignment_id) REFERENCES assignments(assignment_id),
    FOREIGN KEY (student_id) REFERENCES users(user_id)
);

-- Initial Super Admin (password: admin123)
-- Ideally use a seeded script or specific setup class for this
-- Initial Users (password is same as username for demo)
-- Super Admin
INSERT INTO users (username, password_hash, full_name, email, phone, department, faculty, role_id) 
SELECT 'superadmin', 'superadmin', 'System Super Admin', 'admin@iuc.edu', '+123456789', 'Administration', 'Global', role_id FROM roles WHERE name = 'SUPER_ADMIN';

-- Admins
INSERT INTO users (username, password_hash, full_name, email, phone, department, faculty, role_id) 
SELECT 'admin', 'admin', 'Engineering Admin', 'staff@iuc.edu', '+112233445', 'Management', 'Engineering', role_id FROM roles WHERE name = 'ADMIN';
INSERT INTO users (username, password_hash, full_name, email, phone, department, faculty, role_id) 
SELECT 'admin2', 'admin2', 'Sciences Admin', 'jane@iuc.edu', '+998877665', 'Registrar', 'Sciences', role_id FROM roles WHERE name = 'ADMIN';

-- Lecturers
INSERT INTO users (username, password_hash, full_name, email, phone, department, role_id, hourly_rate) 
SELECT 'lecturer', 'lecturer', 'Dr. John Smith', 'smith@iuc.edu', '+554433221', 'Computer Science', role_id, 4000.00 FROM roles WHERE name = 'LECTURER';

-- Students
INSERT INTO users (username, password_hash, full_name, email, phone, department, role_id) 
SELECT 'student', 'student', 'Alice Johnson', 'alice@iuc.edu', '+100200300', 'Computer Science', role_id FROM roles WHERE name = 'STUDENT';

-- Demo Data: Courses
INSERT INTO courses (course_code, course_name, description) VALUES 
('CS101', 'Intro to Computer Science', 'Basics of programming'),
('CS202', 'Database Systems', 'SQL and NoSQL management'),
('MATH105', 'Linear Algebra', 'Vectors and Matrices'),
('ENG301', 'Software Engineering', 'SDLC and Design Patterns'),
('CS404', 'Machine Learning', 'AI and Neural Networks');

-- Demo Data: Assignments (Lecturer to Course)
INSERT INTO course_assignments (course_id, lecturer_id) 
SELECT c.course_id, u.user_id FROM courses c, users u WHERE c.course_code = 'CS101' AND u.username = 'lecturer';
INSERT INTO course_assignments (course_id, lecturer_id) 
SELECT c.course_id, u.user_id FROM courses c, users u WHERE c.course_code = 'CS202' AND u.username = 'lecturer';
INSERT INTO course_assignments (course_id, lecturer_id) 
SELECT c.course_id, u.user_id FROM courses c, users u WHERE c.course_code = 'MATH105' AND u.username = 'lecturer2';
INSERT INTO course_assignments (course_id, lecturer_id) 
SELECT c.course_id, u.user_id FROM courses c, users u WHERE c.course_code = 'CS404' AND u.username = 'lecturer';

-- Demo Data: Enrollments (Student to Course)
INSERT INTO student_enrollments (course_id, student_id) 
SELECT c.course_id, u.user_id FROM courses c, users u WHERE c.course_code = 'CS101' AND u.username IN ('student');
INSERT INTO student_enrollments (course_id, student_id) 
SELECT c.course_id, u.user_id FROM courses c, users u WHERE c.course_code = 'CS202' AND u.username IN ('student');
INSERT INTO student_enrollments (course_id, student_id) 
SELECT c.course_id, u.user_id FROM courses c, users u WHERE c.course_code = 'CS404' AND u.username IN ('student');

-- Demo Data: Timetable
INSERT INTO timetables (course_id, day_of_week, start_time, end_time, room) 
SELECT c.course_id, 'MONDAY', '09:00:00', '11:00:00', 'Lab 1' FROM courses c WHERE c.course_code = 'CS101';
INSERT INTO timetables (course_id, day_of_week, start_time, end_time, room) 
SELECT c.course_id, 'WEDNESDAY', '13:00:00', '15:00:00', 'Room 302' FROM courses c WHERE c.course_code = 'CS202';
INSERT INTO timetables (course_id, day_of_week, start_time, end_time, room) 
SELECT c.course_id, 'FRIDAY', '10:00:00', '12:00:00', 'Seminar Room' FROM courses c WHERE c.course_code = 'CS404';

-- Demo Data: Assignments (Work items)
INSERT INTO assignments (course_id, title, description, due_date)
SELECT course_id, 'Programming Project 1', 'Build a calculator', NOW() + INTERVAL 7 DAY FROM courses WHERE course_code = 'CS101';
INSERT INTO assignments (course_id, title, description, due_date)
SELECT course_id, 'SQL Query Exercise', 'Write advanced joins', NOW() + INTERVAL 3 DAY FROM courses WHERE course_code = 'CS202';
INSERT INTO assignments (course_id, title, description, due_date)
SELECT course_id, 'Neural Network Draft', 'Implement a perceptron', NOW() + INTERVAL 14 DAY FROM courses WHERE course_code = 'CS404';

-- Demo Data: Grades
INSERT INTO exam_results (assignment_id, student_id, score)
SELECT a.assignment_id, u.user_id, 85.00 FROM assignments a, users u WHERE a.title = 'Programming Project 1' AND u.username = 'student';
INSERT INTO exam_results (assignment_id, student_id, score)
SELECT a.assignment_id, u.user_id, 92.00 FROM assignments a, users u WHERE a.title = 'SQL Query Exercise' AND u.username = 'student';
INSERT INTO exam_results (assignment_id, student_id, score)
SELECT a.assignment_id, u.user_id, 88.00 FROM assignments a, users u WHERE a.title = 'Neural Network Draft' AND u.username = 'student';

-- Demo Data: Biometric Logs (for Finance Trends)
-- Historical logs to show trend
INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus)
SELECT user_id, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 7 DAY), INTERVAL 7 HOUR), FALSE FROM users WHERE username = 'lecturer';
INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus)
SELECT user_id, DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 6 DAY), INTERVAL 8 HOUR), FALSE FROM users WHERE username = 'lecturer';
INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus)
SELECT user_id, DATE_SUB(NOW(), INTERVAL 5 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 5 DAY), INTERVAL 5 HOUR), FALSE FROM users WHERE username = 'lecturer';
INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus)
SELECT user_id, DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 4 DAY), INTERVAL 9 HOUR), FALSE FROM users WHERE username = 'lecturer';
INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus)
SELECT user_id, DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 3 DAY), INTERVAL 8 HOUR), FALSE FROM users WHERE username = 'lecturer';
INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus)
SELECT user_id, DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 2 DAY), INTERVAL 6 HOUR), FALSE FROM users WHERE username = 'lecturer';
INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus)
SELECT user_id, DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(DATE_SUB(NOW(), INTERVAL 1 DAY), INTERVAL 8 HOUR), FALSE FROM users WHERE username = 'lecturer';
-- Today ACTIVE
INSERT INTO biometric_logs (user_id, check_in_time, check_out_time, on_campus)
SELECT user_id, NOW(), NULL, TRUE FROM users WHERE username = 'lecturer';

