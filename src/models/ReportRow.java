package models;

/**
 * Represents one row of a course attendance report for a student.
 */
public class ReportRow {
    private int studentId;
    private String studentName;
    private int courseId;
    private String courseCode;
    private String courseName;
    private int countedSessions;
    private int absenceCount;
    private int presentCount;
    private double absencePercentage;
    private boolean atRisk;

    public ReportRow() {
    }

    public ReportRow(int studentId, String studentName, int courseId, String courseCode,
                     String courseName, int countedSessions, int absenceCount, int presentCount) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseId = courseId;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.countedSessions = countedSessions;
        this.absenceCount = absenceCount;
        this.presentCount = presentCount;
        if (countedSessions > 0) {
            this.absencePercentage = ((double) absenceCount / (double) countedSessions) * 100.0;
            // Strictly greater than 25% is Warning / At Risk; exactly 25% is not.
            this.atRisk = this.absencePercentage > 25.0;
        } else {
            this.absencePercentage = 0.0;
            this.atRisk = false;
        }
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public int getCountedSessions() {
        return countedSessions;
    }

    public int getAbsenceCount() {
        return absenceCount;
    }

    public int getPresentCount() {
        return presentCount;
    }

    public double getAbsencePercentage() {
        return absencePercentage;
    }

    public boolean isAtRisk() {
        return atRisk;
    }

    public String getFormattedPercentage() {
        if (countedSessions == 0) {
            return "N/A";
        }
        return String.format("%.1f%%", absencePercentage);
    }

    public String getStatusLabel() {
        if (countedSessions == 0) {
            return "No Sessions";
        }
        return atRisk ? "Warning" : "Good";
    }
}
