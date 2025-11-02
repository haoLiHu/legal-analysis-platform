package com.legal.analysis.service;

import com.legal.analysis.dto.DocumentQueryDTO;
import com.legal.analysis.entity.Document;
import com.legal.analysis.vo.DocumentVO;
import com.legal.analysis.vo.PageResult;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DocumentService {

    /**
     * 上传文档
     */
    DocumentVO uploadDocument(MultipartFile file, String description, Long userId, String username);

    /**
     * 根据ID获取文档
     */
    Document getById(Long id);

    /**
     * 分页查询文档列表（支持搜索、过滤）
     */
    PageResult<DocumentVO> getDocumentList(DocumentQueryDTO queryDTO);

    /**
     * 获取用户的文档列表
     */
    List<DocumentVO> getUserDocuments(Long userId);

    /**
     * 获取所有文档列表
     */
    List<DocumentVO> getAllDocuments();

    /**
     * 删除文档
     */
    boolean deleteDocument(Long id, Long userId);

    /**
     * 更新文档
     */
    boolean updateById(Document document);
}
