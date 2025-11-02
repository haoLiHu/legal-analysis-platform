package com.legal.analysis.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.legal.analysis.entity.SystemLog;

import java.time.LocalDateTime;

/**
 * 系统操作日志服务接口
 */
public interface SystemLogService extends IService<SystemLog> {

    /**
     * 记录系统操作日志
     */
    void logOperation(SystemLog systemLog);

    /**
     * 分页查询用户在特定时间范围内的日志
     */
    IPage<SystemLog> getUserLogs(Long userId, LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize);

    /**
     * 分页查询特定操作类型的日志
     */
    IPage<SystemLog> getLogsByActionType(String actionType, int pageNum, int pageSize);

    /**
     * 分页查询失败的操作日志
     */
    IPage<SystemLog> getFailedLogs(int pageNum, int pageSize);

    /**
     * 删除指定日期之前的日志（数据归档）
     */
    int deleteOldLogs(LocalDateTime beforeDate);
}
