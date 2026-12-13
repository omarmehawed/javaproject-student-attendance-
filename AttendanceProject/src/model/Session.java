/*
 * Purpose: Session model matching the sessions table, using LocalDate and LocalTime.
 * Owner: <teammate name>
 */
package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Session {
    private int id;
    private int courseId;
    private int teacherId;
    private LocalDate sessionDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private String qrToken;
    private String qrCodeImage;
    private String status;

    public Session() {}

    public Session(int id, int courseId, int teacherId, LocalDate sessionDate,
                   LocalTime startTime, LocalTime endTime, String qrToken,
                   String qrCodeImage, String status) {
        this.id = id;
        this.courseId = courseId;
        this.teacherId = teacherId;
        this.sessionDate = sessionDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.qrToken = qrToken;
        this.qrCodeImage = qrCodeImage;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }

    public int getTeacherId() { return teacherId; }
    public void setTeacherId(int teacherId) { this.teacherId = teacherId; }

    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public String getQrToken() { return qrToken; }
    public void setQrToken(String qrToken) { this.qrToken = qrToken; }

    public String getQrCodeImage() { return qrCodeImage; }
    public void setQrCodeImage(String qrCodeImage) { this.qrCodeImage = qrCodeImage; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "Session{id=" + id + ", courseId=" + courseId + ", date=" + sessionDate
                + ", start=" + startTime + ", end=" + endTime + ", status='" + status + "'}";
    }
}
