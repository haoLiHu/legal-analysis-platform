package com.legal.analysis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.analysis.entity.LoginLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 登录日志数据访问层
 */
@Mapper
public interface LoginLogMapper extends BaseMapper<LoginLog> {

    /**
     * 查询特定用户的登录记录
     */
    @Select("SELECT * FROM login_log " +
            "WHERE user_id = #{userId} " +
            "ORDER BY login_time DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<LoginLog> selectByUserId(
            @Param("userId") Long userId,
            @Param("limit") int limit,
            @Param("offset") int offset);

    /**
     * 查询特定时间范围内的登录记录
     */
    @Select("SELECT * FROM login_log " +
            "WHERE login_time >= #{startTime} " +
            "AND login_time <= #{endTime} " +
            "ORDER BY login_time DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<LoginLog> selectByDateRange(
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            @Param("limit") int limit,
            @Param("offset") int offset);

    /**
     * 查询登录失败的记录
     */
    @Select("SELECT * FROM login_log " +
            "WHERE login_status = 'FAILED' " +
            "ORDER BY login_time DESC " +
            "LIMIT #{limit} OFFSET #{offset}")
    List<LoginLog> selectFailedLogins(
            @Param("limit") int limit,
            @Param("offset") int offset);

    /**
     * 查询特定用户最后的登录记录
     */
    @Select("SELECT * FROM login_log " +
            "WHERE user_id = #{userId} " +
            "ORDER BY login_time DESC " +
            "LIMIT 1")
    LoginLog selectLastLoginByUserId(@Param("userId") Long userId);
}
