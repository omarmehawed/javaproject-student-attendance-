package models;

/**
 * Represents a student record from the students table.
 */
public class Student extends Person {
    private int studentId;
    private int enrollmentYear;

    public Student() {
    }

    public Student(int studentId, String name, String email, String phone,
                   String department, int enrollmentYear, String username, String password) {
        super(name, email, phone, department, username, password);
        this.studentId = studentId;
        this.enrollmentYear = enrollmentYear;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getEnrollmentYear() {
        return enrollmentYear;
    }

    public void setEnrollmentYear(int enrollmentYear) {
        this.enrollmentYear = enrollmentYear;
    }

    @Override
    public String toString() {
        return studentId + " - " + getName();
    }
}
