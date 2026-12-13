/*
 * Purpose: Attendly Login window matching the Figma Login design and authenticating teachers via MySQL.
 * Owner: <teammate name>
 */
package gui;

import dao.TeacherDAO;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import model.Teacher;

public final class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final TeacherDAO teacherDAO = new TeacherDAO();
    private final JTextField usernameField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final RoundedButton togglePassBtn;
    private final RoundedButton signInButton = UiStyle.createPrimaryButton("Sign In");
    private final RoundedPanel errorBanner;
    private final JLabel errorLabel = new JLabel("");
    private final char defaultEchoChar;
    private boolean passwordVisible = false;

    public LoginFrame() {
        setTitle("Attendly - Sign In");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(UiStyle.WORKSPACE_BG);

        defaultEchoChar = passwordField.getEchoChar();

        ImageIcon eyeIcon = UiStyle.loadIcon("eye_muted.png");
        togglePassBtn = new RoundedButton("", eyeIcon, UiStyle.RADIUS_CONTROL,
                UiStyle.SURFACE, UiStyle.WORKSPACE_BG, UiStyle.MUTED, UiStyle.BLUE, null, null);
        togglePassBtn.setPreferredSize(new Dimension(44, UiStyle.CONTROL_HEIGHT));
        togglePassBtn.setToolTipText("Show password");

        errorBanner = new RoundedPanel(new BorderLayout(), UiStyle.RADIUS_CONTROL, UiStyle.ABSENT_TINT, null);
        errorBanner.setBorder(new EmptyBorder(10, 12, 10, 12));
        errorLabel.setFont(UiStyle.FONT_BODY);
        errorLabel.setForeground(UiStyle.ABSENT);
        errorBanner.add(errorLabel, BorderLayout.CENTER);
        errorBanner.setVisible(false);

        add(buildLoginCard());

        wireEvents();
        getRootPane().setDefaultButton(signInButton);

        setSize(UiStyle.WINDOW_WIDTH, UiStyle.WINDOW_HEIGHT);
        setMinimumSize(new Dimension(UiStyle.MIN_WIDTH, UiStyle.MIN_HEIGHT));
        setLocationRelativeTo(null);

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                usernameField.requestFocusInWindow();
            }
        });
    }

    private RoundedPanel buildLoginCard() {
        RoundedPanel card = new RoundedPanel(UiStyle.RADIUS_CARD, UiStyle.SURFACE, UiStyle.LINE);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 32, 32, 32));
        card.setPreferredSize(new Dimension(430, 440));

        JPanel brandWrap = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        brandWrap.setOpaque(false);
        brandWrap.add(UiStyle.createBrandPanel(false));
        brandWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        brandWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        JLabel title = new JLabel("Welcome Back", SwingConstants.CENTER);
        title.setFont(UiStyle.FONT_PAGE_TITLE);
        title.setForeground(UiStyle.INK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        title.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        JLabel subtitle = new JLabel("Sign in to manage attendance", SwingConstants.CENTER);
        subtitle.setFont(UiStyle.FONT_BODY);
        subtitle.setForeground(UiStyle.MUTED);
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));

        UiStyle.styleInput(usernameField);
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel passwordRow = buildPasswordRow();
        passwordRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        errorBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        signInButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        signInButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, UiStyle.CONTROL_HEIGHT));

        card.add(brandWrap);
        card.add(Box.createRigidArea(new Dimension(0, 26)));
        card.add(title);
        card.add(Box.createRigidArea(new Dimension(0, 4)));
        card.add(subtitle);
        card.add(Box.createRigidArea(new Dimension(0, 24)));
        card.add(makeFieldLabel("Username"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(usernameField);
        card.add(Box.createRigidArea(new Dimension(0, 16)));
        card.add(makeFieldLabel("Password"));
        card.add(Box.createRigidArea(new Dimension(0, 6)));
        card.add(passwordRow);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(errorBanner);
        card.add(Box.createRigidArea(new Dimension(0, 14)));
        card.add(signInButton);
        return card;
    }

    private JPanel buildPasswordRow() {
        JPanel row = new JPanel(new BorderLayout(0, 0));
        row.setBackground(UiStyle.SURFACE);
        row.setBorder(new LineBorder(UiStyle.LINE, 1, true));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, UiStyle.CONTROL_HEIGHT));
        row.setPreferredSize(new Dimension(366, UiStyle.CONTROL_HEIGHT));

        passwordField.setFont(UiStyle.FONT_BODY);
        passwordField.setForeground(UiStyle.INK);
        passwordField.setBackground(UiStyle.SURFACE);
        passwordField.setBorder(new EmptyBorder(9, 12, 9, 6));

        row.add(passwordField, BorderLayout.CENTER);
        row.add(togglePassBtn, BorderLayout.EAST);
        return row;
    }

    private JLabel makeFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(UiStyle.FONT_BODY_BOLD);
        lbl.setForeground(UiStyle.INK);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private void wireEvents() {
        signInButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });

        togglePassBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                passwordVisible = !passwordVisible;
                if (passwordVisible) {
                    passwordField.setEchoChar((char) 0);
                    togglePassBtn.setIcon(UiStyle.loadIcon("hide_muted.png"));
                    togglePassBtn.setToolTipText("Hide password");
                } else {
                    passwordField.setEchoChar(defaultEchoChar);
                    togglePassBtn.setIcon(UiStyle.loadIcon("eye_muted.png"));
                    togglePassBtn.setToolTipText("Show password");
                }
            }
        });

        KeyAdapter clearErrorOnType = new KeyAdapter() {
            @Override
            public void keyTyped(KeyEvent e) {
                if (errorBanner.isVisible()) {
                    errorBanner.setVisible(false);
                }
            }
        };
        usernameField.addKeyListener(clearErrorOnType);
        passwordField.addKeyListener(clearErrorOnType);
    }

    private void showInlineError(String msg) {
        errorLabel.setText(msg);
        errorBanner.setVisible(true);
        usernameField.setBorder(new CompoundBorder(
                new LineBorder(UiStyle.ABSENT, 1, true),
                new EmptyBorder(9, 12, 9, 12)));
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showInlineError("Please enter username and password.");
            return;
        }

        try {
            Teacher teacher = teacherDAO.login(username, password);
            if (teacher != null) {
                new MainFrame(teacher).setVisible(true);
                dispose();
            } else {
                showInlineError("Incorrect username or password.");
                passwordField.setText("");
                passwordField.requestFocusInWindow();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, UiStyle.DB_DOWN_MESSAGE,
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
