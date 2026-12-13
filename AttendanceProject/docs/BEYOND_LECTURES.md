# Classes and APIs Used Beyond Core Lectures

This project stays strictly inside the Java OOP, Collections, Exceptions, Files, Swing, and JDBC topics taught in the course. Every class or API not shown directly on a lecture slide is listed below with a one-line justification and where it is used.

| Class / API | Where Used | Justification |
|---|---|---|
| `java.awt.CardLayout` | `MainFrame`, `StudentsPanel`, `CoursesPanel`, `SessionsPanel` | Standard layout manager used to switch module panels and inline Add/Edit forms inside one desktop window without `JDialog`. |
| `java.awt.BorderLayout`, `GridLayout`, `FlowLayout`, `GridBagLayout`, `javax.swing.BoxLayout`, `javax.swing.Box` | `UiStyle`, `LoginFrame`, `MainFrame`, all `*Panel` classes | Standard Swing layout managers required to arrange the sidebar, top bar, KPI cards, and pixel-aligned custom tables without `JTable`. |
| `javax.swing.JScrollPane` | `UiStyle`, all `*Panel` classes | Allows long tables and rosters to scroll cleanly inside the `1366 x 768` window. |
| `javax.swing.ImageIcon` | `UiStyle`, `LoginFrame`, `MainFrame`, all `*Panel` classes | Loads the 36 PNG icons exported from the Figma design in `assets/`. |
| `java.awt.Graphics2D`, `RenderingHints` | `RoundedPanel`, `RoundedButton` | Isolated `JPanel`/`JButton` subclasses overriding `paintComponent(Graphics)` (Lecture 8) to draw rounded cards, buttons, pills, and avatars. |
| `java.awt.event.MouseAdapter`, `FocusAdapter`, `KeyAdapter` | `RoundedButton`, `UiStyle`, `LoginFrame` | Anonymous inner classes (Lecture 9) implementing hover states, blue input focus borders, and clearing login errors while typing (no lambdas). |
| `java.awt.Color`, `Font`, `Dimension`, `Cursor`, `javax.swing.border.*` | `UiStyle`, `LoginFrame`, `MainFrame`, all `*Panel` classes | Applies the Attendly color palette, Arial typography scale, and borders. |
| `javax.swing.SwingUtilities.invokeLater` | `Main`, `LoginFrame` | Starts the GUI and focuses the username field safely on Swing's Event Dispatch Thread. |
| `com.mysql.cj.jdbc.Driver` (`lib/mysql-connector-j-9.5.0.jar`) | `DBConnection` | MySQL JDBC driver replacing UCanAccess while using the exact same `Class.forName` and `DriverManager.getConnection` API. |
| `java.sql.Date`, `java.sql.Time`, `java.sql.SQLIntegrityConstraintViolationException` | `SessionDAO`, `AttendanceDAO`, `CoursesPanel` | Standard `java.sql` types for binding `LocalDate`/`LocalTime` to MySQL `DATE`/`TIME` columns and handling unique/foreign-key constraint errors. |
| `java.time.DayOfWeek`, `java.time.format.DateTimeFormatter`, `DateTimeParseException` | `MainFrame`, `OverviewPanel`, `SessionsPanel` | Computes the current week for Overview KPIs, formats the top-bar date, and validates typed dates/times. |
