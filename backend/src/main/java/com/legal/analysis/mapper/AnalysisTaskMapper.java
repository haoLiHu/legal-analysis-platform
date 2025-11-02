package com.legal.analysis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.analysis.entity.AnalysisTask;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分析任务映射器
 */
@Mapper
public interface AnalysisTaskMapper extends BaseMapper<AnalysisTask> {
    // 继承BaseMapper即可获得标准CRUD操作
}
