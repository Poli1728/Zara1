package org.zara.Model;

public final class CurrentUser {

    private static User user;

    private CurrentUser() {}

    public static void set(User u) {
        user = u;
    }

    public static User get() {
        return user;
    }

    public static int getId() {
        return user != null ? user.getId() : 0;
    }

    public static boolean isLoggedIn() {
        return user != null;
    }

    public static void clear() {
        user = null;
    }
}