package models;

/**
 * Represents a teacher record from the teachers table.
 */
public class Teacher extends Person {
    private int teacherId;

    public Teacher() {
    }

    public Teacher(int teacherId, String name, String email, String phone,
                   String department, String username, String password) {
        super(name, email, phone, department, username, password);
        this.teacherId = teacherId;
    }

    @Override
    public String getRole() {
        return "Teacher";
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    @Override
    public String toString() {
        return teacherId + " - " + getName();
    }
}
