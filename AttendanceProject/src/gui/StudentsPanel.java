/*
 * Purpose: Attendly Students Management panel with in-memory filtering, paged table, and inline CardLayout form.
 * Owner: <teammate name>
 */
package gui;

import dao.StudentDAO;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import model.Student;

public final class StudentsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int MIN_YEAR = 1990;
    private static final int MAX_YEAR = 2100;

    private final StudentDAO studentDAO = new StudentDAO();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    // List view controls
    private final JTextField searchField = new JTextField(16);
    private final JTextField deptFilterField = new JTextField(12);
    private final JTextField yearFilterField = new JTextField(8);
    private final JPanel tableContainer = new JPanel();
    private final JLabel pageInfoLabel = new JLabel("");
    private final JLabel pageNumLabel = new JLabel("");
    private final RoundedButton prevBtn = UiStyle.createSecondaryButton("Previous", UiStyle.loadIcon("left_ink.png"));
    private final RoundedButton nextBtn = UiStyle.createSecondaryButton("Next", UiStyle.loadIcon("right_ink.png"));

    // Form view controls
    private final JLabel formTitleLabel = new JLabel("Add Student");
    private final JTextField nameField = new JTextField(18);
    private final JTextField emailField = new JTextField(18);
    private final JTextField phoneField = new JTextField(18);
    private final JTextField deptField = new JTextField(18);
    private final JTextField yearField = new JTextField(18);
    private final JTextField usernameField = new JTextField(18);
    private final JTextField passwordField = new JTextField(18);
    private final RoundedButton saveBtn = UiStyle.createPrimaryButton("Save Student");

    private List<Student> allStudents = new ArrayList<Student>();
    private List<Student> filteredStudents = new ArrayList<Student>();
    private int currentPage = 1;
    private Student editingStudent = null;
    private boolean viewOnlyMode = false;

    public StudentsPanel() {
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
            allStudents = studentDAO.getAllStudents();
            applyFiltersAndRender();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not load students: " + e.getMessage());
        }
    }

    private JPanel buildListView() {
        JPanel page = new JPanel();
        page.setBackground(UiStyle.WORKSPACE_BG);
        page.setLayout(new BoxLayout(page, BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(24, 28, 24, 28));

        RoundedButton addBtn = UiStyle.createPrimaryButton("Add Student", UiStyle.loadIcon("plus_white.png"));
        addBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openForm(null, false);
            }
        });

        JPanel heading = UiStyle.createPageHeading(
                "Students Management",
                "Manage and organize student information.",
                addBtn);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        page.add(heading);
        page.add(Box.createRigidArea(new Dimension(0, 20)));

        RoundedPanel tableCard = UiStyle.createSurfaceCard();
        tableCard.add(buildFilterBar(), BorderLayout.NORTH);

        tableContainer.setBackground(UiStyle.SURFACE);
        tableContainer.setLayout(new BoxLayout(tableContainer, BoxLayout.Y_AXIS));
        tableCard.add(tableContainer, BorderLayout.CENTER);
        tableCard.add(buildPaginationFooter(), BorderLayout.SOUTH);

        page.add(tableCard);
        return wrapScroll(page);
    }

    private JPanel wrapScroll(JPanel inner) {
        JPanel host = new JPanel(new BorderLayout());
        host.setBackground(UiStyle.WORKSPACE_BG);
        host.add(UiStyle.createCleanScrollPane(inner), BorderLayout.CENTER);
        return host;
    }

    private JPanel buildFilterBar() {
        JPanel bar = new JPanel(new GridLayout(1, 4, 12, 0));
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(16, 16, 16, 16));

        bar.add(UiStyle.createLabeledInput("Search (Name or ID)", searchField));
        bar.add(UiStyle.createLabeledInput("Department", deptFilterField));
        bar.add(UiStyle.createLabeledInput("Enrollment Year", yearFilterField));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 22));
        actions.setOpaque(false);
        RoundedButton filterBtn = UiStyle.createPrimaryButton("Filter");
        RoundedButton resetBtn = UiStyle.createSecondaryButton("Reset");

        filterBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentPage = 1;
                applyFiltersAndRender();
            }
        });
        resetBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchField.setText("");
                deptFilterField.setText("");
                yearFilterField.setText("");
                currentPage = 1;
                applyFiltersAndRender();
            }
        });
        actions.add(filterBtn);
        actions.add(resetBtn);
        bar.add(actions);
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
                if (currentPage > 1) {
                    currentPage--;
                    renderTablePage();
                }
            }
        });
        nextBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int totalPages = Math.max(1, (int) Math.ceil(filteredStudents.size() / (double) UiStyle.PAGE_SIZE));
                if (currentPage < totalPages) {
                    currentPage++;
                    renderTablePage();
                }
            }
        });

        controls.add(prevBtn);
        controls.add(pageNumLabel);
        controls.add(nextBtn);
        inner.add(controls, BorderLayout.EAST);

        footer.add(inner, BorderLayout.CENTER);
        return footer;
    }

    private void applyFiltersAndRender() {
        String q = searchField.getText().trim().toLowerCase();
        String dept = deptFilterField.getText().trim().toLowerCase();
        String year = yearFilterField.getText().trim();

        filteredStudents = new ArrayList<Student>();
        for (Student s : allStudents) {
            boolean matchQ = q.isEmpty()
                    || s.getName().toLowerCase().contains(q)
                    || String.valueOf(s.getId()).contains(q);
            boolean matchDept = dept.isEmpty() || s.getDepartment().toLowerCase().contains(dept);
            boolean matchYear = year.isEmpty() || String.valueOf(s.getEnrollmentYear()).equals(year);
            if (matchQ && matchDept && matchYear) {
                filteredStudents.add(s);
            }
        }
        renderTablePage();
    }

    private void renderTablePage() {
        tableContainer.removeAll();
        tableContainer.add(buildHeaderRow());

        int total = filteredStudents.size();
        int totalPages = Math.max(1, (int) Math.ceil(total / (double) UiStyle.PAGE_SIZE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        if (total == 0) {
            tableContainer.add(UiStyle.createEmptyState("No students match the current filter."));
            pageInfoLabel.setText("0 records");
        } else {
            int start = (currentPage - 1) * UiStyle.PAGE_SIZE;
            int end = Math.min(start + UiStyle.PAGE_SIZE, total);
            for (int i = start; i < end; i++) {
                tableContainer.add(buildStudentRow(filteredStudents.get(i)));
            }
            pageInfoLabel.setText("Showing " + (start + 1) + "-" + end + " of " + total);
        }

        pageNumLabel.setText(currentPage + " / " + totalPages);
        prevBtn.setEnabled(currentPage > 1);
        nextBtn.setEnabled(currentPage < totalPages);

        tableContainer.revalidate();
        tableContainer.repaint();
    }

    private static final int[] COL_WIDTHS = { 60, 175, 175, 225, 125, 65, 195 };

    private JPanel buildHeaderRow() {
        String[] headers = { "ID", "Name", "Department", "Email", "Phone", "Year", "Actions" };
        java.awt.Component[] cells = new java.awt.Component[headers.length];
        for (int i = 0; i < headers.length; i++) {
            cells[i] = makeCell(headers[i], true, UiStyle.MUTED, i == 0 ? 16 : 6);
        }
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, 40, true);
    }

    private JPanel buildStudentRow(final Student s) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        actions.setOpaque(false);
        RoundedButton viewBtn = UiStyle.createSmallRowButton("View", false);
        RoundedButton editBtn = UiStyle.createSmallRowButton("Edit", false);
        RoundedButton delBtn = UiStyle.createSmallRowButton("Delete", true);

        viewBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { openForm(s, true); }
        });
        editBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { openForm(s, false); }
        });
        delBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) { deleteStudent(s); }
        });

        actions.add(viewBtn);
        actions.add(editBtn);
        actions.add(delBtn);

        java.awt.Component[] cells = {
            makeCell("#" + s.getId(), false, UiStyle.MUTED, 16),
            makeCell(s.getName(), true, UiStyle.INK, 6),
            makeCell(s.getDepartment(), false, UiStyle.INK, 6),
            makeCell(s.getEmail(), false, UiStyle.MUTED, 6),
            makeCell(s.getPhone() == null ? "-" : s.getPhone(), false, UiStyle.MUTED, 6),
            makeCell(String.valueOf(s.getEnrollmentYear()), false, UiStyle.INK, 6),
            actions
        };
        return UiStyle.buildAlignedRow(cells, COL_WIDTHS, UiStyle.TABLE_ROW_HEIGHT, false);
    }

    private JPanel buildFormView() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(UiStyle.WORKSPACE_BG);

        RoundedPanel formCard = UiStyle.createSurfaceCard();
        formCard.setPreferredSize(new Dimension(640, 490));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new MatteBorder(0, 0, 1, 0, UiStyle.LINE));
        formTitleLabel.setFont(UiStyle.FONT_SECTION_TITLE);
        formTitleLabel.setForeground(UiStyle.INK);
        formTitleLabel.setBorder(new EmptyBorder(16, 20, 16, 20));
        header.add(formTitleLabel, BorderLayout.WEST);

        RoundedButton closeBtn = UiStyle.createSecondaryButton("Back to List");
        closeBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cards, "LIST");
            }
        });
        JPanel closeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        closeWrap.setOpaque(false);
        closeWrap.add(closeBtn);
        header.add(closeWrap, BorderLayout.EAST);
        formCard.add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(4, 2, 16, 12));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(20, 20, 20, 20));
        grid.add(UiStyle.createLabeledInput("Student Name *", nameField));
        grid.add(UiStyle.createLabeledInput("Email *", emailField));
        grid.add(UiStyle.createLabeledInput("Phone Number", phoneField));
        grid.add(UiStyle.createLabeledInput("Department *", deptField));
        grid.add(UiStyle.createLabeledInput("Enrollment Year *", yearField));
        grid.add(UiStyle.createLabeledInput("Username *", usernameField));
        grid.add(UiStyle.createLabeledInput("Password *", passwordField));
        formCard.add(grid, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setOpaque(false);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, UiStyle.LINE));
        RoundedButton cancelBtn = UiStyle.createSecondaryButton("Cancel");
        cancelBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cardLayout.show(cards, "LIST");
            }
        });
        saveBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveStudent();
            }
        });
        footer.add(cancelBtn);
        footer.add(saveBtn);
        formCard.add(footer, BorderLayout.SOUTH);

        outer.add(formCard);
        return outer;
    }

    private void openForm(Student s, boolean viewOnly) {
        editingStudent = s;
        viewOnlyMode = viewOnly;
        if (s == null) {
            formTitleLabel.setText("Add Student");
            nameField.setText("");
            emailField.setText("");
            phoneField.setText("");
            deptField.setText("");
            yearField.setText("");
            usernameField.setText("");
            passwordField.setText("");
        } else {
            String title = viewOnly
                    ? "Student Details (#" + s.getId() + ")"
                    : "Edit Student (#" + s.getId() + ")";
            formTitleLabel.setText(title);
            nameField.setText(s.getName());
            emailField.setText(s.getEmail());
            phoneField.setText(s.getPhone() == null ? "" : s.getPhone());
            deptField.setText(s.getDepartment());
            yearField.setText(String.valueOf(s.getEnrollmentYear()));
            usernameField.setText(s.getUsername());
            passwordField.setText(s.getPassword());
        }
        setFormEditable(!viewOnly);
        saveBtn.setVisible(!viewOnly);
        cardLayout.show(cards, "FORM");
    }

    private void setFormEditable(boolean editable) {
        nameField.setEditable(editable);
        emailField.setEditable(editable);
        phoneField.setEditable(editable);
        deptField.setEditable(editable);
        yearField.setEditable(editable);
        usernameField.setEditable(editable);
        passwordField.setEditable(editable);
    }

    private void saveStudent() {
        if (viewOnlyMode) {
            return;
        }
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String dept = deptField.getText().trim();
        String yearText = yearField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (name.isEmpty() || email.isEmpty() || dept.isEmpty()
                || yearText.isEmpty() || username.isEmpty() || password.isEmpty()) {
            UiStyle.showWarning(this, "Please fill all required (*) fields.");
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            UiStyle.showWarning(this, "Please enter a valid email address containing '@' and '.'.");
            return;
        }
        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException e) {
            UiStyle.showWarning(this, "Enrollment year must be an integer (e.g. 2025).");
            return;
        }
        if (year < MIN_YEAR || year > MAX_YEAR) {
            UiStyle.showWarning(this, "Enrollment year must be between " + MIN_YEAR + " and " + MAX_YEAR + ".");
            return;
        }

        try {
            int excludeId = (editingStudent == null) ? -1 : editingStudent.getId();
            if (studentDAO.isEmailTaken(email, excludeId)) {
                UiStyle.showWarning(this, "Email '" + email + "' is already used.");
                return;
            }
            if (studentDAO.isUsernameTaken(username, excludeId)) {
                UiStyle.showWarning(this, "Username '" + username + "' is already used.");
                return;
            }
            if (editingStudent == null) {
                Student created = new Student(0, name, email, phone, dept, year, username, password);
                studentDAO.addStudent(created);
                UiStyle.showInfo(this, "Student added successfully.");
            } else {
                Student updated = new Student(
                        editingStudent.getId(), name, email, phone, dept, year, username, password);
                studentDAO.updateStudent(updated);
                UiStyle.showInfo(this, "Student updated successfully.");
            }
            cardLayout.show(cards, "LIST");
            refreshData();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not save student: " + e.getMessage());
        }
    }

    private void deleteStudent(Student s) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete student '" + s.getName() + "' (#" + s.getId() + ")?\n"
                        + "Related attendance records will also be removed.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            studentDAO.deleteStudent(s.getId());
            UiStyle.showInfo(this, "Student deleted.");
            refreshData();
        } catch (SQLException e) {
            e.printStackTrace();
            UiStyle.showError(this, "Could not delete student: " + e.getMessage());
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
