package com.nchu.bookmarket.service;

import com.github.pagehelper.PageInfo;
import com.nchu.bookmarket.entity.User;

public interface UserService {
    /**
     * 注册普通用户：校验字段、用户名唯一，密码经 BCrypt 加密后保存。
     */
    User register(String username, String rawPassword, String confirmPassword, String nickname, String phone);

    /**
     * 校验用户名密码与账号状态；失败时抛出带统一中文提示的 BusinessException。
     */
    User authenticate(String username, String rawPassword);

    /**
     * 修改当前登录用户自己的密码。
     */
    void changePassword(Long userId, String oldPassword, String newPassword, String confirmPassword);

    PageInfo<User> listUsers(int pageNo);

    /**
     * 管理员禁用/启用普通用户；拒绝修改任何管理员账号。
     */
    User changeUserStatus(Long targetUserId, Integer status);
}
