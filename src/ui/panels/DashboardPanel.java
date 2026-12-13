package ui.panels;

import dao.AttendanceDAO;
import dao.CourseDAO;
import dao.ReportDAO;
import dao.SessionDAO;
import dao.StudentDAO;
import models.ReportRow;
import models.Session;
import models.SessionStatus;
import ui.components.AppColors;
import ui.components.AppStyles;
import ui.components.StatCardPanel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Overview Dashboard screen.
 * Displays live database metrics, recent sessions, and students at risk (>25% absence).
 */
public class DashboardPanel extends JPanel {
    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final SessionDAO sessionDAO = new SessionDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    private final StatCardPanel studentsCard = new StatCardPanel(
        "Total Students", "0", "Registered in system", AppColors.PRIMARY_BLUE
    );
    private final StatCardPanel coursesCard = new StatCardPanel(
        "Active Courses", "0", "Available courses", AppColors.TURQUOISE
    );
    private final StatCardPanel sessionsWeekCard = new StatCardPanel(
        "Sessions This Week", "0", "Scheduled Mon - Sun", AppColors.DARK_BLUE
    );
    private final StatCardPanel attendanceRateCard = new StatCardPanel(
        "Overall Attendance", "N/A", "Across recorded sessions", AppColors.SUCCESS
    );

    private final JPanel recentSessionsList = new JPanel();
    private final JPanel atRiskList = new JPanel();

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 18));
        setBackground(AppColors.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setBackground(AppColors.BACKGROUND);
        top.add(AppStyles.createPageHeader(
            "Overview",
            "Live summary of students, courses, recent sessions, and attendance alerts."
        ), BorderLayout.NORTH);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setBackground(AppColors.BACKGROUND);
        statsRow.add(studentsCard);
        statsRow.add(coursesCard);
        statsRow.add(sessionsWeekCard);
        statsRow.add(attendanceRateCard);
        top.add(statsRow, BorderLayout.CENTER);
        add(top, BorderLayout.NORTH);

        JPanel lowerGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        lowerGrid.setBackground(AppColors.BACKGROUND);
        lowerGrid.add(buildSectionCard("Recent Sessions", recentSessionsList));
        lowerGrid.add(buildSectionCard("Students at Risk (Absence > 25%)", atRiskList));
        add(lowerGrid, BorderLayout.CENTER);

        loadDashboardData();
    }

    private JPanel buildSectionCard(String title, JPanel listBody) {
        JPanel card = AppStyles.createCardPanel();

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppStyles.SECTION_TITLE);
        titleLbl.setForeground(AppColors.PRIMARY_TEXT);
        titleLbl.setBorder(new EmptyBorder(0, 0, 12, 0));
        card.add(titleLbl, BorderLayout.NORTH);

        listBody.setLayout(new BoxLayout(listBody, BoxLayout.Y_AXIS));
        listBody.setBackground(AppColors.SURFACE);
        card.add(AppStyles.createCleanScrollPane(listBody), BorderLayout.CENTER);
        return card;
    }

    private void loadDashboardData() {
        try {
            studentsCard.setValue(String.valueOf(studentDAO.countStudents()));
            coursesCard.setValue(String.valueOf(courseDAO.countCourses()));
            sessionsWeekCard.setValue(String.valueOf(sessionDAO.countSessionsThisWeek()));

            double rate = attendanceDAO.getOverallAttendanceRate();
            if (rate < 0) {
                attendanceRateCard.setValue("N/A");
                attendanceRateCard.setSubtitle("No attendance recorded yet");
            } else {
                attendanceRateCard.setValue(String.format("%.1f%%", rate));
                attendanceRateCard.setSubtitle("Present across all records");
            }

            // Recent sessions
            recentSessionsList.removeAll();
            List<Session> recent = sessionDAO.getRecentSessions(8);
            if (recent.isEmpty()) {
                recentSessionsList.add(AppStyles.createEmptyState("No sessions scheduled yet."));
            } else {
                for (int i = 0; i < recent.size(); i++) {
                    recentSessionsList.add(buildRecentSessionRow(recent.get(i)));
                }
                recentSessionsList.add(Box.createVerticalGlue());
            }

            // Students at risk
            atRiskList.removeAll();
            List<ReportRow> atRisk = reportDAO.getStudentsAtRisk();
            if (atRisk.isEmpty()) {
                atRiskList.add(AppStyles.createEmptyState(
                    "No students currently exceed the 25% absence threshold."
                ));
            } else {
                for (int i = 0; i < atRisk.size(); i++) {
                    atRiskList.add(buildAtRiskRow(atRisk.get(i)));
                }
                atRiskList.add(Box.createVerticalGlue());
            }

            recentSessionsList.revalidate();
            recentSessionsList.repaint();
            atRiskList.revalidate();
            atRiskList.repaint();
        } catch (SQLException ex) {
            System.err.println("Dashboard load error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Could not load dashboard metrics: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel buildRecentSessionRow(Session s) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(AppColors.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(AppColors.SURFACE);
        left.setBorder(new EmptyBorder(8, 4, 8, 4));

        JLabel title = new JLabel(s.getCourseCode() + " — " + s.getCourseName());
        title.setFont(AppStyles.BODY_BOLD);
        title.setForeground(AppColors.PRIMARY_TEXT);

        JLabel meta = new JLabel(s.getSessionDate() + "  |  " + s.getStartTime() + "-" + s.getEndTime()
                + "  |  " + s.getTeacherName());
        meta.setFont(AppStyles.HELPER);
        meta.setForeground(AppColors.SECONDARY_TEXT);

        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(meta);

        boolean isOpen = s.getStatus() == SessionStatus.OPEN;
        JLabel badge = isOpen
                ? AppStyles.createBadge("OPEN", AppColors.COMPLETED_TINT, AppColors.SUCCESS)
                : AppStyles.createBadge("CLOSED", AppColors.TABLE_HEADER_BG, AppColors.SECONDARY_TEXT);

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(AppColors.SURFACE);
        right.setBorder(new EmptyBorder(16, 4, 16, 4));
        right.add(badge, BorderLayout.CENTER);

        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private JPanel buildAtRiskRow(ReportRow r) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(AppColors.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(AppColors.SURFACE);
        left.setBorder(new EmptyBorder(8, 4, 8, 4));

        JLabel title = new JLabel(r.getStudentName() + " (ID: " + r.getStudentId() + ")");
        title.setFont(AppStyles.BODY_BOLD);
        title.setForeground(AppColors.PRIMARY_TEXT);

        JLabel meta = new JLabel(r.getCourseCode() + " — " + r.getAbsenceCount() + " absent of "
                + r.getCountedSessions() + " closed session(s)");
        meta.setFont(AppStyles.HELPER);
        meta.setForeground(AppColors.SECONDARY_TEXT);

        left.add(title);
        left.add(Box.createVerticalStrut(2));
        left.add(meta);

        JLabel badge = AppStyles.createBadge(
            r.getFormattedPercentage() + " Absent",
            AppColors.ERROR_TINT,
            AppColors.DANGER
        );

        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(AppColors.SURFACE);
        right.setBorder(new EmptyBorder(16, 4, 16, 4));
        right.add(badge, BorderLayout.CENTER);

        row.add(left, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }
}
