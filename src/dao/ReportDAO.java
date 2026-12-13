package dao;

import database.DBConnection;
import models.ReportRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for attendance reports and students-at-risk calculations.
 *
 * Calculation rules:
 * - Only CLOSED sessions are counted in the denominator.
 * - Only sessions occurring on or after the student's enrollment date are counted.
 * - Absence Percentage = (Absence Count / Counted Sessions) * 100.
 * - A student is flagged as Warning / At Risk when Absence Percentage > 25.0 (strictly greater).
 */
public class ReportDAO {

    public List<ReportRow> getCourseReport(int courseId, String studentSearch) throws SQLException {
        List<ReportRow> rows = new ArrayList<>();
        boolean hasFilter = studentSearch != null && !studentSearch.trim().isEmpty();

        String sql = "SELECT st.student_id, st.name AS student_name, "
                   + "c.course_id, c.course_code, c.course_name, "
                   + "COUNT(ses.session_id) AS counted_sessions, "
                   + "SUM(CASE WHEN ses.session_id IS NOT NULL AND a.status = 'PRESENT' THEN 1 ELSE 0 END) AS present_count, "
                   + "SUM(CASE WHEN ses.session_id IS NOT NULL AND (a.status IS NULL OR a.status = 'ABSENT') THEN 1 ELSE 0 END) AS absence_count "
                   + "FROM student_courses sc "
                   + "JOIN students st ON st.student_id = sc.student_id "
                   + "JOIN courses c ON c.course_id = sc.course_id "
                   + "LEFT JOIN sessions ses ON ses.course_id = sc.course_id "
                   + "    AND ses.status = 'CLOSED' "
                   + "    AND ses.session_date >= sc.enrolled_at "
                   + "LEFT JOIN attendance a ON a.session_id = ses.session_id "
                   + "    AND a.student_id = st.student_id "
                   + "WHERE sc.course_id = ? ";

        if (hasFilter) {
            sql += "AND (CAST(st.student_id AS TEXT) LIKE ? OR LOWER(st.name) LIKE ?) ";
        }

        sql += "GROUP BY st.student_id, st.name, c.course_id, c.course_code, c.course_name "
             + "ORDER BY st.student_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            if (hasFilter) {
                String pattern = "%" + studentSearch.trim().toLowerCase() + "%";
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new ReportRow(
                        rs.getInt("student_id"),
                        rs.getString("student_name"),
                        rs.getInt("course_id"),
                        rs.getString("course_code"),
                        rs.getString("course_name"),
                        rs.getInt("counted_sessions"),
                        rs.getInt("absence_count"),
                        rs.getInt("present_count")
                    ));
                }
            }
        }
        return rows;
    }

    /**
     * Returns all (student, course) rows across all courses where the student's
     * absence percentage is strictly greater than 25%.
     */
    public List<ReportRow> getStudentsAtRisk() throws SQLException {
        List<ReportRow> atRiskList = new ArrayList<>();
        String sql = "SELECT st.student_id, st.name AS student_name, "
                   + "c.course_id, c.course_code, c.course_name, "
                   + "COUNT(ses.session_id) AS counted_sessions, "
                   + "SUM(CASE WHEN ses.session_id IS NOT NULL AND a.status = 'PRESENT' THEN 1 ELSE 0 END) AS present_count, "
                   + "SUM(CASE WHEN ses.session_id IS NOT NULL AND (a.status IS NULL OR a.status = 'ABSENT') THEN 1 ELSE 0 END) AS absence_count "
                   + "FROM student_courses sc "
                   + "JOIN students st ON st.student_id = sc.student_id "
                   + "JOIN courses c ON c.course_id = sc.course_id "
                   + "LEFT JOIN sessions ses ON ses.course_id = sc.course_id "
                   + "    AND ses.status = 'CLOSED' "
                   + "    AND ses.session_date >= sc.enrolled_at "
                   + "LEFT JOIN attendance a ON a.session_id = ses.session_id "
                   + "    AND a.student_id = st.student_id "
                   + "GROUP BY st.student_id, st.name, c.course_id, c.course_code, c.course_name "
                   + "ORDER BY c.course_code ASC, st.student_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ReportRow row = new ReportRow(
                    rs.getInt("student_id"),
                    rs.getString("student_name"),
                    rs.getInt("course_id"),
                    rs.getString("course_code"),
                    rs.getString("course_name"),
                    rs.getInt("counted_sessions"),
                    rs.getInt("absence_count"),
                    rs.getInt("present_count")
                );
                if (row.isAtRisk()) {
                    atRiskList.add(row);
                }
            }
        }
        return atRiskList;
    }
}
