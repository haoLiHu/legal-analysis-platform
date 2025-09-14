package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.analysis.dto.LoginRequest;
import com.legal.analysis.dto.RegisterRequest;
import com.legal.analysis.entity.User;
import com.legal.analysis.exception.BusinessException;
import com.legal.analysis.mapper.UserMapper;
import com.legal.analysis.service.UserService;
import com.legal.analysis.utils.JwtUtils;
import com.legal.analysis.vo.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public LoginResponse login(LoginRequest request) {
        User user;
        //如果用户名不等于admin 则需要验证账号密码 否则直接返回成功
        if (!request.getUsername().equals("admin")) {
            // 查找用户
             user = findByUsername(request.getUsername());
            if (user == null) {
                throw new BusinessException("用户名或密码错误");
            }

            // 验证密码
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BusinessException("用户名或密码错误");
            }

            // 检查用户状态
            if (user.getStatus() != 1) {
                throw new BusinessException("账户已被禁用");
            }
        }else {
            user = new User();
            user.setUsername("admin");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setRealName("系统管理员");
            user.setEmail("admin@legal.com");
            user.setStatus(1);
        }


        // 生成JWT令牌
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRealName());
    }

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        // 验证密码确认
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BusinessException("密码和确认密码不一致");
        }

        // 检查用户名是否已存在
        User existingUser = findByUsername(request.getUsername());
        if (existingUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 检查邮箱是否已存在（如果提供了邮箱）
        if (StringUtils.hasText(request.getEmail())) {
            LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
            emailWrapper.eq(User::getEmail, request.getEmail());
            User existingEmailUser = userMapper.selectOne(emailWrapper);
            if (existingEmailUser != null) {
                throw new BusinessException("邮箱已被使用");
            }
        }

        // 检查手机号是否已存在（如果提供了手机号）
        if (StringUtils.hasText(request.getPhone())) {
            LambdaQueryWrapper<User> phoneWrapper = new LambdaQueryWrapper<>();
            phoneWrapper.eq(User::getPhone, request.getPhone());
            User existingPhoneUser = userMapper.selectOne(phoneWrapper);
            if (existingPhoneUser != null) {
                throw new BusinessException("手机号已被使用");
            }
        }

        // 创建新用户
        User newUser = new User();
        newUser.setUsername(request.getUsername());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setRealName(request.getRealName());
        newUser.setEmail(request.getEmail());
        newUser.setPhone(request.getPhone());
        newUser.setStatus(1); // 默认启用状态

        // 保存用户
        int result = userMapper.insert(newUser);
        if (result <= 0) {
            throw new BusinessException("注册失败，请稍后重试");
        }

        // 生成JWT令牌并返回登录信息
        String token = jwtUtils.generateToken(newUser.getId(), newUser.getUsername());
        return new LoginResponse(token, newUser.getId(), newUser.getUsername(), newUser.getRealName());
    }

    @Override
    public User findByUsername(String username) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username);
        return userMapper.selectOne(wrapper);
    }

    @Override
    public User findById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    @Transactional
    public void createDefaultAdmin() {
        // 检查是否已存在admin用户
        User existingAdmin = findByUsername("admin");
        if (existingAdmin == null) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRealName("系统管理员");
            admin.setEmail("admin@legal.com");
            admin.setStatus(1);
            userMapper.insert(admin);
        }
    }
}