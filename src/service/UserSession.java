package service;

import model.User;

/**
 * Holds the currently authenticated user session so all DAOs isolate records per user.
 */
public class UserSession {

    private static User currentUser;

    private UserSession() {
    }

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static int getCurrentUserId() {
        return currentUser != null ? currentUser.getUserId() : 1;
    }

    public static void clear() {
        currentUser = null;
    }
}
