package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.analysis.entity.Document;
import com.legal.analysis.mapper.DocumentMapper;
import com.legal.analysis.service.DashboardService;
import com.legal.analysis.vo.DashboardStatsVO;
import com.legal.analysis.vo.DocumentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private DocumentMapper documentMapper;

    @Override
    public DashboardStatsVO getStats(Long userId) {
        // 构建查询条件：查询当前用户的文档（包括upload_user_id为null的文档）
        LambdaQueryWrapper<Document> baseWrapper = new LambdaQueryWrapper<>();
        baseWrapper.and(w -> w.eq(Document::getUploadUserId, userId)
                             .or()
                             .isNull(Document::getUploadUserId));

        // 总文档数
        Long totalDocuments = documentMapper.selectCount(baseWrapper);

        // 已分析文档数（status=3表示分析完成）
        LambdaQueryWrapper<Document> analyzedWrapper = new LambdaQueryWrapper<>();
        analyzedWrapper.and(w -> w.eq(Document::getUploadUserId, userId)
                                 .or()
                                 .isNull(Document::getUploadUserId))
                      .eq(Document::getStatus, 3);
        Long analyzedDocuments = documentMapper.selectCount(analyzedWrapper);

        // 分析中文档数（status=2表示分析中）
        LambdaQueryWrapper<Document> analyzingWrapper = new LambdaQueryWrapper<>();
        analyzingWrapper.and(w -> w.eq(Document::getUploadUserId, userId)
                                  .or()
                                  .isNull(Document::getUploadUserId))
                       .eq(Document::getStatus, 2);
        Long analyzingDocuments = documentMapper.selectCount(analyzingWrapper);

        // 本月上传文档数
        LocalDate firstDayOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDateTime monthStart = firstDayOfMonth.atStartOfDay();

        LambdaQueryWrapper<Document> monthlyWrapper = new LambdaQueryWrapper<>();
        monthlyWrapper.and(w -> w.eq(Document::getUploadUserId, userId)
                                .or()
                                .isNull(Document::getUploadUserId))
                     .ge(Document::getCreateTime, monthStart);
        Long monthlyUploads = documentMapper.selectCount(monthlyWrapper);

        return new DashboardStatsVO(
            totalDocuments,
            analyzedDocuments,
            analyzingDocuments,
            monthlyUploads
        );
    }

    @Override
    public List<DocumentVO> getRecentDocuments(Long userId, int limit) {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> w.eq(Document::getUploadUserId, userId)
                         .or()
                         .isNull(Document::getUploadUserId))
               .orderByDesc(Document::getCreateTime)
               .last("LIMIT " + limit);

        List<Document> documents = documentMapper.selectList(wrapper);
        return documents.stream()
                       .map(this::convertToVO)
                       .collect(Collectors.toList());
    }

    private DocumentVO convertToVO(Document document) {
        return new DocumentVO(
            document.getId(),
            document.getOriginalName(),
            document.getFileSize(),
            document.getFileType(),
            document.getFileExtension(),
            document.getUploadUsername(),
            document.getStatus(),
            document.getDescription(),
            document.getCreateTime()
        );
    }
}
