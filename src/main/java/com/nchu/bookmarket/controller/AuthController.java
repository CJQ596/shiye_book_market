package com.nchu.bookmarket.controller;

import com.nchu.bookmarket.entity.LoginUser;
import com.nchu.bookmarket.entity.User;
import com.nchu.bookmarket.exception.BusinessException;
import com.nchu.bookmarket.interceptor.LoginInterceptor;
import com.nchu.bookmarket.service.UserService;
import com.nchu.bookmarket.util.CaptchaUtil;
import com.nchu.bookmarket.util.SessionConstants;
import com.nchu.bookmarket.util.ValidationUtil;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 注册、登录、退出、修改密码。
 */
@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "registered", required = false) String registered,
                            @RequestParam(value = "changed", required = false) String changed,
                            Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new User());
        }
        if ("1".equals(registered)) {
            model.addAttribute("successMessage", "注册成功，请登录");
        } else if ("1".equals(changed)) {
            model.addAttribute("successMessage", "密码修改成功，请使用新密码重新登录");
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam(value = "username", required = false) String username,
                        @RequestParam(value = "password", required = false) String password,
                        @RequestParam(value = "captcha", required = false) String captcha,
                        HttpServletRequest request,
                        Model model) {
        // 需求规定：先校验验证码（一次性），再校验用户名与密码
        if (!CaptchaUtil.verify(request, captcha)) {
            return loginError(model, username, "验证码错误，请重新输入");
        }

        User user;
        try {
            user = userService.authenticate(username, password);
        } catch (BusinessException ex) {
            return loginError(model, username, ex.getMessage());
        }

        // 登录成功后更换 Session ID，降低会话固定攻击风险
        request.changeSessionId();
        HttpSession session = request.getSession(false);
        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
        session.setAttribute(SessionConstants.LOGIN_USER, loginUser);
        Object savedTarget = session.getAttribute(SessionConstants.LOGIN_REDIRECT);
        session.removeAttribute(SessionConstants.LOGIN_REDIRECT);

        // 管理员登录后进入后台首页
        if (loginUser.isAdmin()) {
            return "redirect:/admin/books";
        }
        // 普通用户优先返回登录前访问的站内页面；不允许直接回跳到后台地址
        if (savedTarget instanceof String) {
            String target = (String) savedTarget;
            if (LoginInterceptor.isSafeLocalTarget(target) && !target.startsWith("/admin")) {
                return "redirect:" + target;
            }
        }
        return "redirect:/books";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new User());
        }
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam(value = "username", required = false) String username,
                           @RequestParam(value = "password", required = false) String password,
                           @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
                           @RequestParam(value = "nickname", required = false) String nickname,
                           @RequestParam(value = "phone", required = false) String phone,
                           @RequestParam(value = "captcha", required = false) String captcha,
                           HttpServletRequest request,
                           Model model) {
        // 先校验验证码，再校验表单格式和用户名是否重复；失败时只回填非密码字段
        if (!CaptchaUtil.verify(request, captcha)) {
            return registerError(model, username, nickname, phone, "验证码错误，请重新输入");
        }
        try {
            userService.register(username, password, confirmPassword, nickname, phone);
        } catch (BusinessException ex) {
            return registerError(model, username, nickname, phone, ex.getMessage());
        }
        return "redirect:/login?registered=1";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/books";
    }

    @GetMapping("/password")
    public String passwordPage() {
        return "password";
    }

    @PostMapping("/password")
    public String changePassword(@RequestParam(value = "oldPassword", required = false) String oldPassword,
                                 @RequestParam(value = "newPassword", required = false) String newPassword,
                                 @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
                                 HttpServletRequest request,
                                 Model model) {
        LoginUser loginUser = SessionConstants.currentUser(request.getSession(false));
        if (loginUser == null) {
            return "redirect:/login";
        }
        try {
            // 只允许修改 Session 当前登录用户自己的密码，不接受任何目标用户参数
            userService.changePassword(loginUser.getId(), oldPassword, newPassword, confirmPassword);
        } catch (BusinessException ex) {
            // 失败时留在本页提示具体原因，任何密码输入框都不回显
            model.addAttribute("errorMessage", ex.getMessage());
            return "password";
        }

        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?changed=1";
    }

    private String loginError(Model model, String username, String message) {
        User form = new User();
        form.setUsername(username == null ? "" : username.trim());
        model.addAttribute("form", form);
        model.addAttribute("errorMessage", message);
        return "login";
    }

    private String registerError(Model model, String username, String nickname, String phone, String message) {
        User form = new User();
        // 非密码字段原样回填；密码、确认密码、验证码绝不回显
        form.setUsername(username == null ? "" : username);
        form.setNickname(nickname == null ? "" : nickname);
        form.setPhone(phone == null ? "" : phone);
        model.addAttribute("form", form);
        model.addAttribute("errorMessage", message);
        return "register";
    }
}
