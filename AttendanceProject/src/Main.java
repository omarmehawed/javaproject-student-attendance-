/*
 * Purpose: Application entry point. Initializes the database schema/seed data and opens LoginFrame.
 * Owner: <teammate name>
 */
import database.DatabaseSetup;
import gui.LoginFrame;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static final String DB_DOWN_MESSAGE =
            "Cannot connect to MySQL. Make sure MySQL is running and the settings in DBConnection.java are correct.";

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    DatabaseSetup.initialize();
                } catch (SQLException e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(null, DB_DOWN_MESSAGE,
                            "Database Connection Error", JOptionPane.ERROR_MESSAGE);
                }
                new LoginFrame().setVisible(true);
            }
        });
    }
}
