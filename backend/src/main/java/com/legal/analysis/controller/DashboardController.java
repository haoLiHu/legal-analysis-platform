package com.legal.analysis.controller;

import com.legal.analysis.service.DashboardService;
import com.legal.analysis.utils.JwtUtils;
import com.legal.analysis.utils.R;
import com.legal.analysis.vo.DashboardStatsVO;
import com.legal.analysis.vo.DocumentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "仪表板接口", description = "仪表板统计数据相关接口")
@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private JwtUtils jwtUtils;

    @Operation(summary = "获取仪表板统计数据", description = "获取当前用户的文档统计信息")
    @GetMapping("/stats")
    public R<DashboardStatsVO> getStats(HttpServletRequest request) {
        Long userId = getUserIdFromRequest(request);
        DashboardStatsVO stats = dashboardService.getStats(userId);
        return R.success("获取统计数据成功", stats);
    }

    @Operation(summary = "获取仪表板完整数据", description = "获取统计数据和最近文档列表")
    @GetMapping("/data")
    public R<Map<String, Object>> getDashboardData(
            HttpServletRequest request,
            @RequestParam(defaultValue = "5") int recentLimit) {

        Long userId = getUserIdFromRequest(request);

        // 获取统计数据
        DashboardStatsVO stats = dashboardService.getStats(userId);

        // 获取最近文档
        List<DocumentVO> recentDocuments = dashboardService.getRecentDocuments(userId, recentLimit);

        Map<String, Object> data = new HashMap<>();
        data.put("stats", stats);
        data.put("recentDocuments", recentDocuments);

        return R.success("获取仪表板数据成功", data);
    }

    private Long getUserIdFromRequest(HttpServletRequest request) {
        String token = getTokenFromRequest(request);
        if (token != null && jwtUtils.validateToken(token)) {
            return jwtUtils.getUserIdFromToken(token);
        }
        return 1L; // 默认用户ID
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
