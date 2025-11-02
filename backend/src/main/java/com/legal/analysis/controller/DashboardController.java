package com.legal.analysis.controller;

import com.legal.analysis.service.DashboardService;
import com.legal.analysis.utils.R;
import com.legal.analysis.vo.DashboardStatsVO;
import com.legal.analysis.vo.DashboardDataVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 仪表板API
 * 提供系统统计信息和概览数据
 */
@Tag(name = "仪表板接口", description = "系统统计和概览数据")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Operation(summary = "获取仪表板统计数据", description = "获取系统的各类统计信息，包括文档数、分析状态等")
    @GetMapping("/stats")
    public R<DashboardStatsVO> getDashboardStats() {
        try {
            DashboardStatsVO stats = dashboardService.getDashboardStats();
            return R.success("获取仪表板统计数据成功", stats);
        } catch (Exception e) {
            return R.error("获取仪表板统计数据失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取文档统计", description = "获取文档相关的统计数据")
    @GetMapping("/document-stats")
    public R<DashboardStatsVO> getDocumentStats() {
        try {
            DashboardStatsVO stats = dashboardService.getDocumentStats();
            return R.success("获取文档统计成功", stats);
        } catch (Exception e) {
            return R.error("获取文档统计失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取分析统计", description = "获取分析任务相关的统计数据")
    @GetMapping("/analysis-stats")
    public R<DashboardStatsVO> getAnalysisStats() {
        try {
            DashboardStatsVO stats = dashboardService.getAnalysisStats();
            return R.success("获取分析统计成功", stats);
        } catch (Exception e) {
            return R.error("获取分析统计失败: " + e.getMessage());
        }
    }

    @Operation(summary = "获取仪表板完整数据", description = "获取统计数据和最近上传的文档列表")
    @GetMapping("/data")
    public R<DashboardDataVO> getDashboardData(@RequestParam(defaultValue = "5") int recentLimit) {
        try {
            DashboardDataVO data = dashboardService.getDashboardData(recentLimit);
            return R.success("获取仪表板完整数据成功", data);
        } catch (Exception e) {
            return R.error("获取仪表板完整数据失败: " + e.getMessage());
        }
    }
}
