/*
 * Purpose: Student entity extending Person with enrollment year.
 * Owner: <teammate name>
 */
package model;

public class Student extends Person {
    private int enrollmentYear;

    public Student() {
        super();
    }

    public Student(int id, String name, String email, String phone,
                   String department, int enrollmentYear, String username, String password) {
        super(id, name, email, phone, department, username, password);
        this.enrollmentYear = enrollmentYear;
    }

    @Override
    public String getRole() {
        return "Student";
    }

    public int getEnrollmentYear() { return enrollmentYear; }
    public void setEnrollmentYear(int enrollmentYear) { this.enrollmentYear = enrollmentYear; }

    @Override
    public String toString() {
        return "Student{id=" + getId() + ", name='" + getName() + "', email='" + getEmail()
                + "', department='" + getDepartment() + "', enrollmentYear=" + enrollmentYear + "}";
    }
}
