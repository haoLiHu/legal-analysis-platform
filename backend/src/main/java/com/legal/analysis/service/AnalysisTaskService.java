package com.legal.analysis.service;

import com.legal.analysis.entity.AnalysisTask;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 分析任务服务接口
 */
public interface AnalysisTaskService extends IService<AnalysisTask> {

    /**
     * 创建分析任务
     *
     * @param documentId 文档ID
     * @param analysisType 分析类型
     * @param prompt 分析提示词
     * @param userId 用户ID
     * @return 任务ID
     */
    Long createAnalysisTask(Long documentId, String analysisType, String prompt, Long userId);

    /**
     * 执行分析任务（异步）
     *
     * @param taskId 任务ID
     */
    void analyzeDocument(Long taskId);

    /**
     * 获取任务结果
     *
     * @param taskId 任务ID
     * @return 任务对象
     */
    AnalysisTask getTaskResult(Long taskId);

    /**
     * 获取用户的分析任务列表
     *
     * @param userId 用户ID
     * @return 任务列表
     */
    List<AnalysisTask> getUserTasks(Long userId);

    /**
     * 获取文档的分析任务列表
     *
     * @param documentId 文档ID
     * @return 任务列表
     */
    List<AnalysisTask> getDocumentTasks(Long documentId);

    /**
     * 取消任务
     *
     * @param taskId 任务ID
     */
    void cancelTask(Long taskId);
}
