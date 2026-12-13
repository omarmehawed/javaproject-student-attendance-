package dao;

import database.DBConnection;
import models.Attendance;
import models.AttendanceStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for attendance records.
 * Enforces one attendance record per (student_id, session_id).
 */
public class AttendanceDAO {
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public List<Attendance> getAttendanceBySession(int sessionId) throws SQLException {
        List<Attendance> list = new ArrayList<>();
        String sql = "SELECT a.attendance_id, a.student_id, a.session_id, a.status, a.recorded_at, "
                   + "a.ip_address, s.name AS student_name "
                   + "FROM attendance a "
                   + "JOIN students s ON s.student_id = a.student_id "
                   + "WHERE a.session_id = ? ORDER BY a.student_id ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Attendance att = new Attendance();
                    att.setAttendanceId(rs.getInt("attendance_id"));
                    att.setStudentId(rs.getInt("student_id"));
                    att.setSessionId(rs.getInt("session_id"));
                    att.setStatus(AttendanceStatus.fromString(rs.getString("status")));
                    att.setRecordedAt(rs.getString("recorded_at"));
                    att.setIpAddress(rs.getString("ip_address"));
                    att.setStudentName(rs.getString("student_name"));
                    list.add(att);
                }
            }
        }
        return list;
    }

    /**
     * Inserts or updates attendance records for all students in a session within one transaction.
     * Uses SQLite's ON CONFLICT(student_id, session_id) clause to guarantee no duplicates.
     */
    public void saveSessionAttendance(int sessionId, List<Attendance> records) throws SQLException {
        String now = LocalDateTime.now().format(TS_FORMAT);
        String sql = "INSERT INTO attendance (student_id, session_id, status, recorded_at, ip_address) "
                   + "VALUES (?, ?, ?, ?, ?) "
                   + "ON CONFLICT(student_id, session_id) DO UPDATE SET "
                   + "status = excluded.status, recorded_at = excluded.recorded_at, ip_address = excluded.ip_address";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (int i = 0; i < records.size(); i++) {
                    Attendance att = records.get(i);
                    ps.setInt(1, att.getStudentId());
                    ps.setInt(2, sessionId);
                    ps.setString(3, att.getStatus().name());
                    ps.setString(4, now);
                    ps.setString(5, att.getIpAddress() != null ? att.getIpAddress() : "127.0.0.1");
                    ps.executeUpdate();
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Returns overall attendance percentage (0.0 to 100.0) across recorded attendance rows,
     * or -1.0 if no attendance records exist yet.
     */
    public double getOverallAttendanceRate() throws SQLException {
        String sql = "SELECT COUNT(*) AS total, "
                   + "SUM(CASE WHEN status = 'PRESENT' THEN 1 ELSE 0 END) AS present_count "
                   + "FROM attendance";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                int total = rs.getInt("total");
                int present = rs.getInt("present_count");
                if (total == 0) {
                    return -1.0;
                }
                return ((double) present / (double) total) * 100.0;
            }
        }
        return -1.0;
    }
}
