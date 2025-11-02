package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.legal.analysis.entity.AnalysisTask;
import com.legal.analysis.entity.Document;
import com.legal.analysis.mapper.AnalysisTaskMapper;
import com.legal.analysis.mapper.DocumentMapper;
import com.legal.analysis.service.DashboardService;
import com.legal.analysis.vo.DashboardStatsVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;

/**
 * 仪表板服务实现
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Logger logger = LoggerFactory.getLogger(DashboardServiceImpl.class);

    @Autowired
    private DocumentMapper documentMapper;

    @Autowired
    private AnalysisTaskMapper analysisTaskMapper;

    @Override
    public DashboardStatsVO getDashboardStats() {
        try {
            // 获取总文档数
            long totalDocuments = documentMapper.selectCount(null);

            // 获取已分析的文档数（包含成功和失败）
            LambdaQueryWrapper<AnalysisTask> analysisWrapper = Wrappers.lambdaQuery(AnalysisTask.class)
                    .in(AnalysisTask::getStatus, 2, 3); // 状态2=成功，3=失败
            long analyzedCount = analysisTaskMapper.selectCount(analysisWrapper);

            // 获取分析中的文档数
            LambdaQueryWrapper<AnalysisTask> processingWrapper = Wrappers.lambdaQuery(AnalysisTask.class)
                    .in(AnalysisTask::getStatus, 0, 1); // 状态0=待处理，1=处理中
            long processingCount = analysisTaskMapper.selectCount(processingWrapper);

            // 获取本月上传的文档数
            YearMonth currentMonth = YearMonth.now();
            LocalDateTime monthStart = currentMonth.atDay(1).atStartOfDay();
            LocalDateTime monthEnd = currentMonth.atEndOfMonth().atTime(23, 59, 59);
            LambdaQueryWrapper<Document> monthlyWrapper = Wrappers.lambdaQuery(Document.class)
                    .ge(Document::getCreateTime, monthStart)
                    .le(Document::getCreateTime, monthEnd);
            long monthlyUploadCount = documentMapper.selectCount(monthlyWrapper);

            DashboardStatsVO stats = new DashboardStatsVO(
                    totalDocuments,
                    analyzedCount,
                    processingCount,
                    monthlyUploadCount
            );

            logger.info("仪表板统计数据已生成: 总文档数={}, 已分析={}, 分析中={}, 本月上传={}",
                    totalDocuments, analyzedCount, processingCount, monthlyUploadCount);

            return stats;
        } catch (Exception e) {
            logger.error("获取仪表板统计数据失败", e);
            // 返回默认的零值对象
            return new DashboardStatsVO(0L, 0L, 0L, 0L);
        }
    }

    @Override
    public DashboardStatsVO getDocumentStats() {
        return getDashboardStats();
    }

    @Override
    public DashboardStatsVO getAnalysisStats() {
        return getDashboardStats();
    }
}
