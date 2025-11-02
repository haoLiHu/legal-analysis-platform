package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.analysis.entity.LoginLog;
import com.legal.analysis.mapper.LoginLogMapper;
import com.legal.analysis.service.LoginLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 登录日志服务实现
 */
@Service
public class LoginLogServiceImpl extends ServiceImpl<LoginLogMapper, LoginLog> implements LoginLogService {

    private static final Logger logger = LoggerFactory.getLogger(LoginLogServiceImpl.class);

    @Override
    @Transactional
    public void recordLoginSuccess(Long userId, String username, String ipAddress, String userAgent, String device) {
        try {
            LoginLog loginLog = LoginLog.builder()
                    .userId(userId)
                    .username(username)
                    .loginStatus("SUCCESS")
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .device(device)
                    .loginTime(LocalDateTime.now())
                    .createTime(LocalDateTime.now())
                    .build();
            this.save(loginLog);
            logger.info("用户登录成功记录: 用户ID={}, 用户名={}, IP={}", userId, username, ipAddress);
        } catch (Exception e) {
            logger.error("保存登录成功日志失败", e);
        }
    }

    @Override
    @Transactional
    public void recordLoginFail(String username, String ipAddress, String userAgent, String failReason) {
        try {
            LoginLog loginLog = LoginLog.builder()
                    .username(username)
                    .loginStatus("FAILED")
                    .failReason(failReason)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .loginTime(LocalDateTime.now())
                    .createTime(LocalDateTime.now())
                    .build();
            this.save(loginLog);
            logger.warn("用户登录失败记录: 用户名={}, 失败原因={}, IP={}", username, failReason, ipAddress);
        } catch (Exception e) {
            logger.error("保存登录失败日志失败", e);
        }
    }

    @Override
    public IPage<LoginLog> getUserLoginLogs(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<LoginLog> queryWrapper = Wrappers.lambdaQuery(LoginLog.class)
                .eq(LoginLog::getUserId, userId)
                .orderByDesc(LoginLog::getLoginTime);

        return this.page(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public IPage<LoginLog> getFailedLogins(int pageNum, int pageSize) {
        LambdaQueryWrapper<LoginLog> queryWrapper = Wrappers.lambdaQuery(LoginLog.class)
                .eq(LoginLog::getLoginStatus, "FAILED")
                .orderByDesc(LoginLog::getLoginTime);

        return this.page(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public IPage<LoginLog> getLoginLogsByDateRange(LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize) {
        LambdaQueryWrapper<LoginLog> queryWrapper = Wrappers.lambdaQuery(LoginLog.class)
                .ge(LoginLog::getLoginTime, startTime)
                .le(LoginLog::getLoginTime, endTime)
                .orderByDesc(LoginLog::getLoginTime);

        return this.page(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public LoginLog getLastLogin(Long userId) {
        return this.baseMapper.selectLastLoginByUserId(userId);
    }

    @Override
    @Transactional
    public void recordLogout(Long userId) {
        try {
            LoginLog lastLogin = this.getLastLogin(userId);
            if (lastLogin != null && lastLogin.getLogoutTime() == null) {
                lastLogin.setLogoutTime(LocalDateTime.now());
                if (lastLogin.getLoginTime() != null) {
                    long durationSeconds = java.time.temporal.ChronoUnit.SECONDS
                            .between(lastLogin.getLoginTime(), lastLogin.getLogoutTime());
                    lastLogin.setSessionDurationSeconds(durationSeconds);
                }
                this.updateById(lastLogin);
                logger.info("用户登出记录: 用户ID={}", userId);
            }
        } catch (Exception e) {
            logger.error("更新登出时间失败", e);
        }
    }
}
