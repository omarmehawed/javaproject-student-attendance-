/*
 * Purpose: Attendly Courses Management panel with 3 KPI cards, paged table, Assign Me, and inline form.
 * Owner: <teammate name>
 */
package gui;

import dao.CourseDAO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import model.Course;
import model.Student;
import model.Teacher;

public final class CoursesPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int MIN_CREDITS = 1;
    private static final int MAX_CREDITS = 12;

    private final Teacher currentTeacher;
    private final CourseDAO courseDAO = new CourseDAO();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private final JPanel metricsPanel = new JPanel(new GridLayout(1, 3, 16, 0));
    private final JTextField searchField = new JTextField(20);
    private final JPanel tableContainer = new JPanel();
    private final JLabel pageInfoLabel = new JLabel("");
    private final JLabel pageNumLabel = new JLabel("");
    private final RoundedButton prevBtn = UiStyle.createSecondaryButton("Previous", UiStyle.loadIcon("left_ink.png"));
    private final RoundedButton nextBtn = UiStyle.createSecondaryButton("Next", UiStyle.loadIcon("right_ink.png"));

    private final JLabel formTitleLabel = new JLabel("Add Course");
    private final JTextField codeField = new JTextField(16);
    private final JTextField nameField = new JTextField(18);
    private final JTextField creditsField = new JTextField(10);
    private final JTextField descField = new JTextField(24);
    private final RoundedButton saveBtn = UiStyle.createPrimaryButton("Save Course");

    private List<Course> allCourses = new ArrayList<Course>();
    private List<Course> filteredCourses = new ArrayList<Course>();
    private HashSet<Integer> myCourseIds = new HashSet<Integer>();
    private int currentPage = 1;
    private Course editingCourse = null;
    private boolean viewOnlyMode = false;

    public CoursesPanel(Teacher teacher) {
        this.currentTeacher = teacher;

        setLayout(new BorderLayout());
        setBackground(UiStyle.WORKSPACE_BG);

        cards.setBackground(UiStyle.WORKSPACE_BG);
        cards.add(buildListView(), "LIST");
        cards.add(buildFormView(), "FORM");
        add(cards, BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        try {
            allCourses = courseDAO.getAllCourses();
            myCourseIds = new HashSet<Integer>();
            for (Course c : courseDAO.getCoursesOfTeacher(currentTeacher.getId())) {
                myCourseIds.add(Integer.valueOf(c.getId()));
            }
            updateMetrics();
            applyFilterAndRender();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load courses: " + e.getMessage());
        }
    }

    private void updateMetrics() throws SQLException {
        HashSet<Integer> uniqueEnrolled = new HashSet<Integer>();
        for (Course c : allCourses) {
            for (Student s : courseDAO.getStudentsOfCourse(c.getId())) {
                uniqueEnrolled.add(Integer.valueOf(s.getId()));
            }
        }
        metricsPanel.removeAll();
        metricsPanel.add(UiStyle.createMetricCard("Total Courses",
                String.valueOf(allCourses.size()), "courses_blue.png", "blue"));
        metricsPanel.add(UiStyle.createMetricCard("Assigned to Me",
                String.valueOf(myCourseIds.size()), "teachers_teal.png", "teal"));
        metricsPanel.add(UiStyle.createMetricCard("Enrolled Students",
                String.valueOf(uniqueEnrolled.size()), "students_dark.png", "dark"));
        metricsPanel.revalidate();
        metricsPanel.repaint();
    }

    private JPanel buildListView() {
        JPanel page = new JPanel();
        page.setBackground(UiStyle.WORKSPACE_BG);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedButton addBtn = UiStyle.createPrimaryButton("Add Course", UiStyle.loadIcon("plus_white.png"));
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { openForm(null, false); }
        });

        JPanel heading = UiStyle.createPageHeading(
                "Courses Management",
                "Organize courses and their academic assignments.",
                addBtn);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        page.add(heading);
        page.add(Box.createRigidArea(new Dimension(0, 18)));

        metricsPanel.setOpaque(false);
        metricsPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 136));
        page.add(metricsPanel);
        page.add(Box.createRigidArea(new Dimension(0, 18)));

        RoundedPanel tableCard = UiStyle.createSurfaceCard();
        tableCard.add(buildFilterBar(), BorderLayout.NORTH);

        tableContainer.setBackground(UiStyle.SURFACE);
        tableContainer.setLayout(new BoxLayout(tableContainer, BoxLayout.Y_AXIS));
        tableCard.add(tableContainer, BorderLayout.CENTER);
        tableCard.add(buildPaginationFooter(), BorderLayout.SOUTH);

        page.add(tableCard);

        JPanel host = new JPanel(new BorderLayout());
        host.setBackground(UiStyle.WORKSPACE_BG);
        host.add(UiStyle.createCleanScrollPane(page), BorderLayout.CENTER);
        return host;
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 14));
        bar.setOpaque(false);

        JPanel searchBox = UiStyle.createLabeledInput("Search (Course Code or Name)", searchField);
        searchBox.setPreferredSize(new Dimension(320, 68));
        bar.add(searchBox);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 22));
        btns.setOpaque(false);
        RoundedButton filterBtn = UiStyle.createPrimaryButton("Filter");
        RoundedButton resetBtn = UiStyle.createSecondaryButton("Reset");

        filterBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentPage = 1;
                applyFilterAndRender();
            }
        });
        resetBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                currentPage = 1;
                applyFilterAndRender();
            }
        });
        btns.add(filterBtn);
        btns.add(resetBtn);
        bar.add(btns);
        return bar;
    }

    private JPanel buildPaginationFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.LINE));
        JPanel inner = new JPanel(new BorderLayout());
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(10, 16, 10, 16));

        pageInfoLabel.setFont(UiStyle.FONT_BODY);
        pageInfoLabel.setForeground(UiStyle.MUTED);
        inner.add(pageInfoLabel, BorderLayout.WEST);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        controls.setOpaque(false);
        pageNumLabel.setFont(UiStyle.FONT_BODY);
        pageNumLabel.setForeground(UiStyle.MUTED);

        prevBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentPage > 1) { currentPage--; renderTablePage(); }
            }
        });
        nextBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int totalPages = Math.max(1, (int) Math.ceil(filteredCourses.size() / (double) UiStyle.PAGE_SIZE));
                if (currentPage < totalPages) { currentPage++; renderTablePage(); }
            }
        });
        controls.add(prevBtn);
        controls.add(pageNumLabel);
        controls.add(nextBtn);
        inner.add(controls, BorderLayout.EAST);
        footer.add(inner, BorderLayout.CENTER);
        return footer;
    }

    private void applyFilterAndRender() {
        String q = searchField.getText().trim().toLowerCase();
        filteredCourses = new ArrayList<Course>();
        for (Course c : allCourses) {
            if (q.isEmpty()
                    || c.getCourseCode().toLowerCase().contains(q)
                    || c.getCourseName().toLowerCase().contains(q)) {
                filteredCourses.add(c);
            }
        }
        renderTablePage();
    }

    private void renderTablePage() {
        tableContainer.removeAll();
        tableContainer.add(buildHeaderRow());

        int total = filteredCourses.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) UiStyle.PAGE_SIZE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        if (total == 0) {
            tableContainer.add(UiStyle.createEmptyState("No courses match the current filter."));
            pageInfoLabel.setText("0 records");
        } else {
            int start = (currentPage - 1) * UiStyle.PAGE_SIZE;
            int end = Math.min(start + UiStyle.PAGE_SIZE, total);
            for (int i = start; i < end; i++) {
                tableContainer.add(buildCourseRow(filteredCourses.get(i)));
            }
            pageInfoLabel.setText("Showing " + (start + 1) + "-" + end + " of " + total);
        }

        pageNumLabel.setText(currentPage + " / " + totalPages);
        prevBtn.setEnabled(currentPage > 1);
        nextBtn.setEnabled(currentPage < totalPages);
        tableContainer.revalidate();
        tableContainer.repaint();
    }

    private static final int[] COL_WIDTHS = { 60, 110, 210, 75, 165, 85, 315 };

    private JPanel buildHeaderRow() {
        String[] headers = { "ID", "Course Code", "Course Name", "Credits", "Teacher", "Students", "Actions" };
        java.awt.Component[] cells = new java.awt.Component[headers.length];
        for (int i = 0; i < headers.length; i++) {
            cells[i] = makeCell(headers[i], true, UiStyle.MUTED, i == 0 ? 16 : 6);
        }
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, 40, true);
    }

    private JPanel buildCourseRow(final Course c) {
        int studentCount = 0;
        try {
            studentCount = courseDAO.getStudentsOfCourse(c.getId()).size();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        boolean assigned = myCourseIds.contains(Integer.valueOf(c.getId()));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        actions.setOpaque(false);
        RoundedButton assignBtn = UiStyle.createSmallRowButton("Assign Me", false);
        assignBtn.setEnabled(!assigned);
        RoundedButton viewBtn = UiStyle.createSmallRowButton("View", false);
        RoundedButton editBtn = UiStyle.createSmallRowButton("Edit", false);
        RoundedButton delBtn = UiStyle.createSmallRowButton("Delete", true);

        assignBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { assignMe(c); }
        });
        viewBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { openForm(c, true); }
        });
        editBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { openForm(c, false); }
        });
        delBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { deleteCourse(c); }
        });

        actions.add(assignBtn);
        actions.add(viewBtn);
        actions.add(editBtn);
        actions.add(delBtn);

        java.awt.Component[] cells = {
            makeCell("#" + c.getId(), false, UiStyle.MUTED, 16),
            makeCell(c.getCourseCode(), true, UiStyle.BLUE, 6),
            makeCell(c.getCourseName(), true, UiStyle.INK, 6),
            makeCell(String.valueOf(c.getCreditHours()), false, UiStyle.INK, 6),
            makeCell(assigned ? currentTeacher.getName() : "Unassigned", false, UiStyle.MUTED, 6),
            makeCell(String.valueOf(studentCount), false, UiStyle.INK, 6),
            actions
        };
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, UiStyle.TABLE_ROW_HEIGHT, false);
    }

    private JPanel buildFormView() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UiStyle.WORKSPACE_BG);

        RoundedPanel formCard = UiStyle.createSurfaceCard();
        formCard.setPreferredSize(new Dimension(600, 400));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new MatteBorder(0, 0, 1, 0, UiStyle.LINE));
        formTitleLabel.setFont(UiStyle.FONT_SECTION_TITLE);
        formTitleLabel.setForeground(UiStyle.INK);
        formTitleLabel.setBorder(new EmptyBorder(16, 20, 16, 20));
        header.add(formTitleLabel, BorderLayout.WEST);

        RoundedButton backBtn = UiStyle.createSecondaryButton("Back to List");
        backBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { cardLayout.show(cards, "LIST"); }
        });
        JPanel bw = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        bw.setOpaque(false);
        bw.add(backBtn);
        header.add(bw, BorderLayout.EAST);
        formCard.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 14));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(20, 20, 20, 20));
        grid.add(UiStyle.createLabeledInput("Course Code *", codeField));
        grid.add(UiStyle.createLabeledInput("Course Name *", nameField));
        grid.add(UiStyle.createLabeledInput("Credit Hours *", creditsField));
        grid.add(UiStyle.createLabeledInput("Description", descField));
        formCard.add(grid, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.LINE));
        RoundedButton cancelBtn = UiStyle.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { cardLayout.show(cards, "LIST"); }
        });
        saveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { saveCourse(); }
        });
        footer.add(cancelBtn);
        footer.add(saveBtn);
        formCard.add(footer, BorderLayout.SOUTH);

        outer.add(formCard);
        return outer;
    }

    private void openForm(Course c, boolean viewOnly) {
        editingCourse = c;
        viewOnlyMode = viewOnly;
        if (c == null) {
            formTitleLabel.setText("Add Course");
            codeField.setText("");
            nameField.setText("");
            creditsField.setText("3");
            descField.setText("");
        } else {
            String title = viewOnly
                    ? "Course Details (#" + c.getId() + ")"
                    : "Edit Course (#" + c.getId() + ")";
            formTitleLabel.setText(title);
            codeField.setText(c.getCourseCode());
            nameField.setText(c.getCourseName());
            creditsField.setText(String.valueOf(c.getCreditHours()));
            descField.setText(c.getDescription() == null ? "" : c.getDescription());
        }
        codeField.setEditable(!viewOnly);
        nameField.setEditable(!viewOnly);
        creditsField.setEditable(!viewOnly);
        descField.setEditable(!viewOnly);
        saveBtn.setVisible(!viewOnly);
        cardLayout.show(cards, "FORM");
    }

    private void saveCourse() {
        if (viewOnlyMode) {
            return;
        }
        String code = codeField.getText().trim();
        String name = nameField.getText().trim();
        String creditsText = creditsField.getText().trim();
        String desc = descField.getText().trim();

        if (code.isEmpty() || name.isEmpty() || creditsText.isEmpty()) {
            UiStyle.showWarning(this, "Please fill all required (*) fields.");
            return;
        }
        int credits;
        try {
            credits = Integer.parseInt(creditsText);
        } catch (NumberFormatException e) {
            UiStyle.showWarning(this, "Credit hours must be an integer.");
            return;
        }
        if (credits < MIN_CREDITS || credits > MAX_CREDITS) {
            UiStyle.showWarning(this, "Credit hours must be between " + MIN_CREDITS + " and " + MAX_CREDITS + ".");
            return;
        }

        try {
            int excludeId = (editingCourse == null) ? -1 : editingCourse.getId();
            if (courseDAO.isCodeTaken(code, excludeId)) {
                UiStyle.showWarning(this, "Course code '" + code + "' already exists.");
                return;
            }
            if (editingCourse == null) {
                courseDAO.addCourse(new Course(0, code, name, desc, credits));
                UiStyle.showInfo(this, "Course added successfully.");
            } else {
                courseDAO.updateCourse(new Course(editingCourse.getId(), code, name, desc, credits));
                UiStyle.showInfo(this, "Course updated successfully.");
            }
            cardLayout.show(cards, "LIST");
            refreshData();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not save course: " + e.getMessage());
        }
    }

    private void assignMe(Course c) {
        try {
            courseDAO.assignTeacher(c.getId(), currentTeacher.getId());
            UiStyle.showInfo(this, "Assigned " + currentTeacher.getName() + " to " + c.getCourseCode() + ".");
            refreshData();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showWarning(this, "Could not assign teacher: " + e.getMessage());
        }
    }

    private void deleteCourse(Course c) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete course '" + c.getCourseCode() + " - " + c.getCourseName() + "'?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            courseDAO.deleteCourse(c.getId());
            UiStyle.showInfo(this, "Course deleted.");
            refreshData();
        } catch (SQLIntegrityConstraintViolationException e) {
            UiStyle.showError(this, "Cannot delete this course because it already has lecture sessions recorded.");
        } catch (SQLException e) {
            e.printStackTrace();
            if (e.getErrorCode() == 1451) {
                UiStyle.showError(this, "Cannot delete this course because it already has lecture sessions recorded.");
            } else {
                UiStyle.showError(this, "Could not delete course: " + e.getMessage());
            }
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
