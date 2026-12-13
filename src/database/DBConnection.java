package database;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages JDBC connections to the local SQLite database.
 * Enables SQLite foreign-key enforcement on every connection.
 */
public class DBConnection {
    private static String databasePath = "database/attendance.db";

    /**
     * Allows changing the database path (for example, to run automated tests
     * against a temporary database file).
     */
    public static void setDatabasePath(String path) {
        if (path != null && !path.trim().isEmpty()) {
            databasePath = path.trim();
        }
    }

    public static String getDatabasePath() {
        return databasePath;
    }

    /**
     * Opens a new JDBC Connection to the SQLite database file and enables
     * foreign key constraints.
     */
    public static Connection getConnection() throws SQLException {
        File dbFile = new File(databasePath);
        File parentDir = dbFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found on classpath.", e);
        }

        String url = "jdbc:sqlite:" + dbFile.getPath();
        Connection conn = DriverManager.getConnection(url);

        // SQLite requires enabling foreign keys per connection
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }

        return conn;
    }
}
