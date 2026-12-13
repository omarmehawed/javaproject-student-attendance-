/*
 * Purpose: Attendly Overview dashboard panel (4 KPI metric cards, Recent Sessions, Students at Risk).
 * Owner: <teammate name>
 */
package gui;

import dao.CourseDAO;
import dao.ReportDAO;
import dao.ReportDAO.CourseReportRow;
import dao.SessionDAO;
import dao.StudentDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import model.Course;
import model.Session;
import model.Student;
import model.Teacher;

public final class OverviewPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final MainFrame mainFrame;
    private final Teacher currentTeacher;
    private final StudentDAO studentDAO = new StudentDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final SessionDAO sessionDAO = new SessionDAO();
    private final ReportDAO reportDAO = new ReportDAO();

    private final JPanel body = new JPanel();

    public OverviewPanel(MainFrame mainFrame, Teacher currentTeacher) {
        this.mainFrame = mainFrame;
        this.currentTeacher = currentTeacher;

        setLayout(new BorderLayout());
        setBackground(UiStyle.WORKSPACE_BG);

        body.setBackground(UiStyle.WORKSPACE_BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(24, 28, 24, 28));

        add(UiStyle.createCleanScrollPane(body), BorderLayout.CENTER);
        refreshData();
    }

    public void refreshData() {
        body.removeAll();

        RoundedButton createSessionBtn = UiStyle.createPrimaryButton("Create Session",
                UiStyle.loadIcon("plus_white.png"));
        createSessionBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.openCreateSession();
            }
        });

        JPanel heading = UiStyle.createPageHeading(
                "Overview",
                "Here's what's happening with attendance across your institution.",
                createSessionBtn);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        body.add(heading);
        body.add(Box.createRigidArea(new Dimension(0, 20)));

        try {
            List<Student> students = studentDAO.getAllStudents();
            List<Course> courses = courseDAO.getAllCourses();

            HashMap<Integer, Course> courseMap = new HashMap<Integer, Course>();
            HashMap<Integer, Student> studentMap = new HashMap<Integer, Student>();
            for (Student s : students) {
                studentMap.put(s.getId(), s);
            }

            List<Session> allSessions = new ArrayList<Session>();
            int totalPresent = 0;
            int totalAbsent = 0;
            HashMap<Integer, int[]> studentTotals = new HashMap<Integer, int[]>();

            for (Course c : courses) {
                courseMap.put(c.getId(), c);
                List<Session> courseSessions = sessionDAO.getSessionsOfCourse(c.getId());
                for (Session s : courseSessions) {
                    allSessions.add(s);
                }
                List<CourseReportRow> report = reportDAO.getCourseReport(c.getId());
                for (CourseReportRow row : report) {
                    totalPresent += row.getPresentCount();
                    totalAbsent += row.getAbsentCount();
                    int[] pair = studentTotals.get(row.getStudentId());
                    if (pair == null) {
                        pair = new int[2];
                        studentTotals.put(row.getStudentId(), pair);
                    }
                    pair[0] += row.getPresentCount();
                    pair[1] += row.getAbsentCount();
                }
            }

            int sessionsThisWeek = countSessionsThisWeek(allSessions);
            String rateText = (totalPresent + totalAbsent == 0)
                    ? "-"
                    : String.format("%.1f%%", (totalPresent * 100.0) / (totalPresent + totalAbsent));

            JPanel metricsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
            metricsGrid.setOpaque(false);
            metricsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 136));
            metricsGrid.add(UiStyle.createMetricCard("Total Students",
                    String.valueOf(students.size()), "students_blue.png", "blue"));
            metricsGrid.add(UiStyle.createMetricCard("Active Courses",
                    String.valueOf(courses.size()), "courses_teal.png", "teal"));
            metricsGrid.add(UiStyle.createMetricCard("Sessions This Week",
                    String.valueOf(sessionsThisWeek), "sessions_dark.png", "dark"));
            metricsGrid.add(UiStyle.createMetricCard("Attendance Rate",
                    rateText, "attendance_green.png", "green"));

            body.add(metricsGrid);
            body.add(Box.createRigidArea(new Dimension(0, 20)));

            // Two-column bottom grid matching Figma's 1.43fr : 1fr ratio
            JPanel twoCol = new JPanel(new GridBagLayout());
            twoCol.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = 0;
            gbc.fill = GridBagConstraints.BOTH;
            gbc.weighty = 1.0;

            gbc.gridx = 0;
            gbc.weightx = 1.43;
            gbc.insets = new Insets(0, 0, 0, 16);
            twoCol.add(buildRecentSessionsCard(allSessions, courseMap), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1.0;
            gbc.insets = new Insets(0, 0, 0, 0);
            twoCol.add(buildAtRiskCard(studentTotals, studentMap), gbc);

            twoCol.setMaximumSize(new Dimension(Integer.MAX_VALUE, 460));
            body.add(twoCol);
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load overview metrics: " + e.getMessage());
        }

        body.revalidate();
        body.repaint();
    }

    private RoundedPanel buildRecentSessionsCard(List<Session> allSessions,
                                                 HashMap<Integer, Course> courseMap) {
        RoundedPanel card = UiStyle.createSurfaceCard();
        card.add(UiStyle.createCardSectionHeader(
                "Recent Sessions",
                "Latest class sessions across all courses.",
                "sessions_blue.png", UiStyle.BLUE_TINT), BorderLayout.NORTH);

        // Sort newest date first using simple insertion/selection sort (no lambdas)
        List<Session> sorted = new ArrayList<Session>(allSessions);
        for (int i = 0; i < sorted.size(); i++) {
            for (int j = i + 1; j < sorted.size(); j++) {
                if (sorted.get(j).getSessionDate().isAfter(sorted.get(i).getSessionDate())) {
                    Session tmp = sorted.get(i);
                    sorted.set(i, sorted.get(j));
                    sorted.set(j, tmp);
                }
            }
        }

        JPanel table = new JPanel();
        table.setBackground(UiStyle.SURFACE);
        table.setLayout(new BoxLayout(table, BoxLayout.Y_AXIS));
        table.add(buildSessionHeaderRow());

        int limit = Math.min(5, sorted.size());
        if (limit == 0) {
            table.add(UiStyle.createEmptyState("No sessions have been scheduled yet."));
        } else {
            for (int i = 0; i < limit; i++) {
                Session s = sorted.get(i);
                Course c = courseMap.get(s.getCourseId());
                String code = (c != null) ? c.getCourseCode() : ("Course #" + s.getCourseId());
                String name = (c != null) ? c.getCourseName() : "Unassigned";
                table.add(buildSessionDataRow(code, name, currentTeacher.getName(),
                        s.getSessionDate().toString(), s.getStatus()));
            }
        }

        card.add(table, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.LINE));
        RoundedButton viewAll = UiStyle.createTextButton("View all sessions",
                UiStyle.loadIcon("arrow_blue.png"));
        viewAll.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.navigateTo("Sessions");
            }
        });
        footer.add(viewAll);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildSessionHeaderRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 8, 0));
        row.setBackground(UiStyle.WORKSPACE_BG);
        row.setBorder(new MatteBorder(1, 0, 1, 0, UiStyle.LINE));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        String[] cols = { "Course", "Teacher", "Date", "Status" };
        for (int i = 0; i < cols.length; i++) {
            JLabel lbl = new JLabel(cols[i]);
            lbl.setFont(UiStyle.FONT_TABLE_BOLD);
            lbl.setForeground(UiStyle.MUTED);
            lbl.setBorder(new EmptyBorder(8, i == 0 ? 16 : 6, 8, 6));
            row.add(lbl);
        }
        return row;
    }

    private JPanel buildSessionDataRow(String code, String courseName, String teacher,
                                       String date, String status) {
        JPanel row = new JPanel(new GridLayout(1, 4, 8, 0));
        row.setBackground(UiStyle.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, UiStyle.LINE));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JPanel courseCell = new JPanel();
        courseCell.setOpaque(false);
        courseCell.setLayout(new BoxLayout(courseCell, BoxLayout.Y_AXIS));
        courseCell.setBorder(new EmptyBorder(8, 16, 8, 4));
        JLabel c1 = new JLabel(code);
        c1.setFont(UiStyle.FONT_TABLE_BOLD);
        c1.setForeground(UiStyle.INK);
        JLabel c2 = new JLabel(courseName);
        c2.setFont(UiStyle.FONT_BADGE);
        c2.setForeground(UiStyle.MUTED);
        courseCell.add(c1);
        courseCell.add(c2);

        JLabel teacherLbl = new JLabel(teacher);
        teacherLbl.setFont(UiStyle.FONT_TABLE);
        teacherLbl.setForeground(UiStyle.INK);
        teacherLbl.setBorder(new EmptyBorder(0, 6, 0, 4));

        JLabel dateLbl = new JLabel(date);
        dateLbl.setFont(UiStyle.FONT_TABLE);
        dateLbl.setForeground(UiStyle.MUTED);
        dateLbl.setBorder(new EmptyBorder(0, 6, 0, 4));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 12));
        badgeWrap.setOpaque(false);
        boolean closed = "Closed".equalsIgnoreCase(status);
        badgeWrap.add(UiStyle.createBadge(closed ? "Completed" : "Open", closed ? "green" : "blue"));

        row.add(courseCell);
        row.add(teacherLbl);
        row.add(dateLbl);
        row.add(badgeWrap);
        return row;
    }

    private RoundedPanel buildAtRiskCard(HashMap<Integer, int[]> totals,
                                         HashMap<Integer, Student> studentMap) {
        RoundedPanel card = UiStyle.createSurfaceCard();
        card.add(UiStyle.createCardSectionHeader(
                "Students at Risk",
                "Students above the 25% absence limit.",
                "warning_orange.png", UiStyle.WARNING_TINT), BorderLayout.NORTH);

        List<Student> atRiskStudents = new ArrayList<Student>();
        List<Double> atRiskRates = new ArrayList<Double>();

        for (Integer studentId : totals.keySet()) {
            int[] pair = totals.get(studentId);
            int recorded = pair[0] + pair[1];
            if (recorded > 0) {
                double rate = (pair[1] * 100.0) / recorded;
                if (rate > ReportDAO.HIGH_ABSENCE_PERCENT) {
                    Student st = studentMap.get(studentId);
                    if (st != null) {
                        atRiskStudents.add(st);
                        atRiskRates.add(Double.valueOf(rate));
                    }
                }
            }
        }

        // Sort descending by absence rate
        for (int i = 0; i < atRiskRates.size(); i++) {
            for (int j = i + 1; j < atRiskRates.size(); j++) {
                if (atRiskRates.get(j).doubleValue() > atRiskRates.get(i).doubleValue()) {
                    Double tmpR = atRiskRates.get(i);
                    atRiskRates.set(i, atRiskRates.get(j));
                    atRiskRates.set(j, tmpR);
                    Student tmpS = atRiskStudents.get(i);
                    atRiskStudents.set(i, atRiskStudents.get(j));
                    atRiskStudents.set(j, tmpS);
                }
            }
        }

        JPanel table = new JPanel();
        table.setBackground(UiStyle.SURFACE);
        table.setLayout(new BoxLayout(table, BoxLayout.Y_AXIS));
        table.add(buildRiskHeaderRow());

        int limit = Math.min(5, atRiskStudents.size());
        if (limit == 0) {
            table.add(UiStyle.createEmptyState("No students are above the absence limit."));
        } else {
            for (int i = 0; i < limit; i++) {
                table.add(buildRiskDataRow(atRiskStudents.get(i), atRiskRates.get(i).doubleValue(), i));
            }
        }
        card.add(table, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.LINE));
        RoundedButton viewReport = UiStyle.createTextButton("View Report",
                UiStyle.loadIcon("arrow_blue.png"));
        viewReport.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainFrame.navigateTo("Reports");
            }
        });
        footer.add(viewReport);
        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildRiskHeaderRow() {
        JPanel row = new JPanel(new GridLayout(1, 3, 8, 0));
        row.setBackground(UiStyle.WORKSPACE_BG);
        row.setBorder(new MatteBorder(1, 0, 1, 0, UiStyle.LINE));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel c1 = new JLabel("Student");
        c1.setFont(UiStyle.FONT_TABLE_BOLD);
        c1.setForeground(UiStyle.MUTED);
        c1.setBorder(new EmptyBorder(8, 16, 8, 4));

        JLabel c2 = new JLabel("Department");
        c2.setFont(UiStyle.FONT_TABLE_BOLD);
        c2.setForeground(UiStyle.MUTED);
        c2.setBorder(new EmptyBorder(8, 6, 8, 4));

        JLabel c3 = new JLabel("Absence %", SwingConstants.RIGHT);
        c3.setFont(UiStyle.FONT_TABLE_BOLD);
        c3.setForeground(UiStyle.MUTED);
        c3.setBorder(new EmptyBorder(8, 4, 8, 16));

        row.add(c1);
        row.add(c2);
        row.add(c3);
        return row;
    }

    private JPanel buildRiskDataRow(Student s, double rate, int idx) {
        JPanel row = new JPanel(new GridLayout(1, 3, 8, 0));
        row.setBackground(UiStyle.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, UiStyle.LINE));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JPanel studentCell = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        studentCell.setOpaque(false);
        studentCell.setBorder(new EmptyBorder(0, 6, 0, 0));
        studentCell.add(UiStyle.createAvatar(s.getName(), idx, false));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        JLabel n = new JLabel(s.getName());
        n.setFont(UiStyle.FONT_TABLE_BOLD);
        n.setForeground(UiStyle.INK);
        JLabel idLbl = new JLabel("ID #" + s.getId());
        idLbl.setFont(UiStyle.FONT_BADGE);
        idLbl.setForeground(UiStyle.MUTED);
        text.add(n);
        text.add(idLbl);
        studentCell.add(text);

        JLabel dept = new JLabel(s.getDepartment());
        dept.setFont(UiStyle.FONT_TABLE);
        dept.setForeground(UiStyle.MUTED);
        dept.setBorder(new EmptyBorder(0, 6, 0, 4));

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 12));
        badgeWrap.setOpaque(false);
        badgeWrap.add(UiStyle.createBadge(String.format("%.1f%%", rate), "red"));

        row.add(studentCell);
        row.add(dept);
        row.add(badgeWrap);
        return row;
    }

    private int countSessionsThisWeek(List<Session> sessions) {
        LocalDate today = LocalDate.now();
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        int count = 0;
        for (Session s : sessions) {
            LocalDate d = s.getSessionDate();
            if (!d.isBefore(monday) && !d.isAfter(sunday)) {
                count++;
            }
        }
        return count;
    }
}
