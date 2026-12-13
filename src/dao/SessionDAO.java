package dao;

import database.DBConnection;
import models.Session;
import models.SessionStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Data Access Object for class sessions and attendance token generation.
 */
public class SessionDAO {
    private static final String TOKEN_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private final Random random = new Random();

    public String generateUniqueToken() throws SQLException {
        for (int attempt = 0; attempt < 25; attempt++) {
            StringBuilder sb = new StringBuilder("ATD-");
            for (int i = 0; i < 6; i++) {
                sb.append(TOKEN_CHARS.charAt(random.nextInt(TOKEN_CHARS.length())));
            }
            String token = sb.toString();
            if (!tokenExists(token)) {
                return token;
            }
        }
        throw new SQLException("Unable to generate a unique session token.");
    }

    private boolean tokenExists(String token) throws SQLException {
        String sql = "SELECT COUNT(*) FROM sessions WHERE qr_token = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int createSession(Session session) throws SQLException {
        validateDateTime(session.getSessionDate(), session.getStartTime(), session.getEndTime());

        String token = session.getQrToken();
        if (token == null || token.trim().isEmpty()) {
            token = generateUniqueToken();
            session.setQrToken(token);
        }
        if (session.getQrExpiresAt() == null || session.getQrExpiresAt().trim().isEmpty()) {
            session.setQrExpiresAt(session.getSessionDate() + " " + session.getEndTime());
        }
        if (session.getStatus() == null) {
            session.setStatus(SessionStatus.OPEN);
        }

        String sql = "INSERT INTO sessions (course_id, teacher_id, session_date, start_time, end_time, "
                   + "qr_token, qr_expires_at, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, session.getCourseId());
            ps.setInt(2, session.getTeacherId());
            ps.setString(3, session.getSessionDate());
            ps.setString(4, session.getStartTime());
            ps.setString(5, session.getEndTime());
            ps.setString(6, session.getQrToken());
            ps.setString(7, session.getQrExpiresAt());
            ps.setString(8, session.getStatus().name());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    session.setSessionId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public void validateDateTime(String dateStr, String startStr, String endStr) throws SQLException {
        if (dateStr == null || startStr == null || endStr == null) {
            throw new SQLException("Session date, start time, and end time are required.");
        }
        try {
            LocalDate.parse(dateStr.trim());
            LocalTime start = LocalTime.parse(startStr.trim());
            LocalTime end = LocalTime.parse(endStr.trim());
            if (!end.isAfter(start)) {
                throw new SQLException("End time must be strictly later than start time.");
            }
        } catch (DateTimeParseException e) {
            throw new SQLException("Invalid date/time format. Use YYYY-MM-DD and HH:mm (24-hour).");
        }
    }

    public boolean updateSessionStatus(int sessionId, SessionStatus status) throws SQLException {
        String sql = "UPDATE sessions SET status = ? WHERE session_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, sessionId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Session> getAllSessions() throws SQLException {
        List<Session> list = new ArrayList<>();
        String sql = baseSelectSql() + "ORDER BY s.session_date DESC, s.start_time DESC, s.session_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Session> getSessionsByCourse(int courseId) throws SQLException {
        List<Session> list = new ArrayList<>();
        String sql = baseSelectSql() + "WHERE s.course_id = ? "
                   + "ORDER BY s.session_date DESC, s.start_time DESC, s.session_id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Session> getRecentSessions(int limit) throws SQLException {
        List<Session> list = new ArrayList<>();
        String sql = baseSelectSql() + "ORDER BY s.session_date DESC, s.start_time DESC, s.session_id DESC LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Session getSessionById(int sessionId) throws SQLException {
        String sql = baseSelectSql() + "WHERE s.session_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int countSessionsThisWeek() throws SQLException {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = today.with(DayOfWeek.SUNDAY);

        String sql = "SELECT COUNT(*) FROM sessions WHERE session_date >= ? AND session_date <= ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, monday.toString());
            ps.setString(2, sunday.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private String baseSelectSql() {
        return "SELECT s.session_id, s.course_id, s.teacher_id, s.session_date, s.start_time, s.end_time, "
             + "s.qr_token, s.qr_expires_at, s.status, "
             + "c.course_code, c.course_name, t.name AS teacher_name "
             + "FROM sessions s "
             + "JOIN courses c ON c.course_id = s.course_id "
             + "JOIN teachers t ON t.teacher_id = s.teacher_id ";
    }

    private Session mapRow(ResultSet rs) throws SQLException {
        Session s = new Session();
        s.setSessionId(rs.getInt("session_id"));
        s.setCourseId(rs.getInt("course_id"));
        s.setTeacherId(rs.getInt("teacher_id"));
        s.setSessionDate(rs.getString("session_date"));
        s.setStartTime(rs.getString("start_time"));
        s.setEndTime(rs.getString("end_time"));
        s.setQrToken(rs.getString("qr_token"));
        s.setQrExpiresAt(rs.getString("qr_expires_at"));
        s.setStatus(SessionStatus.fromString(rs.getString("status")));
        s.setCourseCode(rs.getString("course_code"));
        s.setCourseName(rs.getString("course_name"));
        s.setTeacherName(rs.getString("teacher_name"));
        return s;
    }
}
