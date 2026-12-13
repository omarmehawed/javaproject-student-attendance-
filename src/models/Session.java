package models;

/**
 * Represents a class session from the sessions table.
 */
public class Session {
    private int sessionId;
    private int courseId;
    private int teacherId;
    private String sessionDate;   // ISO format: YYYY-MM-DD
    private String startTime;     // HH:mm
    private String endTime;       // HH:mm
    private String qrToken;
    private String qrExpiresAt;
    private SessionStatus status;

    // Display helper fields joined from courses and teachers
    private String courseCode;
    private String courseName;
    private String teacherName;

    public Session() {
        this.status = SessionStatus.OPEN;
    }

    public Session(int sessionId, int courseId, int teacherId, String sessionDate,
                   String startTime, String endTime, String qrToken,
                   String qrExpiresAt, SessionStatus status) {
        this.sessionId = sessionId;
        this.courseId = courseId;
        this.teacherId = teacherId;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.qrToken = qrToken;
        this.qrExpiresAt = qrExpiresAt;
        this.status = status;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public String getSessionDate() {
        return sessionDate;
    }

    public void setSessionDate(String sessionDate) {
        this.sessionDate = sessionDate;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getQrToken() {
        return qrToken;
    }

    public void setQrToken(String qrToken) {
        this.qrToken = qrToken;
    }

    public String getQrExpiresAt() {
        return qrExpiresAt;
    }

    public void setQrExpiresAt(String qrExpiresAt) {
        this.qrExpiresAt = qrExpiresAt;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    @Override
    public String toString() {
        String label = "#" + sessionId + " | " + sessionDate + " (" + startTime + "-" + endTime + ")";
        if (status != null) {
            label += " [" + status.name() + "]";
        }
        return label;
    }
}
