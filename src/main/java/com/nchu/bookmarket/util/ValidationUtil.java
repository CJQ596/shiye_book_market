package com.nchu.bookmarket.util;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * 纯函数式的输入校验工具，供 Controller 与 Service 共同使用。
 */
public final class ValidationUtil {
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,20}$");
    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern PRICE = Pattern.compile("^\\d{1,4}(\\.\\d{1,2})?$");
    private static final BigDecimal MAX_PRICE = new BigDecimal("9999.99");

    private ValidationUtil() {
    }

    public static String trim(String value) {
        return value == null ? "" : value.trim();
    }

    public static String trimToNull(String value) {
        String text = trim(value);
        return text.isEmpty() ? null : text;
    }

    public static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /** 以 Unicode 码点计数，避免 emoji 等字符被重复计算。 */
    public static int charCount(String value) {
        return value == null ? 0 : value.codePointCount(0, value.length());
    }

    public static boolean isValidUsername(String value) {
        return value != null && USERNAME.matcher(value).matches();
    }

    public static boolean isValidPassword(String value) {
        int length = charCount(value);
        return length >= 6 && length <= 20;
    }

    public static boolean isValidPhone(String value) {
        return value != null && PHONE.matcher(value).matches();
    }

    /**
     * 价格：必填，大于 0，最多两位小数，不超过 9999.99。
     */
    public static boolean isValidPrice(String raw) {
        if (raw == null) {
            return false;
        }
        String value = raw.trim();
        if (!PRICE.matcher(value).matches()) {
            return false;
        }
        BigDecimal price;
        try {
            price = new BigDecimal(value);
        } catch (NumberFormatException ex) {
            return false;
        }
        return price.compareTo(BigDecimal.ZERO) > 0 && price.compareTo(MAX_PRICE) <= 0;
    }

    public static BigDecimal toPrice(String raw) {
        return new BigDecimal(raw.trim()).setScale(2, java.math.RoundingMode.UNNECESSARY);
    }

    public static Long parseId(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty() || value.length() > 18 || !value.chars().allMatch(Character::isDigit)) {
            return null;
        }
        try {
            long id = Long.parseLong(value);
            return id > 0 ? id : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    /**
     * 解析可选的分类 id；空值、非法值、非正数返回 null（视为未筛选/未选择）。
     */
    public static Integer parsePositiveInt(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty() || value.length() > 9 || !value.chars().allMatch(Character::isDigit)) {
            return null;
        }
        int number = Integer.parseInt(value);
        return number > 0 ? number : null;
    }

    /**
     * 页码解析：非法、非正数一律回退第一页；超过合理范围的数字交给 PageHelper 的 reasonable 回退末页。
     */
    public static int parsePageNo(String raw) {
        if (raw == null) {
            return 1;
        }
        String value = raw.trim();
        if (value.isEmpty() || value.length() > 9 || !value.chars().allMatch(Character::isDigit)) {
            return 1;
        }
        int pageNo = Integer.parseInt(value);
        return Math.max(pageNo, 1);
    }
}
