package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.legal.analysis.dto.DocumentQueryDTO;
import com.legal.analysis.entity.Document;
import com.legal.analysis.exception.BusinessException;
import com.legal.analysis.mapper.DocumentMapper;
import com.legal.analysis.service.DocumentService;
import com.legal.analysis.service.FileParseService;
import com.legal.analysis.vo.DocumentVO;
import com.legal.analysis.vo.PageResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DocumentServiceImpl implements DocumentService {

    private static final Logger logger = LoggerFactory.getLogger(DocumentServiceImpl.class);

    @Autowired
    private DocumentMapper documentMapper;

    @Autowired
    private FileParseService fileParseService;

    @Value("${file.upload.path}")
    private String uploadPath;

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(
            ".pdf", ".doc", ".docx", ".jpg", ".jpeg", ".png", ".gif"
    );

    private static final long MAX_FILE_SIZE = 100 * 1024 * 1024; // 100MB

    @Override
    @Transactional
    public DocumentVO uploadDocument(MultipartFile file, String description, Long userId, String username) {
        // 验证文件
        validateFile(file);
        
        // 生成文件名和路径
        String originalFileName = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFileName);
        String fileName = generateFileName(originalFileName);
        String relativePath = generateFilePath(fileName);
        String absolutePath = uploadPath + File.separator + relativePath;
        
        // 创建目录
        createDirectories(absolutePath);
        
        // 保存文件
        try {
            Path filePath = Paths.get(absolutePath);
            Files.copy(file.getInputStream(), filePath);
        } catch (IOException e) {
            throw new BusinessException("文件保存失败: " + e.getMessage());
        }
        
        // 保存文档信息到数据库
        Document document = new Document();
        document.setOriginalName(originalFileName);
        document.setFilePath(relativePath);
        document.setFileSize(file.getSize());
        document.setFileType(file.getContentType());
        document.setFileExtension(fileExtension);
        document.setUploadUserId(userId);
        document.setUploadUsername(username);
        document.setStatus(1); // 上传完成
        document.setDescription(description);
        
        int result = documentMapper.insert(document);
        if (result <= 0) {
            throw new BusinessException("文档信息保存失败");
        }

        // 异步触发文档解析
        try {
            logger.info("触发文档解析，文档ID: {}, 文件名: {}", document.getId(), originalFileName);
            fileParseService.parseDocumentAsync(document.getId());
        } catch (Exception e) {
            logger.error("触发文档解析失败，文档ID: {}", document.getId(), e);
            // 解析失败不影响文档上传，只记录日志
        }

        return convertToVO(document);
    }

    @Override
    public PageResult<DocumentVO> getDocumentList(DocumentQueryDTO queryDTO) {
        // 创建分页对象
        Page<Document> page = new Page<>(queryDTO.getPage(), queryDTO.getSize());
        
        // 构建查询条件
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索（文档名称）
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.like(Document::getOriginalName, queryDTO.getKeyword());
        }
        
        // 状态过滤
        if (queryDTO.getStatus() != null) {
            wrapper.eq(Document::getStatus, queryDTO.getStatus());
        }
        
        // 用户ID过滤
        if (queryDTO.getUserId() != null) {
            wrapper.eq(Document::getUploadUserId, queryDTO.getUserId());
        }
        
        // 日期范围过滤
        if (StringUtils.hasText(queryDTO.getStartDate())) {
            LocalDate startDate = LocalDate.parse(queryDTO.getStartDate());
            wrapper.ge(Document::getCreateTime, startDate.atStartOfDay());
        }
        if (StringUtils.hasText(queryDTO.getEndDate())) {
            LocalDate endDate = LocalDate.parse(queryDTO.getEndDate());
            wrapper.le(Document::getCreateTime, endDate.plusDays(1).atStartOfDay());
        }
        
        // 按创建时间倒序排列
        wrapper.orderByDesc(Document::getCreateTime);
        
        // 执行分页查询
        IPage<Document> result = documentMapper.selectPage(page, wrapper);
        
        // 转换为VO对象
        List<DocumentVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        
        return new PageResult<>(
                (int) result.getCurrent(),
                (int) result.getSize(),
                result.getTotal(),
                voList
        );
    }

    @Override
    public Document getById(Long id) {
        return documentMapper.selectById(id);
    }

    @Override
    public List<DocumentVO> getUserDocuments(Long userId) {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Document::getUploadUserId, userId)
               .orderByDesc(Document::getCreateTime);
        
        List<Document> documents = documentMapper.selectList(wrapper);
        return documents.stream()
                       .map(this::convertToVO)
                       .collect(Collectors.toList());
    }

    @Override
    public List<DocumentVO> getAllDocuments() {
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Document::getCreateTime);
        
        List<Document> documents = documentMapper.selectList(wrapper);
        return documents.stream()
                       .map(this::convertToVO)
                       .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public boolean deleteDocument(Long id, Long userId) {
        Document document = documentMapper.selectById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }
        
        // 检查权限：只有上传者可以删除
        if (document.getUploadUserId() == null || !document.getUploadUserId().equals(userId)) {
            throw new BusinessException("无权限删除此文档");
        }
        
        // 删除物理文件
        try {
            String absolutePath = uploadPath + File.separator + document.getFilePath();
            Path filePath = Paths.get(absolutePath);
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            // 记录日志，但不影响数据库删除
            System.err.println("删除物理文件失败: " + e.getMessage());
        }
        
        // 删除数据库记录
        return documentMapper.deleteById(id) > 0;
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new BusinessException("文件大小不能超过100MB");
        }
        
        String originalFileName = file.getOriginalFilename();
        if (!StringUtils.hasText(originalFileName)) {
            throw new BusinessException("文件名不能为空");
        }
        
        String extension = getFileExtension(originalFileName).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException("不支持的文件类型，仅支持: " + String.join(", ", ALLOWED_EXTENSIONS));
        }
    }

    private String getFileExtension(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            return "";
        }
        int lastDotIndex = fileName.lastIndexOf('.');
        return lastDotIndex >= 0 ? fileName.substring(lastDotIndex) : "";
    }

    private String generateFileName(String originalFileName) {
        String extension = getFileExtension(originalFileName);
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return uuid + extension;
    }

    private String generateFilePath(String fileName) {
        // 按日期分目录存储：2024/09/12/filename.ext
        String dateFolder = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        return dateFolder + File.separator + fileName;
    }

    private void createDirectories(String filePath) {
        try {
            Path path = Paths.get(filePath);
            Files.createDirectories(path.getParent());
        } catch (IOException e) {
            throw new BusinessException("创建目录失败: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public boolean updateById(Document document) {
        try {
            int result = documentMapper.updateById(document);
            return result > 0;
        } catch (Exception e) {
            logger.error("更新文档失败: {}", e.getMessage(), e);
            throw new BusinessException("更新文档失败: " + e.getMessage());
        }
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