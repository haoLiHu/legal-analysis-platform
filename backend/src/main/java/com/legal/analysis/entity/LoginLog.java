package com.legal.analysis.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 用户登录日志实体
 * 记录用户的登录情况，用于安全审计
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("login_log")
public class LoginLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 用户名
     */
    @TableField("username")
    private String username;

    /**
     * 登录状态（成功/失败）
     */
    @TableField("login_status")
    private String loginStatus;

    /**
     * 登录失败原因（如果失败）
     */
    @TableField("fail_reason")
    private String failReason;

    /**
     * 登录IP地址
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 用户代理信息（浏览器/客户端标识）
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 设备信息
     */
    @TableField("device")
    private String device;

    /**
     * 登录时间
     */
    @TableField("login_time")
    private LocalDateTime loginTime;

    /**
     * 登出时间（可选）
     */
    @TableField("logout_time")
    private LocalDateTime logoutTime;

    /**
     * 会话持续时间（秒）
     */
    @TableField("session_duration_seconds")
    private Long sessionDurationSeconds;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
