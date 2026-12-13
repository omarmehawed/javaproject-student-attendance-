import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class LoginFrame extends JFrame {
    private static final Color NAVY = new Color(0x0B3D91);
    private static final Color TEAL = new Color(0x2EC4B6);
    private static final Color BLUE = new Color(0x0A3FE0);
    private static final Color PAGE_BG = new Color(0xEEF1F5);
    private static final Color CARD_BORDER = new Color(0xD9DEE5);
    private static final Color FIELD_BG = new Color(0xF3F4F6);
    private static final Color FIELD_BORDER = new Color(0xD1D5DB);
    private static final Color MUTED = new Color(0x6B7280);
    private static final Color TEXT = new Color(0x1F2937);
    private static final String FONT = "Segoe UI";

    private final JTextField usernameField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JButton loginButton = new JButton("Login");
    private final JButton clearButton = new JButton("Clear form");

    public LoginFrame() {
        setTitle("Attendance System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(PAGE_BG);

        add(buildHeader(), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(PAGE_BG);
        center.add(buildCard());
        add(center, BorderLayout.CENTER);

        loginButton.addActionListener(e -> doLogin());
        clearButton.addActionListener(e -> clearForm());
        getRootPane().setDefaultButton(loginButton);

        setSize(620, 600);
        setMinimumSize(new Dimension(520, 560));
        setLocationRelativeTo(null);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 28, 20, 28));

        JLabel crumb = new JLabel("UNIVERSITY ADMINISTRATION / LOGIN");
        crumb.setFont(new Font(FONT, Font.BOLD, 10));
        crumb.setForeground(TEAL);

        JLabel title = new JLabel("Attendance System");
        title.setFont(new Font(FONT, Font.BOLD, 24));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(6, 0, 2, 0));

        JLabel sub = new JLabel("Sign in to manage students, courses, sessions and attendance");
        sub.setFont(new Font(FONT, Font.PLAIN, 12));
        sub.setForeground(Color.WHITE);

        header.add(crumb);
        header.add(title);
        header.add(sub);
        return header;
    }

    private JPanel buildCard() {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new LineBorder(CARD_BORDER),
                new CompoundBorder(new MatteBorder(0, 4, 0, 0, BLUE),
                        new EmptyBorder(24, 26, 26, 26))));
        card.setPreferredSize(new Dimension(400, 400));

        JLabel heading = new JLabel("Sign in");
        heading.setFont(new Font(FONT, Font.BOLD, 18));
        heading.setForeground(TEXT);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel hint = new JLabel("Enter your credentials to continue");
        hint.setFont(new Font(FONT, Font.PLAIN, 12));
        hint.setForeground(MUTED);
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        hint.setBorder(new EmptyBorder(4, 0, 6, 0));

        styleField(usernameField);
        styleField(passwordField);
        styleButton(loginButton, BLUE, Color.WHITE, false);
        styleButton(clearButton, Color.WHITE, MUTED, true);

        card.add(heading);
        card.add(hint);
        card.add(fieldLabel("USERNAME"));
        card.add(usernameField);
        card.add(fieldLabel("PASSWORD"));
        card.add(passwordField);
        card.add(Box.createRigidArea(new Dimension(0, 22)));
        card.add(loginButton);
        card.add(Box.createRigidArea(new Dimension(0, 8)));
        card.add(clearButton);
        return card;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT, Font.BOLD, 10));
        l.setForeground(MUTED);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(14, 0, 5, 0));
        return l;
    }

    private void styleField(JTextField f) {
        f.setFont(new Font(FONT, Font.PLAIN, 13));
        f.setForeground(TEXT);
        f.setBackground(FIELD_BG);
        f.setBorder(new CompoundBorder(new LineBorder(FIELD_BORDER),
                new EmptyBorder(9, 10, 9, 10)));
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
    }

    private void styleButton(JButton b, Color bg, Color fg, boolean outlined) {
        b.setFont(new Font(FONT, Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFocusPainted(false);
        b.setBorderPainted(outlined);
        if (outlined) {
            b.setBorder(new LineBorder(FIELD_BORDER));
        } else {
            b.setBorder(new EmptyBorder(11, 12, 11, 12));
        }
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setPreferredSize(new Dimension(100, 42));
    }

    // Replace this with a database / backend check later.
    private boolean validateCredentials(String username, String password) {
        return "admin".equals(username) && "1234".equals(password);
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
            JOptionPane.showMessageDialog(this, "Please enter username and password.",
                    "Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (validateCredentials(username, password)) {
            new MainFrame().setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password.",
                    "Login Failed", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }
}