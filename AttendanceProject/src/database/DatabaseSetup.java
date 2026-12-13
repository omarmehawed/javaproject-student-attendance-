/*
 * Purpose: Initializes the MySQL database, creates tables if missing, and seeds sample data if empty.
 * Owner: <teammate name>
 */
package database;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseSetup {

    public static void initialize() throws SQLException {
        createDatabaseIfNotExists();
        try (Connection conn = DBConnection.getConnection()) {
            createTables(conn);
            if (isDatabaseEmpty(conn)) {
                insertSeedData(conn);
            }
        }
    }

    private static void createDatabaseIfNotExists() throws SQLException {
        String sql = "CREATE DATABASE IF NOT EXISTS " + DBConnection.DATABASE
                + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci";
        try (Connection conn = DBConnection.getServerConnection();
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        String[] ddlStatements = {
            "CREATE TABLE IF NOT EXISTS students ("
                + "student_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "name VARCHAR(100) NOT NULL, "
                + "email VARCHAR(100) NOT NULL UNIQUE, "
                + "phone VARCHAR(30), "
                + "department VARCHAR(100) NOT NULL, "
                + "enrollment_year INT, "
                + "username VARCHAR(50) NOT NULL UNIQUE, "
                + "password VARCHAR(100) NOT NULL"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            "CREATE TABLE IF NOT EXISTS teachers ("
                + "teacher_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "name VARCHAR(100) NOT NULL, "
                + "email VARCHAR(100) NOT NULL UNIQUE, "
                + "phone VARCHAR(30), "
                + "department VARCHAR(100) NOT NULL, "
                + "username VARCHAR(50) NOT NULL UNIQUE, "
                + "password VARCHAR(100) NOT NULL"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            "CREATE TABLE IF NOT EXISTS courses ("
                + "course_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "course_code VARCHAR(30) NOT NULL UNIQUE, "
                + "course_name VARCHAR(120) NOT NULL, "
                + "description VARCHAR(255), "
                + "credit_hours INT"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            "CREATE TABLE IF NOT EXISTS course_teachers ("
                + "assignment_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "course_id INT NOT NULL, "
                + "teacher_id INT NOT NULL, "
                + "UNIQUE (course_id, teacher_id), "
                + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE, "
                + "FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            "CREATE TABLE IF NOT EXISTS student_courses ("
                + "student_course_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "student_id INT NOT NULL, "
                + "course_id INT NOT NULL, "
                + "enrolled_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "UNIQUE (student_id, course_id), "
                + "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE, "
                + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            "CREATE TABLE IF NOT EXISTS sessions ("
                + "session_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "course_id INT NOT NULL, "
                + "teacher_id INT NOT NULL, "
                + "session_date DATE NOT NULL, "
                + "start_time TIME NOT NULL, "
                + "end_time TIME NOT NULL, "
                + "qr_token VARCHAR(100) NOT NULL UNIQUE, "
                + "qr_code_image VARCHAR(255) NULL, "
                + "status ENUM('Open', 'Closed') NOT NULL DEFAULT 'Open', "
                + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE RESTRICT"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci",

            "CREATE TABLE IF NOT EXISTS attendance ("
                + "attendance_id INT PRIMARY KEY AUTO_INCREMENT, "
                + "student_id INT NOT NULL, "
                + "session_id INT NOT NULL, "
                + "status ENUM('Present', 'Absent') NOT NULL, "
                + "recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "ip_address VARCHAR(45) NULL, "
                + "UNIQUE (student_id, session_id), "
                + "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE CASCADE, "
                + "FOREIGN KEY (session_id) REFERENCES sessions(session_id) ON DELETE CASCADE"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String ddl : ddlStatements) {
                stmt.executeUpdate(ddl);
            }
        }
    }

    private static boolean isDatabaseEmpty(Connection conn) throws SQLException {
        String sql = "SELECT COUNT(*) FROM teachers";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
            return true;
        }
    }

    private static void insertSeedData(Connection conn) throws SQLException {
        String[] seedStatements = {
            "INSERT INTO teachers (teacher_id, name, email, phone, department, username, password) VALUES "
                + "(1, 'Admin Teacher', 'admin@university.edu', '01000000001', 'Computer Science', 'admin', '1234')",

            "INSERT INTO courses (course_id, course_code, course_name, description, credit_hours) VALUES "
                + "(1, 'CS101', 'Programming 2', 'Object-oriented programming with Java and Swing', 3), "
                + "(2, 'CS102', 'Databases', 'Relational database design, SQL, and JDBC', 3), "
                + "(3, 'CS103', 'Networks', 'Fundamentals of computer networking and protocols', 3)",

            "INSERT INTO course_teachers (course_id, teacher_id) VALUES (1, 1), (2, 1), (3, 1)",

            "INSERT INTO students (student_id, name, email, phone, department, enrollment_year, username, password) VALUES "
                + "(1, 'Ahmed Hassan', 'ahmed.hassan@student.edu', '01011110001', 'Computer Science', 2024, 'ahmed.hassan', 'pass123'), "
                + "(2, 'Sara Ali', 'sara.ali@student.edu', '01011110002', 'Computer Science', 2024, 'sara.ali', 'pass123'), "
                + "(3, 'Omar Khaled', 'omar.khaled@student.edu', '01011110003', 'Computer Science', 2024, 'omar.khaled', 'pass123'), "
                + "(4, 'Mona Ibrahim', 'mona.ibrahim@student.edu', '01011110004', 'Information Systems', 2024, 'mona.ibrahim', 'pass123'), "
                + "(5, 'Youssef Tarek', 'youssef.tarek@student.edu', '01011110005', 'Computer Science', 2025, 'youssef.tarek', 'pass123'), "
                + "(6, 'Nour Mahmoud', 'nour.mahmoud@student.edu', '01011110006', 'Information Systems', 2025, 'nour.mahmoud', 'pass123'), "
                + "(7, 'Karim Adel', 'karim.adel@student.edu', '01011110007', 'Software Engineering', 2025, 'karim.adel', 'pass123'), "
                + "(8, 'Salma Mostafa', 'salma.mostafa@student.edu', '01011110008', 'Software Engineering', 2025, 'salma.mostafa', 'pass123'), "
                + "(9, 'Hassan Samir', 'hassan.samir@student.edu', '01011110009', 'Computer Science', 2024, 'hassan.samir', 'pass123'), "
                + "(10, 'Layla Farouk', 'layla.farouk@student.edu', '01011110010', 'Information Systems', 2025, 'layla.farouk', 'pass123')",

            "INSERT INTO student_courses (student_id, course_id) VALUES "
                + "(1, 1), (2, 1), (3, 1), (4, 1), (5, 1), (6, 1), (7, 1), "
                + "(1, 2), (2, 2), (3, 2), (4, 2), (5, 2), (6, 2), "
                + "(5, 3), (6, 3), (7, 3), (8, 3), (9, 3), (10, 3)",

            "INSERT INTO sessions (session_id, course_id, teacher_id, session_date, start_time, end_time, qr_token, qr_code_image, status) VALUES "
                + "(1, 1, 1, '2026-10-01', '09:00:00', '10:30:00', 'CS101-2026-10-01-0900', NULL, 'Closed'), "
                + "(2, 1, 1, '2026-10-08', '09:00:00', '10:30:00', 'CS101-2026-10-08-0900', NULL, 'Closed'), "
                + "(3, 2, 1, '2026-10-02', '11:00:00', '12:30:00', 'CS102-2026-10-02-1100', NULL, 'Closed'), "
                + "(4, 3, 1, '2026-10-03', '13:00:00', '14:30:00', 'CS103-2026-10-03-1300', NULL, 'Closed')",

            "INSERT INTO attendance (student_id, session_id, status, ip_address) VALUES "
                + "(1, 1, 'Present', NULL), (2, 1, 'Present', NULL), (3, 1, 'Absent', NULL), "
                + "(4, 1, 'Absent', NULL), (5, 1, 'Present', NULL), (6, 1, 'Present', NULL), (7, 1, 'Present', NULL), "
                + "(1, 2, 'Present', NULL), (2, 2, 'Present', NULL), (3, 2, 'Present', NULL), "
                + "(4, 2, 'Absent', NULL), (5, 2, 'Present', NULL), (6, 2, 'Absent', NULL), (7, 2, 'Present', NULL), "
                + "(1, 3, 'Present', NULL), (2, 3, 'Absent', NULL), (3, 3, 'Present', NULL), "
                + "(4, 3, 'Absent', NULL), (5, 3, 'Present', NULL), (6, 3, 'Present', NULL), "
                + "(5, 4, 'Present', NULL), (6, 4, 'Present', NULL), (7, 4, 'Absent', NULL), "
                + "(8, 4, 'Present', NULL), (9, 4, 'Absent', NULL), (10, 4, 'Present', NULL)"
        };

        try (Statement stmt = conn.createStatement()) {
            for (String sql : seedStatements) {
                stmt.executeUpdate(sql);
            }
        }
    }
}
