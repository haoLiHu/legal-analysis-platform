package com.legal.analysis.service;

import com.legal.analysis.vo.DashboardStatsVO;
import com.legal.analysis.vo.DashboardDataVO;

/**
 * 仪表板服务接口
 * 提供系统统计信息
 */
public interface DashboardService {

    /**
     * 获取仪表板统计数据
     */
    DashboardStatsVO getDashboardStats();

    /**
     * 获取文档统计数据
     */
    DashboardStatsVO getDocumentStats();

    /**
     * 获取分析统计数据
     */
    DashboardStatsVO getAnalysisStats();

    /**
     * 获取仪表板完整数据（包含统计和最近文档）
     * @param recentLimit 最近文档数量限制
     * @return 仪表板完整数据
     */
    DashboardDataVO getDashboardData(int recentLimit);
}
