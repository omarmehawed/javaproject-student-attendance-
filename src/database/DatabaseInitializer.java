package database;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initializes the Attendly SQLite database schema on first launch.
 * Creates all seven ERD tables along with primary keys, foreign keys,
 * check constraints, and uniqueness rules.
 */
public class DatabaseInitializer {

    public static void initialize() throws SQLException {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {

            // 1. students table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS students ("
                + "student_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "phone TEXT, "
                + "department TEXT NOT NULL, "
                + "enrollment_year INTEGER NOT NULL, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL"
                + ");"
            );

            // 2. teachers table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS teachers ("
                + "teacher_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "name TEXT NOT NULL, "
                + "email TEXT NOT NULL UNIQUE, "
                + "phone TEXT, "
                + "department TEXT NOT NULL, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL"
                + ");"
            );

            // 3. courses table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS courses ("
                + "course_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "course_code TEXT NOT NULL UNIQUE, "
                + "course_name TEXT NOT NULL, "
                + "description TEXT, "
                + "credit_hours INTEGER NOT NULL CHECK (credit_hours > 0)"
                + ");"
            );

            // 4. course_teachers join table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS course_teachers ("
                + "assignment_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "course_id INTEGER NOT NULL, "
                + "teacher_id INTEGER NOT NULL, "
                + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE RESTRICT, "
                + "UNIQUE (course_id, teacher_id)"
                + ");"
            );

            // 5. student_courses join table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS student_courses ("
                + "enrollment_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_id INTEGER NOT NULL, "
                + "course_id INTEGER NOT NULL, "
                + "enrolled_at TEXT NOT NULL, "
                + "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE RESTRICT, "
                + "UNIQUE (student_id, course_id)"
                + ");"
            );

            // 6. sessions table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS sessions ("
                + "session_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "course_id INTEGER NOT NULL, "
                + "teacher_id INTEGER NOT NULL, "
                + "session_date TEXT NOT NULL, "
                + "start_time TEXT NOT NULL, "
                + "end_time TEXT NOT NULL, "
                + "qr_token TEXT NOT NULL UNIQUE, "
                + "qr_expires_at TEXT, "
                + "status TEXT NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'CLOSED')), "
                + "FOREIGN KEY (course_id) REFERENCES courses(course_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY (teacher_id) REFERENCES teachers(teacher_id) ON DELETE RESTRICT"
                + ");"
            );

            // 7. attendance table
            stmt.execute(
                "CREATE TABLE IF NOT EXISTS attendance ("
                + "attendance_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "student_id INTEGER NOT NULL, "
                + "session_id INTEGER NOT NULL, "
                + "status TEXT NOT NULL CHECK (status IN ('PRESENT', 'ABSENT')), "
                + "recorded_at TEXT NOT NULL, "
                + "ip_address TEXT, "
                + "FOREIGN KEY (student_id) REFERENCES students(student_id) ON DELETE RESTRICT, "
                + "FOREIGN KEY (session_id) REFERENCES sessions(session_id) ON DELETE RESTRICT, "
                + "UNIQUE (student_id, session_id)"
                + ");"
            );
        }
    }
}
