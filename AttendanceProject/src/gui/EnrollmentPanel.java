/*
 * Purpose: Attendly Student Enrollment panel for many-to-many course enrollments and roster management.
 * Owner: <teammate name>
 */
package gui;

import dao.CourseDAO;
import dao.StudentDAO;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import model.Course;
import model.Student;

public final class EnrollmentPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final CourseDAO courseDAO = new CourseDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    private final JTextField studentIdField = new JTextField(10);
    private final JTextField courseIdField = new JTextField(10);
    private final JLabel coursesHintLabel = new JLabel("");
    private final JLabel rosterTitleLabel = new JLabel("Course Roster");
    private final JPanel rosterContainer = new JPanel();

    private int selectedCourseId = 1;

    public EnrollmentPanel() {
        setLayout(new BorderLayout());
        setBackground(UiStyle.WORKSPACE_BG);

        JPanel page = new JPanel();
        page.setBackground(UiStyle.WORKSPACE_BG);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel heading = UiStyle.createPageHeading(
                "Student Enrollment",
                "Enroll or unenroll students in courses and inspect course rosters.",
                null);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        page.add(heading);
        page.add(Box.createRigidArea(new Dimension(0, 18)));

        page.add(buildControlCard());
        page.add(Box.createRigidArea(new Dimension(0, 18)));
        page.add(buildRosterCard());

        add(UiStyle.createCleanScrollPane(page), BorderLayout.CENTER);
        refreshData();
    }

    public void refreshData() {
        try {
            List<Course> courses = courseDAO.getAllCourses();
            StringBuilder sb = new StringBuilder("Available Courses: ");
            for (int i = 0; i < courses.size(); i++) {
                if (i > 0) {
                    sb.append("   |   ");
                }
                Course c = courses.get(i);
                sb.append("ID ").append(c.getId()).append(": ").append(c.getCourseCode())
                  .append(" (").append(c.getCourseName()).append(")");
            }
            coursesHintLabel.setText(sb.toString());

            if (!courses.isEmpty() && courseDAO.getCourseById(selectedCourseId) == null) {
                selectedCourseId = courses.get(0).getId();
            }
            if (courseIdField.getText().trim().isEmpty() && !courses.isEmpty()) {
                courseIdField.setText(String.valueOf(selectedCourseId));
            }
            renderRoster();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load enrollment data: " + e.getMessage());
        }
    }

    private RoundedPanel buildControlCard() {
        RoundedPanel card = UiStyle.createSurfaceCard();
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        JPanel wrap = new JPanel(new BorderLayout(0, 10));
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel row = new JPanel(new GridLayout(1, 3, 14, 0));
        row.setOpaque(false);
        row.add(UiStyle.createLabeledInput("Student ID", studentIdField));
        row.add(UiStyle.createLabeledInput("Course ID", courseIdField));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 22));
        btns.setOpaque(false);
        RoundedButton enrollBtn = UiStyle.createPrimaryButton("Enroll");
        RoundedButton unenrollBtn = UiStyle.createDangerButton("Unenroll");
        RoundedButton viewBtn = UiStyle.createSecondaryButton("View Roster");

        enrollBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { handleEnroll(); }
        });
        unenrollBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { handleUnenroll(); }
        });
        viewBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { handleViewRoster(); }
        });
        btns.add(enrollBtn);
        btns.add(unenrollBtn);
        btns.add(viewBtn);
        row.add(btns);

        coursesHintLabel.setFont(UiStyle.FONT_TABLE);
        coursesHintLabel.setForeground(UiStyle.MUTED);

        wrap.add(row, BorderLayout.CENTER);
        wrap.add(coursesHintLabel, BorderLayout.SOUTH);
        card.add(wrap, BorderLayout.CENTER);
        return card;
    }

    private RoundedPanel buildRosterCard() {
        RoundedPanel card = UiStyle.createSurfaceCard();

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 18, 14, 18));
        rosterTitleLabel.setFont(UiStyle.FONT_SECTION_TITLE);
        rosterTitleLabel.setForeground(UiStyle.INK);
        header.add(rosterTitleLabel, BorderLayout.WEST);
        card.add(header, BorderLayout.NORTH);

        rosterContainer.setBackground(UiStyle.SURFACE);
        rosterContainer.setLayout(new BoxLayout(rosterContainer, BoxLayout.Y_AXIS));
        card.add(rosterContainer, BorderLayout.CENTER);
        return card;
    }

    private void handleEnroll() {
        int studentId = parseId(studentIdField.getText(), "Student ID");
        int courseId = parseId(courseIdField.getText(), "Course ID");
        if (studentId < 0 || courseId < 0) {
            return;
        }
        try {
            if (studentDAO.getStudentById(studentId) == null) {
                UiStyle.showWarning(this, "Student #" + studentId + " does not exist.");
                return;
            }
            if (courseDAO.getCourseById(courseId) == null) {
                UiStyle.showWarning(this, "Course #" + courseId + " does not exist.");
                return;
            }
            if (courseDAO.isStudentEnrolled(studentId, courseId)) {
                UiStyle.showWarning(this,
                        "Student #" + studentId + " is already enrolled in course #" + courseId + ".");
                return;
            }
            courseDAO.enrollStudent(studentId, courseId);
            UiStyle.showInfo(this, "Student enrolled successfully.");
            selectedCourseId = courseId;
            renderRoster();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Enrollment failed: " + e.getMessage());
        }
    }

    private void handleUnenroll() {
        int studentId = parseId(studentIdField.getText(), "Student ID");
        int courseId = parseId(courseIdField.getText(), "Course ID");
        if (studentId < 0 || courseId < 0) {
            return;
        }
        try {
            if (courseDAO.unenrollStudent(studentId, courseId)) {
                UiStyle.showInfo(this, "Student unenrolled.");
                selectedCourseId = courseId;
                renderRoster();
            } else {
                UiStyle.showWarning(this, "Student #" + studentId + " is not enrolled in course #" + courseId + ".");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Unenroll failed: " + e.getMessage());
        }
    }

    private void handleViewRoster() {
        int courseId = parseId(courseIdField.getText(), "Course ID");
        if (courseId < 0) {
            return;
        }
        selectedCourseId = courseId;
        try {
            renderRoster();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load roster: " + e.getMessage());
        }
    }

    private void renderRoster() throws SQLException {
        rosterContainer.removeAll();
        Course course = courseDAO.getCourseById(selectedCourseId);
        if (course == null) {
            rosterTitleLabel.setText("Course Roster");
            rosterContainer.add(UiStyle.createEmptyState("Enter a valid Course ID to view enrolled students."));
        } else {
            List<Student> enrolled = courseDAO.getStudentsOfCourse(selectedCourseId);
            rosterTitleLabel.setText("Enrolled Students in " + course.getCourseCode()
                    + " - " + course.getCourseName() + " (" + enrolled.size() + ")");
            rosterContainer.add(buildHeaderRow());
            if (enrolled.isEmpty()) {
                rosterContainer.add(UiStyle.createEmptyState("No students enrolled in this course yet."));
            } else {
                for (Student s : enrolled) {
                    rosterContainer.add(buildStudentRow(s));
                }
            }
        }
        rosterContainer.revalidate();
        rosterContainer.repaint();
    }

    private static final int[] COL_WIDTHS = { 100, 230, 310, 230, 150 };

    private JPanel buildHeaderRow() {
        String[] cols = { "Student ID", "Name", "Email", "Department", "Action" };
        java.awt.Component[] cells = new java.awt.Component[cols.length];
        for (int i = 0; i < cols.length; i++) {
            cells[i] = makeCell(cols[i], true, UiStyle.MUTED, i == 0 ? 18 : 6);
        }
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, 40, true);
    }

    private JPanel buildStudentRow(final Student s) {
        JPanel act = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        act.setOpaque(false);
        RoundedButton removeBtn = UiStyle.createSmallRowButton("Unenroll", true);
        removeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    courseDAO.unenrollStudent(s.getId(), selectedCourseId);
                    renderRoster();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                    UiStyle.showError(EnrollmentPanel.this, "Unenroll failed: " + ex.getMessage());
                }
            }
        });
        act.add(removeBtn);

        java.awt.Component[] cells = {
            makeCell("#" + s.getId(), false, UiStyle.MUTED, 18),
            makeCell(s.getName(), true, UiStyle.INK, 6),
            makeCell(s.getEmail(), false, UiStyle.MUTED, 6),
            makeCell(s.getDepartment(), false, UiStyle.INK, 6),
            act
        };
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, UiStyle.TABLE_ROW_HEIGHT, false);
    }

    private int parseId(String raw, String fieldName) {
        String trimmed = raw.trim();
        if (trimmed.isEmpty()) {
            UiStyle.showWarning(this, "Please enter " + fieldName + ".");
            return -1;
        }
        try {
            int val = Integer.parseInt(trimmed);
            if (val <= 0) {
                UiStyle.showWarning(this, fieldName + " must be a positive integer.");
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
            UiStyle.showWarning(this, fieldName + " must be a valid integer.");
            return -1;
        }
    }

    private JLabel makeCell(String text, boolean bold, java.awt.Color color, int leftPad) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(bold ? UiStyle.FONT_TABLE_BOLD : UiStyle.FONT_TABLE);
        lbl.setForeground(color);
        lbl.setBorder(new EmptyBorder(0, leftPad, 0, 6));
        return lbl;
    }
}
