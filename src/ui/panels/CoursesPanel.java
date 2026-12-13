package ui.panels;

import dao.CourseDAO;
import dao.StudentDAO;
import dao.TeacherDAO;
import models.Course;
import models.Student;
import models.Teacher;
import ui.components.AppColors;
import ui.components.AppStyles;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

/**
 * Courses Management screen: course CRUD, teacher assignments (course_teachers),
 * and student enrollments (student_courses).
 */
public class CoursesPanel extends JPanel {
    private final CourseDAO courseDAO = new CourseDAO();
    private final TeacherDAO teacherDAO = new TeacherDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final JTextField searchField = AppStyles.createTextField(24);
    private final JPanel listContainer = new JPanel();

    public CoursesPanel() {
        setLayout(new BorderLayout());
        setBackground(AppColors.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.BACKGROUND);
        top.add(AppStyles.createPageHeader(
            "Courses Management",
            "Manage courses, assign teachers, and enroll students."
        ), BorderLayout.NORTH);
        top.add(buildToolbar(), BorderLayout.SOUTH);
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

        loadCourses("");
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(AppColors.BACKGROUND);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(AppColors.BACKGROUND);
        searchField.setPreferredSize(new Dimension(280, 38));
        JButton searchBtn = AppStyles.createSecondaryButton("Search");
        JButton resetBtn = AppStyles.createSecondaryButton("Reset");

        searchBtn.addActionListener(e -> loadCourses(searchField.getText()));
        searchField.addActionListener(e -> loadCourses(searchField.getText()));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadCourses("");
        });

        left.add(searchField);
        left.add(searchBtn);
        left.add(resetBtn);

        JButton addBtn = AppStyles.createPrimaryButton("+ Add Course");
        addBtn.addActionListener(e -> openCourseDialog(null));

        bar.add(left, BorderLayout.WEST);
        bar.add(addBtn, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildHeaderRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.TABLE_HEADER_BG);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        addCell(row, headerLabel("Code"), 0, 0.10);
        addCell(row, headerLabel("Course Name"), 1, 0.22);
        addCell(row, headerLabel("Credits"), 2, 0.08);
        addCell(row, headerLabel("Assigned Teachers"), 3, 0.20);
        addCell(row, headerLabel("Enrolled"), 4, 0.09);
        addCell(row, headerLabel("Actions"), 5, 0.31);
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

    private void loadCourses(String keyword) {
        listContainer.removeAll();
        try {
            List<Course> courses = courseDAO.searchCourses(keyword);
            if (courses.isEmpty()) {
                listContainer.add(AppStyles.createEmptyState(
                    keyword.trim().isEmpty()
                        ? "No courses created yet. Click '+ Add Course' to add one."
                        : "No courses match your search criteria."
                ));
            } else {
                for (int i = 0; i < courses.size(); i++) {
                    listContainer.add(buildCourseRow(courses.get(i)));
                }
                listContainer.add(Box.createVerticalGlue());
            }
        } catch (SQLException ex) {
            System.err.println("Error loading courses: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Could not load courses: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel buildCourseRow(Course c) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        JLabel codeLbl = AppStyles.createBadge(c.getCourseCode(), AppColors.INFO_TINT, AppColors.DARK_BLUE);

        JLabel nameLbl = new JLabel(c.getCourseName());
        nameLbl.setFont(AppStyles.BODY_BOLD);
        nameLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel creditsLbl = new JLabel(c.getCreditHours() + " cr");
        creditsLbl.setFont(AppStyles.BODY);
        creditsLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel teachersLbl = new JLabel(c.getTeacherSummary());
        teachersLbl.setFont(AppStyles.BODY);
        teachersLbl.setForeground(
            "Unassigned".equals(c.getTeacherSummary()) ? AppColors.SECONDARY_TEXT : AppColors.PRIMARY_TEXT
        );

        JLabel enrolledLbl = new JLabel(c.getEnrolledCount() + " student(s)");
        enrolledLbl.setFont(AppStyles.BODY);
        enrolledLbl.setForeground(AppColors.PRIMARY_TEXT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        actions.setBackground(AppColors.SURFACE);

        JButton editBtn = AppStyles.createSmallButton("Edit", AppColors.SURFACE, AppColors.PRIMARY_BLUE, true);
        JButton assignBtn = AppStyles.createSmallButton("Teachers", AppColors.SURFACE, AppColors.DARK_BLUE, true);
        JButton enrollBtn = AppStyles.createSmallButton("Enroll", AppColors.SURFACE, AppColors.TURQUOISE, true);
        JButton delBtn = AppStyles.createSmallButton("Delete", AppColors.ERROR_TINT, AppColors.DANGER, false);

        editBtn.addActionListener(e -> openCourseDialog(c));
        assignBtn.addActionListener(e -> openAssignTeachersDialog(c));
        enrollBtn.addActionListener(e -> openEnrollStudentsDialog(c));
        delBtn.addActionListener(e -> confirmDelete(c));

        actions.add(editBtn);
        actions.add(assignBtn);
        actions.add(enrollBtn);
        actions.add(delBtn);

        addCell(row, codeLbl, 0, 0.10);
        addCell(row, nameLbl, 1, 0.22);
        addCell(row, creditsLbl, 2, 0.08);
        addCell(row, teachersLbl, 3, 0.20);
        addCell(row, enrolledLbl, 4, 0.09);
        addCell(row, actions, 5, 0.31);
        return row;
    }

    private void confirmDelete(Course c) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete course '" + c.getCourseCode() + " - " + c.getCourseName() + "'?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            courseDAO.deleteCourse(c.getCourseId());
            JOptionPane.showMessageDialog(this, "Course deleted successfully.",
                    "Deleted", JOptionPane.INFORMATION_MESSAGE);
            loadCourses(searchField.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Delete Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void openCourseDialog(Course existing) {
        boolean isEdit = existing != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, isEdit ? "Edit Course" : "Add Course",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(AppColors.SURFACE);

        JTextField codeField = AppStyles.createTextField(20);
        JTextField nameField = AppStyles.createTextField(20);
        JTextField creditsField = AppStyles.createTextField(20);
        JTextArea descArea = new JTextArea(4, 20);
        AppStyles.styleTextArea(descArea);
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(new LineBorder(AppColors.BORDER, 1));

        if (isEdit) {
            codeField.setText(existing.getCourseCode());
            nameField.setText(existing.getCourseName());
            creditsField.setText(String.valueOf(existing.getCreditHours()));
            descArea.setText(existing.getDescription() != null ? existing.getDescription() : "");
        } else {
            creditsField.setText("3");
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.SURFACE);
        form.setBorder(new EmptyBorder(20, 24, 12, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        addFormComp(form, gbc, 0, "Course Code *", codeField);
        addFormComp(form, gbc, 1, "Course Name *", nameField);
        addFormComp(form, gbc, 2, "Credit Hours *", creditsField);
        addFormComp(form, gbc, 3, "Description", descScroll);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(AppColors.BACKGROUND);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JButton cancelBtn = AppStyles.createSecondaryButton("Cancel");
        JButton saveBtn = AppStyles.createPrimaryButton(isEdit ? "Save Changes" : "Add Course");

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            String code = codeField.getText().trim().toUpperCase();
            String name = nameField.getText().trim();
            String creditsText = creditsField.getText().trim();
            String desc = descArea.getText().trim();

            if (code.isEmpty() || name.isEmpty() || creditsText.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Course code, name, and credit hours are required.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int credits;
            try {
                credits = Integer.parseInt(creditsText);
                if (credits <= 0 || credits > 12) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Credit hours must be a positive number (1-12).",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int excludeId = isEdit ? existing.getCourseId() : -1;
                if (courseDAO.existsByCourseCode(code, excludeId)) {
                    JOptionPane.showMessageDialog(dialog, "A course with code '" + code + "' already exists.",
                            "Duplicate Code", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (isEdit) {
                    existing.setCourseCode(code);
                    existing.setCourseName(name);
                    existing.setCreditHours(credits);
                    existing.setDescription(desc);
                    courseDAO.updateCourse(existing);
                } else {
                    courseDAO.addCourse(new Course(0, code, name, desc, credits));
                }
                dialog.dispose();
                loadCourses(searchField.getText());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, "Could not save course: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        footer.add(cancelBtn);
        footer.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(480, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openAssignTeachersDialog(Course course) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Assign Teachers — " + course.getCourseCode(),
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(0, 12));
        dialog.getContentPane().setBackground(AppColors.SURFACE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 14));
        top.setBackground(AppColors.BACKGROUND);
        top.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        JComboBox<Teacher> teacherCombo = new JComboBox<>();
        AppStyles.styleComboBox(teacherCombo);
        try {
            List<Teacher> allTeachers = teacherDAO.getAllTeachers();
            for (int i = 0; i < allTeachers.size(); i++) {
                teacherCombo.addItem(allTeachers.get(i));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialog, "Could not load teachers: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        JButton assignBtn = AppStyles.createPrimaryButton("Assign Teacher");
        top.add(teacherCombo);
        top.add(assignBtn);

        JPanel assignedList = new JPanel();
        assignedList.setLayout(new BoxLayout(assignedList, BoxLayout.Y_AXIS));
        assignedList.setBackground(AppColors.SURFACE);
        assignedList.setBorder(new EmptyBorder(10, 16, 10, 16));

        Runnable refreshAssigned = () -> {
            assignedList.removeAll();
            try {
                List<Teacher> assigned = courseDAO.getAssignedTeachers(course.getCourseId());
                if (assigned.isEmpty()) {
                    assignedList.add(AppStyles.createEmptyState("No teachers assigned to this course yet."));
                } else {
                    for (int i = 0; i < assigned.size(); i++) {
                        Teacher t = assigned.get(i);
                        JPanel row = new JPanel(new BorderLayout());
                        row.setBackground(AppColors.SURFACE);
                        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
                        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

                        JLabel lbl = new JLabel(t.getName() + " (" + t.getDepartment() + ")");
                        lbl.setFont(AppStyles.BODY);
                        lbl.setBorder(new EmptyBorder(8, 6, 8, 6));

                        JButton removeBtn = AppStyles.createSmallButton("Remove", AppColors.ERROR_TINT, AppColors.DANGER, false);
                        removeBtn.addActionListener(ev -> {
                            try {
                                courseDAO.removeTeacherAssignment(course.getCourseId(), t.getTeacherId());
                                loadCourses(searchField.getText());
                                dialog.dispose();
                                openAssignTeachersDialog(course);
                            } catch (SQLException ex) {
                                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                                        "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        });

                        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
                        right.setBackground(AppColors.SURFACE);
                        right.add(removeBtn);

                        row.add(lbl, BorderLayout.WEST);
                        row.add(right, BorderLayout.EAST);
                        assignedList.add(row);
                    }
                    assignedList.add(Box.createVerticalGlue());
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            assignedList.revalidate();
            assignedList.repaint();
        };

        assignBtn.addActionListener(e -> {
            Teacher selected = (Teacher) teacherCombo.getSelectedItem();
            if (selected == null) {
                return;
            }
            try {
                courseDAO.assignTeacher(course.getCourseId(), selected.getTeacherId());
                refreshAssigned.run();
                loadCourses(searchField.getText());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Assignment Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        refreshAssigned.run();

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setBackground(AppColors.BACKGROUND);
        JButton closeBtn = AppStyles.createSecondaryButton("Done");
        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(closeBtn);

        dialog.add(top, BorderLayout.NORTH);
        dialog.add(AppStyles.createCleanScrollPane(assignedList), BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(520, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void openEnrollStudentsDialog(Course course) {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Enroll Students — " + course.getCourseCode(),
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout(0, 12));
        dialog.getContentPane().setBackground(AppColors.SURFACE);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        top.setBackground(AppColors.BACKGROUND);
        top.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        JComboBox<Student> studentCombo = new JComboBox<>();
        AppStyles.styleComboBox(studentCombo);
        studentCombo.setPreferredSize(new Dimension(220, 38));
        try {
            List<Student> allStudents = studentDAO.getAllStudents();
            for (int i = 0; i < allStudents.size(); i++) {
                studentCombo.addItem(allStudents.get(i));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(dialog, "Could not load students: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }

        JTextField dateField = AppStyles.createTextField(10);
        dateField.setText(LocalDate.now().toString());
        dateField.setPreferredSize(new Dimension(115, 38));
        dateField.setToolTipText("Enrollment date (YYYY-MM-DD)");

        JButton enrollBtn = AppStyles.createPrimaryButton("Enroll");
        top.add(studentCombo);
        top.add(new JLabel("Date:"));
        top.add(dateField);
        top.add(enrollBtn);

        JPanel enrolledList = new JPanel();
        enrolledList.setLayout(new BoxLayout(enrolledList, BoxLayout.Y_AXIS));
        enrolledList.setBackground(AppColors.SURFACE);
        enrolledList.setBorder(new EmptyBorder(10, 16, 10, 16));

        Runnable refreshEnrolled = () -> {
            enrolledList.removeAll();
            try {
                List<Student> enrolled = courseDAO.getEnrolledStudents(course.getCourseId());
                if (enrolled.isEmpty()) {
                    enrolledList.add(AppStyles.createEmptyState("No students enrolled in this course yet."));
                } else {
                    for (int i = 0; i < enrolled.size(); i++) {
                        Student st = enrolled.get(i);
                        JPanel row = new JPanel(new BorderLayout());
                        row.setBackground(AppColors.SURFACE);
                        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
                        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

                        JLabel lbl = new JLabel("#" + st.getStudentId() + "  " + st.getName()
                                + " (" + st.getDepartment() + ")");
                        lbl.setFont(AppStyles.BODY);
                        lbl.setBorder(new EmptyBorder(8, 6, 8, 6));

                        JButton removeBtn = AppStyles.createSmallButton("Remove", AppColors.ERROR_TINT, AppColors.DANGER, false);
                        removeBtn.addActionListener(ev -> {
                            try {
                                courseDAO.unenrollStudent(st.getStudentId(), course.getCourseId());
                                loadCourses(searchField.getText());
                                dialog.dispose();
                                openEnrollStudentsDialog(course);
                            } catch (SQLException ex) {
                                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                                        "Cannot Remove", JOptionPane.WARNING_MESSAGE);
                            }
                        });

                        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
                        right.setBackground(AppColors.SURFACE);
                        right.add(removeBtn);

                        row.add(lbl, BorderLayout.WEST);
                        row.add(right, BorderLayout.EAST);
                        enrolledList.add(row);
                    }
                    enrolledList.add(Box.createVerticalGlue());
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            enrolledList.revalidate();
            enrolledList.repaint();
        };

        enrollBtn.addActionListener(e -> {
            Student selected = (Student) studentCombo.getSelectedItem();
            if (selected == null) {
                JOptionPane.showMessageDialog(dialog, "Please add a student first before enrolling.",
                        "No Student", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String dateStr = dateField.getText().trim();
            try {
                LocalDate.parse(dateStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Enrollment date must be in YYYY-MM-DD format.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                courseDAO.enrollStudent(selected.getStudentId(), course.getCourseId(), dateStr);
                refreshEnrolled.run();
                loadCourses(searchField.getText());
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(),
                        "Enrollment Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        refreshEnrolled.run();

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        footer.setBackground(AppColors.BACKGROUND);
        JButton closeBtn = AppStyles.createSecondaryButton("Done");
        closeBtn.addActionListener(e -> dialog.dispose());
        footer.add(closeBtn);

        dialog.add(top, BorderLayout.NORTH);
        dialog.add(AppStyles.createCleanScrollPane(enrolledList), BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(580, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addFormComp(JPanel form, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        form.add(AppStyles.createFormLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        form.add(comp, gbc);
    }
}
