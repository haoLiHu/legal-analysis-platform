package com.legal.analysis.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.legal.analysis.entity.AnalysisTask;
import com.legal.analysis.service.ReportExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Base64;
import java.util.Date;

/**
 * 报告导出服务实现类
 * 生成HTML和JSON格式的报告，PDF在前端通过html2pdf生成
 */
@Service
public class ReportExportServiceImpl implements ReportExportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportExportServiceImpl.class);

    @Override
    public byte[] generatePDFReport(AnalysisTask analysisTask) throws IOException {
        // PDF生成在前端处理，这里返回HTML内容的Base64编码
        // 前端会使用html2pdf库将HTML转换为PDF
        logger.info("生成可导出的HTML内容，任务ID: {}", analysisTask.getId());
        String htmlContent = generateHTMLReport(analysisTask);
        return htmlContent.getBytes("UTF-8");
    }

    @Override
    public String generateHTMLReport(AnalysisTask analysisTask) {
        StringBuilder html = new StringBuilder();
        html.append("<html><head><meta charset='UTF-8'><title>法律文档分析报告</title>");
        html.append("<style>");
        html.append("body { font-family: Arial, sans-serif; margin: 20px; }");
        html.append("h1 { text-align: center; color: #333; }");
        html.append("h2 { color: #555; border-bottom: 2px solid #007bff; padding-bottom: 5px; }");
        html.append("table { width: 100%; border-collapse: collapse; margin: 10px 0; }");
        html.append("td { padding: 8px; border: 1px solid #ddd; }");
        html.append("th { background-color: #007bff; color: white; padding: 8px; }");
        html.append(".footer { text-align: center; margin-top: 30px; font-size: 12px; color: #999; }");
        html.append("</style></head><body>");

        html.append("<h1>法律文档分析报告</h1>");

        // 基本信息
        html.append("<h2>基本信息</h2>");
        html.append("<table>");
        html.append("<tr><td>文档标题</td><td>").append(analysisTask.getDocumentTitle() != null ? analysisTask.getDocumentTitle() : "-").append("</td></tr>");
        html.append("<tr><td>分析类型</td><td>").append(getAnalysisTypeName(analysisTask.getAnalysisType())).append("</td></tr>");
        html.append("<tr><td>生成时间</td><td>").append(formatDateTime(new Date())).append("</td></tr>");
        html.append("<tr><td>处理耗时</td><td>").append(analysisTask.getDurationMs() != null ? analysisTask.getDurationMs() + "ms" : "-").append("</td></tr>");
        html.append("</table>");

        // 用户需求
        if (analysisTask.getPrompt() != null && !analysisTask.getPrompt().isEmpty()) {
            html.append("<h2>用户需求</h2>");
            html.append("<p>").append(analysisTask.getPrompt()).append("</p>");
        }

        // 分析结果
        if (analysisTask.getResult() != null && !analysisTask.getResult().isEmpty()) {
            html.append("<h2>分析结果</h2>");
            html.append("<p>").append(analysisTask.getResult().replace("\n", "<br>")).append("</p>");
        }

        // 错误信息
        if (analysisTask.getStatus() == 3 && analysisTask.getErrorMessage() != null) {
            html.append("<h2>错误信息</h2>");
            html.append("<p style='color: red;'>").append(analysisTask.getErrorMessage()).append("</p>");
        }

        html.append("<div class='footer'>");
        html.append("<p>本报告由AI法律分析系统自动生成，仅供参考。</p>");
        html.append("</div>");
        html.append("</body></html>");

        return html.toString();
    }

    @Override
    public String generateJSONReport(AnalysisTask analysisTask) {
        JSONObject report = new JSONObject();
        report.put("documentTitle", analysisTask.getDocumentTitle());
        report.put("analysisType", analysisTask.getAnalysisType());
        report.put("analysisTypeName", getAnalysisTypeName(analysisTask.getAnalysisType()));
        report.put("status", analysisTask.getStatus());
        report.put("statusName", analysisTask.getStatusName());
        report.put("createdAt", formatDateTime(analysisTask.getCreateTime()));
        report.put("startTime", analysisTask.getStartTime() != null ? formatDateTime(analysisTask.getStartTime()) : null);
        report.put("endTime", analysisTask.getEndTime() != null ? formatDateTime(analysisTask.getEndTime()) : null);
        report.put("durationMs", analysisTask.getDurationMs());
        report.put("prompt", analysisTask.getPrompt());

        // 尝试解析结果为JSON，否则作为纯文本
        if (analysisTask.getResult() != null && !analysisTask.getResult().isEmpty()) {
            try {
                report.put("result", JSON.parseObject(analysisTask.getResult()));
            } catch (Exception e) {
                report.put("result", analysisTask.getResult());
            }
        }

        if (analysisTask.getErrorMessage() != null) {
            report.put("errorMessage", analysisTask.getErrorMessage());
        }

        return report.toJSONString();
    }

    /**
     * 获取分析类型名称
     */
    private String getAnalysisTypeName(String type) {
        if (type == null) return "未知";
        return switch (type) {
            case "legal_review" -> "法律评审";
            case "risk_assessment" -> "风险评估";
            case "improvement_suggestions" -> "改进建议";
            default -> type;
        };
    }

    /**
     * 格式化日期时间
     */
    private String formatDateTime(Object dateObj) {
        if (dateObj == null) return "-";
        if (dateObj instanceof Date) {
            return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format((Date) dateObj);
        } else if (dateObj instanceof java.time.LocalDateTime) {
            return dateObj.toString().substring(0, 19);
        }
        return dateObj.toString();
    }
}
