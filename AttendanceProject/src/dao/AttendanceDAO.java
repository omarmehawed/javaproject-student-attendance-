/*
 * Purpose: Data Access Object for recording and viewing student attendance per session.
 * Owner: <teammate name>
 */
package dao;

import database.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import model.Attendance;
import model.AttendanceStatus;
import model.DuplicateAttendanceException;
import model.Session;

public class AttendanceDAO {

    private final SessionDAO sessionDAO = new SessionDAO();

    public void markAttendance(int studentId, int sessionId, AttendanceStatus status)
            throws DuplicateAttendanceException, SQLException {
        Session session = sessionDAO.getSessionById(sessionId);
        if (session == null) {
            throw new SQLException("Session ID " + sessionId + " was not found.");
        }
        if (!"Open".equalsIgnoreCase(session.getStatus())) {
            throw new SQLException("Session ID " + sessionId + " is closed and can no longer be edited.");
        }
        if (!isStudentEnrolledInSessionCourse(studentId, sessionId)) {
            throw new SQLException("Student ID " + studentId + " is not enrolled in this session's course.");
        }
        if (hasAttendanceRecord(studentId, sessionId)) {
            throw new DuplicateAttendanceException(
                    "Attendance already recorded for this student in this session.");
        }

        String sql = "INSERT INTO attendance (student_id, session_id, status, ip_address) "
                + "VALUES (?, ?, ?, NULL)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, sessionId);
            ps.setString(3, status.toDbValue());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new DuplicateAttendanceException(
                    "Attendance already recorded for this student in this session.", e);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new DuplicateAttendanceException(
                        "Attendance already recorded for this student in this session.", e);
            }
            throw e;
        }
    }

    public List<Attendance> getAttendanceOfSession(int sessionId) throws SQLException {
        List<Attendance> list = new ArrayList<Attendance>();
        String sql = "SELECT attendance_id, student_id, session_id, status, recorded_at, ip_address "
                + "FROM attendance WHERE session_id = ? ORDER BY student_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Attendance(
                            rs.getInt("attendance_id"),
                            rs.getInt("student_id"),
                            rs.getInt("session_id"),
                            AttendanceStatus.fromDbValue(rs.getString("status")),
                            rs.getString("recorded_at"),
                            rs.getString("ip_address")
                    ));
                }
            }
        }
        return list;
    }

    public boolean isStudentEnrolledInSessionCourse(int studentId, int sessionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM student_courses sc "
                + "JOIN sessions s ON sc.course_id = s.course_id "
                + "WHERE sc.student_id = ? AND s.session_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private boolean hasAttendanceRecord(int studentId, int sessionId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM attendance WHERE student_id = ? AND session_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
