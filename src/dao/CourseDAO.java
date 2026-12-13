package dao;

import database.DBConnection;
import models.Course;
import models.Student;
import models.Teacher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for courses, teacher assignments (course_teachers),
 * and student enrollments (student_courses).
 */
public class CourseDAO {

    public int addCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (course_code, course_name, description, credit_hours) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDescription());
            ps.setInt(4, course.getCreditHours());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    course.setCourseId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateCourse(Course course) throws SQLException {
        String sql = "UPDATE courses SET course_code = ?, course_name = ?, description = ?, credit_hours = ? "
                   + "WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDescription());
            ps.setInt(4, course.getCreditHours());
            ps.setInt(5, course.getCourseId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasDependencies(int courseId) throws SQLException {
        String[] checks = {
            "SELECT COUNT(*) FROM sessions WHERE course_id = ?",
            "SELECT COUNT(*) FROM student_courses WHERE course_id = ?",
            "SELECT COUNT(*) FROM course_teachers WHERE course_id = ?"
        };
        try (Connection conn = DBConnection.getConnection()) {
            for (int i = 0; i < checks.length; i++) {
                try (PreparedStatement ps = conn.prepareStatement(checks[i])) {
                    ps.setInt(1, courseId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            return true;
                        }
                    }
                }
            }
        }
        return false;
    }

    public boolean deleteCourse(int courseId) throws SQLException {
        if (hasDependencies(courseId)) {
            throw new SQLException(
                "Cannot delete this course because it has assigned teachers, enrolled students, or sessions."
            );
        }
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Course> getAllCourses() throws SQLException {
        return searchCourses("");
    }

    public List<Course> searchCourses(String keyword) throws SQLException {
        List<Course> list = new ArrayList<>();
        boolean hasFilter = keyword != null && !keyword.trim().isEmpty();
        String sql = "SELECT c.course_id, c.course_code, c.course_name, c.description, c.credit_hours, "
                   + "(SELECT GROUP_CONCAT(t.name, ', ') FROM course_teachers ct "
                   + " JOIN teachers t ON t.teacher_id = ct.teacher_id "
                   + " WHERE ct.course_id = c.course_id) AS teacher_names, "
                   + "(SELECT COUNT(*) FROM student_courses sc WHERE sc.course_id = c.course_id) AS enrolled_count "
                   + "FROM courses c ";
        if (hasFilter) {
            sql += "WHERE LOWER(c.course_code) LIKE ? OR LOWER(c.course_name) LIKE ? OR LOWER(COALESCE(c.description, '')) LIKE ? ";
        }
        sql += "ORDER BY c.course_code ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (hasFilter) {
                String pattern = "%" + keyword.trim().toLowerCase() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Course c = new Course();
                    c.setCourseId(rs.getInt("course_id"));
                    c.setCourseCode(rs.getString("course_code"));
                    c.setCourseName(rs.getString("course_name"));
                    c.setDescription(rs.getString("description"));
                    c.setCreditHours(rs.getInt("credit_hours"));
                    String tNames = rs.getString("teacher_names");
                    c.setTeacherSummary((tNames == null || tNames.isEmpty()) ? "Unassigned" : tNames);
                    c.setEnrolledCount(rs.getInt("enrolled_count"));
                    list.add(c);
                }
            }
        }
        return list;
    }

    public Course getCourseById(int courseId) throws SQLException {
        String sql = "SELECT course_id, course_code, course_name, description, credit_hours "
                   + "FROM courses WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Course(
                        rs.getInt("course_id"),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        rs.getString("description"),
                        rs.getInt("credit_hours")
                    );
                }
            }
        }
        return null;
    }

    public int countCourses() throws SQLException {
        String sql = "SELECT COUNT(*) FROM courses";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean existsByCourseCode(String code, int excludeCourseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM courses WHERE LOWER(course_code) = LOWER(?) AND course_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setInt(2, excludeCourseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // --- Teacher assignments (course_teachers) ---

    public boolean isTeacherAssigned(int courseId, int teacherId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM course_teachers WHERE course_id = ? AND teacher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setInt(2, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void assignTeacher(int courseId, int teacherId) throws SQLException {
        if (isTeacherAssigned(courseId, teacherId)) {
            throw new SQLException("This teacher is already assigned to the selected course.");
        }
        String sql = "INSERT INTO course_teachers (course_id, teacher_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setInt(2, teacherId);
            ps.executeUpdate();
        }
    }

    public void removeTeacherAssignment(int courseId, int teacherId) throws SQLException {
        String sql = "DELETE FROM course_teachers WHERE course_id = ? AND teacher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setInt(2, teacherId);
            ps.executeUpdate();
        }
    }

    public List<Teacher> getAssignedTeachers(int courseId) throws SQLException {
        List<Teacher> list = new ArrayList<>();
        String sql = "SELECT t.teacher_id, t.name, t.email, t.phone, t.department, t.username "
                   + "FROM course_teachers ct "
                   + "JOIN teachers t ON t.teacher_id = ct.teacher_id "
                   + "WHERE ct.course_id = ? ORDER BY t.name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Teacher t = new Teacher();
                    t.setTeacherId(rs.getInt("teacher_id"));
                    t.setName(rs.getString("name"));
                    t.setEmail(rs.getString("email"));
                    t.setPhone(rs.getString("phone"));
                    t.setDepartment(rs.getString("department"));
                    t.setUsername(rs.getString("username"));
                    list.add(t);
                }
            }
        }
        return list;
    }

    // --- Student enrollments (student_courses) ---

    public boolean isStudentEnrolled(int studentId, int courseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM student_courses WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void enrollStudent(int studentId, int courseId, String enrolledDate) throws SQLException {
        if (isStudentEnrolled(studentId, courseId)) {
            throw new SQLException("This student is already enrolled in the selected course.");
        }
        String dateToUse = (enrolledDate == null || enrolledDate.trim().isEmpty())
                ? LocalDate.now().toString()
                : enrolledDate.trim();
        String sql = "INSERT INTO student_courses (student_id, course_id, enrolled_at) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.setString(3, dateToUse);
            ps.executeUpdate();
        }
    }

    public void unenrollStudent(int studentId, int courseId) throws SQLException {
        String checkAtt = "SELECT COUNT(*) FROM attendance a "
                        + "JOIN sessions s ON s.session_id = a.session_id "
                        + "WHERE a.student_id = ? AND s.course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(checkAtt)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    throw new SQLException(
                        "Cannot remove enrollment because this student already has attendance history in this course."
                    );
                }
            }
        }
        String sql = "DELETE FROM student_courses WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }

    public List<Student> getEnrolledStudents(int courseId) throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT s.student_id, s.name, s.email, s.phone, s.department, s.enrollment_year, s.username "
                   + "FROM student_courses sc "
                   + "JOIN students s ON s.student_id = sc.student_id "
                   + "WHERE sc.course_id = ? ORDER BY s.student_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Student s = new Student();
                    s.setStudentId(rs.getInt("student_id"));
                    s.setName(rs.getString("name"));
                    s.setEmail(rs.getString("email"));
                    s.setPhone(rs.getString("phone"));
                    s.setDepartment(rs.getString("department"));
                    s.setEnrollmentYear(rs.getInt("enrollment_year"));
                    s.setUsername(rs.getString("username"));
                    list.add(s);
                }
            }
        }
        return list;
    }
}
