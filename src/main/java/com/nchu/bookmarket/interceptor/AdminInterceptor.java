package com.nchu.bookmarket.interceptor;

import com.nchu.bookmarket.entity.LoginUser;
import com.nchu.bookmarket.exception.ForbiddenException;
import com.nchu.bookmarket.util.SessionConstants;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * 管理员拦截器：未登录跳转登录页；已登录非管理员由统一异常处理返回 403 页面。
 */
public class AdminInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        LoginUser loginUser = SessionConstants.currentUser(request.getSession(false));
        if (loginUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!loginUser.isAdmin()) {
            throw new ForbiddenException("无权限访问后台管理页面");
        }
        return true;
    }
}
