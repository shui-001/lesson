package edu.neusoft.mall.chronic_disease_diet_assistant.service;

import edu.neusoft.mall.chronic_disease_diet_assistant.mapper.UserAccountMapper;
import edu.neusoft.mall.chronic_disease_diet_assistant.model.UserAccount;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Set;

@Service
public class UserService {

    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";

    private final UserAccountMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final String adminRegisterCode;

    public UserService(UserAccountMapper userMapper,
                       @Value("${app.admin-register-code:123456}") String adminRegisterCode) {
        this.userMapper = userMapper;
        this.adminRegisterCode = adminRegisterCode;
    }

    public UserAccount register(String username, String password, String realName, String phone) {
        if (!StringUtils.hasText(username) || !StringUtils.hasText(password)) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }
        if (userMapper.findByUsername(username) != null) {
            throw new IllegalArgumentException("用户名已存在");
        }
        UserAccount user = new UserAccount();
        user.setUsername(username.trim());
        user.setPasswordHash(passwordEncoder.encode(password));
        user.setRealName(realName);
        user.setPhone(phone);
        user.setRole(ROLE_USER);
        user.setMember(false);
        userMapper.insert(user);
        return user;
    }

    public UserAccount register(String username, String password, String realName, String phone, String role, String adminCode) {
        String requestedRole = ROLE_ADMIN.equals(role) ? ROLE_ADMIN : ROLE_USER;
        if (ROLE_ADMIN.equals(requestedRole) && !adminRegisterCode.equals(adminCode)) {
            throw new IllegalArgumentException("管理员注册码不正确");
        }
        UserAccount user = register(username, password, realName, phone);
        if (ROLE_ADMIN.equals(requestedRole)) {
            userMapper.updateRole(user.getId(), ROLE_ADMIN);
            user.setRole(ROLE_ADMIN);
        }
        return user;
    }

    public UserAccount login(String username, String password) {
        UserAccount user = userMapper.findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        return user;
    }

    public UserAccount login(String username, String password, String role) {
        UserAccount user = login(username, password);
        String requestedRole = ROLE_ADMIN.equals(role) ? ROLE_ADMIN : ROLE_USER;
        if (!requestedRole.equals(user.getRole())) {
            throw new IllegalArgumentException("登录身份与账号角色不匹配");
        }
        return user;
    }

    public UserAccount findById(Long id) {
        return userMapper.findById(id);
    }

    public List<UserAccount> findAll() {
        return userMapper.findAll();
    }

    public int countAll() {
        return userMapper.countAll();
    }

    public void updateProfile(UserAccount user) {
        userMapper.updateProfile(user);
    }

    public void changePassword(Long userId, String oldPassword, String newPassword) {
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (newPassword.length() < 6) {
            throw new IllegalArgumentException("新密码长度不能少于6位");
        }
        UserAccount user = userMapper.findById(userId);
        if (user == null || !passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("旧密码错误");
        }
        userMapper.updatePassword(userId, passwordEncoder.encode(newPassword));
    }

    public void updateRole(Long targetUserId, String role, Long currentUserId) {
        if (targetUserId == null || targetUserId.equals(currentUserId)) {
            throw new IllegalArgumentException("不能修改当前登录账号的角色");
        }
        if (!Set.of(ROLE_USER, ROLE_ADMIN).contains(role)) {
            throw new IllegalArgumentException("角色类型不正确");
        }
        userMapper.updateRole(targetUserId, role);
    }
}
