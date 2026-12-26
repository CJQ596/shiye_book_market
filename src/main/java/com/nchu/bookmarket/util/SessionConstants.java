package com.nchu.bookmarket.util;

import com.nchu.bookmarket.entity.LoginUser;

import javax.servlet.http.HttpSession;

/**
 * Session 属性名集中管理，避免各处拼写不一致。
 */
public final class SessionConstants {
    public static final String LOGIN_USER = "loginUser";
    public static final String LOGIN_REDIRECT = "loginRedirect";

    private SessionConstants() {
    }

    public static LoginUser currentUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        Object value = session.getAttribute(LOGIN_USER);
        return value instanceof LoginUser ? (LoginUser) value : null;
    }
}
