package ui;

import dao.TeacherDAO;
import models.Teacher;
import ui.components.AppColors;
import ui.components.AppStyles;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * First-run setup screen shown only when no teacher account exists in the database.
 * Creates the initial teacher account in the teachers table, then opens LoginFrame.
 */
public class FirstRunSetupFrame extends JFrame {
    private final JTextField nameField = AppStyles.createTextField(24);
    private final JTextField emailField = AppStyles.createTextField(24);
    private final JTextField phoneField = AppStyles.createTextField(24);
    private final JTextField departmentField = AppStyles.createTextField(24);
    private final JTextField usernameField = AppStyles.createTextField(24);
    private final JPasswordField passwordField = AppStyles.createPasswordField(24);
    private final JPasswordField confirmField = AppStyles.createPasswordField(24);
    private final JButton createButton = AppStyles.createPrimaryButton("Create Account & Continue");
    private final TeacherDAO teacherDAO = new TeacherDAO();

    public FirstRunSetupFrame() {
        setTitle("Attendly — First-Run Setup");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BACKGROUND);

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(AppColors.BACKGROUND);
        center.setBorder(new EmptyBorder(20, 24, 24, 24));
        center.add(buildCard());
        add(center, BorderLayout.CENTER);

        createButton.addActionListener(e -> createFirstTeacher());
        getRootPane().setDefaultButton(createButton);

        setSize(700, 720);
        setMinimumSize(new Dimension(600, 640));
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(AppColors.DEEP_NAVY);
        header.setBorder(new EmptyBorder(20, 32, 20, 32));

        JLabel crumb = new JLabel("FIRST-RUN ACCOUNT SETUP");
        crumb.setFont(new Font(AppStyles.FONT_FAMILY, Font.BOLD, 11));
        crumb.setForeground(AppColors.TURQUOISE);

        JLabel title = new JLabel("Welcome to Attendly");
        title.setFont(new Font(AppStyles.FONT_FAMILY, Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(4, 0, 2, 0));

        JLabel sub = new JLabel("No teacher accounts exist yet. Create the first teacher account to get started.");
        sub.setFont(AppStyles.HELPER);
        sub.setForeground(AppColors.SIDEBAR_TEXT);

        header.add(crumb);
        header.add(title);
        header.add(sub);
        return header;
    }

    private JPanel buildCard() {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(AppColors.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1),
            new EmptyBorder(24, 28, 24, 28)
        ));
        card.setPreferredSize(new Dimension(520, 520));

        JLabel heading = new JLabel("Create Initial Teacher Account");
        heading.setFont(AppStyles.SECTION_TITLE);
        heading.setForeground(AppColors.PRIMARY_TEXT);
        card.add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(AppColors.SURFACE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        addRow(form, gbc, 0, "Full Name *", nameField);
        addRow(form, gbc, 1, "Email Address *", emailField);
        addRow(form, gbc, 2, "Phone Number", phoneField);
        addRow(form, gbc, 3, "Department *", departmentField);
        addRow(form, gbc, 4, "Username *", usernameField);
        addRow(form, gbc, 5, "Password *", passwordField);
        addRow(form, gbc, 6, "Confirm Password *", confirmField);

        card.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel();
        footer.setLayout(new BoxLayout(footer, BoxLayout.Y_AXIS));
        footer.setBackground(AppColors.SURFACE);
        createButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        footer.add(Box.createVerticalStrut(6));
        footer.add(createButton);

        card.add(footer, BorderLayout.SOUTH);
        return card;
    }

    private void addRow(JPanel form, GridBagConstraints gbc, int row, String label, JTextField field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.35;
        form.add(AppStyles.createFormLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        field.setPreferredSize(new Dimension(260, 38));
        form.add(field, gbc);
    }

    private void createFirstTeacher() {
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String dept = departmentField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (name.isEmpty() || email.isEmpty() || dept.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all required fields marked with *.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!email.contains("@") || !email.contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (password.length() < 4) {
            JOptionPane.showMessageDialog(this, "Password must be at least 4 characters long.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Teacher teacher = new Teacher(0, name, email, phone, dept, username, password);
            teacherDAO.addTeacher(teacher);
            JOptionPane.showMessageDialog(
                this,
                "Teacher account created successfully. Please sign in to continue.",
                "Setup Complete",
                JOptionPane.INFORMATION_MESSAGE
            );
            new LoginFrame().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            System.err.println("First-run setup error: " + ex.getMessage());
            JOptionPane.showMessageDialog(
                this,
                "Could not create account: " + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
