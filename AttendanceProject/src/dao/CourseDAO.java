/*
 * Purpose: Data Access Object for courses, student enrollments, and teacher assignments.
 * Owner: <teammate name>
 */
package dao;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Student;

public class CourseDAO {

    public void addCourse(Course course) throws SQLException {
        String sql = "INSERT INTO courses (course_code, course_name, description, credit_hours) "
                + "VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDescription());
            ps.setInt(4, course.getCreditHours());
            ps.executeUpdate();
        }
    }

    public boolean updateCourse(Course course) throws SQLException {
        String sql = "UPDATE courses SET course_code = ?, course_name = ?, description = ?, "
                + "credit_hours = ? WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, course.getCourseCode());
            ps.setString(2, course.getCourseName());
            ps.setString(3, course.getDescription());
            ps.setInt(4, course.getCreditHours());
            ps.setInt(5, course.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteCourse(int courseId) throws SQLException {
        String sql = "DELETE FROM courses WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Course> getAllCourses() throws SQLException {
        List<Course> list = new ArrayList<Course>();
        String sql = "SELECT course_id, course_code, course_name, description, credit_hours "
                + "FROM courses ORDER BY course_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapCourse(rs));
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
                    return mapCourse(rs);
                }
            }
        }
        return null;
    }

    public boolean isCodeTaken(String courseCode) throws SQLException {
        return isCodeTaken(courseCode, -1);
    }

    public boolean isCodeTaken(String courseCode, int excludeCourseId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM courses WHERE course_code = ? AND course_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, courseCode);
            ps.setInt(2, excludeCourseId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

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

    public void enrollStudent(int studentId, int courseId) throws SQLException {
        String sql = "INSERT INTO student_courses (student_id, course_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            ps.executeUpdate();
        }
    }

    public boolean unenrollStudent(int studentId, int courseId) throws SQLException {
        String sql = "DELETE FROM student_courses WHERE student_id = ? AND course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, courseId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Student> getStudentsOfCourse(int courseId) throws SQLException {
        List<Student> list = new ArrayList<Student>();
        String sql = "SELECT s.student_id, s.name, s.email, s.phone, s.department, "
                + "s.enrollment_year, s.username, s.password "
                + "FROM students s "
                + "JOIN student_courses sc ON s.student_id = sc.student_id "
                + "WHERE sc.course_id = ? ORDER BY s.student_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Student(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getString("email"),
                            rs.getString("phone"),
                            rs.getString("department"),
                            rs.getInt("enrollment_year"),
                            rs.getString("username"),
                            rs.getString("password")
                    ));
                }
            }
        }
        return list;
    }

    public List<Course> getCoursesOfStudent(int studentId) throws SQLException {
        List<Course> list = new ArrayList<Course>();
        String sql = "SELECT c.course_id, c.course_code, c.course_name, c.description, c.credit_hours "
                + "FROM courses c "
                + "JOIN student_courses sc ON c.course_id = sc.course_id "
                + "WHERE sc.student_id = ? ORDER BY c.course_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapCourse(rs));
                }
            }
        }
        return list;
    }

    public void assignTeacher(int courseId, int teacherId) throws SQLException {
        String sql = "INSERT INTO course_teachers (course_id, teacher_id) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            ps.setInt(2, teacherId);
            ps.executeUpdate();
        }
    }

    public List<Course> getCoursesOfTeacher(int teacherId) throws SQLException {
        List<Course> list = new ArrayList<Course>();
        String sql = "SELECT c.course_id, c.course_code, c.course_name, c.description, c.credit_hours "
                + "FROM courses c "
                + "JOIN course_teachers ct ON c.course_id = ct.course_id "
                + "WHERE ct.teacher_id = ? ORDER BY c.course_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapCourse(rs));
                }
            }
        }
        return list;
    }

    private Course mapCourse(ResultSet rs) throws SQLException {
        return new Course(
                rs.getInt("course_id"),
                rs.getString("course_code"),
                rs.getString("course_name"),
                rs.getString("description"),
                rs.getInt("credit_hours")
        );
    }
}
