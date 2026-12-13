import dao.AttendanceDAO;
import dao.CourseDAO;
import dao.ReportDAO;
import dao.SessionDAO;
import dao.StudentDAO;
import dao.TeacherDAO;
import database.DBConnection;
import database.DatabaseInitializer;
import models.Attendance;
import models.AttendanceStatus;
import models.Course;
import models.ReportRow;
import models.Session;
import models.SessionStatus;
import models.Student;
import models.Teacher;

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Automated plain-Java test suite verifying database schema, constraints,
 * authentication, CRUD, relationships, sessions, attendance, and report math.
 */
public class DbSelfTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void check(String name, boolean condition) {
        if (condition) {
            System.out.println("[PASS] " + name);
            passed++;
        } else {
            System.out.println("[FAIL] " + name);
            failed++;
        }
    }

    public static void main(String[] args) throws Exception {
        String testDbPath = "/tmp/attendly_self_test.db";
        File dbFile = new File(testDbPath);
        if (dbFile.exists()) {
            dbFile.delete();
        }
        DBConnection.setDatabasePath(testDbPath);

        // 1. Schema initialization
        DatabaseInitializer.initialize();
        check("Database file created", dbFile.exists() && dbFile.length() > 0);

        String[] expectedTables = {
            "students", "teachers", "courses", "course_teachers",
            "student_courses", "sessions", "attendance"
        };
        int tableCount = 0;
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT name FROM sqlite_master WHERE type='table' AND name = ?")) {
            for (int i = 0; i < expectedTables.length; i++) {
                ps.setString(1, expectedTables[i]);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        tableCount++;
                    }
                }
            }
        }
        check("All 7 ERD tables exist", tableCount == 7);

        TeacherDAO teacherDAO = new TeacherDAO();
        StudentDAO studentDAO = new StudentDAO();
        CourseDAO courseDAO = new CourseDAO();
        SessionDAO sessionDAO = new SessionDAO();
        AttendanceDAO attendanceDAO = new AttendanceDAO();
        ReportDAO reportDAO = new ReportDAO();

        // 2. Authentication & first-run check
        check("Initially 0 teachers", teacherDAO.countTeachers() == 0);
        check("Hard-coded admin/1234 rejected", teacherDAO.authenticate("admin", "1234") == null);

        Teacher t1 = new Teacher(0, "Dr. Sarah Ahmed", "sarah@univ.edu", "01000000001", "CS", "dr.sarah", "Pass@2026");
        int t1Id = teacherDAO.addTeacher(t1);
        check("Add first teacher", t1Id > 0);

        Teacher authOk = teacherDAO.authenticate("dr.sarah", "Pass@2026");
        check("Valid teacher login succeeds", authOk != null && authOk.getTeacherId() == t1Id);
        check("Password not exposed on authenticated Teacher", authOk != null && authOk.getPassword() == null);
        check("Wrong password rejected", teacherDAO.authenticate("dr.sarah", "wrong") == null);
        check("Wrong username rejected", teacherDAO.authenticate("unknown", "Pass@2026") == null);

        boolean dupTeacherRejected = false;
        try {
            teacherDAO.addTeacher(new Teacher(0, "Dup", "sarah@univ.edu", "010", "CS", "dr.sarah2", "pw"));
        } catch (SQLException e) {
            dupTeacherRejected = true;
        }
        check("Duplicate teacher email rejected", dupTeacherRejected);

        boolean lastTeacherDeleteBlocked = false;
        try {
            teacherDAO.deleteTeacher(t1Id);
        } catch (SQLException e) {
            lastTeacherDeleteBlocked = true;
        }
        check("Deleting last teacher account blocked", lastTeacherDeleteBlocked);

        // 3. Students CRUD
        Student s1 = new Student(0, "Ali Hassan", "ali@student.edu", "0111", "CS", 2024, "ali2024", "stud123");
        Student s2 = new Student(0, "Mona Tarek", "mona@student.edu", "0112", "CS", 2024, "mona2024", "stud123");
        Student s3 = new Student(0, "Youssef Adel", "youssef@student.edu", "0113", "IS", 2025, "youssef25", "stud123");
        Student sTemp = new Student(0, "Temp Student", "temp@student.edu", "0114", "CS", 2025, "temp25", "stud123");
        int s1Id = studentDAO.addStudent(s1);
        int s2Id = studentDAO.addStudent(s2);
        int s3Id = studentDAO.addStudent(s3);
        int sTempId = studentDAO.addStudent(sTemp);
        check("Add 4 students", studentDAO.countStudents() == 4);

        boolean dupStudentRejected = false;
        try {
            studentDAO.addStudent(new Student(0, "Dup", "other@student.edu", "011", "CS", 2024, "ali2024", "pw"));
        } catch (SQLException e) {
            dupStudentRejected = true;
        }
        check("Duplicate student username rejected", dupStudentRejected);

        check("Search student by name", studentDAO.searchStudents("Mona").size() == 1);
        sTemp.setName("Temp Updated");
        studentDAO.updateStudent(sTemp, false);
        check("Update student persisted", "Temp Updated".equals(studentDAO.getStudentById(sTempId).getName()));
        check("Delete unreferenced student succeeds", studentDAO.deleteStudent(sTempId));

        // 4. Courses, teacher assignments, student enrollments
        Course c1 = new Course(0, "CS201", "Object-Oriented Programming", "Java OOP & Swing", 3);
        Course cEmpty = new Course(0, "CS101", "Intro to CS", "Foundations", 2);
        int c1Id = courseDAO.addCourse(c1);
        int cEmptyId = courseDAO.addCourse(cEmpty);
        check("Add 2 courses", courseDAO.countCourses() == 2);

        courseDAO.assignTeacher(c1Id, t1Id);
        check("Assign teacher to course", courseDAO.getAssignedTeachers(c1Id).size() == 1);

        boolean dupAssignRejected = false;
        try {
            courseDAO.assignTeacher(c1Id, t1Id);
        } catch (SQLException e) {
            dupAssignRejected = true;
        }
        check("Duplicate teacher-course assignment rejected", dupAssignRejected);

        courseDAO.enrollStudent(s1Id, c1Id, "2026-10-01");
        courseDAO.enrollStudent(s2Id, c1Id, "2026-10-05"); // enrolled after session 1!
        courseDAO.enrollStudent(s3Id, c1Id, "2026-10-01");
        courseDAO.enrollStudent(s1Id, cEmptyId, "2026-10-01");
        check("Enrolled students count in CS201", courseDAO.getEnrolledStudents(c1Id).size() == 3);

        boolean dupEnrollRejected = false;
        try {
            courseDAO.enrollStudent(s1Id, c1Id, "2026-10-01");
        } catch (SQLException e) {
            dupEnrollRejected = true;
        }
        check("Duplicate student-course enrollment rejected", dupEnrollRejected);

        boolean deleteEnrolledStudentBlocked = false;
        try {
            studentDAO.deleteStudent(s1Id);
        } catch (SQLException e) {
            deleteEnrolledStudentBlocked = true;
        }
        check("Deleting student with enrollment history blocked", deleteEnrolledStudentBlocked);

        // 5. Sessions & validation
        boolean invalidTimeRejected = false;
        try {
            sessionDAO.createSession(new Session(0, c1Id, t1Id, "2026-10-02", "11:00", "10:00", null, null, SessionStatus.OPEN));
        } catch (SQLException e) {
            invalidTimeRejected = true;
        }
        check("Session with end_time <= start_time rejected", invalidTimeRejected);

        // Create 5 closed sessions + 1 open session
        String[] dates = {"2026-10-02", "2026-10-06", "2026-10-08", "2026-10-10", "2026-10-12", "2026-10-14"};
        int[] sesIds = new int[dates.length];
        for (int i = 0; i < dates.length; i++) {
            Session ses = new Session(0, c1Id, t1Id, dates[i], "09:00", "10:30", null, null, SessionStatus.OPEN);
            sesIds[i] = sessionDAO.createSession(ses);
            check("Session " + (i + 1) + " created with token " + ses.getQrToken(),
                sesIds[i] > 0 && ses.getQrToken() != null && ses.getQrToken().startsWith("ATD-"));
        }

        // Mark attendance:
        // s1 (enrolled 10-01 -> 5 closed sessions): 1 absent, 4 present => 20.0% (Good)
        // s2 (enrolled 10-05 -> 4 closed sessions: #2..#5): 1 absent, 3 present => 25.0% (Good, NOT > 25%)
        // s3 (enrolled 10-01 -> 5 closed sessions): 2 absent, 3 present => 40.0% (Warning / At Risk)
        AttendanceStatus[][] matrix = {
            {AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.ABSENT},  // ses 0 (10-02)
            {AttendanceStatus.ABSENT,  AttendanceStatus.ABSENT,  AttendanceStatus.ABSENT},  // ses 1 (10-06)
            {AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT}, // ses 2 (10-08)
            {AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT}, // ses 3 (10-10)
            {AttendanceStatus.PRESENT, AttendanceStatus.PRESENT, AttendanceStatus.PRESENT}, // ses 4 (10-12)
            {AttendanceStatus.ABSENT,  AttendanceStatus.ABSENT,  AttendanceStatus.ABSENT}   // ses 5 (10-14, stays OPEN)
        };
        int[] studentIds = {s1Id, s2Id, s3Id};

        for (int i = 0; i < dates.length; i++) {
            List<Attendance> batch = new ArrayList<>();
            for (int j = 0; j < studentIds.length; j++) {
                batch.add(new Attendance(0, studentIds[j], sesIds[i], matrix[i][j], null, "127.0.0.1"));
            }
            attendanceDAO.saveSessionAttendance(sesIds[i], batch);
        }

        // Re-save session 0 to verify upsert prevents duplicates
        List<Attendance> resave = new ArrayList<>();
        resave.add(new Attendance(0, s1Id, sesIds[0], AttendanceStatus.PRESENT, null, "127.0.0.1"));
        attendanceDAO.saveSessionAttendance(sesIds[0], resave);
        check("Upsert prevents duplicate (student_id, session_id)",
            attendanceDAO.getAttendanceBySession(sesIds[0]).size() == 3);

        // Close first 5 sessions; leave session 5 OPEN
        for (int i = 0; i < 5; i++) {
            sessionDAO.updateSessionStatus(sesIds[i], SessionStatus.CLOSED);
        }

        // 6. Report math verification
        List<ReportRow> report = reportDAO.getCourseReport(c1Id, "");
        check("Course report has 3 enrolled students", report.size() == 3);
        ReportRow r1 = report.get(0);
        ReportRow r2 = report.get(1);
        ReportRow r3 = report.get(2);

        check("Student 1: 5 closed sessions, 1 absence, 20.0%, NOT at risk",
            r1.getCountedSessions() == 5 && r1.getAbsenceCount() == 1
                && Math.abs(r1.getAbsencePercentage() - 20.0) < 0.01 && !r1.isAtRisk());
        check("Student 2: 4 closed sessions after enrollment, 1 absence, 25.0%, NOT at risk",
            r2.getCountedSessions() == 4 && r2.getAbsenceCount() == 1
                && Math.abs(r2.getAbsencePercentage() - 25.0) < 0.01 && !r2.isAtRisk());
        check("Student 3: 5 closed sessions, 2 absences, 40.0%, AT RISK",
            r3.getCountedSessions() == 5 && r3.getAbsenceCount() == 2
                && Math.abs(r3.getAbsencePercentage() - 40.0) < 0.01 && r3.isAtRisk());

        List<ReportRow> zeroReport = reportDAO.getCourseReport(cEmptyId, "");
        check("Zero closed sessions handled safely without divide-by-zero",
            zeroReport.size() == 1 && zeroReport.get(0).getCountedSessions() == 0
                && "N/A".equals(zeroReport.get(0).getFormattedPercentage()));

        List<ReportRow> atRisk = reportDAO.getStudentsAtRisk();
        check("Students at risk returns only Student 3", atRisk.size() == 1 && atRisk.get(0).getStudentId() == s3Id);

        boolean deleteCourseWithSessionsBlocked = false;
        try {
            courseDAO.deleteCourse(c1Id);
        } catch (SQLException e) {
            deleteCourseWithSessionsBlocked = true;
        }
        check("Deleting course with sessions blocked", deleteCourseWithSessionsBlocked);

        // Clean up temp test db
        dbFile.delete();

        System.out.println("=========================================");
        System.out.println("DbSelfTest Summary: " + passed + " passed, " + failed + " failed.");
        if (failed > 0) {
            System.exit(1);
        }
    }
}
