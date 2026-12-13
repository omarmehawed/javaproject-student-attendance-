# Test Checklist & Verification Results

Tested with **OpenJDK 21.0.13.1** (`javac -encoding UTF-8 -Xlint:all,-serial`), **MySQL Connector/J 9.5.0**, and a live local MySQL-compatible server (**MariaDB 10.4.28** on `localhost:3306`, touching only `attendance_db`).

## Build, Audit & Packaging Checks

| # | Check | Result | Notes |
|---|---|---|---|
| 1 | Clean build from scratch (`scripts/build.sh`) | PASS | 29 `.java` files compiled with 0 errors and 0 warnings. |
| 2 | Forbidden API grep audit on `src/` | PASS | Zero lambdas (`->`), `::`, `var`, `.stream(`, `Optional`, `JTable`, `JComboBox`, `JList`, `JTabbedPane`, `JDialog`, `Random`, `Thread`, `Timer`, `SwingWorker`, `@SuppressWarnings`, `transient`; only `@Override` annotations. |
| 3 | Assets audit | PASS | 36 PNG icons in `assets/`, every one referenced by code; 2 unused PNGs removed. |
| 4 | Zip extraction test in path containing spaces | PASS | Extracted `AttendanceProject.zip` to a temp directory with spaces, built with `scripts/build.sh`, launched Login + icons, logged in with `admin`/`1234`, opened `MainFrame`, then cleaned up. |
| 5 | Zip cleanliness check (`unzip -l`) | PASS | Single top-level `AttendanceProject/` folder; zero `.class`, `out/`, `Figma UI`, IDE junk, or test files. |

## Database, DAO & Business Logic Tests

| # | Test Case | Result | Notes |
|---|---|---|---|
| 1 | `DatabaseSetup.initialize()` & idempotency | PASS | Creates `attendance_db`, 7 tables, and seeds 1 teacher, 3 courses, 10 students, 19 enrollments, 4 closed sessions, 26 attendance rows without duplicates. |
| 2 | Manual `sql/schema.sql` + `sql/seed.sql` | PASS | Executed cleanly via `mysql` CLI with identical counts. |
| 3 | Teacher login (`admin`/`1234` vs wrong password) | PASS | Valid returns `Teacher`; invalid returns `null` and shows inline error banner. |
| 4 | DB-down handling | PASS | Unreachable MySQL throws `SQLException` cleanly; UI shows `UiStyle.DB_DOWN_MESSAGE`. |
| 5 | Student CRUD, search, duplicate email/username | PASS | Verified `addStudent`, `getStudentById`, `updateStudent`, `deleteStudent`, `searchByName`, `isEmailTaken`, `isUsernameTaken`. |
| 6 | Course CRUD, `Assign Me`, FK `RESTRICT` delete | PASS | Deleting CS101 (has sessions) blocked by FK; deleting sessionless course succeeds. |
| 7 | Enrollment & duplicate enrollment prevention | PASS | Duplicate enrollment rejected; enroll/unenroll updates roster cleanly. |
| 8 | Start session deterministic `qr_token` | PASS | Generates `<course_code>-<yyyy-MM-dd>-<HHmm>` with `Open` status and `NULL` image/IP. |
| 9 | Duplicate attendance & non-enrolled rejection | PASS | Throws `DuplicateAttendanceException` on duplicate; rejects unenrolled students. |
| 10 | Transactional session close | PASS | Sets status `Closed` and auto-inserts 6 `Absent` rows for unmarked CS101 students; blocks further edits. |
| 11 | Report formula & 25% threshold (including late enrollment) | PASS | `absent * 100.0 / (present + absent)` verified on seeded data and late-enrolled student (`100.0%` flagged). |

## UI Fidelity (`docs/ui-check/`)

All 8 screens rendered cleanly at `1366 x 768` on `DISPLAY=:0` and visually verified against the Figma design:
- `01_Login.png`, `02_Overview.png`, `03_Students.png`, `04_Courses.png`, `05_Enrollment.png`, `06_Sessions.png`, `07_Attendance.png`, `08_Reports.png`.

## What Was NOT Executed in This Environment

- **Windows `.bat` scripts (`scripts/build.bat`, `scripts/run.bat`):** Carefully reviewed line-by-line (CRLF line endings, `cd /d "%~dp0.."`, quoted paths for spaces, `-encoding UTF-8`, exit code checks), but not executed natively because this environment runs Linux.
- **Manual mouse clicking through every `JOptionPane` dialog:** All 8 screens were rendered and navigated programmatically on `DISPLAY=:0` and all underlying DAO actions were verified by automated tests; interactive user clicking of every dialog button was not manually performed.
