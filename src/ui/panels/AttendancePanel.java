package ui.panels;

import dao.AttendanceDAO;
import dao.CourseDAO;
import dao.SessionDAO;
import models.Attendance;
import models.AttendanceStatus;
import models.Course;
import models.Session;
import models.SessionStatus;
import models.Student;
import ui.components.AppColors;
import ui.components.AppStyles;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Attendance Management screen: select course and session, load enrolled students,
 * mark Present/Absent (default ABSENT), and save to SQLite.
 */
public class AttendancePanel extends JPanel {
    private final CourseDAO courseDAO = new CourseDAO();
    private final SessionDAO sessionDAO = new SessionDAO();
    private final AttendanceDAO attendanceDAO = new AttendanceDAO();

    private final JComboBox<Course> courseCombo = new JComboBox<>();
    private final JComboBox<Session> sessionCombo = new JComboBox<>();
    private final JLabel statusInfoLabel = new JLabel("Select a course and session");
    private final JButton saveButton = AppStyles.createPrimaryButton("Save Attendance");
    private final JButton unlockButton = AppStyles.createSecondaryButton("Unlock Closed Session");
    private final JPanel listContainer = new JPanel();

    private final List<StudentRowBinding> rowBindings = new ArrayList<>();
    private boolean unlockedForCorrection = false;

    private static class StudentRowBinding {
        final Student student;
        final JRadioButton presentRadio;
        final JRadioButton absentRadio;

        StudentRowBinding(Student student, JRadioButton presentRadio, JRadioButton absentRadio) {
            this.student = student;
            this.presentRadio = presentRadio;
            this.absentRadio = absentRadio;
        }
    }

    public AttendancePanel() {
        setLayout(new BorderLayout());
        setBackground(AppColors.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.BACKGROUND);
        top.add(AppStyles.createPageHeader(
            "Attendance Management",
            "Default rule: Unmarked students default to ABSENT. Mark attendees PRESENT, then click Save Attendance."
        ), BorderLayout.NORTH);
        top.add(buildSelectorBar(), BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);

        JPanel card = AppStyles.createCardPanel();
        card.add(buildListHeader(), BorderLayout.NORTH);

        listContainer.setLayout(new BoxLayout(listContainer, BoxLayout.Y_AXIS));
        listContainer.setBackground(AppColors.SURFACE);
        card.add(AppStyles.createCleanScrollPane(listContainer), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(AppColors.SURFACE);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JPanel leftFooter = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        leftFooter.setBackground(AppColors.SURFACE);
        statusInfoLabel.setFont(AppStyles.BODY_BOLD);
        statusInfoLabel.setForeground(AppColors.SECONDARY_TEXT);
        leftFooter.add(statusInfoLabel);

        JPanel rightFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        rightFooter.setBackground(AppColors.SURFACE);
        unlockButton.setVisible(false);
        unlockButton.addActionListener(e -> requestUnlock());
        saveButton.addActionListener(e -> saveAttendance());
        rightFooter.add(unlockButton);
        rightFooter.add(saveButton);

        footer.add(leftFooter, BorderLayout.WEST);
        footer.add(rightFooter, BorderLayout.EAST);
        card.add(footer, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(AppColors.BACKGROUND);
        wrapper.setBorder(new EmptyBorder(14, 0, 0, 0));
        wrapper.add(card, BorderLayout.CENTER);
        add(wrapper, BorderLayout.CENTER);

        loadCourses();
    }

    private JPanel buildSelectorBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bar.setBackground(AppColors.BACKGROUND);

        AppStyles.styleComboBox(courseCombo);
        AppStyles.styleComboBox(sessionCombo);
        sessionCombo.setPreferredSize(new Dimension(320, 38));

        courseCombo.addActionListener(e -> loadSessionsForCourse());
        sessionCombo.addActionListener(e -> {
            unlockedForCorrection = false;
            loadStudentsForSession();
        });

        bar.add(AppStyles.createFormLabel("Course:"));
        bar.add(courseCombo);
        bar.add(AppStyles.createFormLabel("Session:"));
        bar.add(sessionCombo);
        return bar;
    }

    private JPanel buildListHeader() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.TABLE_HEADER_BG);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        addCell(row, headerLabel("Student ID"), 0, 0.14);
        addCell(row, headerLabel("Student Name"), 1, 0.34);
        addCell(row, headerLabel("Department"), 2, 0.22);
        addCell(row, headerLabel("Attendance Status"), 3, 0.30);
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
        gbc.insets = new Insets(10, 10, 10, 10);
        row.add(comp, gbc);
    }

    private void loadCourses() {
        courseCombo.removeAllItems();
        try {
            List<Course> courses = courseDAO.getAllCourses();
            for (int i = 0; i < courses.size(); i++) {
                courseCombo.addItem(courses.get(i));
            }
            if (courses.isEmpty()) {
                showEmpty("No courses available yet. Create a course and session first.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load courses: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadSessionsForCourse() {
        sessionCombo.removeAllItems();
        Course selected = (Course) courseCombo.getSelectedItem();
        if (selected == null) {
            showEmpty("Select a course to view its sessions.");
            return;
        }
        try {
            List<Session> sessions = sessionDAO.getSessionsByCourse(selected.getCourseId());
            for (int i = 0; i < sessions.size(); i++) {
                sessionCombo.addItem(sessions.get(i));
            }
            if (sessions.isEmpty()) {
                showEmpty("No sessions found for " + selected.getCourseCode() + ". Create a session in the Sessions tab.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load sessions: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadStudentsForSession() {
        rowBindings.clear();
        listContainer.removeAll();

        Course course = (Course) courseCombo.getSelectedItem();
        Session session = (Session) sessionCombo.getSelectedItem();
        if (course == null || session == null) {
            saveButton.setEnabled(false);
            unlockButton.setVisible(false);
            return;
        }

        boolean isClosed = session.getStatus() == SessionStatus.CLOSED;
        boolean editable = !isClosed || unlockedForCorrection;

        if (isClosed && !unlockedForCorrection) {
            statusInfoLabel.setText("Session Status: CLOSED (Editing locked — click Unlock for admin correction)");
            statusInfoLabel.setForeground(AppColors.WARNING);
            unlockButton.setVisible(true);
            saveButton.setEnabled(false);
        } else if (isClosed) {
            statusInfoLabel.setText("Session Status: CLOSED (Unlocked for controlled correction)");
            statusInfoLabel.setForeground(AppColors.DANGER);
            unlockButton.setVisible(false);
            saveButton.setEnabled(true);
        } else {
            statusInfoLabel.setText("Session Status: OPEN  |  Token: " + session.getQrToken());
            statusInfoLabel.setForeground(AppColors.SUCCESS);
            unlockButton.setVisible(false);
            saveButton.setEnabled(true);
        }

        try {
            List<Student> enrolled = courseDAO.getEnrolledStudents(course.getCourseId());
            if (enrolled.isEmpty()) {
                showEmpty("No students are enrolled in " + course.getCourseCode()
                        + ". Enroll students in the Courses tab first.");
                saveButton.setEnabled(false);
                return;
            }

            List<Attendance> existing = attendanceDAO.getAttendanceBySession(session.getSessionId());

            for (int i = 0; i < enrolled.size(); i++) {
                Student st = enrolled.get(i);
                AttendanceStatus savedStatus = findStatus(existing, st.getStudentId());
                listContainer.add(buildStudentRow(st, savedStatus, editable));
            }
            listContainer.add(Box.createVerticalGlue());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not load attendance data: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        listContainer.revalidate();
        listContainer.repaint();
    }

    private AttendanceStatus findStatus(List<Attendance> existing, int studentId) {
        for (int i = 0; i < existing.size(); i++) {
            if (existing.get(i).getStudentId() == studentId) {
                return existing.get(i).getStatus();
            }
        }
        // Explicit default rule: ABSENT until marked PRESENT
        return AttendanceStatus.ABSENT;
    }

    private JPanel buildStudentRow(Student st, AttendanceStatus status, boolean editable) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 52));

        JLabel idLbl = new JLabel(String.valueOf(st.getStudentId()));
        idLbl.setFont(AppStyles.BODY_BOLD);
        idLbl.setForeground(AppColors.SECONDARY_TEXT);

        JLabel nameLbl = new JLabel(st.getName());
        nameLbl.setFont(AppStyles.BODY_BOLD);
        nameLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel deptLbl = new JLabel(st.getDepartment());
        deptLbl.setFont(AppStyles.BODY);
        deptLbl.setForeground(AppColors.PRIMARY_TEXT);

        JRadioButton presentRadio = new JRadioButton("Present");
        presentRadio.setFont(AppStyles.BODY_BOLD);
        presentRadio.setForeground(AppColors.SUCCESS);
        presentRadio.setBackground(AppColors.SURFACE);

        JRadioButton absentRadio = new JRadioButton("Absent");
        absentRadio.setFont(AppStyles.BODY_BOLD);
        absentRadio.setForeground(AppColors.DANGER);
        absentRadio.setBackground(AppColors.SURFACE);

        ButtonGroup group = new ButtonGroup();
        group.add(presentRadio);
        group.add(absentRadio);

        if (status == AttendanceStatus.PRESENT) {
            presentRadio.setSelected(true);
        } else {
            absentRadio.setSelected(true);
        }

        presentRadio.setEnabled(editable);
        absentRadio.setEnabled(editable);

        rowBindings.add(new StudentRowBinding(st, presentRadio, absentRadio));

        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        radioPanel.setBackground(AppColors.SURFACE);
        radioPanel.add(presentRadio);
        radioPanel.add(absentRadio);

        addCell(row, idLbl, 0, 0.14);
        addCell(row, nameLbl, 1, 0.34);
        addCell(row, deptLbl, 2, 0.22);
        addCell(row, radioPanel, 3, 0.30);
        return row;
    }

    private void requestUnlock() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "This session is CLOSED. Do you want to unlock attendance for a controlled correction?",
            "Confirm Admin Correction",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            unlockedForCorrection = true;
            loadStudentsForSession();
        }
    }

    private void saveAttendance() {
        Session session = (Session) sessionCombo.getSelectedItem();
        if (session == null || rowBindings.isEmpty()) {
            return;
        }
        List<Attendance> toSave = new ArrayList<>();
        for (int i = 0; i < rowBindings.size(); i++) {
            StudentRowBinding binding = rowBindings.get(i);
            AttendanceStatus status = binding.presentRadio.isSelected()
                    ? AttendanceStatus.PRESENT
                    : AttendanceStatus.ABSENT;
            toSave.add(new Attendance(0, binding.student.getStudentId(), session.getSessionId(),
                    status, null, "127.0.0.1"));
        }

        try {
            attendanceDAO.saveSessionAttendance(session.getSessionId(), toSave);
            unlockedForCorrection = false;
            JOptionPane.showMessageDialog(
                this,
                "Attendance saved successfully for " + toSave.size() + " student(s).",
                "Attendance Saved",
                JOptionPane.INFORMATION_MESSAGE
            );
            loadStudentsForSession();
        } catch (SQLException ex) {
            System.err.println("Error saving attendance: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Could not save attendance: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showEmpty(String message) {
        listContainer.removeAll();
        listContainer.add(AppStyles.createEmptyState(message));
        listContainer.revalidate();
        listContainer.repaint();
        saveButton.setEnabled(false);
        unlockButton.setVisible(false);
        statusInfoLabel.setText(message);
        statusInfoLabel.setForeground(AppColors.SECONDARY_TEXT);
    }
}
