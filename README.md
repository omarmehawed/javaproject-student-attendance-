# Attendly — Student Attendance Management System

Attendly is a Java Swing + JDBC + SQLite desktop application for managing students, teachers, courses, course enrollments, class sessions, attendance records, and attendance reports (highlighting students with >25% absence).

## Prerequisites

- **JDK 17 or newer** (developed and verified on OpenJDK Temurin `21.0.13.1`, compiled with `--release 17`).
- **SQLite JDBC Driver:** included at `lib/sqlite-jdbc-3.47.1.0.jar` (no other external libraries required).

## Quick Start

### Linux / macOS

```bash
chmod +x run.sh
./run.sh
```

Or compile and run manually from the project root:

```bash
mkdir -p build
javac --release 17 -cp "lib/sqlite-jdbc-3.47.1.0.jar" -d build $(find src -name "*.java")
java -cp "build:lib/sqlite-jdbc-3.47.1.0.jar" Main
```

*(If `javac`/`java` are not on your `PATH`, set `JAVA_HOME` or invoke `~/.local/jdk/bin/javac` and `~/.local/jdk/bin/java`.)*

### Windows

Double-click `run.bat` or run in Command Prompt from the project root:

```bat
run.bat
```

## Database Setup & First-Run Account Creation

1. On first launch, Attendly automatically creates `database/attendance.db` with all 7 required tables, primary keys, foreign keys (`PRAGMA foreign_keys = ON`), and uniqueness constraints.
2. There are **no hard-coded credentials**. When the `teachers` table is empty, Attendly automatically opens the **First-Run Setup** screen so you can create the initial teacher account.
3. After creating the account, Attendly opens the **Sign In** screen where you log in with the username and password you just created.

## Key Features

- **Overview Dashboard:** Live database counts (Total Students, Active Courses, Sessions This Week, Overall Attendance Rate), Recent Sessions, and Students at Risk (> 25% absence).
- **Students Management:** Add, search, edit, and safely delete students (blocks deletion if enrollment or attendance history exists).
- **Teachers Management:** Add, search, edit, and safely delete teacher accounts (passwords are hashed with SHA-256 and never displayed).
- **Courses Management:** Add/edit/delete courses, assign teachers (`course_teachers`), and enroll students (`student_courses`) with duplicate protection.
- **Sessions Management:** Create class sessions with date/time validation, generate unique attendance tokens (`ATD-XXXXXX`), view token details, and open/close sessions.
- **Attendance Management:** Select a course and session, mark enrolled students Present or Absent (defaults to Absent), save atomically without duplicates, and lock routine edits once a session is Closed (with controlled unlock confirmation).
- **Attendance Reports:** Filter by course and student; counts only `CLOSED` sessions on or after each student's enrollment date; highlights absence strictly greater than `25%` in red.

## Documentation

- [Starter Audit](docs/STARTER_AUDIT.md)
- [Database Schema](docs/DATABASE_SCHEMA.md)
- [Course Concept Mapping](docs/COURSE_CONCEPT_MAPPING.md)
- [User Guide](docs/USER_GUIDE.md)
- [Test Report](docs/TEST_REPORT.md)

## Known Limitation (QR Scanning)

The schema preserves the `qr_token` and `qr_expires_at` fields and Attendly generates and displays a unique session attendance token. Mobile phone QR scanning and network sync are outside the scope of this local Java Swing + SQLite desktop application.

## Troubleshooting

- **`javac: command not found`:** Install JDK 17+ or set `JAVA_HOME` to your JDK installation directory.
- **`SQLite JDBC driver not found`:** Make sure you run commands from the project root so `lib/sqlite-jdbc-3.47.1.0.jar` is on the classpath.
- **Cannot delete a student/teacher/course:** Referential integrity (`ON DELETE RESTRICT`) prevents deleting records with enrollments, assignments, sessions, or attendance history.
