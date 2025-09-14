package com.legal.analysis.service;

import com.legal.analysis.dto.LoginRequest;
import com.legal.analysis.dto.RegisterRequest;
import com.legal.analysis.entity.User;
import com.legal.analysis.vo.LoginResponse;

public interface UserService {
    
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * 用户注册
     */
    LoginResponse register(RegisterRequest request);
    
    /**
     * 根据用户名查找用户
     */
    User findByUsername(String username);
    
    /**
     * 根据ID查找用户
     */
    User findById(Long id);
    
    /**
     * 创建默认管理员账户
     */
    void createDefaultAdmin();
}