import dao.TeacherDAO;
import database.DatabaseInitializer;
import ui.FirstRunSetupFrame;
import ui.LoginFrame;

import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Application entry point for Attendly — Student Attendance Management System.
 * Initializes the SQLite database and opens FirstRunSetupFrame (if no teacher exists)
 * or LoginFrame on the Swing Event Dispatch Thread.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseInitializer.initialize();
                TeacherDAO teacherDAO = new TeacherDAO();
                if (teacherDAO.countTeachers() == 0) {
                    new FirstRunSetupFrame().setVisible(true);
                } else {
                    new LoginFrame().setVisible(true);
                }
            } catch (SQLException ex) {
                System.err.println("Startup database error: " + ex.getMessage());
                JOptionPane.showMessageDialog(
                    null,
                    "Failed to initialize the Attendly database:\n" + ex.getMessage(),
                    "Startup Error",
                    JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        });
    }
}
