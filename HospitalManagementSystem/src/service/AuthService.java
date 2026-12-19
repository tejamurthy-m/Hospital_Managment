package service;

import dao.UserDAO;
import model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

/**
 * Handles user authentication and SHA-256 password hashing.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public boolean authenticate(String username, String plainPassword) throws SQLException {
        if (username == null || username.trim().isEmpty()
                || plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Username and password are required.");
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null) {
            return false;
        }
        String inputHash = hashPassword(plainPassword);
        return inputHash.equalsIgnoreCase(user.getPasswordHash());
    }

    /**
     * Generates a lowercase 64-character SHA-256 hex digest.
     */
    public String hashPassword(String plainPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available.", e);
        }
    }
}
