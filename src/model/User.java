package model;

/**
 * User entity for system authentication and role-based dashboard access.
 */
public class User {

    private int userId;
    private String username;
    private String passwordHash;

    /** Default constructor. */
    public User() {
    }

    /** Parameterized constructor. */
    public User(int userId, String username, String passwordHash) {
        this.userId = userId;
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Built-in 'admin' and 'staff' accounts get the full Administration Dashboard;
     * newly registered users get the User Portal Dashboard.
     */
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(username) || "staff".equalsIgnoreCase(username);
    }
}
