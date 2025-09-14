package com.legal.analysis.controller;

import com.legal.analysis.utils.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "测试接口", description = "用于测试系统是否正常运行的接口")
@RestController
@RequestMapping("/api/public")
public class TestController {

    @Operation(summary = "健康检查", description = "检查系统是否正常运行")
    @GetMapping("/health")
    public R<String> health() {
        return R.success("系统运行正常");
    }

    @Operation(summary = "版本信息", description = "获取系统版本信息")
    @GetMapping("/version")
    public R<String> version() {
        return R.success("法律文件分析平台 v1.0.0");
    }
}