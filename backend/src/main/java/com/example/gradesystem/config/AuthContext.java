package com.example.gradesystem.config;

public class AuthContext {
    private static final ThreadLocal<LoginUser> CURRENT = new ThreadLocal<>();

    public static void set(LoginUser user) { CURRENT.set(user); }
    public static LoginUser get() { return CURRENT.get(); }
    public static void clear() { CURRENT.remove(); }

    public static Long requireUserId() {
        LoginUser u = get();
        if (u == null) throw new com.example.gradesystem.common.BusinessException(401, "未登录或登录已过期");
        return u.userId();
    }

    public static String requireRole() {
        LoginUser u = get();
        if (u == null) throw new com.example.gradesystem.common.BusinessException(401, "未登录或登录已过期");
        return u.role();
    }

    public record LoginUser(Long userId, String username, String role, String realName) {}
}
