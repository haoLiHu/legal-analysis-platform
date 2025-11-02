package com.legal.analysis.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

/**
 * 仪表板完整数据VO（包含统计和最近文档）
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "仪表板完整数据")
public class DashboardDataVO {

    @Schema(description = "统计数据")
    private DashboardStatsVO stats;

    @Schema(description = "最近上传的文档列表")
    private List<RecentDocumentVO> recentDocuments;

    /**
     * 最近文档信息
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RecentDocumentVO {
        @Schema(description = "文档ID")
        private Long id;

        @Schema(description = "文档名称")
        private String originalName;

        @Schema(description = "文档类型")
        private String fileType;

        @Schema(description = "上传时间")
        private java.time.LocalDateTime createTime;

        @Schema(description = "文档状态")
        private Integer status;
    }
}
