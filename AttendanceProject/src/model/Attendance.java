/*
 * Purpose: Attendance record model matching the attendance table.
 * Owner: <teammate name>
 */
package model;

public class Attendance {
    private int id;
    private int studentId;
    private int sessionId;
    private AttendanceStatus status;
    private String recordedAt;
    private String ipAddress;

    public Attendance() {}

    public Attendance(int id, int studentId, int sessionId, AttendanceStatus status,
                      String recordedAt, String ipAddress) {
        this.id = id;
        this.studentId = studentId;
        this.sessionId = sessionId;
        this.status = status;
        this.recordedAt = recordedAt;
        this.ipAddress = ipAddress;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public AttendanceStatus getStatus() { return status; }
    public void setStatus(AttendanceStatus status) { this.status = status; }

    public String getRecordedAt() { return recordedAt; }
    public void setRecordedAt(String recordedAt) { this.recordedAt = recordedAt; }

    public String getIpAddress() { return ipAddress; }
    public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }

    @Override
    public String toString() {
        return "Attendance{id=" + id + ", studentId=" + studentId + ", sessionId=" + sessionId
                + ", status=" + status + ", recordedAt='" + recordedAt + "'}";
    }
}
