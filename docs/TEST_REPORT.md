# Attendly Test Report

**Environment:** Linux, OpenJDK Temurin `21.0.13.1` (compiled with `--release 17`), SQLite JDBC `3.47.1.0`, Live X Display `DISPLAY=:0`.

## 1. Clean Build Verification
- Command: `javac --release 17 -Xlint:unchecked -cp "lib/sqlite-jdbc-3.47.1.0.jar" -d build $(find src -name "*.java")`
- Result: **PASS** (0 errors, 0 warnings; all 28 `.java` files compiled cleanly from scratch).

## 2. Automated Database, DAO, Business Logic & Report Tests (`test/DbSelfTest.java`)
Executed against a clean temporary SQLite database (`/tmp/attendly_self_test.db`):
- **37 / 37 PASS, 0 FAIL**

| Category | Verified Checks | Result |
|---|---|---|
| Schema & Constraints | DB creation, all 7 ERD tables exist, `PRAGMA foreign_keys = ON` | PASS |
| Auth & Security | 0 teachers initially, hard-coded `admin`/`1234` rejected, teacher creation, valid login succeeds, password cleared on returned object, wrong password/username rejected, duplicate teacher email rejected, deleting last teacher blocked | PASS |
| Students CRUD | Add 4 students, duplicate username rejected, search by name, update persisted, delete unreferenced student succeeds, delete enrolled student blocked | PASS |
| Courses & Relations | Add 2 courses, assign teacher, duplicate assignment rejected, enroll 3 students, duplicate enrollment rejected, delete course with sessions blocked | PASS |
| Sessions & Attendance | `end_time <= start_time` rejected, 6 sessions created with unique `ATD-XXXXXX` tokens, attendance saved & re-saved without duplicating `(student_id, session_id)` | PASS |
| Report Math | Open session excluded from denominator; enrollment-date filtering applied; 20.0% = Good; 25.0% = Good (not >25%); 40.0% = At Risk (Warning); 0 closed sessions = `N/A` without divide-by-zero; `getStudentsAtRisk()` returns only the >25% student | PASS |

## 3. Headed Swing UI Smoke Test (`test/UiSmokeTest.java`)
Executed on `DISPLAY=:0` against a clean seeded temporary database (`/tmp/attendly_ui_smoke.db`):
- **11 / 11 PASS**
  - `FirstRunSetupFrame` rendered cleanly (`700x720`) on empty DB.
  - `LoginFrame` rendered cleanly (`640x620`).
  - `MainFrame` rendered cleanly at initial size (`1366x768`) and resized to minimum size (`1100x680`) without layout or runtime exceptions.
  - All 7 panels (`DashboardPanel`, `StudentsPanel`, `TeachersPanel`, `CoursesPanel`, `SessionsPanel`, `AttendancePanel`, `ReportsPanel`) initialized, queried SQLite, and laid out cleanly.

## 4. Clean ZIP Extraction Verification
- `Attendly.zip` extracted into `/tmp/attendly_zip_verify` and compiled + tested from scratch (see Phase 9 handover).

## 5. Honest Scope Note
- Individual manual mouse-clicks through every modal dialog (Add/Edit/Assign/Enroll/Token) were not driven by a UI robot; their underlying DAO methods, validation rules, and parent panels were verified by `DbSelfTest` and `UiSmokeTest`.
