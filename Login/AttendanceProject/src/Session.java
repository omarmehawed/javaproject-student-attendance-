public class Session {
    private int id;
    private int courseId;
    private String date;   // e.g. 2026-12-11
    private String topic;

    public Session() {}

    public Session(int id, int courseId, String date, String topic) {
        this.id = id;
        this.courseId = courseId;
        this.date = date;
        this.topic = topic;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCourseId() { return courseId; }
    public void setCourseId(int courseId) { this.courseId = courseId; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    @Override
    public String toString() {
        return "Session{id=" + id + ", courseId=" + courseId + ", date='" + date + "', topic='" + topic + "'}";
    }
}
