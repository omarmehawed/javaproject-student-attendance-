# Attendly User Guide

## 1. First Launch & Account Setup
1. Start Attendly using `./run.sh` (Linux/macOS) or `run.bat` (Windows).
2. On a fresh installation, Attendly creates `database/attendance.db` and opens **First-Run Setup**.
3. Fill in your Full Name, Email, Phone (optional), Department, Username, Password, and Confirm Password, then click **Create Account & Continue**.
4. Sign in on the **Teacher Sign In** screen using your new username and password (press `Enter` or click **Login**).

## 2. Overview Dashboard
- View live counts for **Total Students**, **Active Courses**, **Sessions This Week**, and **Overall Attendance**.
- Review **Recent Sessions** on the left and **Students at Risk (Absence > 25%)** on the right.

## 3. Managing Students & Teachers
- Open **Students** or **Teachers** from the left sidebar.
- Use the search bar to filter by ID, name, email, or department.
- Click **+ Add Student** / **+ Add Teacher** to register new records, or use **Edit** / **Delete** on any row.
- Deleting a student or teacher with existing enrollments, assignments, sessions, or attendance history is automatically blocked to protect academic records.

## 4. Managing Courses, Assignments & Enrollments
- Open **Courses** and click **+ Add Course** to create a course (code, name, credit hours, description).
- Click **Teachers** on a course row to assign or remove teachers (`course_teachers`).
- Click **Enroll** on a course row to enroll students (`student_courses`) with an enrollment date (`YYYY-MM-DD`).

## 5. Creating Sessions & Sharing Attendance Tokens
- Open **Sessions** and click **+ Create Session**.
- Choose the Course, Teacher, Date (`YYYY-MM-DD`), Start Time (`HH:mm`), and End Time (`HH:mm`). End time must be later than start time.
- Attendly automatically generates a unique attendance token (e.g., `ATD-7K9P2M`) and displays it in the token dialog.
- Click **Close Session** when the class finishes so the session counts in reports and locks routine attendance edits.

## 6. Taking Attendance
- Open **Attendance** and select a **Course** and **Session**.
- Enrolled students are listed with **Present** / **Absent** radio buttons (unmarked students default to **Absent**).
- Mark attending students **Present** and click **Save Attendance**.
- If a session is **CLOSED**, editing is locked; click **Unlock Closed Session** and confirm to make a controlled correction.

## 7. Viewing Attendance Reports
- Open **Reports**, select a **Course**, and optionally filter by student ID or name.
- Only **CLOSED** sessions on or after each student's enrollment date are counted.
- Students with absence strictly greater than **25%** are highlighted in red with a **Warning (>25%)** badge (exactly 25.0% is marked **Good**).
