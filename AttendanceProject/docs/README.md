# Attendly — Student Attendance Management System

A university desktop application built with **Java Swing + JDBC + MySQL** for managing students, courses, enrollments, lecture sessions, attendance recording, and high-absence reports. Built strictly inside the course syllabus using plain `javac` with no build tools or third-party UI frameworks.

## Features

- **Teacher Authentication:** Login via MySQL (`teachers` table) with password visibility toggle and clear database-down diagnostics.
- **Overview Dashboard:** Live KPI cards (Total Students, Active Courses, Sessions This Week, Attendance Rate), Recent Sessions table, and Students at Risk (>25% absence) table.
- **Students Management:** Add, view, edit, delete, filter by name/ID/department/year, email & username uniqueness checks, 8-row pagination.
- **Courses Management:** Add, view, edit, delete (with foreign-key protection when sessions exist), assign current teacher, KPI summary cards.
- **Student Enrollment:** Many-to-many course enrollment/unenrollment with live course rosters and duplicate prevention.
- **Sessions Management:** Start lecture sessions with deterministic `qr_token` (`<course_code>-<yyyy-MM-dd>-<HHmm>`), filter by course/date/status, and close sessions inside a single database transaction that automatically inserts `Absent` rows for unmarked enrolled students.
- **Attendance Management:** Load Open sessions, mark enrolled students Present or Absent, Mark All Present, prevent duplicate attendance via `DuplicateAttendanceException`, block edits on Closed sessions.
- **Attendance Reports:** Filter by course/department/student, view 4 KPI cards, compute `absencePercentage = absent * 100.0 / (present + absent)` over closed sessions, flag students above `25%`, and export to `report.txt`.

## Requirements

1. **JDK 17 or newer** (`javac` and `java` on `PATH`).
2. **MySQL 8.x** or **MariaDB (XAMPP)** running locally on `localhost:3306`.
3. **MySQL JDBC Driver:** `lib/mysql-connector-j-9.5.0.jar` is already included (uses the standard `com.mysql.cj.jdbc.Driver` JDBC API taught in lectures).

## Setup and Run

### Windows
```bat
cd AttendanceProject
scripts\build.bat
scripts\run.bat
```

### Linux / macOS
```bash
cd AttendanceProject
./scripts/build.sh
./scripts/run.sh
```
*(On HiDPI Linux displays, `run.sh` defaults to `UI_SCALE=1.5`. Override if needed: `UI_SCALE=1.0 ./scripts/run.sh`.)*

### Opening in an IDE (Plain Java Project)
> **Important:** Icons in `assets/` are loaded using relative paths (`assets/...`). Always keep the IDE working directory set to the `AttendanceProject/` root folder so all icons load cleanly.

- **IntelliJ IDEA:** Open `AttendanceProject` -> mark `src` as Sources Root -> Project Structure -> Libraries -> add `lib/mysql-connector-j-9.5.0.jar` -> Run `Main`.
- **NetBeans:** New Project -> Java Application with Existing Sources -> Source Package Folders: `AttendanceProject/src` -> Project Properties -> Libraries -> Add JAR `lib/mysql-connector-j-9.5.0.jar` -> Run `Main`.
- **VS Code:** Open `AttendanceProject` -> add `lib/mysql-connector-j-9.5.0.jar` to Referenced Libraries in Java Projects -> Run `Main.java`.

## Default Login Credentials

- **Username:** `admin`
- **Password:** `1234`
- **Teacher Name:** `Admin Teacher`

## Database Setup & Configuration

- **Automatic Setup:** On startup, `DatabaseSetup.initialize()` connects to MySQL, creates `attendance_db` (`utf8mb4`), creates all 7 InnoDB tables if missing, and inserts seed data only if the `teachers` table is empty.
- **Manual Setup:** You can also run `sql/schema.sql` followed by `sql/seed.sql` in MySQL Workbench or the MySQL CLI.
- **Resetting the Database:**
  ```sql
  DROP DATABASE IF EXISTS attendance_db;
  ```
  Then restart the application (or re-run `sql/schema.sql` and `sql/seed.sql`).
- **Changing Connection Settings:** Edit the constants at the top of `src/database/DBConnection.java` (`HOST`, `PORT`, `DATABASE`, `USER`, `PASSWORD`), then rebuild.

## Troubleshooting

- **"Cannot connect to MySQL..."**: Start your MySQL / XAMPP service and verify it listens on port `3306`.
- **Port 3306 busy or different port:** Update `PORT` in `src/database/DBConnection.java` and rebuild.
- **`Public Key Retrieval is not allowed` (MySQL 8.x):** If your MySQL 8 user uses `caching_sha2_password`, update `URL_PARAMS` in `src/database/DBConnection.java` to:
  ```java
  private static final String URL_PARAMS = "?useUnicode=true&characterEncoding=UTF-8&allowPublicKeyRetrieval=true&useSSL=false";
  ```
- **`javac: command not found`:** Install JDK 17+ and ensure its `bin` folder is on your system `PATH` (or set `JAVA_HOME`).

## Project Structure

```text
AttendanceProject/
  README.md
  .gitignore
  src/
    Main.java
    model/      Person.java, Student.java, Teacher.java, Course.java, Session.java,
                Attendance.java, AttendanceStatus.java, DuplicateAttendanceException.java
    database/   DBConnection.java, DatabaseSetup.java
    dao/        TeacherDAO.java, StudentDAO.java, CourseDAO.java, SessionDAO.java,
                AttendanceDAO.java, ReportDAO.java
    gui/        UiStyle.java, RoundedPanel.java, RoundedButton.java, LoginFrame.java,
                MainFrame.java, OverviewPanel.java, StudentsPanel.java, CoursesPanel.java,
                EnrollmentPanel.java, SessionsPanel.java, AttendancePanel.java, ReportsPanel.java
  lib/          mysql-connector-j-9.5.0.jar
  sql/          schema.sql, seed.sql
  assets/       36 PNG icons loaded via ImageIcon
  scripts/      build.bat, run.bat, build.sh, run.sh
  docs/         README.md, FILE_OWNERSHIP.md, BEYOND_LECTURES.md, TEST_CHECKLIST.md, ui-check/
```

## Known Limitations

- **Plain-text passwords:** Passwords are stored in plain text because cryptographic hashing libraries (BCrypt/PBKDF2) are outside the course syllabus.
- **QR code scanning not implemented:** The `sessions.qr_token`, `sessions.qr_code_image`, and `attendance.ip_address` columns match the submitted ER diagram (`qr_token` stores a deterministic code; `qr_code_image` and `ip_address` remain `NULL`).
- **Teacher management not implemented:** Only teacher login is implemented in `TeacherDAO`.

## Future Work

- Generate QR code images for each session and allow students to check in by scanning them.
- Add salted password hashing (e.g., BCrypt) and a Teacher Management CRUD screen.
