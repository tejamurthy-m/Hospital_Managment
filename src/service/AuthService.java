package service;

import dao.UserDAO;
import model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

/**
 * Service layer for user login, registration, and SHA-256 password hashing.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    /**
     * Authenticates an existing user against the MySQL users table.
     */
    public User authenticate(String username, String password) throws SQLException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required.");
        }

        User user = userDAO.findByUsername(username.trim());
        if (user == null) {
            return null;
        }

        String enteredHash = hashPassword(password);
        return enteredHash.equalsIgnoreCase(user.getPasswordHash()) ? user : null;
    }

    /**
     * Registers a new user with SHA-256 hashed password in MySQL.
     */
    public User register(String username, String password, String confirmPassword) throws SQLException {
        if (username == null || username.trim().length() < 3) {
            throw new IllegalArgumentException("Username must be at least 3 characters.");
        }
        String cleanUsername = username.trim();
        if (cleanUsername.contains(" ")) {
            throw new IllegalArgumentException("Username cannot contain spaces.");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
        if (userDAO.usernameExists(cleanUsername)) {
            throw new IllegalArgumentException("Username '" + cleanUsername + "' is already taken.");
        }

        User newUser = new User(0, cleanUsername, hashPassword(password));
        userDAO.createUser(newUser);
        return newUser;
    }

    /**
     * Changes the current user's password after verifying their current password.
     */
    public boolean changePassword(User user, String currentPassword, String newPassword, String confirmPassword)
            throws SQLException {
        if (user == null) {
            throw new IllegalArgumentException("No active user session.");
        }
        if (currentPassword == null || currentPassword.isEmpty()) {
            throw new IllegalArgumentException("Current password is required.");
        }
        if (!hashPassword(currentPassword).equalsIgnoreCase(user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("New password must be at least 4 characters.");
        }
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("New passwords do not match.");
        }
        String newHash = hashPassword(newPassword);
        boolean updated = userDAO.updatePasswordHash(user.getUserId(), newHash);
        if (updated) {
            user.setPasswordHash(newHash);
        }
        return updated;
    }

    /**
     * Computes a SHA-256 hex digest for a plain-text password.
     */
    public static String hashPassword(String plainText) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(plainText.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available.", e);
        }
    }
}
