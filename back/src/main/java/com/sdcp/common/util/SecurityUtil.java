package com.sdcp.common.util;

import com.sdcp.security.LoginUser;

public final class SecurityUtil {
    private SecurityUtil() {}

    private static final ThreadLocal<LoginUser> CURRENT_USER = new ThreadLocal<>();

    public static void setCurrentUser(LoginUser user) {
        CURRENT_USER.set(user);
    }

    public static LoginUser getCurrentUser() {
        return CURRENT_USER.get();
    }

    public static Long getCurrentUserId() {
        LoginUser user = CURRENT_USER.get();
        return user != null ? user.getUserId() : null;
    }

    public static String getCurrentUsername() {
        LoginUser user = CURRENT_USER.get();
        return user != null ? user.getUsername() : null;
    }

    public static boolean isAdmin() {
        LoginUser user = CURRENT_USER.get();
        return user != null && "admin".equals(user.getRole());
    }

    public static void clear() {
        CURRENT_USER.remove();
    }
}
