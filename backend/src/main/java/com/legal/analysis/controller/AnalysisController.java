package com.legal.analysis.controller;

import com.legal.analysis.entity.AnalysisTask;
import com.legal.analysis.service.AnalysisTaskService;
import com.legal.analysis.service.ReportExportService;
import com.legal.analysis.utils.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分析任务管理API
 * 处理AI驱动的法律文档分析请求
 */
@Tag(name = "分析任务接口", description = "法律文档AI分析")
@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    @Autowired
    private AnalysisTaskService analysisTaskService;

    @Autowired
    private ReportExportService reportExportService;

    @Operation(summary = "创建分析任务", description = "创建一个新的文档分析任务")
    @PostMapping("/create")
    public R<Long> createTask(
            @RequestParam Long documentId,
            @RequestParam String analysisType,
            @RequestParam(required = false) String prompt,
            Authentication authentication) {

        // 从认证信息获取用户ID
        Long userId = extractUserIdFromAuthentication(authentication);

        try {
            Long taskId = analysisTaskService.createAnalysisTask(
                documentId, analysisType, prompt, userId);

            // 异步执行分析
            analysisTaskService.analyzeDocument(taskId);

            return R.success("分析任务已创建，任务ID: " + taskId, taskId);
        } catch (Exception e) {
            return R.error("创建任务失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取任务状态", description = "获取指定任务的状态和结果")
    @GetMapping("/task/{taskId}")
    public R<AnalysisTask> getTask(@PathVariable Long taskId) {
        try {
            AnalysisTask task = analysisTaskService.getTaskResult(taskId);
            return R.success("获取成功", task);
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }

    @Operation(summary = "获取用户的分析任务列表", description = "获取当前用户的所有分析任务")
    @GetMapping("/my-tasks")
    public R<List<AnalysisTask>> getUserTasks(Authentication authentication) {
        Long userId = extractUserIdFromAuthentication(authentication);

        try {
            List<AnalysisTask> tasks = analysisTaskService.getUserTasks(userId);
            return R.success("获取成功", tasks);
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }

    @Operation(summary = "获取文档的分析任务", description = "获取指定文档的所有分析任务")
    @GetMapping("/document/{documentId}")
    public R<List<AnalysisTask>> getDocumentTasks(@PathVariable Long documentId) {
        try {
            List<AnalysisTask> tasks = analysisTaskService.getDocumentTasks(documentId);
            return R.success("获取成功", tasks);
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }

    @Operation(summary = "取消任务", description = "取消一个未开始的分析任务")
    @PostMapping("/cancel/{taskId}")
    public R<String> cancelTask(@PathVariable Long taskId) {
        try {
            analysisTaskService.cancelTask(taskId);
            return R.success("任务已取消");
        } catch (Exception e) {
            return R.error(e.getMessage());
        }
    }

    @Operation(summary = "导出PDF报告", description = "将分析结果导出为PDF报告")
    @GetMapping("/export/pdf/{taskId}")
    public ResponseEntity<byte[]> exportPDF(@PathVariable Long taskId) {
        try {
            AnalysisTask task = analysisTaskService.getTaskResult(taskId);
            byte[] pdfContent = reportExportService.generatePDFReport(task);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment",
                    "analysis_report_" + taskId + ".pdf");
            headers.setContentLength(pdfContent.length);

            return ResponseEntity.ok().headers(headers).body(pdfContent);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @Operation(summary = "导出HTML报告", description = "将分析结果导出为HTML报告")
    @GetMapping("/export/html/{taskId}")
    public ResponseEntity<String> exportHTML(@PathVariable Long taskId) {
        try {
            AnalysisTask task = analysisTaskService.getTaskResult(taskId);
            String htmlContent = reportExportService.generateHTMLReport(task);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.TEXT_HTML);
            headers.setContentDispositionFormData("attachment",
                    "analysis_report_" + taskId + ".html");

            return ResponseEntity.ok().headers(headers).body(htmlContent);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    @Operation(summary = "导出JSON报告", description = "将分析结果导出为JSON格式")
    @GetMapping("/export/json/{taskId}")
    public R<String> exportJSON(@PathVariable Long taskId) {
        try {
            AnalysisTask task = analysisTaskService.getTaskResult(taskId);
            String jsonContent = reportExportService.generateJSONReport(task);
            return R.success("导出成功", jsonContent);
        } catch (Exception e) {
            return R.error("导出失败: " + e.getMessage());
        }
    }

    /**
     * 从认证信息中提取用户ID
     */
    private Long extractUserIdFromAuthentication(Authentication authentication) {
        // 这里假设在JWT token中包含了用户ID
        // 实际实现需要根据具体的认证方案调整
        Object principal = authentication != null ? authentication.getPrincipal() : null;

        if (principal instanceof String) {
            // 如果需要从token中提取用户ID，这里需要调用相关的解析方法
            // 这是一个简化的实现，实际应该从SecurityContext或token中获取
            try {
                return Long.parseLong((String) principal);
            } catch (NumberFormatException e) {
                return 1L; // 默认用户ID
            }
        }
        return 1L; // 默认用户ID
    }
}
