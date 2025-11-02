package com.legal.analysis.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 分析任务实体类
 * 用于记录AI分析任务的状态和相关信息
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName("analysis_task")
public class AnalysisTask extends BaseEntity {

    /**
     * 文档ID
     */
    @TableField("document_id")
    private Long documentId;

    /**
     * 文档标题
     */
    @TableField("document_title")
    private String documentTitle;

    /**
     * 任务状态：0-待处理 1-处理中 2-已完成 3-处理失败
     */
    @TableField("status")
    private Integer status;

    /**
     * 分析类型：legal_review-法律评审、risk_assessment-风险评估、improvement_suggestions-改进建议等
     */
    @TableField("analysis_type")
    private String analysisType;

    /**
     * 用户提供的分析提示词/要求
     */
    @TableField("prompt")
    private String prompt;

    /**
     * AI分析结果（JSON格式）
     */
    @TableField("result")
    private String result;

    /**
     * 错误信息
     */
    @TableField("error_message")
    private String errorMessage;

    /**
     * 处理开始时间
     */
    @TableField("start_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    /**
     * 处理结束时间
     */
    @TableField("end_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    /**
     * 处理耗时（毫秒）
     */
    @TableField("duration_ms")
    private Long durationMs;

    /**
     * 使用的模型名称
     */
    @TableField("model_name")
    private String modelName;

    /**
     * token使用数
     */
    @TableField("token_count")
    private Integer tokenCount;

    /**
     * 创建人ID
     */
    @TableField("created_by")
    private Long createdBy;

    /**
     * 逻辑删除标记
     */
    @TableLogic
    @TableField("deleted")
    private Integer deleted;

    /**
     * 获取任务状态名称
     */
    public String getStatusName() {
        return switch (this.status) {
            case 0 -> "待处理";
            case 1 -> "处理中";
            case 2 -> "已完成";
            case 3 -> "处理失败";
            default -> "未知";
        };
    }
}
