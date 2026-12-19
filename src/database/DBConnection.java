package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Centralized JDBC connection utility for MySQL.
 * Update DB_PASSWORD to match your local MySQL root password if needed.
 */
public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/hospital_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = System.getProperty("hms.db.user", "root");
    private static final String DB_PASSWORD = System.getProperty("hms.db.password", "root");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Add mysql-connector-j.jar to the classpath.");
        }
    }

    private DBConnection() {
        // Prevent instantiation of utility class
    }

    /**
     * Opens and returns a new JDBC Connection to hospital_management.
     *
     * @return active Connection object
     * @throws SQLException if MySQL is unreachable or credentials are invalid
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}
