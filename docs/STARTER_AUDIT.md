# Starter Project Audit (`Login.zip` & Workspace Scaffold)

## 1. Files Found in `Login/AttendanceProject/`

| Path | Status | Assessment |
|---|---|---|
| `Login/AttendanceProject/src/Main.java` | 7 lines | Launches `LoginFrame` via `SwingUtilities.invokeLater`. **Reused** as the startup pattern in `src/Main.java`, extended to initialize the SQLite database and launch `FirstRunSetupFrame` when no teacher account exists. |
| `Login/AttendanceProject/src/LoginFrame.java` | 175 lines | Clean card-based Swing login screen (`JFrame`, `JPanel`, `BorderLayout`, `BoxLayout`, `GridBagLayout`, `JTextField`, `JPasswordField`, `JButton`, `JOptionPane`, Enter-to-login default button, Clear Form button). **Reused & upgraded** in `src/ui/LoginFrame.java`. |
| `Login/AttendanceProject/src/MainFrame.java` | 11 lines | Placeholder frame showing only `"Welcome to the main screen"`. **Replaced** with the full Attendly shell (`src/ui/MainFrame.java`) containing persistent Deep Navy sidebar, top header bar, and replaceable content area. |
| `Login/AttendanceProject/src/Student.java` | 25 lines | Basic POJO with `id`, `name`, `email`. **Rewritten** in `src/models/Student.java` to include all assignment ERD fields (`student_id`, `name`, `email`, `phone`, `department`, `enrollment_year`, `username`, `password`). |
| `Login/AttendanceProject/src/Course.java` | 25 lines | Basic POJO with `id`, `name`, `instructor`. **Rewritten** in `src/models/Course.java` to match ERD (`course_id`, `course_code`, `course_name`, `description`, `credit_hours`), moving teacher relationships to `course_teachers`. |
| `Login/AttendanceProject/src/Session.java` | 29 lines | Basic POJO with `id`, `courseId`, `date`, `topic`. **Rewritten** in `src/models/Session.java` to match ERD (`session_id`, `course_id`, `teacher_id`, `session_date`, `start_time`, `end_time`, `qr_token`, `qr_expires_at`, `status`). |
| `Login/AttendanceProject/src/Attendance.java` | 29 lines | Basic POJO with `id`, `studentId`, `sessionId`, `boolean present`. **Rewritten** in `src/models/Attendance.java` to match ERD (`attendance_id`, `student_id`, `session_id`, `status`, `recorded_at`, `ip_address`). |
| `Login/AttendanceProject/out/*.class` | 7 compiled `.class` files | Stale build artifacts. **Excluded** from compilation and from the final project ZIP. All classes are compiled cleanly from `src/` into `build/`. |

## 2. Pre-existing Empty Workspace Files Audited

Before implementation, `src/` contained 14 zero-byte placeholder `.java` files and `database/attendance.db` was a zero-byte file (not a valid SQLite database):
- Removed 0-byte `database/attendance.db` so `DatabaseInitializer` creates a valid SQLite database on first launch.
- Removed 0-byte multi-window frame placeholders (`src/ui/AttendanceFrame.java`, `CoursesFrame.java`, `DashboardFrame.java`, `SessionsFrame.java`, `StudentsFrame.java`, `TeachersFrame.java`) because Attendly uses a single-window `MainFrame` with replaceable content panels (`src/ui/panels/*Panel.java`).
- Kept `Login/AttendanceProject/` untouched in the workspace as the original reference, excluded from compilation and from the final deliverable ZIP.

## 3. Bugs, Placeholders, Missing Parts & Schema Mismatches

1. **Hard-coded authentication:** `LoginFrame.validateCredentials()` checked `"admin".equals(username) && "1234".equals(password)`. **Completely removed** and replaced by database-backed authentication against the `teachers` table using a `PreparedStatement` and SHA-256 password hashing (`PasswordUtil`).
2. **Missing entities & backend:** No `Teacher` model, no `DBConnection`, no `DatabaseInitializer`, no DAO layer, no SQLite JDBC driver JAR, and no CRUD/reporting logic.
3. **ERD mismatches:** Starter models omitted student phone/department/enrollment_year/username/password, course code/description/credit_hours, session teacher_id/start_time/end_time/qr_token/status, and attendance recorded_at/ip_address/enum status; `Course.instructor` was a plain string instead of a `course_teachers` join table.
4. **Branding mismatch:** Starter `LoginFrame` used colors `#0B3D91`, `#2EC4B6`, `#0A3FE0`, `#EEF1F5`. Unified to the approved Attendly palette (`#102A43` Deep Navy, `#2563EB` Primary Blue, `#18A6A6` Turquoise, `#F4F7FB` Background, `#FFFFFF` Surface, `#E2E8F0` Border).

## 4. Course-Compatibility & Minimal Swing Additions Note

Checked against `ilovepdf_merged.md` (Programming 2 lecture pack):
- **Covered in lectures:** Java basics, OOP (encapsulation, constructors, inheritance, polymorphism, abstraction), enums, wrapper classes, `LocalDate`/`LocalTime`/`DateTimeFormatter`, `ArrayList`/`List`, exceptions & try-with-resources, Swing (`JFrame`, `JPanel`, `JButton`, `JLabel`, `JTextField`, `JOptionPane`), JDBC (`DriverManager`, `Connection`, `Statement`, `PreparedStatement`, `ResultSet`, `executeQuery`, `executeUpdate`).
- **Standard Swing additions documented & kept minimal:**
  - `JPasswordField` (already used in starter `LoginFrame.java`).
  - Standard layout managers: `BorderLayout`, `BoxLayout`, `GridBagLayout`, `FlowLayout`, `GridLayout` (several already used in starter `LoginFrame.java`).
  - `JScrollPane` (scrollable lists/forms), `JComboBox` (selecting course/teacher/session), `JRadioButton` + `ButtonGroup` (Present/Absent toggles), `JTextArea` (multi-line course description), `JDialog` (modal Add/Edit/Assign forms).
  - **Not used:** `JTable`, `CardLayout`, custom table models/renderers, Java Streams, `Optional`, records, external UI/ORM frameworks. Lists are built using simple `JPanel` rows and `JLabel`s; navigation swaps panels directly via `removeAll()`, `add(...)`, `revalidate()`, `repaint()`.
- **Database driver:** `lib/sqlite-jdbc-3.47.1.0.jar` (only external dependency, required for SQLite JDBC).
- **Security note:** Password hashing uses standard Java `java.security.MessageDigest` (SHA-256) as a documented enhancement beyond the basic lectures.
