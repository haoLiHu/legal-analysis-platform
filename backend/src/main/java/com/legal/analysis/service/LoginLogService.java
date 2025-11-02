package com.legal.analysis.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.analysis.entity.LoginLog;

import java.time.LocalDateTime;

/**
 * 登录日志服务接口
 */
public interface LoginLogService extends IService<LoginLog> {

    /**
     * 记录用户登录
     */
    void recordLoginSuccess(Long userId, String username, String ipAddress, String userAgent, String device);

    /**
     * 记录登录失败
     */
    void recordLoginFail(String username, String ipAddress, String userAgent, String failReason);

    /**
     * 分页查询用户登录记录
     */
    IPage<LoginLog> getUserLoginLogs(Long userId, int pageNum, int pageSize);

    /**
     * 分页查询登录失败记录
     */
    IPage<LoginLog> getFailedLogins(int pageNum, int pageSize);

    /**
     * 分页查询特定时间范围内的登录记录
     */
    IPage<LoginLog> getLoginLogsByDateRange(LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize);

    /**
     * 获取用户最后一次登录记录
     */
    LoginLog getLastLogin(Long userId);

    /**
     * 更新登出时间
     */
    void recordLogout(Long userId);
}
