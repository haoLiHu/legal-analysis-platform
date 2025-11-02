package com.legal.analysis.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.legal.analysis.entity.LoginLog;
import com.legal.analysis.entity.SystemLog;
import com.legal.analysis.service.LoginLogService;
import com.legal.analysis.service.SystemLogService;
import com.legal.analysis.utils.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * 审计日志管理API
 * 提供系统操作日志和登录日志的查询接口
 */
@Tag(name = "审计日志接口", description = "系统操作日志和登录日志管理")
@RestController
@RequestMapping("/audit")
public class AuditController {

    @Autowired
    private SystemLogService systemLogService;

    @Autowired
    private LoginLogService loginLogService;

    // ==================== 系统操作日志相关接口 ====================

    @Operation(summary = "获取用户操作日志", description = "分页查询指定用户在时间范围内的操作日志")
    @GetMapping("/system-logs/user/{userId}")
    public R<IPage<SystemLog>> getUserLogs(
            @PathVariable Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            if (startTime == null) {
                startTime = LocalDateTime.now().minusMonths(1);
            }
            if (endTime == null) {
                endTime = LocalDateTime.now();
            }

            IPage<SystemLog> logs = systemLogService.getUserLogs(userId, startTime, endTime, pageNum, pageSize);
            return R.success("获取成功", logs);
        } catch (Exception e) {
            return R.error("获取用户操作日志失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取特定操作类型的日志", description = "分页查询特定操作类型的所有日志")
    @GetMapping("/system-logs/action/{actionType}")
    public R<IPage<SystemLog>> getLogsByActionType(
            @PathVariable String actionType,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            IPage<SystemLog> logs = systemLogService.getLogsByActionType(actionType, pageNum, pageSize);
            return R.success("获取成功", logs);
        } catch (Exception e) {
            return R.error("获取操作日志失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取失败的操作日志", description = "分页查询失败的操作日志")
    @GetMapping("/system-logs/failed")
    public R<IPage<SystemLog>> getFailedLogs(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            IPage<SystemLog> logs = systemLogService.getFailedLogs(pageNum, pageSize);
            return R.success("获取成功", logs);
        } catch (Exception e) {
            return R.error("获取失败日志失败: " + e.getMessage());
        }
    }

    @Operation(summary = "清理旧日志", description = "删除指定日期之前的操作日志")
    @PostMapping("/system-logs/cleanup")
    public R<String> cleanupOldLogs(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime beforeDate) {

        try {
            int deletedCount = systemLogService.deleteOldLogs(beforeDate);
            return R.success("成功删除 " + deletedCount + " 条日志");
        } catch (Exception e) {
            return R.error("清理日志失败: " + e.getMessage());
        }
    }

    // ==================== 登录日志相关接口 ====================

    @Operation(summary = "获取用户登录记录", description = "分页查询指定用户的登录记录")
    @GetMapping("/login-logs/user/{userId}")
    public R<IPage<LoginLog>> getUserLoginLogs(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            IPage<LoginLog> logs = loginLogService.getUserLoginLogs(userId, pageNum, pageSize);
            return R.success("获取成功", logs);
        } catch (Exception e) {
            return R.error("获取登录记录失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取登录失败记录", description = "分页查询登录失败的记录")
    @GetMapping("/login-logs/failed")
    public R<IPage<LoginLog>> getFailedLogins(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            IPage<LoginLog> logs = loginLogService.getFailedLogins(pageNum, pageSize);
            return R.success("获取成功", logs);
        } catch (Exception e) {
            return R.error("获取登录失败记录失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取时间范围内的登录记录", description = "分页查询指定时间范围内的登录记录")
    @GetMapping("/login-logs/date-range")
    public R<IPage<LoginLog>> getLoginLogsByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            IPage<LoginLog> logs = loginLogService.getLoginLogsByDateRange(startTime, endTime, pageNum, pageSize);
            return R.success("获取成功", logs);
        } catch (Exception e) {
            return R.error("获取登录记录失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取用户最后一次登录", description = "获取指定用户最后一次登录的详细信息")
    @GetMapping("/login-logs/user/{userId}/last")
    public R<LoginLog> getLastLogin(@PathVariable Long userId) {
        try {
            LoginLog lastLogin = loginLogService.getLastLogin(userId);
            if (lastLogin != null) {
                return R.success("获取成功", lastLogin);
            } else {
                return R.error("未找到登录记录");
            }
        } catch (Exception e) {
            return R.error("获取登录记录失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取当前用户的登录记录", description = "获取当前认证用户的登录日志")
    @GetMapping("/login-logs/my-logs")
    public R<IPage<LoginLog>> getMyLoginLogs(
            Authentication authentication,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            Long userId = extractUserIdFromAuthentication(authentication);
            if (userId == null) {
                return R.error("获取用户ID失败");
            }

            IPage<LoginLog> logs = loginLogService.getUserLoginLogs(userId, pageNum, pageSize);
            return R.success("获取成功", logs);
        } catch (Exception e) {
            return R.error("获取登录记录失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取当前用户的操作日志", description = "获取当前认证用户的操作日志")
    @GetMapping("/system-logs/my-logs")
    public R<IPage<SystemLog>> getMyOperationLogs(
            Authentication authentication,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        try {
            Long userId = extractUserIdFromAuthentication(authentication);
            if (userId == null) {
                return R.error("获取用户ID失败");
            }

            if (startTime == null) {
                startTime = LocalDateTime.now().minusMonths(1);
            }
            if (endTime == null) {
                endTime = LocalDateTime.now();
            }

            IPage<SystemLog> logs = systemLogService.getUserLogs(userId, startTime, endTime, pageNum, pageSize);
            return R.success("获取成功", logs);
        } catch (Exception e) {
            return R.error("获取操作日志失败: " + e.getMessage());
        }
    }

    /**
     * 从认证信息中提取用户ID
     */
    private Long extractUserIdFromAuthentication(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            Object principal = authentication.getPrincipal();
            if (principal instanceof String) {
                try {
                    return Long.parseLong((String) principal);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
        }
        return null;
    }
}
