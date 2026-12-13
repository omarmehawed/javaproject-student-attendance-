-- Student Attendance Management System - Sample Seed Data
-- Run after schema.sql if seeding manually on an empty database.

USE attendance_db;

-- Default Teacher
INSERT INTO teachers (teacher_id, name, email, phone, department, username, password) VALUES
(1, 'Admin Teacher', 'admin@university.edu', '01000000001', 'Computer Science', 'admin', '1234');

-- Courses
INSERT INTO courses (course_id, course_code, course_name, description, credit_hours) VALUES
(1, 'CS101', 'Programming 2', 'Object-oriented programming with Java and Swing', 3),
(2, 'CS102', 'Databases', 'Relational database design, SQL, and JDBC', 3),
(3, 'CS103', 'Networks', 'Fundamentals of computer networking and protocols', 3);

-- Assign Teacher to Courses
INSERT INTO course_teachers (course_id, teacher_id) VALUES
(1, 1),
(2, 1),
(3, 1);

-- Students
INSERT INTO students (student_id, name, email, phone, department, enrollment_year, username, password) VALUES
(1,  'Ahmed Hassan',   'ahmed.hassan@student.edu',   '01011110001', 'Computer Science', 2024, 'ahmed.hassan',   'pass123'),
(2,  'Sara Ali',       'sara.ali@student.edu',       '01011110002', 'Computer Science', 2024, 'sara.ali',       'pass123'),
(3,  'Omar Khaled',    'omar.khaled@student.edu',    '01011110003', 'Computer Science', 2024, 'omar.khaled',    'pass123'),
(4,  'Mona Ibrahim',   'mona.ibrahim@student.edu',   '01011110004', 'Information Systems', 2024, 'mona.ibrahim', 'pass123'),
(5,  'Youssef Tarek',  'youssef.tarek@student.edu',  '01011110005', 'Computer Science', 2025, 'youssef.tarek',  'pass123'),
(6,  'Nour Mahmoud',   'nour.mahmoud@student.edu',   '01011110006', 'Information Systems', 2025, 'nour.mahmoud', 'pass123'),
(7,  'Karim Adel',     'karim.adel@student.edu',     '01011110007', 'Software Engineering', 2025, 'karim.adel',  'pass123'),
(8,  'Salma Mostafa',  'salma.mostafa@student.edu',  '01011110008', 'Software Engineering', 2025, 'salma.mostafa','pass123'),
(9,  'Hassan Samir',   'hassan.samir@student.edu',   '01011110009', 'Computer Science', 2024, 'hassan.samir',   'pass123'),
(10, 'Layla Farouk',   'layla.farouk@student.edu',   '01011110010', 'Information Systems', 2025, 'layla.farouk', 'pass123');

-- Enrollments (each course has at least 6 students)
-- CS101: students 1..7
INSERT INTO student_courses (student_id, course_id) VALUES
(1, 1), (2, 1), (3, 1), (4, 1), (5, 1), (6, 1), (7, 1);

-- CS102: students 1..6
INSERT INTO student_courses (student_id, course_id) VALUES
(1, 2), (2, 2), (3, 2), (4, 2), (5, 2), (6, 2);

-- CS103: students 5..10
INSERT INTO student_courses (student_id, course_id) VALUES
(5, 3), (6, 3), (7, 3), (8, 3), (9, 3), (10, 3);

-- 4 Closed Sessions across the courses
INSERT INTO sessions (session_id, course_id, teacher_id, session_date, start_time, end_time, qr_token, qr_code_image, status) VALUES
(1, 1, 1, '2026-10-01', '09:00:00', '10:30:00', 'CS101-2026-10-01-0900', NULL, 'Closed'),
(2, 1, 1, '2026-10-08', '09:00:00', '10:30:00', 'CS101-2026-10-08-0900', NULL, 'Closed'),
(3, 2, 1, '2026-10-02', '11:00:00', '12:30:00', 'CS102-2026-10-02-1100', NULL, 'Closed'),
(4, 3, 1, '2026-10-03', '13:00:00', '14:30:00', 'CS103-2026-10-03-1300', NULL, 'Closed');

-- Attendance rows for Session 1 (CS101)
INSERT INTO attendance (student_id, session_id, status, ip_address) VALUES
(1, 1, 'Present', NULL),
(2, 1, 'Present', NULL),
(3, 1, 'Absent',  NULL),
(4, 1, 'Absent',  NULL),
(5, 1, 'Present', NULL),
(6, 1, 'Present', NULL),
(7, 1, 'Present', NULL);

-- Attendance rows for Session 2 (CS101)
-- Students 3 (50%), 4 (100%), and 6 (50%) exceed the 25% absence threshold
INSERT INTO attendance (student_id, session_id, status, ip_address) VALUES
(1, 2, 'Present', NULL),
(2, 2, 'Present', NULL),
(3, 2, 'Present', NULL),
(4, 2, 'Absent',  NULL),
(5, 2, 'Present', NULL),
(6, 2, 'Absent',  NULL),
(7, 2, 'Present', NULL);

-- Attendance rows for Session 3 (CS102)
INSERT INTO attendance (student_id, session_id, status, ip_address) VALUES
(1, 3, 'Present', NULL),
(2, 3, 'Absent',  NULL),
(3, 3, 'Present', NULL),
(4, 3, 'Absent',  NULL),
(5, 3, 'Present', NULL),
(6, 3, 'Present', NULL);

-- Attendance rows for Session 4 (CS103)
INSERT INTO attendance (student_id, session_id, status, ip_address) VALUES
(5,  4, 'Present', NULL),
(6,  4, 'Present', NULL),
(7,  4, 'Absent',  NULL),
(8,  4, 'Present', NULL),
(9,  4, 'Absent',  NULL),
(10, 4, 'Present', NULL);
