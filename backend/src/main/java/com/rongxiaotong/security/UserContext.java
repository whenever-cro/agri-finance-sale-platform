package com.rongxiaotong.security;

/** 当前请求的登录用户上下文（ThreadLocal，拦截器写入并在请求结束后清理）。 */
public final class UserContext {

    private static final ThreadLocal<UserInfo> CONTEXT = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(Long userId, String username, Integer role) {
        CONTEXT.set(new UserInfo(userId, username, role));
    }

    public static UserInfo get() {
        return CONTEXT.get();
    }

    public static Long getUserId() {
        UserInfo info = CONTEXT.get();
        return info == null ? null : info.getUserId();
    }

    public static Integer getRole() {
        UserInfo info = CONTEXT.get();
        return info == null ? null : info.getRole();
    }

    public static void clear() {
        CONTEXT.remove();
    }

    /** 简单的用户信息载体。 */
    public static class UserInfo {
        private final Long userId;
        private final String username;
        private final Integer role;

        public UserInfo(Long userId, String username, Integer role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }

        public Long getUserId() {
            return userId;
        }

        public String getUsername() {
            return username;
        }

        public Integer getRole() {
            return role;
        }
    }
}
