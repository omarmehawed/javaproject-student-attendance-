package models;

/**
 * Represents a single attendance record from the attendance table.
 */
public class Attendance {
    private int attendanceId;
    private int studentId;
    private int sessionId;
    private AttendanceStatus status;
    private String recordedAt;
    private String ipAddress;

    // Optional display field
    private String studentName;

    public Attendance() {
        this.status = AttendanceStatus.ABSENT;
    }

    public Attendance(int attendanceId, int studentId, int sessionId,
                      AttendanceStatus status, String recordedAt, String ipAddress) {
        this.attendanceId = attendanceId;
        this.studentId = studentId;
        this.sessionId = sessionId;
        this.status = status;
        this.recordedAt = recordedAt;
        this.ipAddress = ipAddress;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSessionId() {
        return sessionId;
    }

    public void setSessionId(int sessionId) {
        this.sessionId = sessionId;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public String getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(String recordedAt) {
        this.recordedAt = recordedAt;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
}
