/*
 * Purpose: Abstract base class representing a university person (Student or Teacher).
 * Owner: <teammate name>
 */
package model;

public abstract class Person {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String department;
    private String username;
    private String password;

    public Person() {}

    public Person(int id, String name, String email, String phone,
                  String department, String username, String password) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.department = department;
        this.username = username;
        this.password = password;
    }

    // Polymorphic role method overridden by Student and Teacher.
    public abstract String getRole();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        Person other = (Person) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return getRole() + "{id=" + id + ", name='" + name + "', email='" + email
                + "', department='" + department + "', username='" + username + "'}";
    }
}
