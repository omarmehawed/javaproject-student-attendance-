/*
 * Purpose: Teacher entity extending Person.
 * Owner: <teammate name>
 */
package model;

public class Teacher extends Person {

    public Teacher() {
        super();
    }

    public Teacher(int id, String name, String email, String phone,
                   String department, String username, String password) {
        super(id, name, email, phone, department, username, password);
    }

    @Override
    public String getRole() {
        return "Teacher";
    }

    @Override
    public String toString() {
        return "Teacher{id=" + getId() + ", name='" + getName() + "', email='" + getEmail()
                + "', department='" + getDepartment() + "'}";
    }
}
