package ui.panels;

import dao.StudentDAO;
import models.Student;
import ui.components.AppColors;
import ui.components.AppStyles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;
import java.time.Year;
import java.util.List;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

/**
 * Students Management screen: list, search, add, edit, and safe delete.
 */
public class StudentsPanel extends JPanel {
    private final StudentDAO studentDAO = new StudentDAO();
    private final JTextField searchField = AppStyles.createTextField(24);
    private final JPanel listContainer = new JPanel();

    public StudentsPanel() {
        setLayout(new BorderLayout());
        setBackground(AppColors.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.BACKGROUND);
        top.add(AppStyles.createPageHeader(
            "Students Management",
            "Register, search, edit, and manage student records."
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

        loadStudents("");
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(AppColors.BACKGROUND);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(AppColors.BACKGROUND);
        searchField.setPreferredSize(new Dimension(280, 38));
        JButton searchBtn = AppStyles.createSecondaryButton("Search");
        JButton resetBtn = AppStyles.createSecondaryButton("Reset");

        searchBtn.addActionListener(e -> loadStudents(searchField.getText()));
        searchField.addActionListener(e -> loadStudents(searchField.getText()));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadStudents("");
        });

        left.add(searchField);
        left.add(searchBtn);
        left.add(resetBtn);

        JButton addBtn = AppStyles.createPrimaryButton("+ Add Student");
        addBtn.addActionListener(e -> openStudentDialog(null));

        bar.add(left, BorderLayout.WEST);
        bar.add(addBtn, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildHeaderRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.TABLE_HEADER_BG);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        addCell(row, headerLabel("ID"), 0, 0.07);
        addCell(row, headerLabel("Full Name"), 1, 0.22);
        addCell(row, headerLabel("Department"), 2, 0.16);
        addCell(row, headerLabel("Email"), 3, 0.23);
        addCell(row, headerLabel("Year"), 4, 0.10);
        addCell(row, headerLabel("Actions"), 5, 0.22);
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

    private void loadStudents(String keyword) {
        listContainer.removeAll();
        try {
            List<Student> students = studentDAO.searchStudents(keyword);
            if (students.isEmpty()) {
                listContainer.add(AppStyles.createEmptyState(
                    keyword.trim().isEmpty()
                        ? "No students registered yet. Click '+ Add Student' to create one."
                        : "No students match your search criteria."
                ));
            } else {
                for (int i = 0; i < students.size(); i++) {
                    listContainer.add(buildStudentRow(students.get(i)));
                }
                listContainer.add(Box.createVerticalGlue());
            }
        } catch (SQLException ex) {
            System.err.println("Error loading students: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Could not load students: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel buildStudentRow(Student s) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel idLbl = new JLabel(String.valueOf(s.getStudentId()));
        idLbl.setFont(AppStyles.BODY_BOLD);
        idLbl.setForeground(AppColors.SECONDARY_TEXT);

        JLabel nameLbl = new JLabel(s.getName());
        nameLbl.setFont(AppStyles.BODY_BOLD);
        nameLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel deptLbl = new JLabel(s.getDepartment());
        deptLbl.setFont(AppStyles.BODY);
        deptLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel emailLbl = new JLabel(s.getEmail());
        emailLbl.setFont(AppStyles.BODY);
        emailLbl.setForeground(AppColors.SECONDARY_TEXT);

        JLabel yearLbl = new JLabel(String.valueOf(s.getEnrollmentYear()));
        yearLbl.setFont(AppStyles.BODY);
        yearLbl.setForeground(AppColors.PRIMARY_TEXT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setBackground(AppColors.SURFACE);
        JButton editBtn = AppStyles.createSmallButton("Edit", AppColors.SURFACE, AppColors.PRIMARY_BLUE, true);
        JButton delBtn = AppStyles.createSmallButton("Delete", AppColors.ERROR_TINT, AppColors.DANGER, false);

        editBtn.addActionListener(e -> openStudentDialog(s));
        delBtn.addActionListener(e -> confirmDelete(s));

        actions.add(editBtn);
        actions.add(delBtn);

        addCell(row, idLbl, 0, 0.07);
        addCell(row, nameLbl, 1, 0.22);
        addCell(row, deptLbl, 2, 0.16);
        addCell(row, emailLbl, 3, 0.23);
        addCell(row, yearLbl, 4, 0.10);
        addCell(row, actions, 5, 0.22);
        return row;
    }

    private void confirmDelete(Student s) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete student '" + s.getName() + "' (ID: " + s.getStudentId() + ")?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            studentDAO.deleteStudent(s.getStudentId());
            JOptionPane.showMessageDialog(this, "Student deleted successfully.",
                    "Deleted", JOptionPane.INFORMATION_MESSAGE);
            loadStudents(searchField.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Delete Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void openStudentDialog(Student existing) {
        boolean isEdit = existing != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, isEdit ? "Edit Student" : "Add Student",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(AppColors.SURFACE);

        JTextField nameField = AppStyles.createTextField(22);
        JTextField emailField = AppStyles.createTextField(22);
        JTextField phoneField = AppStyles.createTextField(22);
        JTextField deptField = AppStyles.createTextField(22);
        JTextField yearField = AppStyles.createTextField(22);
        JTextField userField = AppStyles.createTextField(22);
        JPasswordField passField = AppStyles.createPasswordField(22);

        if (isEdit) {
            nameField.setText(existing.getName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone() != null ? existing.getPhone() : "");
            deptField.setText(existing.getDepartment());
            yearField.setText(String.valueOf(existing.getEnrollmentYear()));
            userField.setText(existing.getUsername());
        } else {
            yearField.setText(String.valueOf(Year.now().getValue()));
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.SURFACE);
        form.setBorder(new EmptyBorder(20, 24, 12, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addFormRow(form, gbc, 0, "Full Name *", nameField);
        addFormRow(form, gbc, 1, "Email *", emailField);
        addFormRow(form, gbc, 2, "Phone", phoneField);
        addFormRow(form, gbc, 3, "Department *", deptField);
        addFormRow(form, gbc, 4, "Enrollment Year *", yearField);
        addFormRow(form, gbc, 5, "Username *", userField);
        addFormRow(form, gbc, 6, isEdit ? "New Password (optional)" : "Password *", passField);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(AppColors.BACKGROUND);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JButton cancelBtn = AppStyles.createSecondaryButton("Cancel");
        JButton saveBtn = AppStyles.createPrimaryButton(isEdit ? "Save Changes" : "Add Student");

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String dept = deptField.getText().trim();
            String yearText = yearField.getText().trim();
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());

            if (name.isEmpty() || email.isEmpty() || dept.isEmpty() || yearText.isEmpty() || username.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please complete all required fields marked with *.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            int year;
            try {
                year = Integer.parseInt(yearText);
                if (year < 1990 || year > 2100) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Enrollment year must be a valid 4-digit year.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!isEdit && password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Password is required for a new student.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int excludeId = isEdit ? existing.getStudentId() : -1;
                if (studentDAO.existsByEmail(email, excludeId)) {
                    JOptionPane.showMessageDialog(dialog, "A student with this email already exists.",
                            "Duplicate Email", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (studentDAO.existsByUsername(username, excludeId)) {
                    JOptionPane.showMessageDialog(dialog, "A student with this username already exists.",
                            "Duplicate Username", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (isEdit) {
                    existing.setName(name);
                    existing.setEmail(email);
                    existing.setPhone(phone);
                    existing.setDepartment(dept);
                    existing.setEnrollmentYear(year);
                    existing.setUsername(username);
                    existing.setPassword(password);
                    studentDAO.updateStudent(existing, !password.isEmpty());
                } else {
                    Student st = new Student(0, name, email, phone, dept, year, username, password);
                    studentDAO.addStudent(st);
                }
                dialog.dispose();
                loadStudents(searchField.getText());
            } catch (SQLException ex) {
                System.err.println("Error saving student: " + ex.getMessage());
                JOptionPane.showMessageDialog(dialog, "Could not save student: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        footer.add(cancelBtn);
        footer.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(480, 440);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.38;
        form.add(AppStyles.createFormLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.62;
        field.setPreferredSize(new Dimension(240, 36));
        form.add(field, gbc);
    }
}
