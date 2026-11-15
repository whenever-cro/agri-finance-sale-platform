package com.rongxiaotong.security;

import org.mindrot.jbcrypt.BCrypt;

/** BCrypt 密码哈希工具：注册时加密存储，登录时校验（对应需求 6.2「密码BCrypt加密存储」）。 */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hash(String rawPassword) {
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt(10));
    }

    public static boolean matches(String rawPassword, String hashed) {
        if (rawPassword == null || hashed == null || !hashed.startsWith("$2")) {
            return false;
        }
        return BCrypt.checkpw(rawPassword, hashed);
    }
}
