package ui;

import models.Teacher;
import ui.components.AppColors;
import ui.components.AppStyles;
import ui.components.NavigationButton;
import ui.panels.AttendancePanel;
import ui.panels.CoursesPanel;
import ui.panels.DashboardPanel;
import ui.panels.ReportsPanel;
import ui.panels.SessionsPanel;
import ui.panels.StudentsPanel;
import ui.panels.TeachersPanel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Main Attendly application shell.
 * Single JFrame with a persistent Deep Navy sidebar, top header bar,
 * and replaceable content area using simple container replacement.
 */
public class MainFrame extends JFrame {
    private static final DateTimeFormatter HEADER_DATE = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy");

    private final Teacher currentTeacher;
    private final JLabel pageTitleLabel = new JLabel("Overview");
    private final JPanel contentContainer = new JPanel(new BorderLayout());

    private final NavigationButton navOverview = new NavigationButton("Overview", false);
    private final NavigationButton navStudents = new NavigationButton("Students", false);
    private final NavigationButton navTeachers = new NavigationButton("Teachers", false);
    private final NavigationButton navCourses = new NavigationButton("Courses", false);
    private final NavigationButton navSessions = new NavigationButton("Sessions", false);
    private final NavigationButton navAttendance = new NavigationButton("Attendance", false);
    private final NavigationButton navReports = new NavigationButton("Reports", false);
    private final NavigationButton navLogout = new NavigationButton("Logout", true);

    private final NavigationButton[] navButtons = {
        navOverview, navStudents, navTeachers, navCourses, navSessions, navAttendance, navReports
    };

    public MainFrame(Teacher currentTeacher) {
        this.currentTeacher = currentTeacher;

        setTitle("Attendly — Student Attendance Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1366, 768);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildSidebar(), BorderLayout.WEST);

        JPanel rightSide = new JPanel(new BorderLayout());
        rightSide.setBackground(AppColors.BACKGROUND);
        rightSide.add(buildTopHeader(), BorderLayout.NORTH);

        contentContainer.setBackground(AppColors.BACKGROUND);
        contentContainer.setBorder(new EmptyBorder(22, 24, 22, 24));
        rightSide.add(contentContainer, BorderLayout.CENTER);

        add(rightSide, BorderLayout.CENTER);

        wireNavigation();
        showOverview();
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(AppColors.DEEP_NAVY);
        sidebar.setPreferredSize(new Dimension(228, 768));

        // Brand area
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBackground(AppColors.DEEP_NAVY);
        brand.setBorder(new EmptyBorder(22, 20, 22, 20));

        JLabel appName = new JLabel("Attendly");
        appName.setFont(new Font(AppStyles.FONT_FAMILY, Font.BOLD, 24));
        appName.setForeground(Color.WHITE);
        appName.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel appDesc = new JLabel("Attendance Management");
        appDesc.setFont(new Font(AppStyles.FONT_FAMILY, Font.PLAIN, 11));
        appDesc.setForeground(AppColors.TURQUOISE);
        appDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(appName);
        brand.add(Box.createVerticalStrut(3));
        brand.add(appDesc);
        sidebar.add(brand, BorderLayout.NORTH);

        // Navigation menu
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(AppColors.DEEP_NAVY);
        menu.setBorder(new EmptyBorder(8, 12, 12, 12));

        for (int i = 0; i < navButtons.length; i++) {
            menu.add(navButtons[i]);
            menu.add(Box.createVerticalStrut(6));
        }
        sidebar.add(menu, BorderLayout.CENTER);

        // Logout area at bottom
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(AppColors.DEEP_NAVY);
        bottom.setBorder(new EmptyBorder(12, 12, 18, 12));
        bottom.add(navLogout);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppColors.SURFACE);
        header.setPreferredSize(new Dimension(100, 64));
        header.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 18));
        left.setBackground(AppColors.SURFACE);
        pageTitleLabel.setFont(AppStyles.SECTION_TITLE);
        pageTitleLabel.setForeground(AppColors.PRIMARY_TEXT);
        left.add(pageTitleLabel);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 16));
        right.setBackground(AppColors.SURFACE);

        JLabel dateLabel = new JLabel(LocalDate.now().format(HEADER_DATE));
        dateLabel.setFont(AppStyles.HELPER);
        dateLabel.setForeground(AppColors.SECONDARY_TEXT);

        String teacherDisplay = (currentTeacher != null && currentTeacher.getName() != null)
                ? currentTeacher.getName()
                : "Teacher";
        String initials = buildInitials(teacherDisplay);

        JLabel avatarBadge = AppStyles.createBadge(initials, AppColors.DARK_BLUE, Color.WHITE);
        JLabel teacherLabel = new JLabel(teacherDisplay);
        teacherLabel.setFont(AppStyles.BODY_BOLD);
        teacherLabel.setForeground(AppColors.PRIMARY_TEXT);

        right.add(dateLabel);
        right.add(avatarBadge);
        right.add(teacherLabel);

        header.add(left, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private String buildInitials(String name) {
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isEmpty()) {
            return "T";
        }
        if (parts.length == 1) {
            return parts[0].substring(0, 1).toUpperCase();
        }
        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase();
    }

    private void wireNavigation() {
        navOverview.addActionListener(e -> showOverview());
        navStudents.addActionListener(e -> showPanel("Students Management", navStudents, new StudentsPanel()));
        navTeachers.addActionListener(e -> showPanel("Teachers Management", navTeachers, new TeachersPanel(currentTeacher)));
        navCourses.addActionListener(e -> showPanel("Courses Management", navCourses, new CoursesPanel()));
        navSessions.addActionListener(e -> showPanel("Sessions Management", navSessions, new SessionsPanel()));
        navAttendance.addActionListener(e -> showPanel("Attendance Management", navAttendance, new AttendancePanel()));
        navReports.addActionListener(e -> showPanel("Attendance Reports", navReports, new ReportsPanel()));
        navLogout.addActionListener(e -> doLogout());
    }

    private void showOverview() {
        showPanel("Overview", navOverview, new DashboardPanel());
    }

    private void showPanel(String headerTitle, NavigationButton activeBtn, JPanel panel) {
        pageTitleLabel.setText(headerTitle);
        for (int i = 0; i < navButtons.length; i++) {
            navButtons[i].setActive(navButtons[i] == activeBtn);
        }
        contentContainer.removeAll();
        contentContainer.add(panel, BorderLayout.CENTER);
        contentContainer.revalidate();
        contentContainer.repaint();
    }

    private void doLogout() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to log out of Attendly?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        if (choice == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            dispose();
        }
    }
}
