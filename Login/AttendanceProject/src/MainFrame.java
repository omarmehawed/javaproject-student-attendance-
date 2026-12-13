import javax.swing.*;

public class MainFrame extends JFrame {
    public MainFrame() {
        setTitle("Main");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        add(new JLabel("Welcome to the main screen", SwingConstants.CENTER));
    }
}
