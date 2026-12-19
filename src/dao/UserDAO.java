package dao;

import database.DBConnection;
import model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Data Access Object for user authentication queries.
 */
public class UserDAO {

    /**
     * Finds a user by exact username.
     *
     * @param username login username
     * @return User object if found, otherwise null
     * @throws SQLException on database access error
     */
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("user_id"),
                            rs.getString("username"),
                            rs.getString("password_hash")
                    );
                }
            }
        }
        return null;
    }
}
