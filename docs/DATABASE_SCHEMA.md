# Attendly Database Schema

Database engine: **SQLite** (local file at `database/attendance.db`, initialized automatically by `database.DatabaseInitializer`).
Foreign key enforcement (`PRAGMA foreign_keys = ON`) is enabled on every connection in `database.DBConnection`.

> **ERD Note:** The Assignment 2 PDF was not present in the workspace during implementation, so the seven tables and columns below follow the exact entities and field specification provided in Section 5 of the project requirements.

## Tables

### 1. `students`
| Column | Type & Constraints | Description |
|---|---|---|
| `student_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique student identifier |
| `name` | `TEXT NOT NULL` | Full name |
| `email` | `TEXT NOT NULL UNIQUE` | Student email address |
| `phone` | `TEXT` | Contact phone number |
| `department` | `TEXT NOT NULL` | Academic department |
| `enrollment_year` | `INTEGER NOT NULL` | Year enrolled (e.g. 2024) |
| `username` | `TEXT NOT NULL UNIQUE` | Unique login username |
| `password` | `TEXT NOT NULL` | SHA-256 hashed password |

### 2. `teachers`
| Column | Type & Constraints | Description |
|---|---|---|
| `teacher_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique teacher identifier |
| `name` | `TEXT NOT NULL` | Full name |
| `email` | `TEXT NOT NULL UNIQUE` | Teacher email address |
| `phone` | `TEXT` | Contact phone number |
| `department` | `TEXT NOT NULL` | Academic department |
| `username` | `TEXT NOT NULL UNIQUE` | Unique login username (used for Attendly sign-in) |
| `password` | `TEXT NOT NULL` | SHA-256 hashed password |

### 3. `courses`
| Column | Type & Constraints | Description |
|---|---|---|
| `course_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique course identifier |
| `course_code` | `TEXT NOT NULL UNIQUE` | Course code (e.g. `CS201`) |
| `course_name` | `TEXT NOT NULL` | Course title |
| `description` | `TEXT` | Course description |
| `credit_hours` | `INTEGER NOT NULL CHECK (credit_hours > 0)` | Credit hours |

### 4. `course_teachers`
| Column | Type & Constraints | Description |
|---|---|---|
| `assignment_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique assignment ID |
| `course_id` | `INTEGER NOT NULL REFERENCES courses(course_id) ON DELETE RESTRICT` | Assigned course |
| `teacher_id` | `INTEGER NOT NULL REFERENCES teachers(teacher_id) ON DELETE RESTRICT` | Assigned teacher |
| Constraint | `UNIQUE (course_id, teacher_id)` | Prevents duplicate teacher-course assignments |

### 5. `student_courses`
| Column | Type & Constraints | Description |
|---|---|---|
| `enrollment_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique enrollment ID |
| `student_id` | `INTEGER NOT NULL REFERENCES students(student_id) ON DELETE RESTRICT` | Enrolled student |
| `course_id` | `INTEGER NOT NULL REFERENCES courses(course_id) ON DELETE RESTRICT` | Enrolled course |
| `enrolled_at` | `TEXT NOT NULL` | Enrollment date (`YYYY-MM-DD`), used by reports |
| Constraint | `UNIQUE (student_id, course_id)` | Prevents duplicate student enrollment |

### 6. `sessions`
| Column | Type & Constraints | Description |
|---|---|---|
| `session_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique session ID |
| `course_id` | `INTEGER NOT NULL REFERENCES courses(course_id) ON DELETE RESTRICT` | Course |
| `teacher_id` | `INTEGER NOT NULL REFERENCES teachers(teacher_id) ON DELETE RESTRICT` | Session teacher |
| `session_date` | `TEXT NOT NULL` | ISO date (`YYYY-MM-DD`) |
| `start_time` | `TEXT NOT NULL` | Start time (`HH:mm`) |
| `end_time` | `TEXT NOT NULL` | End time (`HH:mm`, validated strictly after `start_time`) |
| `qr_token` | `TEXT NOT NULL UNIQUE` | Unique generated attendance token (`ATD-XXXXXX`) |
| `qr_expires_at` | `TEXT` | Expiration timestamp (`YYYY-MM-DD HH:mm`) |
| `status` | `TEXT NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'CLOSED'))` | Session state |

### 7. `attendance`
| Column | Type & Constraints | Description |
|---|---|---|
| `attendance_id` | `INTEGER PRIMARY KEY AUTOINCREMENT` | Unique attendance record ID |
| `student_id` | `INTEGER NOT NULL REFERENCES students(student_id) ON DELETE RESTRICT` | Student |
| `session_id` | `INTEGER NOT NULL REFERENCES sessions(session_id) ON DELETE RESTRICT` | Session |
| `status` | `TEXT NOT NULL CHECK (status IN ('PRESENT', 'ABSENT'))` | Attendance status |
| `recorded_at` | `TEXT NOT NULL` | Timestamp (`yyyy-MM-dd HH:mm:ss`) |
| `ip_address` | `TEXT` | Optional client IP (`127.0.0.1` for local desktop entry) |
| Constraint | `UNIQUE (student_id, session_id)` | Guarantees one record per student per session |
