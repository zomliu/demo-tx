package org.leon.account.common;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PasswordUtil {

    private static final PasswordEncoder ENCODER = new BCryptPasswordEncoder(12);
    // cost=12 金融行业常用；越大越安全，但越慢，10~14 均可

    // 生成 bcrypt hash
    public static String hashPassword(String rawPassword) {
        return ENCODER.encode(rawPassword);
    }

    // 验证密码
    public static boolean matches(String rawPassword, String encodedPassword) {
        return ENCODER.matches(rawPassword, encodedPassword);
    }

}
