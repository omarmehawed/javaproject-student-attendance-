# Programming (2) Course Concept Mapping

This document maps Attendly's implementation back to the Java concepts covered in the Programming (2) lecture pack (`ilovepdf_merged.md`).

| Course Topic | Where Used in Attendly | Explanation |
|---|---|---|
| **Variables, Data Types, Conditions, Loops** | All `dao/*` and `ui/panels/*` classes | Standard `int`, `double`, `boolean`, `String`, `if`/`else`, `for` loops, and `while (rs.next())` loops. No Java Streams or `Optional`. |
| **Encapsulation (private fields, getters/setters)** | `models/Person.java`, `Student.java`, `Teacher.java`, `Course.java`, `Session.java`, `Attendance.java`, `ReportRow.java` | All entity attributes are `private` with public constructors, getters, and setters. |
| **Abstraction, Inheritance, Polymorphism** | `models/Person.java` (abstract) → `Student.java`, `Teacher.java` | `Person` defines shared fields and `abstract String getRole()`, overridden by `Student` and `Teacher`. |
| **Enums** | `models/SessionStatus.java` (`OPEN`, `CLOSED`), `models/AttendanceStatus.java` (`PRESENT`, `ABSENT`) | Type-safe status values replacing error-prone raw strings. |
| **Collections (`List` / `ArrayList`)** | All `dao/*.java` return `List<...>` backed by `ArrayList` | Stores query results for students, teachers, courses, sessions, attendance rows, and report rows. |
| **Date & Time API (`LocalDate`, `LocalTime`, `LocalDateTime`, `DateTimeFormatter`)** | `dao/SessionDAO.java`, `dao/AttendanceDAO.java`, `dao/CourseDAO.java`, `ui/MainFrame.java` | Parses and validates session dates/times (`end.isAfter(start)`), computes current week range, formats header dates and attendance timestamps. |
| **Exception Handling & Try-With-Resources** | `database/DBConnection.java`, `DatabaseInitializer.java`, all `dao/*.java`, `ui/*` | Every JDBC `Connection`, `Statement`, `PreparedStatement`, and `ResultSet` is closed via try-with-resources; SQL errors are caught and shown as user-friendly `JOptionPane` messages without crashing. |
| **Swing GUI (`JFrame`, `JPanel`, `JButton`, `JLabel`, `JTextField`, `JOptionPane`)** | `ui/LoginFrame.java`, `FirstRunSetupFrame.java`, `MainFrame.java`, `ui/panels/*.java`, `ui/components/*.java` | Single-window desktop shell with panel replacement (`removeAll()`, `add(...)`, `revalidate()`, `repaint()`). Lists use `JPanel` rows instead of `JTable`. |
| **JDBC (`DriverManager`, `Connection`, `Statement`, `PreparedStatement`, `ResultSet`, `executeQuery`, `executeUpdate`)** | `database/DBConnection.java`, `DatabaseInitializer.java`, `dao/*.java` | All user-supplied values are bound via `PreparedStatement` parameters (`?`), never concatenated into SQL strings. |
| **Documented Extras** | `database/PasswordUtil.java` (SHA-256 via `java.security.MessageDigest`), standard Swing `JPasswordField`, `JComboBox`, `JScrollPane`, `JRadioButton`, `JTextArea`, `JDialog` | Kept minimal and limited strictly to standard JDK APIs (only external JAR is `sqlite-jdbc`). |
