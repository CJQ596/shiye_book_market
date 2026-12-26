package com.nchu.bookmarket.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.nchu.bookmarket.entity.User;
import com.nchu.bookmarket.exception.BusinessException;
import com.nchu.bookmarket.exception.NotFoundException;
import com.nchu.bookmarket.mapper.UserMapper;
import com.nchu.bookmarket.service.UserService;
import com.nchu.bookmarket.util.ValidationUtil;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
public class UserServiceImpl implements UserService {

    private static final int PAGE_SIZE = 8;

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User register(String username, String rawPassword, String confirmPassword, String nickname, String phone) {
        String name = ValidationUtil.trim(username);
        String nick = ValidationUtil.trim(nickname);
        String phoneValue = ValidationUtil.trimToNull(phone);

        if (!ValidationUtil.isValidUsername(name)) {
            throw new BusinessException("用户名需为 4～20 位字母、数字或下划线");
        }
        if (!ValidationUtil.isValidPassword(rawPassword)) {
            throw new BusinessException("密码长度必须为 6～20 位");
        }
        if (confirmPassword == null || !confirmPassword.equals(rawPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }
        int nicknameLength = ValidationUtil.charCount(nick);
        if (nicknameLength < 1 || nicknameLength > 20) {
            throw new BusinessException("昵称长度必须为 1～20 个字符");
        }
        if (phoneValue != null && !ValidationUtil.isValidPhone(phoneValue)) {
            throw new BusinessException("手机号格式不正确，请输入 11 位手机号");
        }
        if (userMapper.findByUsername(name) != null) {
            throw new BusinessException("用户名已存在，请更换一个");
        }

        User user = new User();
        user.setUsername(name);
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setNickname(nick);
        user.setPhone(phoneValue);
        user.setRole("USER");
        user.setStatus(1);
        try {
            int rows = userMapper.insert(user);
            if (rows != 1 || user.getId() == null) {
                throw new BusinessException("注册失败，请稍后重试");
            }
        } catch (DuplicateKeyException ex) {
            // 并发注册同名用户时由唯一索引兜底
            throw new BusinessException("用户名已存在，请更换一个");
        }
        return user;
    }

    @Override
    public User authenticate(String username, String rawPassword) {
        String name = ValidationUtil.trim(username);
        if (name.isEmpty() || rawPassword == null || rawPassword.isEmpty()) {
            throw new BusinessException("用户名或密码错误");
        }
        User user = userMapper.findByUsername(name);
        // 用户不存在与密码错误使用同一提示，避免泄露账号是否存在
        if (user == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("账号已被禁用");
        }
        return user;
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String oldPassword, String newPassword, String confirmPassword) {
        if (oldPassword == null || oldPassword.isEmpty()) {
            throw new BusinessException("请输入原密码");
        }
        User user = userId == null ? null : userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("登录状态已失效，请重新登录");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码不正确");
        }
        if (newPassword == null || newPassword.isEmpty()) {
            throw new BusinessException("请输入新密码");
        }
        if (!ValidationUtil.isValidPassword(newPassword)) {
            throw new BusinessException("新密码长度必须为 6～20 位");
        }
        if (confirmPassword == null || !confirmPassword.equals(newPassword)) {
            throw new BusinessException("两次输入的新密码不一致");
        }
        if (newPassword.equals(oldPassword) || passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BusinessException("新密码不能与原密码相同");
        }

        String newHash = passwordEncoder.encode(newPassword);
        int rows = userMapper.updatePassword(user.getId(), newHash);
        if (rows != 1) {
            throw new BusinessException("密码修改失败，请稍后重试");
        }
    }

    @Override
    public PageInfo<User> listUsers(int pageNo) {
        PageHelper.startPage(Math.max(pageNo, 1), PAGE_SIZE);
        List<User> users = userMapper.listAll();
        return new PageInfo<>(users);
    }

    @Override
    @Transactional
    public User changeUserStatus(Long targetUserId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("不支持的用户状态");
        }
        User target = targetUserId == null ? null : userMapper.findById(targetUserId);
        if (target == null) {
            throw new NotFoundException("用户不存在");
        }
        // 包含当前登录管理员自己：任何 ADMIN 账号都不允许通过该功能修改状态
        if ("ADMIN".equals(target.getRole())) {
            throw new BusinessException("管理员账号的状态不能通过该功能修改");
        }
        if (Objects.equals(target.getStatus(), status)) {
            return target;
        }
        int rows = userMapper.updateStatusForUser(target.getId(), status);
        if (rows != 1) {
            throw new BusinessException("用户状态修改失败，请刷新后重试");
        }
        target.setStatus(status);
        return target;
    }
}
