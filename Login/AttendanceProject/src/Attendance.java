public class Attendance {
    private int id;
    private int studentId;
    private int sessionId;
    private boolean present;

    public Attendance() {}

    public Attendance(int id, int studentId, int sessionId, boolean present) {
        this.id = id;
        this.studentId = studentId;
        this.sessionId = sessionId;
        this.present = present;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }
    public boolean isPresent() { return present; }
    public void setPresent(boolean present) { this.present = present; }

    @Override
    public String toString() {
        return "Attendance{id=" + id + ", studentId=" + studentId + ", sessionId=" + sessionId + ", present=" + present + "}";
    }
}
