package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.analysis.entity.SystemLog;
import com.legal.analysis.mapper.SystemLogMapper;
import com.legal.analysis.service.SystemLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 系统操作日志服务实现
 */
@Service
public class SystemLogServiceImpl extends ServiceImpl<SystemLogMapper, SystemLog> implements SystemLogService {

    private static final Logger logger = LoggerFactory.getLogger(SystemLogServiceImpl.class);

    @Override
    @Transactional
    public void logOperation(SystemLog systemLog) {
        try {
            if (systemLog.getCreateTime() == null) {
                systemLog.setCreateTime(LocalDateTime.now());
            }
            this.save(systemLog);
            logger.debug("操作日志已记录: 用户={}, 操作类型={}, 对象类型={}",
                    systemLog.getUserId(), systemLog.getActionType(), systemLog.getObjectType());
        } catch (Exception e) {
            logger.error("保存操作日志失败", e);
            // 不抛出异常，防止日志保存失败影响主业务流程
        }
    }

    @Override
    public IPage<SystemLog> getUserLogs(Long userId, LocalDateTime startTime, LocalDateTime endTime, int pageNum, int pageSize) {
        LambdaQueryWrapper<SystemLog> queryWrapper = Wrappers.lambdaQuery(SystemLog.class)
                .eq(SystemLog::getUserId, userId)
                .ge(SystemLog::getCreateTime, startTime)
                .le(SystemLog::getCreateTime, endTime)
                .orderByDesc(SystemLog::getCreateTime);

        return this.page(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public IPage<SystemLog> getLogsByActionType(String actionType, int pageNum, int pageSize) {
        LambdaQueryWrapper<SystemLog> queryWrapper = Wrappers.lambdaQuery(SystemLog.class)
                .eq(SystemLog::getActionType, actionType)
                .orderByDesc(SystemLog::getCreateTime);

        return this.page(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    public IPage<SystemLog> getFailedLogs(int pageNum, int pageSize) {
        LambdaQueryWrapper<SystemLog> queryWrapper = Wrappers.lambdaQuery(SystemLog.class)
                .eq(SystemLog::getResult, "FAIL")
                .orderByDesc(SystemLog::getCreateTime);

        return this.page(new Page<>(pageNum, pageSize), queryWrapper);
    }

    @Override
    @Transactional
    public int deleteOldLogs(LocalDateTime beforeDate) {
        LambdaQueryWrapper<SystemLog> queryWrapper = Wrappers.lambdaQuery(SystemLog.class)
                .lt(SystemLog::getCreateTime, beforeDate);

        boolean removed = this.remove(queryWrapper);
        return removed ? 1 : 0;
    }
}
