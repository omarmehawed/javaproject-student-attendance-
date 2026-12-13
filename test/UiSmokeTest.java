import dao.AttendanceDAO;
import dao.CourseDAO;
import dao.SessionDAO;
import dao.StudentDAO;
import dao.TeacherDAO;
import database.DBConnection;
import database.DatabaseInitializer;
import models.Attendance;
import models.AttendanceStatus;
import models.Course;
import models.Session;
import models.SessionStatus;
import models.Student;
import models.Teacher;
import ui.FirstRunSetupFrame;
import ui.LoginFrame;
import ui.MainFrame;
import ui.panels.AttendancePanel;
import ui.panels.CoursesPanel;
import ui.panels.DashboardPanel;
import ui.panels.ReportsPanel;
import ui.panels.SessionsPanel;
import ui.panels.StudentsPanel;
import ui.panels.TeachersPanel;

import java.awt.Dimension;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Headed Swing UI smoke test.
 * Launches FirstRunSetupFrame, LoginFrame, and MainFrame + all 7 panels
 * on the live display at 1366x768 and minimum 1100x680 to verify rendering
 * and absence of runtime/layout/SQL exceptions.
 */
public class UiSmokeTest {
    public static void main(String[] args) throws Exception {
        String dbPath = "/tmp/attendly_ui_smoke.db";
        File f = new File(dbPath);
        if (f.exists()) {
            f.delete();
        }
        DBConnection.setDatabasePath(dbPath);
        DatabaseInitializer.initialize();

        // Test 1: FirstRunSetupFrame on empty DB
        SwingUtilities.invokeAndWait(() -> {
            FirstRunSetupFrame setup = new FirstRunSetupFrame();
            setup.setVisible(true);
            setup.validate();
            if (setup.getWidth() < 600 || setup.getHeight() < 640) {
                throw new RuntimeException("FirstRunSetupFrame size too small");
            }
            System.out.println("[PASS] FirstRunSetupFrame rendered (" + setup.getWidth() + "x" + setup.getHeight() + ")");
            setup.dispose();
        });

        // Seed dummy test data
        TeacherDAO teacherDAO = new TeacherDAO();
        StudentDAO studentDAO = new StudentDAO();
        CourseDAO courseDAO = new CourseDAO();
        SessionDAO sessionDAO = new SessionDAO();
        AttendanceDAO attendanceDAO = new AttendanceDAO();

        Teacher teacher = new Teacher(0, "Dr. Omar Khaled", "omar@univ.edu", "01012345678",
                "Computer Science", "omar.k", "TestPass123");
        int teacherId = teacherDAO.addTeacher(teacher);

        Student st1 = new Student(0, "Hana Mahmoud", "hana@student.edu", "0111", "CS", 2024, "hana24", "pw123");
        Student st2 = new Student(0, "Karim Adel", "karim@student.edu", "0112", "CS", 2024, "karim24", "pw123");
        int st1Id = studentDAO.addStudent(st1);
        int st2Id = studentDAO.addStudent(st2);

        Course c1 = new Course(0, "CS202", "Programming II", "Java Swing & JDBC", 3);
        int c1Id = courseDAO.addCourse(c1);
        courseDAO.assignTeacher(c1Id, teacherId);
        courseDAO.enrollStudent(st1Id, c1Id, "2026-10-01");
        courseDAO.enrollStudent(st2Id, c1Id, "2026-10-01");

        Session ses1 = new Session(0, c1Id, teacherId, "2026-10-05", "09:00", "10:30", null, null, SessionStatus.OPEN);
        int ses1Id = sessionDAO.createSession(ses1);
        List<Attendance> attList = new ArrayList<>();
        attList.add(new Attendance(0, st1Id, ses1Id, AttendanceStatus.PRESENT, null, "127.0.0.1"));
        attList.add(new Attendance(0, st2Id, ses1Id, AttendanceStatus.ABSENT, null, "127.0.0.1"));
        attendanceDAO.saveSessionAttendance(ses1Id, attList);
        sessionDAO.updateSessionStatus(ses1Id, SessionStatus.CLOSED);

        // Test 2: LoginFrame
        SwingUtilities.invokeAndWait(() -> {
            LoginFrame login = new LoginFrame();
            login.setVisible(true);
            login.validate();
            System.out.println("[PASS] LoginFrame rendered (" + login.getWidth() + "x" + login.getHeight() + ")");
            login.dispose();
        });

        // Test 3: MainFrame + all 7 panels at 1366x768 and minimum 1100x680
        Teacher loggedIn = teacherDAO.authenticate("omar.k", "TestPass123");
        if (loggedIn == null) {
            throw new RuntimeException("Authentication failed in UiSmokeTest");
        }

        SwingUtilities.invokeAndWait(() -> {
            MainFrame mainFrame = new MainFrame(loggedIn);
            mainFrame.setVisible(true);
            mainFrame.validate();
            System.out.println("[PASS] MainFrame rendered at initial size ("
                    + mainFrame.getWidth() + "x" + mainFrame.getHeight() + ")");

            JPanel[] panels = {
                new DashboardPanel(),
                new StudentsPanel(),
                new TeachersPanel(loggedIn),
                new CoursesPanel(),
                new SessionsPanel(),
                new AttendancePanel(),
                new ReportsPanel()
            };
            for (int i = 0; i < panels.length; i++) {
                panels[i].setSize(1100, 680);
                panels[i].doLayout();
                System.out.println("[PASS] Panel initialized & laid out: " + panels[i].getClass().getSimpleName());
            }

            mainFrame.setSize(new Dimension(1100, 680));
            mainFrame.validate();
            System.out.println("[PASS] MainFrame resized to minimum size (1100x680) without error");
            mainFrame.dispose();
        });

        f.delete();
        System.out.println("=========================================");
        System.out.println("UiSmokeTest Summary: ALL UI CHECKS PASSED.");
    }
}
