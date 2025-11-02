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
 * 系统操作日志实体
 * 记录系统中的所有重要操作，用于审计和追踪
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@TableName("system_log")
public class SystemLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 操作用户名
     */
    @TableField("username")
    private String username;

    /**
     * 操作类型（如：CREATE、UPDATE、DELETE、QUERY、EXPORT等）
     */
    @TableField("action_type")
    private String actionType;

    /**
     * 操作对象（如：document、analysis_task、knowledge等）
     */
    @TableField("object_type")
    private String objectType;

    /**
     * 操作对象ID
     */
    @TableField("object_id")
    private Long objectId;

    /**
     * 操作详情/描述
     */
    @TableField("detail")
    private String detail;

    /**
     * 请求方法（如：GET、POST、PUT、DELETE）
     */
    @TableField("http_method")
    private String httpMethod;

    /**
     * 请求路径
     */
    @TableField("request_path")
    private String requestPath;

    /**
     * 操作结果（成功/失败）
     */
    @TableField("result")
    private String result;

    /**
     * 错误信息（如果操作失败）
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 客户端IP地址
     */
    @TableField("ip_address")
    private String ipAddress;

    /**
     * 用户代理信息
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 操作耗时（毫秒）
     */
    @TableField("duration_ms")
    private Long durationMs;

    /**
     * 创建时间
     */
    @TableField("create_time")
    private LocalDateTime createTime;
}
