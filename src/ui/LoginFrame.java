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
import java.awt.GridBagLayout;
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
 * Attendly Login Screen.
 * Reuses and upgrades the card-based Swing structure from the starter LoginFrame,
 * unified with the Attendly design system and backed by the SQLite teachers table.
 */
public class LoginFrame extends JFrame {
    private final JTextField usernameField = AppStyles.createTextField(22);
    private final JPasswordField passwordField = AppStyles.createPasswordField(22);
    private final JButton loginButton = AppStyles.createPrimaryButton("Login");
    private final JButton clearButton = AppStyles.createSecondaryButton("Clear Form");
    private final TeacherDAO teacherDAO = new TeacherDAO();

    public LoginFrame() {
        setTitle("Attendly — Sign In");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(AppColors.BACKGROUND);

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(AppColors.BACKGROUND);
        center.setBorder(new EmptyBorder(24, 24, 24, 24));
        center.add(buildCard());
        add(center, BorderLayout.CENTER);

        loginButton.addActionListener(e -> doLogin());
        clearButton.addActionListener(e -> clearForm());
        getRootPane().setDefaultButton(loginButton);

        setSize(640, 620);
        setMinimumSize(new Dimension(540, 560));
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(AppColors.DEEP_NAVY);
        header.setBorder(new EmptyBorder(22, 32, 22, 32));

        JLabel crumb = new JLabel("STUDENT ATTENDANCE MANAGEMENT SYSTEM");
        crumb.setFont(new Font(AppStyles.FONT_FAMILY, Font.BOLD, 11));
        crumb.setForeground(AppColors.TURQUOISE);

        JLabel title = new JLabel("Attendly");
        title.setFont(new Font(AppStyles.FONT_FAMILY, Font.BOLD, 26));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(4, 0, 2, 0));

        JLabel sub = new JLabel("Sign in with your teacher account to manage courses, sessions, and attendance");
        sub.setFont(AppStyles.HELPER);
        sub.setForeground(AppColors.SIDEBAR_TEXT);

        header.add(crumb);
        header.add(title);
        header.add(sub);
        return header;
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppColors.SURFACE);
        card.setBorder(new CompoundBorder(
            new LineBorder(AppColors.BORDER, 1),
            new EmptyBorder(28, 32, 28, 32)
        ));
        card.setPreferredSize(new Dimension(430, 380));

        JLabel cardTitle = new JLabel("Teacher Sign In");
        cardTitle.setFont(AppStyles.SECTION_TITLE);
        cardTitle.setForeground(AppColors.PRIMARY_TEXT);
        cardTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel cardSub = new JLabel("Enter your registered username and password.");
        cardSub.setFont(AppStyles.HELPER);
        cardSub.setForeground(AppColors.SECONDARY_TEXT);
        cardSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        clearButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        clearButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        card.add(cardTitle);
        card.add(Box.createVerticalStrut(4));
        card.add(cardSub);
        card.add(Box.createVerticalStrut(18));

        card.add(fieldLabel("USERNAME"));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));

        card.add(fieldLabel("PASSWORD"));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(22));

        card.add(loginButton);
        card.add(Box.createVerticalStrut(10));
        card.add(clearButton);

        return card;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(AppStyles.FONT_FAMILY, Font.BOLD, 11));
        l.setForeground(AppColors.SECONDARY_TEXT);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(0, 0, 6, 0));
        return l;
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        usernameField.requestFocusInWindow();
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter both username and password.",
                "Validation Required",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            Teacher teacher = teacherDAO.authenticate(username, password);
            if (teacher != null) {
                MainFrame mainFrame = new MainFrame(teacher);
                mainFrame.setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
                );
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } catch (SQLException ex) {
            System.err.println("Login database error: " + ex.getMessage());
            JOptionPane.showMessageDialog(
                this,
                "Unable to connect to the database. Please try again.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
