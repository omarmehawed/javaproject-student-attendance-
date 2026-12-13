package ui.panels;

import dao.CourseDAO;
import dao.SessionDAO;
import dao.TeacherDAO;
import models.Course;
import models.Session;
import models.SessionStatus;
import models.Teacher;
import ui.components.AppColors;
import ui.components.AppStyles;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

/**
 * Sessions Management screen: create sessions, generate/view attendance tokens,
 * and open/close sessions.
 */
public class SessionsPanel extends JPanel {
    private final SessionDAO sessionDAO = new SessionDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final TeacherDAO teacherDAO = new TeacherDAO();
    private final JPanel listContainer = new JPanel();

    public SessionsPanel() {
        setLayout(new BorderLayout());
        setBackground(AppColors.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.BACKGROUND);
        top.add(AppStyles.createPageHeader(
            "Sessions Management",
            "Create class sessions, share attendance tokens, and manage Open/Closed status."
        ), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(AppColors.BACKGROUND);
        JButton refreshBtn = AppStyles.createSecondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadSessions());
        JButton createBtn = AppStyles.createPrimaryButton("+ Create Session");
        createBtn.addActionListener(e -> openCreateSessionDialog());
        toolbar.add(refreshBtn, BorderLayout.WEST);
        toolbar.add(createBtn, BorderLayout.EAST);
        top.add(toolbar, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel card = AppStyles.createCardPanel();
        card.add(buildHeaderRow(), BorderLayout.NORTH);

        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(AppColors.SURFACE);
        card.add(AppStyles.createCleanScrollPane(listContainer), BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppColors.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(14, 0, 0, 0));
        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        loadSessions();
    }

    private JPanel buildHeaderRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.TABLE_HEADER_BG);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        addCell(row, headerLabel("Course"), 0, 0.22);
        addCell(row, headerLabel("Teacher"), 1, 0.18);
        addCell(row, headerLabel("Date"), 2, 0.12);
        addCell(row, headerLabel("Time"), 3, 0.14);
        addCell(row, headerLabel("Status"), 4, 0.10);
        addCell(row, headerLabel("Actions"), 5, 0.24);
        return row;
    }

    private JLabel headerLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(AppStyles.CARD_TITLE);
        lbl.setForeground(AppColors.SECONDARY_TEXT);
        return lbl;
    }

    private void addCell(JPanel row, java.awt.Component comp, int col, double weight) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = col;
        gbc.gridy = 0;
        gbc.weightx = weight;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(10, 8, 10, 8);
        row.add(comp, gbc);
    }

    private void loadSessions() {
        listContainer.removeAll();
        try {
            List<Session> sessions = sessionDAO.getAllSessions();
            if (sessions.isEmpty()) {
                listContainer.add(AppStyles.createEmptyState(
                    "No sessions created yet. Click '+ Create Session' to schedule a class session."
                ));
            } else {
                for (int i = 0; i < sessions.size(); i++) {
                    listContainer.add(buildSessionRow(sessions.get(i)));
                }
                listContainer.add(Box.createVerticalGlue());
            }
        } catch (SQLException ex) {
            System.err.println("Error loading sessions: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Could not load sessions: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel buildSessionRow(Session s) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JLabel courseLbl = new JLabel(s.getCourseCode() + " — " + s.getCourseName());
        courseLbl.setFont(AppStyles.BODY_BOLD);
        courseLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel teacherLbl = new JLabel(s.getTeacherName());
        teacherLbl.setFont(AppStyles.BODY);
        teacherLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel dateLbl = new JLabel(s.getSessionDate());
        dateLbl.setFont(AppStyles.BODY);
        dateLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel timeLbl = new JLabel(s.getStartTime() + " - " + s.getEndTime());
        timeLbl.setFont(AppStyles.BODY);
        timeLbl.setForeground(AppColors.SECONDARY_TEXT);

        boolean isOpen = s.getStatus() == SessionStatus.OPEN;
        JLabel statusBadge = isOpen
                ? AppStyles.createBadge("OPEN", AppColors.COMPLETED_TINT, AppColors.SUCCESS)
                : AppStyles.createBadge("CLOSED", AppColors.TABLE_HEADER_BG, AppColors.SECONDARY_TEXT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setBackground(AppColors.SURFACE);

        JButton tokenBtn = AppStyles.createSmallButton("View Token", AppColors.INFO_TINT, AppColors.PRIMARY_BLUE, false);
        tokenBtn.addActionListener(e -> showTokenDialog(s));

        JButton toggleBtn;
        if (isOpen) {
            toggleBtn = AppStyles.createSmallButton("Close Session", AppColors.WARNING_TINT, AppColors.WARNING, false);
            toggleBtn.addActionListener(e -> changeSessionStatus(s, SessionStatus.CLOSED));
        } else {
            toggleBtn = AppStyles.createSmallButton("Reopen", AppColors.SURFACE, AppColors.PRIMARY_TEXT, true);
            toggleBtn.addActionListener(e -> changeSessionStatus(s, SessionStatus.OPEN));
        }

        actions.add(tokenBtn);
        actions.add(toggleBtn);

        addCell(row, courseLbl, 0, 0.22);
        addCell(row, teacherLbl, 1, 0.18);
        addCell(row, dateLbl, 2, 0.12);
        addCell(row, timeLbl, 3, 0.14);
        addCell(row, statusBadge, 4, 0.10);
        addCell(row, actions, 5, 0.24);
        return row;
    }

    private void changeSessionStatus(Session s, SessionStatus target) {
        String msg = target == SessionStatus.CLOSED
                ? "Close this session? Closed sessions count toward attendance reports and lock routine edits."
                : "Reopen this session for attendance updates?";
        int confirm = JOptionPane.showConfirmDialog(this, msg, "Update Session Status",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            sessionDAO.updateSessionStatus(s.getSessionId(), target);
            loadSessions();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not update session: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showTokenDialog(Session s) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Session Attendance Token",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(AppColors.SURFACE);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(AppColors.SURFACE);
        body.setBorder(new EmptyBorder(24, 28, 20, 28));

        JLabel title = new JLabel(s.getCourseCode() + " — " + s.getCourseName());
        title.setFont(AppStyles.SECTION_TITLE);
        title.setForeground(AppColors.PRIMARY_TEXT);

        JLabel meta = new JLabel("Teacher: " + s.getTeacherName()
                + "  |  Date: " + s.getSessionDate()
                + " (" + s.getStartTime() + " - " + s.getEndTime() + ")");
        meta.setFont(AppStyles.HELPER);
        meta.setForeground(AppColors.SECONDARY_TEXT);

        JLabel tokenBox = new JLabel(s.getQrToken(), SwingConstants.CENTER);
        tokenBox.setFont(new Font(Font.MONOSPACED, Font.BOLD, 28));
        tokenBox.setForeground(AppColors.DEEP_NAVY);
        tokenBox.setOpaque(true);
        tokenBox.setBackground(AppColors.BACKGROUND);
        tokenBox.setBorder(new CompoundBorder(
            new LineBorder(AppColors.PRIMARY_BLUE, 2),
            new EmptyBorder(18, 24, 18, 24)
        ));
        tokenBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        JLabel note = new JLabel(
            "<html><body style='width:380px'>Communicate this unique session token to students. "
            + "Note: Mobile QR code scanning requires a network/mobile component outside this local desktop application; "
            + "attendance is recorded directly in the Attendance tab.</body></html>"
        );
        note.setFont(AppStyles.HELPER);
        note.setForeground(AppColors.SECONDARY_TEXT);

        body.add(title);
        body.add(Box.createVerticalStrut(4));
        body.add(meta);
        body.add(Box.createVerticalStrut(18));
        body.add(tokenBox);
        body.add(Box.createVerticalStrut(14));
        body.add(note);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setBackground(AppColors.BACKGROUND);
        JButton closeBtn = AppStyles.createPrimaryButton("Close");
        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(closeBtn);

        dialog.add(body, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(480, 310);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openCreateSessionDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Create New Session",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(AppColors.SURFACE);

        JComboBox<Course> courseCombo = new JComboBox<>();
        JComboBox<Teacher> teacherCombo = new JComboBox<>();
        AppStyles.styleComboBox(courseCombo);
        AppStyles.styleComboBox(teacherCombo);

        JTextField dateField = AppStyles.createTextField(16);
        dateField.setText(LocalDate.now().toString());
        JTextField startField = AppStyles.createTextField(16);
        startField.setText("09:00");
        JTextField endField = AppStyles.createTextField(16);
        endField.setText("10:30");

        Runnable loadTeachersForSelectedCourse = () -> {
            teacherCombo.removeAllItems();
            Course selected = (Course) courseCombo.getSelectedItem();
            if (selected == null) {
                return;
            }
            try {
                List<Teacher> assigned = courseDAO.getAssignedTeachers(selected.getCourseId());
                if (assigned.isEmpty()) {
                    // Fallback to all teachers if none explicitly assigned yet
                    List<Teacher> all = teacherDAO.getAllTeachers();
                    for (int i = 0; i < all.size(); i++) {
                        teacherCombo.addItem(all.get(i));
                    }
                } else {
                    for (int i = 0; i < assigned.size(); i++) {
                        teacherCombo.addItem(assigned.get(i));
                    }
                }
            } catch (SQLException ex) {
                System.err.println("Error loading teachers for course: " + ex.getMessage());
            }
        };

        try {
            List<Course> courses = courseDAO.getAllCourses();
            for (int i = 0; i < courses.size(); i++) {
                courseCombo.addItem(courses.get(i));
            }
            loadTeachersForSelectedCourse.run();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialog, "Could not load courses: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        courseCombo.addActionListener(e -> loadTeachersForSelectedCourse.run());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.SURFACE);
        form.setBorder(new EmptyBorder(20, 24, 12, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gbc, 0, "Course *", courseCombo);
        addFormRow(form, gbc, 1, "Teacher *", teacherCombo);
        addFormRow(form, gbc, 2, "Date (YYYY-MM-DD) *", dateField);
        addFormRow(form, gbc, 3, "Start Time (HH:mm) *", startField);
        addFormRow(form, gbc, 4, "End Time (HH:mm) *", endField);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(AppColors.BACKGROUND);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JButton cancelBtn = AppStyles.createSecondaryButton("Cancel");
        JButton createBtn = AppStyles.createPrimaryButton("Create Session");

        cancelBtn.addActionListener(e -> dialog.dispose());
        createBtn.addActionListener(e -> {
            Course course = (Course) courseCombo.getSelectedItem();
            Teacher teacher = (Teacher) teacherCombo.getSelectedItem();
            if (course == null || teacher == null) {
                JOptionPane.showMessageDialog(dialog, "Please select both a course and a teacher.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Session s = new Session();
            s.setCourseId(course.getCourseId());
            s.setTeacherId(teacher.getTeacherId());
            s.setSessionDate(dateField.getText().trim());
            s.setStartTime(startField.getText().trim());
            s.setEndTime(endField.getText().trim());
            s.setStatus(SessionStatus.OPEN);
            s.setCourseCode(course.getCourseCode());
            s.setCourseName(course.getCourseName());
            s.setTeacherName(teacher.getName());

            try {
                sessionDAO.createSession(s);
                dialog.dispose();
                loadSessions();
                showTokenDialog(s);
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Validation / Database Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        footer.add(cancelBtn);
        footer.add(createBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(490, 360);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.40;
        form.add(AppStyles.createFormLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.60;
        form.add(comp, gbc);
    }
}
