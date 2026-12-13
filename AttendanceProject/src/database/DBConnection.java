/*
 * Purpose: Central MySQL JDBC connection settings and connection factory.
 * Owner: <teammate name>
 */
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Change these constants if your local MySQL server uses a different host, port, user, or password.
    public static final String HOST = "localhost";
    public static final int PORT = 3306;
    public static final String DATABASE = "attendance_db";
    public static final String USER = "root";
    public static final String PASSWORD = "";

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL_PARAMS = "?useUnicode=true&characterEncoding=UTF-8";

    // Connects to the MySQL server without selecting a database (used during initial setup).
    public static Connection getServerConnection() throws SQLException {
        loadDriver();
        String url = "jdbc:mysql://" + HOST + ":" + PORT + "/" + URL_PARAMS;
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    // Connects directly to the attendance_db database.
    public static Connection getConnection() throws SQLException {
        loadDriver();
        String url = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE + URL_PARAMS;
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    private static void loadDriver() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Place mysql-connector-j jar in lib/.", e);
        }
    }
}
