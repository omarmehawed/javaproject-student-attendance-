package ui.panels;

import dao.TeacherDAO;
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
 * Teachers Management screen: list, search, add, edit, and safe delete.
 * Passwords are never displayed in the teacher list.
 */
public class TeachersPanel extends JPanel {
    private final TeacherDAO teacherDAO = new TeacherDAO();
    private final Teacher currentTeacher;
    private final JTextField searchField = AppStyles.createTextField(24);
    private final JPanel listContainer = new JPanel();

    public TeachersPanel(Teacher currentTeacher) {
        this.currentTeacher = currentTeacher;
        setLayout(new BorderLayout());
        setBackground(AppColors.BACKGROUND);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppColors.BACKGROUND);
        top.add(AppStyles.createPageHeader(
            "Teachers Management",
            "Manage authorized academic staff and teacher login accounts."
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

        loadTeachers("");
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(AppColors.BACKGROUND);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setBackground(AppColors.BACKGROUND);
        searchField.setPreferredSize(new Dimension(280, 38));
        JButton searchBtn = AppStyles.createSecondaryButton("Search");
        JButton resetBtn = AppStyles.createSecondaryButton("Reset");

        searchBtn.addActionListener(e -> loadTeachers(searchField.getText()));
        searchField.addActionListener(e -> loadTeachers(searchField.getText()));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadTeachers("");
        });

        left.add(searchField);
        left.add(searchBtn);
        left.add(resetBtn);

        JButton addBtn = AppStyles.createPrimaryButton("+ Add Teacher");
        addBtn.addActionListener(e -> openTeacherDialog(null));

        bar.add(left, BorderLayout.WEST);
        bar.add(addBtn, BorderLayout.EAST);
        return bar;
    }

    private JPanel buildHeaderRow() {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.TABLE_HEADER_BG);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));

        addCell(row, headerLabel("ID"), 0, 0.07);
        addCell(row, headerLabel("Teacher Name"), 1, 0.22);
        addCell(row, headerLabel("Department"), 2, 0.16);
        addCell(row, headerLabel("Email"), 3, 0.21);
        addCell(row, headerLabel("Phone"), 4, 0.14);
        addCell(row, headerLabel("Actions"), 5, 0.20);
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

    private void loadTeachers(String keyword) {
        listContainer.removeAll();
        try {
            List<Teacher> teachers = teacherDAO.searchTeachers(keyword);
            if (teachers.isEmpty()) {
                listContainer.add(AppStyles.createEmptyState(
                    keyword.trim().isEmpty()
                        ? "No teachers found."
                        : "No teachers match your search criteria."
                ));
            } else {
                for (int i = 0; i < teachers.size(); i++) {
                    listContainer.add(buildTeacherRow(teachers.get(i)));
                }
                listContainer.add(Box.createVerticalGlue());
            }
        } catch (SQLException ex) {
            System.err.println("Error loading teachers: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Could not load teachers: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
        listContainer.revalidate();
        listContainer.repaint();
    }

    private JPanel buildTeacherRow(Teacher t) {
        JPanel row = new JPanel(new GridBagLayout());
        row.setBackground(AppColors.SURFACE);
        row.setBorder(new MatteBorder(0, 0, 1, 0, AppColors.BORDER));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));

        JLabel idLbl = new JLabel(String.valueOf(t.getTeacherId()));
        idLbl.setFont(AppStyles.BODY_BOLD);
        idLbl.setForeground(AppColors.SECONDARY_TEXT);

        JLabel nameLbl = new JLabel(t.getName());
        nameLbl.setFont(AppStyles.BODY_BOLD);
        nameLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel deptLbl = new JLabel(t.getDepartment());
        deptLbl.setFont(AppStyles.BODY);
        deptLbl.setForeground(AppColors.PRIMARY_TEXT);

        JLabel emailLbl = new JLabel(t.getEmail());
        emailLbl.setFont(AppStyles.BODY);
        emailLbl.setForeground(AppColors.SECONDARY_TEXT);

        JLabel phoneLbl = new JLabel(t.getPhone() != null && !t.getPhone().isEmpty() ? t.getPhone() : "-");
        phoneLbl.setFont(AppStyles.BODY);
        phoneLbl.setForeground(AppColors.PRIMARY_TEXT);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setBackground(AppColors.SURFACE);
        JButton editBtn = AppStyles.createSmallButton("Edit", AppColors.SURFACE, AppColors.PRIMARY_BLUE, true);
        JButton delBtn = AppStyles.createSmallButton("Delete", AppColors.ERROR_TINT, AppColors.DANGER, false);

        editBtn.addActionListener(e -> openTeacherDialog(t));
        delBtn.addActionListener(e -> confirmDelete(t));

        actions.add(editBtn);
        actions.add(delBtn);

        addCell(row, idLbl, 0, 0.07);
        addCell(row, nameLbl, 1, 0.22);
        addCell(row, deptLbl, 2, 0.16);
        addCell(row, emailLbl, 3, 0.21);
        addCell(row, phoneLbl, 4, 0.14);
        addCell(row, actions, 5, 0.20);
        return row;
    }

    private void confirmDelete(Teacher t) {
        if (currentTeacher != null && currentTeacher.getTeacherId() == t.getTeacherId()) {
            JOptionPane.showMessageDialog(this, "You cannot delete the currently signed-in teacher account.",
                    "Delete Blocked", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Delete teacher '" + t.getName() + "' (ID: " + t.getTeacherId() + ")?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            teacherDAO.deleteTeacher(t.getTeacherId());
            JOptionPane.showMessageDialog(this, "Teacher deleted successfully.",
                    "Deleted", JOptionPane.INFORMATION_MESSAGE);
            loadTeachers(searchField.getText());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Delete Blocked", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void openTeacherDialog(Teacher existing) {
        boolean isEdit = existing != null;
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, isEdit ? "Edit Teacher" : "Add Teacher",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(AppColors.SURFACE);

        JTextField nameField = AppStyles.createTextField(22);
        JTextField emailField = AppStyles.createTextField(22);
        JTextField phoneField = AppStyles.createTextField(22);
        JTextField deptField = AppStyles.createTextField(22);
        JTextField userField = AppStyles.createTextField(22);
        JPasswordField passField = AppStyles.createPasswordField(22);

        if (isEdit) {
            nameField.setText(existing.getName());
            emailField.setText(existing.getEmail());
            phoneField.setText(existing.getPhone() != null ? existing.getPhone() : "");
            deptField.setText(existing.getDepartment());
            userField.setText(existing.getUsername());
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
        addFormRow(form, gbc, 4, "Username *", userField);
        addFormRow(form, gbc, 5, isEdit ? "New Password (optional)" : "Password *", passField);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(AppColors.BACKGROUND);
        footer.setBorder(new MatteBorder(1, 0, 0, 0, AppColors.BORDER));

        JButton cancelBtn = AppStyles.createSecondaryButton("Cancel");
        JButton saveBtn = AppStyles.createPrimaryButton(isEdit ? "Save Changes" : "Add Teacher");

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String dept = deptField.getText().trim();
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());

            if (name.isEmpty() || email.isEmpty() || dept.isEmpty() || username.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please complete all required fields marked with *.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!email.contains("@") || !email.contains(".")) {
                JOptionPane.showMessageDialog(dialog, "Please enter a valid email address.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!isEdit && password.length() < 4) {
                JOptionPane.showMessageDialog(dialog, "Password must be at least 4 characters long.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int excludeId = isEdit ? existing.getTeacherId() : -1;
                if (teacherDAO.existsByEmail(email, excludeId)) {
                    JOptionPane.showMessageDialog(dialog, "A teacher with this email already exists.",
                            "Duplicate Email", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (teacherDAO.existsByUsername(username, excludeId)) {
                    JOptionPane.showMessageDialog(dialog, "A teacher with this username already exists.",
                            "Duplicate Username", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (isEdit) {
                    existing.setName(name);
                    existing.setEmail(email);
                    existing.setPhone(phone);
                    existing.setDepartment(dept);
                    existing.setUsername(username);
                    existing.setPassword(password);
                    teacherDAO.updateTeacher(existing, !password.isEmpty());
                } else {
                    Teacher t = new Teacher(0, name, email, phone, dept, username, password);
                    teacherDAO.addTeacher(t);
                }
                dialog.dispose();
                loadTeachers(searchField.getText());
            } catch (SQLException ex) {
                System.err.println("Error saving teacher: " + ex.getMessage());
                JOptionPane.showMessageDialog(dialog, "Could not save teacher: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        footer.add(cancelBtn);
        footer.add(saveBtn);

        dialog.add(form, BorderLayout.CENTER);
        dialog.add(footer, BorderLayout.SOUTH);
        dialog.setSize(480, 400);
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
