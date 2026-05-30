package com.example.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 密码工具类：使用 SHA-256 对密码进行哈希处理。
 * 注意：生产环境建议使用 BCrypt 等专门的密码哈希算法。
 */
public class PasswordUtil {
    private static final Logger LOGGER = Logger.getLogger(PasswordUtil.class.getName());

    private PasswordUtil() {}

    /**
     * 对密码进行 SHA-256 哈希
     */
    public static String hash(String password) {
        if (password == null) return null;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            LOGGER.log(Level.SEVERE, "SHA-256 算法不可用", e);
            throw new RuntimeException("密码哈希失败", e);
        }
    }

    /**
     * 验证密码是否匹配哈希
     */
    public static boolean verify(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) return false;
        return hash(rawPassword).equals(hashedPassword);
    }

    /**
     * 判断密码是否已经是哈希格式（64位十六进制字符串）
     */
    public static boolean isHashed(String password) {
        if (password == null) return false;
        return password.matches("[0-9a-f]{64}");
    }
}
