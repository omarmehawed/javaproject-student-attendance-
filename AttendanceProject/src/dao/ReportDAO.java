/*
 * Purpose: Data Access Object for computing course and student attendance reports using SQL aggregation.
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

public class ReportDAO {

    // Students whose absence percentage exceeds this threshold are flagged.
    public static final double HIGH_ABSENCE_PERCENT = 25.0;

    public static class CourseReportRow {
        private final int studentId;
        private final String studentName;
        private final int totalClosedSessions;
        private final int presentCount;
        private final int absentCount;
        private final double absencePercentage;

        public CourseReportRow(int studentId, String studentName, int totalClosedSessions,
                               int presentCount, int absentCount) {
            this.studentId = studentId;
            this.studentName = studentName;
            this.totalClosedSessions = totalClosedSessions;
            this.presentCount = presentCount;
            this.absentCount = absentCount;
            int recordedTotal = presentCount + absentCount;
            if (recordedTotal == 0) {
                this.absencePercentage = 0.0;
            } else {
                this.absencePercentage = (absentCount * 100.0) / recordedTotal;
            }
        }

        public int getStudentId() { return studentId; }
        public String getStudentName() { return studentName; }
        public int getTotalClosedSessions() { return totalClosedSessions; }
        public int getPresentCount() { return presentCount; }
        public int getAbsentCount() { return absentCount; }
        public double getAbsencePercentage() { return absencePercentage; }

        public boolean isHighAbsence() {
            return absencePercentage > HIGH_ABSENCE_PERCENT;
        }
    }

    public static class StudentReportRow {
        private final int courseId;
        private final String courseCode;
        private final String courseName;
        private final int totalClosedSessions;
        private final int presentCount;
        private final int absentCount;
        private final double absencePercentage;

        public StudentReportRow(int courseId, String courseCode, String courseName,
                                int totalClosedSessions, int presentCount, int absentCount) {
            this.courseId = courseId;
            this.courseCode = courseCode;
            this.courseName = courseName;
            this.totalClosedSessions = totalClosedSessions;
            this.presentCount = presentCount;
            this.absentCount = absentCount;
            int recordedTotal = presentCount + absentCount;
            if (recordedTotal == 0) {
                this.absencePercentage = 0.0;
            } else {
                this.absencePercentage = (absentCount * 100.0) / recordedTotal;
            }
        }

        public int getCourseId() { return courseId; }
        public String getCourseCode() { return courseCode; }
        public String getCourseName() { return courseName; }
        public int getTotalClosedSessions() { return totalClosedSessions; }
        public int getPresentCount() { return presentCount; }
        public int getAbsentCount() { return absentCount; }
        public double getAbsencePercentage() { return absencePercentage; }

        public boolean isHighAbsence() {
            return absencePercentage > HIGH_ABSENCE_PERCENT;
        }
    }

    public List<CourseReportRow> getCourseReport(int courseId) throws SQLException {
        List<CourseReportRow> rows = new ArrayList<CourseReportRow>();
        String sql = "SELECT st.student_id, st.name, "
                + "COUNT(s.session_id) AS total_closed, "
                + "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present_count, "
                + "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absent_count "
                + "FROM student_courses sc "
                + "JOIN students st ON st.student_id = sc.student_id "
                + "LEFT JOIN sessions s ON s.course_id = sc.course_id AND s.status = 'Closed' "
                + "LEFT JOIN attendance a ON a.session_id = s.session_id AND a.student_id = st.student_id "
                + "WHERE sc.course_id = ? "
                + "GROUP BY st.student_id, st.name "
                + "ORDER BY st.student_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new CourseReportRow(
                            rs.getInt("student_id"),
                            rs.getString("name"),
                            rs.getInt("total_closed"),
                            rs.getInt("present_count"),
                            rs.getInt("absent_count")
                    ));
                }
            }
        }
        return rows;
    }

    public List<StudentReportRow> getStudentReport(int studentId) throws SQLException {
        List<StudentReportRow> rows = new ArrayList<StudentReportRow>();
        String sql = "SELECT c.course_id, c.course_code, c.course_name, "
                + "COUNT(s.session_id) AS total_closed, "
                + "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present_count, "
                + "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absent_count "
                + "FROM student_courses sc "
                + "JOIN courses c ON c.course_id = sc.course_id "
                + "LEFT JOIN sessions s ON s.course_id = sc.course_id AND s.status = 'Closed' "
                + "LEFT JOIN attendance a ON a.session_id = s.session_id AND a.student_id = sc.student_id "
                + "WHERE sc.student_id = ? "
                + "GROUP BY c.course_id, c.course_code, c.course_name "
                + "ORDER BY c.course_id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new StudentReportRow(
                            rs.getInt("course_id"),
                            rs.getString("course_code"),
                            rs.getString("course_name"),
                            rs.getInt("total_closed"),
                            rs.getInt("present_count"),
                            rs.getInt("absent_count")
                    ));
                }
            }
        }
        return rows;
    }
}
