package com.nchu.bookmarket.util;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.security.SecureRandom;

/**
 * 图形验证码的生成与一次性校验工具。验证码文本只保存在 Session 中。
 */
public final class CaptchaUtil {
    public static final String SESSION_KEY = "bookmarket.captcha";
    private static final char[] CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    private CaptchaUtil() {
    }

    public static String generateCode() {
        StringBuilder builder = new StringBuilder(4);
        for (int i = 0; i < 4; i++) {
            builder.append(CHARS[RANDOM.nextInt(CHARS.length)]);
        }
        return builder.toString();
    }

    /**
     * 校验验证码：不区分大小写；无论成功还是失败，校验后都立即从 Session 中删除，防止重放。
     */
    public static boolean verify(HttpServletRequest request, String input) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return false;
        }
        Object stored = session.getAttribute(SESSION_KEY);
        session.removeAttribute(SESSION_KEY);
        if (!(stored instanceof String) || input == null) {
            return false;
        }
        String submitted = input.trim();
        return !submitted.isEmpty() && stored.toString().equalsIgnoreCase(submitted);
    }
}
