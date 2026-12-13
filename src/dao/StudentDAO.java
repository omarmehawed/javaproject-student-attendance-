package dao;

import database.DBConnection;
import database.PasswordUtil;
import models.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for CRUD and search operations on the students table.
 */
public class StudentDAO {

    public int addStudent(Student student) throws SQLException {
        String sql = "INSERT INTO students (name, email, phone, department, enrollment_year, username, password) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getEnrollmentYear());
            ps.setString(6, student.getUsername());
            ps.setString(7, PasswordUtil.hashPassword(student.getPassword()));

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    student.setStudentId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateStudent(Student student, boolean updatePassword) throws SQLException {
        String sql;
        if (updatePassword && student.getPassword() != null && !student.getPassword().isEmpty()) {
            sql = "UPDATE students SET name = ?, email = ?, phone = ?, department = ?, "
                + "enrollment_year = ?, username = ?, password = ? WHERE student_id = ?";
        } else {
            sql = "UPDATE students SET name = ?, email = ?, phone = ?, department = ?, "
                + "enrollment_year = ?, username = ? WHERE student_id = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getName());
            ps.setString(2, student.getEmail());
            ps.setString(3, student.getPhone());
            ps.setString(4, student.getDepartment());
            ps.setInt(5, student.getEnrollmentYear());
            ps.setString(6, student.getUsername());
            if (updatePassword && student.getPassword() != null && !student.getPassword().isEmpty()) {
                ps.setString(7, PasswordUtil.hashPassword(student.getPassword()));
                ps.setInt(8, student.getStudentId());
            } else {
                ps.setInt(7, student.getStudentId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasHistory(int studentId) throws SQLException {
        String sqlEnroll = "SELECT COUNT(*) FROM student_courses WHERE student_id = ?";
        String sqlAtt = "SELECT COUNT(*) FROM attendance WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlEnroll)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlAtt)) {
                ps.setInt(1, studentId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean deleteStudent(int studentId) throws SQLException {
        if (hasHistory(studentId)) {
            throw new SQLException(
                "Cannot delete this student because they have course enrollments or attendance history."
            );
        }
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Student> getAllStudents() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT student_id, name, email, phone, department, enrollment_year, username "
                   + "FROM students ORDER BY student_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Student> searchStudents(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStudents();
        }
        List<Student> list = new ArrayList<>();
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        String sql = "SELECT student_id, name, email, phone, department, enrollment_year, username "
                   + "FROM students "
                   + "WHERE CAST(student_id AS TEXT) LIKE ? "
                   + "   OR LOWER(name) LIKE ? "
                   + "   OR LOWER(email) LIKE ? "
                   + "   OR LOWER(department) LIKE ? "
                   + "ORDER BY student_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Student getStudentById(int studentId) throws SQLException {
        String sql = "SELECT student_id, name, email, phone, department, enrollment_year, username "
                   + "FROM students WHERE student_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int countStudents() throws SQLException {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public boolean existsByEmail(String email, int excludeStudentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE LOWER(email) = LOWER(?) AND student_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, excludeStudentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existsByUsername(String username, int excludeStudentId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE LOWER(username) = LOWER(?) AND student_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeStudentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setName(rs.getString("name"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setDepartment(rs.getString("department"));
        s.setEnrollmentYear(rs.getInt("enrollment_year"));
        s.setUsername(rs.getString("username"));
        // Password is never loaded into list/display objects
        s.setPassword(null);
        return s;
    }
}
