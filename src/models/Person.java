package models;

/**
 * Abstract base class representing a person in the Attendly system.
 * Demonstrates OOP abstraction, inheritance, and encapsulation for Student and Teacher.
 */
public abstract class Person {
    private String name;
    private String email;
    private String phone;
    private String department;
    private String username;
    private String password;

    public Person() {
    }

    public Person(String name, String email, String phone, String department,
                  String username, String password) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.username = username;
        this.password = password;
    }

    public abstract String getRole();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
