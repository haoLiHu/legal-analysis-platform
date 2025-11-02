package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.analysis.dto.LoginRequest;
import com.legal.analysis.dto.RegisterRequest;
import com.legal.analysis.entity.User;
import com.legal.analysis.exception.BusinessException;
import com.legal.analysis.mapper.UserMapper;
import com.legal.analysis.service.LoginLogService;
import com.legal.analysis.service.UserService;
import com.legal.analysis.utils.JwtUtils;
import com.legal.analysis.vo.LoginResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private LoginLogService loginLogService;

    @Override
    public LoginResponse login(LoginRequest request) {
        String clientIp = getClientIpAddress();
        String userAgent = getUserAgent();
        String device = inferDevice(userAgent);

        // 从数据库查找用户
        User user = findByUsername(request.getUsername());

        if (user == null) {
            // 记录登录失败
            loginLogService.recordLoginFail(request.getUsername(), clientIp, userAgent, "用户名不存在");
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            // 记录登录失败
            loginLogService.recordLoginFail(request.getUsername(), clientIp, userAgent, "密码错误");
            throw new BusinessException("用户名或密码错误");
        }

        // 检查用户状态
        if (user.getStatus() != 1) {
            // 记录登录失败
            loginLogService.recordLoginFail(request.getUsername(), clientIp, userAgent, "账户已被禁用");
            throw new BusinessException("账户已被禁用");
        }

        // 生成JWT令牌（使用真实的用户ID）
        String token = jwtUtils.generateToken(user.getId(), user.getUsername());

        // 记录登录成功
        loginLogService.recordLoginSuccess(user.getId(), user.getUsername(), clientIp, userAgent, device);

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

        // 记录注册后的自动登录
        String clientIp = getClientIpAddress();
        String userAgent = getUserAgent();
        String device = inferDevice(userAgent);
        loginLogService.recordLoginSuccess(newUser.getId(), newUser.getUsername(), clientIp, userAgent, device);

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

    /**
     * 获取客户端IP地址
     */
    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                return "UNKNOWN";
            }
            HttpServletRequest request = attrs.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getHeader("WL-Proxy-Client-IP");
            }
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }
            // 如果是多个IP，取第一个
            if (ip != null && ip.contains(",")) {
                ip = ip.split(",")[0].trim();
            }
            return ip;
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    /**
     * 获取用户代理信息
     */
    private String getUserAgent() {
        try {
            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) {
                return "UNKNOWN";
            }
            HttpServletRequest request = attrs.getRequest();
            return request.getHeader("User-Agent");
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }

    /**
     * 推断设备类型
     */
    private String inferDevice(String userAgent) {
        if (userAgent == null) {
            return "Unknown";
        }
        if (userAgent.contains("Mobile") || userAgent.contains("Android") || userAgent.contains("iPhone")) {
            return "Mobile";
        } else if (userAgent.contains("Tablet") || userAgent.contains("iPad")) {
            return "Tablet";
        } else {
            return "Desktop";
        }
    }
}