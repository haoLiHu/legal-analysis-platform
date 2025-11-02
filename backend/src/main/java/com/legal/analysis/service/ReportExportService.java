package com.legal.analysis.service;

import com.legal.analysis.entity.AnalysisTask;

import java.io.IOException;

/**
 * 报告导出服务接口
 */
public interface ReportExportService {

    /**
     * 生成PDF报告
     *
     * @param analysisTask 分析任务
     * @return PDF文件字节数组
     */
    byte[] generatePDFReport(AnalysisTask analysisTask) throws IOException;

    /**
     * 生成HTML报告
     *
     * @param analysisTask 分析任务
     * @return HTML内容
     */
    String generateHTMLReport(AnalysisTask analysisTask);

    /**
     * 生成JSON报告
     *
     * @param analysisTask 分析任务
     * @return JSON字符串
     */
    String generateJSONReport(AnalysisTask analysisTask);
}
