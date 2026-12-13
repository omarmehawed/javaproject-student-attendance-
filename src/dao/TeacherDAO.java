package dao;

import database.DBConnection;
import database.PasswordUtil;
import models.Teacher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for authentication and CRUD operations on the teachers table.
 */
public class TeacherDAO {

    public int countTeachers() throws SQLException {
        String sql = "SELECT COUNT(*) FROM teachers";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Authenticates a teacher against the teachers table using a parameterized query.
     * Returns the Teacher object (with password cleared) if valid, or null otherwise.
     */
    public Teacher authenticate(String username, String plainPassword) throws SQLException {
        if (username == null || username.trim().isEmpty() || plainPassword == null || plainPassword.isEmpty()) {
            return null;
        }
        String sql = "SELECT teacher_id, name, email, phone, department, username, password "
                   + "FROM teachers WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        return mapRowWithoutPassword(rs);
                    }
                }
            }
        }
        return null;
    }

    public int addTeacher(Teacher teacher) throws SQLException {
        String sql = "INSERT INTO teachers (name, email, phone, department, username, password) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, teacher.getName());
            ps.setString(2, teacher.getEmail());
            ps.setString(3, teacher.getPhone());
            ps.setString(4, teacher.getDepartment());
            ps.setString(5, teacher.getUsername());
            ps.setString(6, PasswordUtil.hashPassword(teacher.getPassword()));

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    teacher.setTeacherId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateTeacher(Teacher teacher, boolean updatePassword) throws SQLException {
        String sql;
        if (updatePassword && teacher.getPassword() != null && !teacher.getPassword().isEmpty()) {
            sql = "UPDATE teachers SET name = ?, email = ?, phone = ?, department = ?, "
                + "username = ?, password = ? WHERE teacher_id = ?";
        } else {
            sql = "UPDATE teachers SET name = ?, email = ?, phone = ?, department = ?, "
                + "username = ? WHERE teacher_id = ?";
        }

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, teacher.getName());
            ps.setString(2, teacher.getEmail());
            ps.setString(3, teacher.getPhone());
            ps.setString(4, teacher.getDepartment());
            ps.setString(5, teacher.getUsername());
            if (updatePassword && teacher.getPassword() != null && !teacher.getPassword().isEmpty()) {
                ps.setString(6, PasswordUtil.hashPassword(teacher.getPassword()));
                ps.setInt(7, teacher.getTeacherId());
            } else {
                ps.setInt(6, teacher.getTeacherId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasHistory(int teacherId) throws SQLException {
        String sqlAssign = "SELECT COUNT(*) FROM course_teachers WHERE teacher_id = ?";
        String sqlSess = "SELECT COUNT(*) FROM sessions WHERE teacher_id = ?";
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlAssign)) {
                ps.setInt(1, teacherId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlSess)) {
                ps.setInt(1, teacherId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public boolean deleteTeacher(int teacherId) throws SQLException {
        if (countTeachers() <= 1) {
            throw new SQLException("Cannot delete the last remaining teacher account.");
        }
        if (hasHistory(teacherId)) {
            throw new SQLException(
                "Cannot delete this teacher because they are assigned to courses or have session records."
            );
        }
        String sql = "DELETE FROM teachers WHERE teacher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Teacher> getAllTeachers() throws SQLException {
        List<Teacher> list = new ArrayList<>();
        String sql = "SELECT teacher_id, name, email, phone, department, username "
                   + "FROM teachers ORDER BY teacher_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRowWithoutPassword(rs));
            }
        }
        return list;
    }

    public List<Teacher> searchTeachers(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllTeachers();
        }
        List<Teacher> list = new ArrayList<>();
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        String sql = "SELECT teacher_id, name, email, phone, department, username "
                   + "FROM teachers "
                   + "WHERE CAST(teacher_id AS TEXT) LIKE ? "
                   + "   OR LOWER(name) LIKE ? "
                   + "   OR LOWER(email) LIKE ? "
                   + "   OR LOWER(department) LIKE ? "
                   + "ORDER BY teacher_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowWithoutPassword(rs));
                }
            }
        }
        return list;
    }

    public Teacher getTeacherById(int teacherId) throws SQLException {
        String sql = "SELECT teacher_id, name, email, phone, department, username "
                   + "FROM teachers WHERE teacher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, teacherId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowWithoutPassword(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByEmail(String email, int excludeTeacherId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM teachers WHERE LOWER(email) = LOWER(?) AND teacher_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, excludeTeacherId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existsByUsername(String username, int excludeTeacherId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM teachers WHERE LOWER(username) = LOWER(?) AND teacher_id <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, excludeTeacherId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Teacher mapRowWithoutPassword(ResultSet rs) throws SQLException {
        Teacher t = new Teacher();
        t.setTeacherId(rs.getInt("teacher_id"));
        t.setName(rs.getString("name"));
        t.setEmail(rs.getString("email"));
        t.setPhone(rs.getString("phone"));
        t.setDepartment(rs.getString("department"));
        t.setUsername(rs.getString("username"));
        t.setPassword(null);
        return t;
    }
}
