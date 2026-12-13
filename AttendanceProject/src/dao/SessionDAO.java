/*
 * Purpose: Data Access Object for lecture sessions, including transactional session closing.
 * Owner: <teammate name>
 */
package dao;

import database.DBConnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import model.Course;
import model.Session;

public class SessionDAO {

    private final CourseDAO courseDAO = new CourseDAO();

    public Session startSession(int courseId, int teacherId, LocalDate date,
                                LocalTime startTime, LocalTime endTime) throws SQLException {
        Course course = courseDAO.getCourseById(courseId);
        if (course == null) {
            throw new SQLException("Course ID " + courseId + " does not exist.");
        }

        String qrToken = buildUniqueQrToken(course.getCourseCode(), date, startTime);
        String sql = "INSERT INTO sessions (course_id, teacher_id, session_date, start_time, "
                + "end_time, qr_token, qr_code_image, status) VALUES (?, ?, ?, ?, ?, ?, NULL, 'Open')";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, courseId);
            ps.setInt(2, teacherId);
            ps.setDate(3, Date.valueOf(date));
            ps.setTime(4, Time.valueOf(startTime));
            ps.setTime(5, Time.valueOf(endTime));
            ps.setString(6, qrToken);
            ps.executeUpdate();

            int generatedId = 0;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    generatedId = keys.getInt(1);
                }
            }
            return new Session(generatedId, courseId, teacherId, date, startTime, endTime,
                    qrToken, null, "Open");
        }
    }

    // Closes a session and records 'Absent' for every enrolled student without an attendance row,
    // all inside a single database transaction. Returns the number of auto-created Absent rows.
    public int closeSession(int sessionId) throws SQLException {
        Connection conn = DBConnection.getConnection();
        try {
            conn.setAutoCommit(false);

            int courseId = getOpenSessionCourseId(conn, sessionId);

            String updateSql = "UPDATE sessions SET status = 'Closed' WHERE session_id = ?";
            try (PreparedStatement psUpdate = conn.prepareStatement(updateSql)) {
                psUpdate.setInt(1, sessionId);
                psUpdate.executeUpdate();
            }

            String insertAbsentSql = "INSERT INTO attendance (student_id, session_id, status, ip_address) "
                    + "SELECT sc.student_id, ?, 'Absent', NULL "
                    + "FROM student_courses sc "
                    + "WHERE sc.course_id = ? "
                    + "AND NOT EXISTS ("
                    + "    SELECT 1 FROM attendance a "
                    + "    WHERE a.student_id = sc.student_id AND a.session_id = ?"
                    + ")";
            int absentAdded;
            try (PreparedStatement psAbsent = conn.prepareStatement(insertAbsentSql)) {
                psAbsent.setInt(1, sessionId);
                psAbsent.setInt(2, courseId);
                psAbsent.setInt(3, sessionId);
                absentAdded = psAbsent.executeUpdate();
            }

            conn.commit();
            return absentAdded;
        } catch (SQLException e) {
            try {
                conn.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            throw e;
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (SQLException restoreEx) {
                restoreEx.printStackTrace();
            }
            try {
                conn.close();
            } catch (SQLException closeEx) {
                closeEx.printStackTrace();
            }
        }
    }

    public List<Session> getSessionsOfCourse(int courseId) throws SQLException {
        List<Session> list = new ArrayList<Session>();
        String sql = "SELECT session_id, course_id, teacher_id, session_date, start_time, "
                + "end_time, qr_token, qr_code_image, status "
                + "FROM sessions WHERE course_id = ? ORDER BY session_date DESC, start_time DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSession(rs));
                }
            }
        }
        return list;
    }

    public Session getSessionById(int sessionId) throws SQLException {
        String sql = "SELECT session_id, course_id, teacher_id, session_date, start_time, "
                + "end_time, qr_token, qr_code_image, status "
                + "FROM sessions WHERE session_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapSession(rs);
                }
            }
        }
        return null;
    }

    public List<Session> getOpenSessions() throws SQLException {
        List<Session> list = new ArrayList<Session>();
        String sql = "SELECT session_id, course_id, teacher_id, session_date, start_time, "
                + "end_time, qr_token, qr_code_image, status "
                + "FROM sessions WHERE status = 'Open' ORDER BY session_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapSession(rs));
            }
        }
        return list;
    }

    private int getOpenSessionCourseId(Connection conn, int sessionId) throws SQLException {
        String sql = "SELECT course_id, status FROM sessions WHERE session_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Session ID " + sessionId + " was not found.");
                }
                if (!"Open".equalsIgnoreCase(rs.getString("status"))) {
                    throw new SQLException("Session ID " + sessionId + " is already closed.");
                }
                return rs.getInt("course_id");
            }
        }
    }

    // Deterministic unique token format: <course_code>-<yyyy-MM-dd>-<HHmm> (with suffix if duplicate).
    private String buildUniqueQrToken(String courseCode, LocalDate date, LocalTime startTime)
            throws SQLException {
        String timePart = String.format("%02d%02d", startTime.getHour(), startTime.getMinute());
        String base = courseCode + "-" + date.toString() + "-" + timePart;
        String candidate = base;
        int suffix = 2;
        while (isQrTokenTaken(candidate)) {
            candidate = base + "-" + suffix;
            suffix++;
        }
        return candidate;
    }

    private boolean isQrTokenTaken(String token) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sessions WHERE qr_token = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private Session mapSession(ResultSet rs) throws SQLException {
        return new Session(
                rs.getInt("session_id"),
                rs.getInt("course_id"),
                rs.getInt("teacher_id"),
                rs.getDate("session_date").toLocalDate(),
                rs.getTime("start_time").toLocalTime(),
                rs.getTime("end_time").toLocalTime(),
                rs.getString("qr_token"),
                rs.getString("qr_code_image"),
                rs.getString("status")
        );
    }
}
