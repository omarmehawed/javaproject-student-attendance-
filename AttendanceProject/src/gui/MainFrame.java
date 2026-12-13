/*
 * Purpose: Main Attendly desktop shell (1366x768) with sidebar, top bar, and CardLayout switching.
 * Owner: <teammate name>
 */
package gui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import model.Teacher;

public final class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final String[] NAV_ITEMS = {
        "Overview", "Students", "Courses", "Enrollment", "Sessions", "Attendance", "Reports"
    };

    private final Teacher currentTeacher;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private final JLabel breadcrumbCurrent = new JLabel("Overview");
    private final HashMap<String, RoundedButton> navButtons = new HashMap<String, RoundedButton>();

    private final OverviewPanel overviewPanel;
    private final StudentsPanel studentsPanel;
    private final CoursesPanel coursesPanel;
    private final EnrollmentPanel enrollmentPanel;
    private final SessionsPanel sessionsPanel;
    private final AttendancePanel attendancePanel;
    private final ReportsPanel reportsPanel;

    private String currentPage = "Overview";

    public MainFrame(Teacher teacher) {
        this.currentTeacher = teacher;

        setTitle("Attendly - Student Attendance Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiStyle.WORKSPACE_BG);

        overviewPanel = new OverviewPanel(this, currentTeacher);
        studentsPanel = new StudentsPanel();
        coursesPanel = new CoursesPanel(currentTeacher);
        enrollmentPanel = new EnrollmentPanel();
        sessionsPanel = new SessionsPanel(this, currentTeacher);
        attendancePanel = new AttendancePanel();
        reportsPanel = new ReportsPanel();

        contentCards.setBackground(UiStyle.WORKSPACE_BG);
        contentCards.add(overviewPanel, "Overview");
        contentCards.add(studentsPanel, "Students");
        contentCards.add(coursesPanel, "Courses");
        contentCards.add(enrollmentPanel, "Enrollment");
        contentCards.add(sessionsPanel, "Sessions");
        contentCards.add(attendancePanel, "Attendance");
        contentCards.add(reportsPanel, "Reports");

        add(buildSidebar(), BorderLayout.WEST);

        JPanel rightColumn = new JPanel(new BorderLayout());
        rightColumn.setBackground(UiStyle.WORKSPACE_BG);
        rightColumn.add(buildTopBar(), BorderLayout.NORTH);
        rightColumn.add(contentCards, BorderLayout.CENTER);
        add(rightColumn, BorderLayout.CENTER);

        setSize(UiStyle.WINDOW_WIDTH, UiStyle.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(UiStyle.MIN_WIDTH, UiStyle.MIN_HEIGHT));
        setLocationRelativeTo(null);

        navigateTo("Overview");
    }

    public void navigateTo(String pageName) {
        currentPage = pageName;
        breadcrumbCurrent.setText(pageName);
        updateSidebarSelection();

        if ("Overview".equals(pageName)) {
            overviewPanel.refreshData();
        } else if ("Students".equals(pageName)) {
            studentsPanel.refreshData();
        } else if ("Courses".equals(pageName)) {
            coursesPanel.refreshData();
        } else if ("Enrollment".equals(pageName)) {
            enrollmentPanel.refreshData();
        } else if ("Sessions".equals(pageName)) {
            sessionsPanel.refreshData();
        } else if ("Attendance".equals(pageName)) {
            attendancePanel.refreshData();
        } else if ("Reports".equals(pageName)) {
            reportsPanel.refreshData();
        }

        cardLayout.show(contentCards, pageName);
    }

    public void openCreateSession() {
        navigateTo("Sessions");
        sessionsPanel.openCreateForm();
    }

    public void openAttendanceForSession(int sessionId) {
        navigateTo("Attendance");
        attendancePanel.loadSessionById(sessionId);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UiStyle.NAVY);
        sidebar.setPreferredSize(new Dimension(UiStyle.SIDEBAR_WIDTH, UiStyle.WINDOW_HEIGHT));

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBorder(new EmptyBorder(26, 20, 12, 20));

        JPanel brand = UiStyle.createBrandPanel(true);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(brand);

        JLabel subtitle = new JLabel("<html>Student Attendance<br>Management System</html>");
        subtitle.setFont(UiStyle.FONT_BODY);
        subtitle.setForeground(UiStyle.SIDEBAR_MUTED);
        subtitle.setBorder(new EmptyBorder(12, 0, 18, 0));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(subtitle);

        JPanel divider = new JPanel();
        divider.setBackground(UiStyle.SIDEBAR_DIVIDER);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(190, 1));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(divider);

        JLabel section = new JLabel("WORKSPACE");
        section.setFont(UiStyle.FONT_BADGE);
        section.setForeground(UiStyle.SIDEBAR_MUTED);
        section.setBorder(new EmptyBorder(16, 4, 6, 0));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        top.add(section);

        sidebar.add(top, BorderLayout.NORTH);

        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(new EmptyBorder(4, 12, 8, 12));

        for (final String item : NAV_ITEMS) {
            String key = item.toLowerCase();
            RoundedButton btn = new RoundedButton(item, UiStyle.loadIcon(key + "_nav.png"),
                    UiStyle.RADIUS_CONTROL,
                    UiStyle.NAVY, UiStyle.DARK_BLUE,
                    UiStyle.SIDEBAR_TEXT, Color.WHITE, null, null);
            btn.setFont(UiStyle.FONT_BODY_BOLD);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setIconTextGap(12);
            btn.setBorder(new EmptyBorder(10, 14, 10, 14));
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, UiStyle.CONTROL_HEIGHT));
            btn.setAlignmentX(Component.LEFT_ALIGNMENT);
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    navigateTo(item);
                }
            });
            navButtons.put(item, btn);
            navList.add(btn);
            navList.add(Box.createRigidArea(new Dimension(0, 4)));
        }
        sidebar.add(navList, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(8, 12, 16, 12));

        JPanel botWrap = new JPanel(new BorderLayout());
        botWrap.setOpaque(false);
        botWrap.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.SIDEBAR_DIVIDER));

        RoundedButton logoutBtn = new RoundedButton("Logout", UiStyle.loadIcon("logout_nav.png"),
                UiStyle.RADIUS_CONTROL,
                UiStyle.NAVY, UiStyle.DARK_BLUE,
                UiStyle.SIDEBAR_TEXT, Color.WHITE, null, null);
        logoutBtn.setFont(UiStyle.FONT_BODY_BOLD);
        logoutBtn.setHorizontalAlignment(SwingConstants.LEFT);
        logoutBtn.setIconTextGap(12);
        logoutBtn.setBorder(new EmptyBorder(12, 14, 12, 14));
        logoutBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new LoginFrame().setVisible(true);
                dispose();
            }
        });
        botWrap.add(logoutBtn, BorderLayout.CENTER);
        bottom.add(botWrap, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UiStyle.SURFACE);
        topBar.setPreferredSize(new Dimension(100, UiStyle.TOPBAR_HEIGHT));
        topBar.setBorder(new MatteBorder(0, 0, 1, 0, UiStyle.LINE));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 14));
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(0, 20, 0, 0));

        RoundedButton homeBtn = new RoundedButton("Home", UiStyle.loadIcon("home_muted.png"),
                UiStyle.RADIUS_CONTROL,
                UiStyle.SURFACE, UiStyle.WORKSPACE_BG,
                UiStyle.MUTED, UiStyle.BLUE, null, null);
        homeBtn.setFont(UiStyle.FONT_BODY);
        homeBtn.setBorder(new EmptyBorder(6, 8, 6, 8));
        homeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                navigateTo("Overview");
            }
        });

        JLabel chevron = new JLabel(UiStyle.loadIcon("right_muted.png"));
        breadcrumbCurrent.setFont(UiStyle.FONT_BODY_BOLD);
        breadcrumbCurrent.setForeground(UiStyle.INK);

        left.add(homeBtn);
        left.add(chevron);
        left.add(breadcrumbCurrent);
        topBar.add(left, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 14));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(0, 0, 0, 22));

        String formattedDate = LocalDate.now().format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy"));
        JLabel dateLbl = new JLabel(formattedDate, UiStyle.loadIcon("sessions_muted.png"), SwingConstants.LEFT);
        dateLbl.setFont(UiStyle.FONT_BODY);
        dateLbl.setForeground(UiStyle.MUTED);
        dateLbl.setIconTextGap(8);

        JPanel sep = new JPanel();
        sep.setBackground(UiStyle.LINE);
        sep.setPreferredSize(new Dimension(1, 28));

        JPanel profile = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        profile.setOpaque(false);
        profile.add(UiStyle.createAvatar(currentTeacher.getName(), 0, true));
        JLabel teacherName = new JLabel(currentTeacher.getName());
        teacherName.setFont(UiStyle.FONT_BODY_BOLD);
        teacherName.setForeground(UiStyle.INK);
        profile.add(teacherName);

        right.add(dateLbl);
        right.add(sep);
        right.add(profile);
        topBar.add(right, BorderLayout.EAST);

        return topBar;
    }

    private void updateSidebarSelection() {
        for (String item : NAV_ITEMS) {
            RoundedButton btn = navButtons.get(item);
            if (btn == null) {
                continue;
            }
            boolean active = item.equals(currentPage);
            String key = item.toLowerCase();
            if (active) {
                btn.setIcon(UiStyle.loadIcon(key + "_white.png"));
                btn.updateColors(UiStyle.BLUE, UiStyle.BLUE, Color.WHITE, Color.WHITE, null, null);
            } else {
                btn.setIcon(UiStyle.loadIcon(key + "_nav.png"));
                btn.updateColors(UiStyle.NAVY, UiStyle.DARK_BLUE, UiStyle.SIDEBAR_TEXT, Color.WHITE, null, null);
            }
        }
    }
}
