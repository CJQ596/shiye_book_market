package com.nchu.bookmarket.interceptor;

import com.nchu.bookmarket.entity.LoginUser;
import com.nchu.bookmarket.util.SessionConstants;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 登录校验拦截器：未登录访问受保护地址时重定向到登录页，并为 GET 记住原访问地址。
 */
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        LoginUser loginUser = SessionConstants.currentUser(session);
        if (loginUser != null) {
            return true;
        }

        // 只记住安全的站内 GET 地址，登录成功后由 AuthController 决定是否回跳
        if ("GET".equalsIgnoreCase(request.getMethod())) {
            String contextPath = request.getContextPath();
            String uri = request.getRequestURI();
            String path = uri.startsWith(contextPath) ? uri.substring(contextPath.length()) : uri;
            String query = request.getQueryString();
            String target = path + (query == null || query.isEmpty() ? "" : "?" + query);
            if (isSafeLocalTarget(target) && !target.startsWith("/logout")) {
                request.getSession(true).setAttribute(SessionConstants.LOGIN_REDIRECT, target);
            }
        }
        response.sendRedirect(request.getContextPath() + "/login");
        return false;
    }

    /**
     * 仅接受以单个 "/" 开头的站内相对地址，防止开放重定向或响应头注入。
     */
    public static boolean isSafeLocalTarget(String target) {
        return target != null
                && target.startsWith("/")
                && !target.startsWith("//")
                && !target.contains("\\")
                && !target.contains("\r")
                && !target.contains("\n");
    }
}
