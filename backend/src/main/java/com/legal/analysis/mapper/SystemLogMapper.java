package com.legal.analysis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.analysis.entity.SystemLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 系统日志数据访问层
 */
@Mapper
public interface SystemLogMapper extends BaseMapper<SystemLog> {

    /**
     * 查询特定用户在时间范围内的日志
     */
    @Select("SELECT * FROM system_log " +
            "WHERE user_id = #{userId} " +
            "AND create_time >= #{startTime} " +
            "AND create_time <= #{endTime} " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<SystemLog> selectByUserIdAndDateRange(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("limit") int limit,
            @Param("offset") int offset);

    /**
     * 查询特定操作类型的日志
     */
    @Select("SELECT * FROM system_log " +
            "WHERE action_type = #{actionType} " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<SystemLog> selectByActionType(
            @Param("actionType") String actionType,
            @Param("limit") int limit,
            @Param("offset") int offset);

    /**
     * 查询失败的操作日志
     */
    @Select("SELECT * FROM system_log " +
            "WHERE result = 'FAIL' " +
            "ORDER BY create_time DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<SystemLog> selectFailedLogs(
            @Param("limit") int limit,
            @Param("offset") int offset);
}
