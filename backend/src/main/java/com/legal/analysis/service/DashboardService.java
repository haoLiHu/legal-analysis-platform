package com.legal.analysis.service;

import com.legal.analysis.vo.DashboardStatsVO;
import com.legal.analysis.vo.DocumentVO;

import java.util.List;

public interface DashboardService {

    /**
     * 获取仪表板统计数据
     */
    DashboardStatsVO getStats(Long userId);

    /**
     * 获取最近上传的文档
     */
    List<DocumentVO> getRecentDocuments(Long userId, int limit);
}
