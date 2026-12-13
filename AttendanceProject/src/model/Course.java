/*
 * Purpose: Course model matching the courses table.
 * Owner: <teammate name>
 */
package model;

public class Course {
    private int id;
    private String courseCode;
    private String courseName;
    private String description;
    private int creditHours;

    public Course() {}

    public Course(int id, String courseCode, String courseName, String description, int creditHours) {
        this.id = id;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.description = description;
        this.creditHours = creditHours;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCreditHours() { return creditHours; }
    public void setCreditHours(int creditHours) { this.creditHours = creditHours; }

    @Override
    public String toString() {
        return "Course{id=" + id + ", code='" + courseCode + "', name='" + courseName
                + "', creditHours=" + creditHours + "}";
    }
}
