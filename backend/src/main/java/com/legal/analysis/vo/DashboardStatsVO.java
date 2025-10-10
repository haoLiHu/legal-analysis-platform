package com.legal.analysis.vo;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "仪表板统计数据")
public class DashboardStatsVO {

    @Schema(description = "总文档数")
    private Long totalDocuments;

    @Schema(description = "已分析文档数")
    private Long analyzedDocuments;

    @Schema(description = "分析中文档数")
    private Long analyzingDocuments;

    @Schema(description = "本月上传文档数")
    private Long monthlyUploads;

    public DashboardStatsVO() {}

    public DashboardStatsVO(Long totalDocuments, Long analyzedDocuments, Long analyzingDocuments, Long monthlyUploads) {
        this.totalDocuments = totalDocuments;
        this.analyzedDocuments = analyzedDocuments;
        this.analyzingDocuments = analyzingDocuments;
        this.monthlyUploads = monthlyUploads;
    }

    public Long getTotalDocuments() {
        return totalDocuments;
    }

    public void setTotalDocuments(Long totalDocuments) {
        this.totalDocuments = totalDocuments;
    }

    public Long getAnalyzedDocuments() {
        return analyzedDocuments;
    }

    public void setAnalyzedDocuments(Long analyzedDocuments) {
        this.analyzedDocuments = analyzedDocuments;
    }

    public Long getAnalyzingDocuments() {
        return analyzingDocuments;
    }

    public void setAnalyzingDocuments(Long analyzingDocuments) {
        this.analyzingDocuments = analyzingDocuments;
    }

    public Long getMonthlyUploads() {
        return monthlyUploads;
    }

    public void setMonthlyUploads(Long monthlyUploads) {
        this.monthlyUploads = monthlyUploads;
    }
}
