package database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Centralized JDBC connection utility for MySQL.
 * Also ensures per-user isolation columns exist on existing databases.
 */
public class DBConnection {

    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/hospital_management?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = System.getProperty("hms.db.user", "root");
    private static final String DB_PASSWORD = System.getProperty("hms.db.password", "root");
    private static boolean schemaVerified = false;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. Add mysql-connector-j.jar to the classpath.");
        }
    }

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
        if (!schemaVerified) {
            ensureUserIdColumns(conn);
            schemaVerified = true;
        }
        return conn;
    }

    /**
     * Automatically adds user_id column if the user imported an older schema.
     */
    private static synchronized void ensureUserIdColumns(Connection conn) throws SQLException {
        String[] tables = {"patients", "doctors", "appointments", "bills"};
        DatabaseMetaData meta = conn.getMetaData();
        for (String table : tables) {
            try (ResultSet rs = meta.getColumns(null, null, table, "user_id")) {
                if (!rs.next()) {
                    try (Statement st = conn.createStatement()) {
                        st.executeUpdate("ALTER TABLE " + table + " ADD COLUMN user_id INT NOT NULL DEFAULT 1");
                    }
                }
            }
        }
    }
}
