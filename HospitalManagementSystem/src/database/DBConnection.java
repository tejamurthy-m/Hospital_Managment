package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralized JDBC connection manager for the hospital_management MySQL database.
 */
public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/hospital_management?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USERNAME = "root";
    private static final String PASSWORD = ""; // Update to your MySQL root password if set

    static {
        // Load MySQL JDBC driver (supports both Connector/J 8.x and 5.1.x)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e1) {
            try {
                Class.forName("com.mysql.jdbc.Driver");
            } catch (ClassNotFoundException e2) {
                System.err.println("MySQL JDBC Driver not found. Add mysql-connector jar to lib/.");
            }
        }
    }

    /**
     * Opens and returns a new Connection to hospital_management.
     *
     * @return active JDBC Connection
     * @throws SQLException if MySQL is unreachable or credentials are invalid
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
