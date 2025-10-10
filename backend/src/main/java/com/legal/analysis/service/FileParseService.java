package com.legal.analysis.service;

import com.legal.analysis.entity.Document;
import com.legal.analysis.entity.FileParseResult;
import com.legal.analysis.exception.BusinessException;
import com.legal.analysis.mapper.DocumentMapper;
import com.legal.analysis.mapper.FileParseResultMapper;
import com.legal.analysis.service.parse.ImageParseService;
import com.legal.analysis.service.parse.PdfParseService;
import com.legal.analysis.service.parse.WordParseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;

/**
 * 文件解析服务（统一调度）
 */
@Service
public class FileParseService {

    private static final Logger logger = LoggerFactory.getLogger(FileParseService.class);

    @Autowired
    private PdfParseService pdfParseService;

    @Autowired
    private WordParseService wordParseService;

    @Autowired
    private ImageParseService imageParseService;

    @Autowired
    private FileParseResultMapper fileParseResultMapper;

    @Autowired
    private DocumentMapper documentMapper;

    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 异步解析文档
     *
     * @param documentId 文档ID
     */
    @Async
    @Transactional
    public void parseDocumentAsync(Long documentId) {
        logger.info("开始异步解析文档，ID: {}", documentId);

        try {
            parseDocument(documentId);
        } catch (Exception e) {
            logger.error("异步解析文档失败，ID: {}", documentId, e);
        }
    }

    /**
     * 同步解析文档
     *
     * @param documentId 文档ID
     * @return 解析结果
     */
    @Transactional
    public FileParseResult parseDocument(Long documentId) {
        // 查询文档信息
        Document document = documentMapper.selectById(documentId);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        // 创建解析结果记录
        FileParseResult parseResult = new FileParseResult();
        parseResult.setFileId(documentId);
        parseResult.setStatus(1); // 解析中
        fileParseResultMapper.insert(parseResult);

        long startTime = System.currentTimeMillis();

        try {
            // 获取文件
            File file = new File(uploadPath + File.separator + document.getFilePath());
            if (!file.exists()) {
                throw new BusinessException("文件不存在: " + file.getAbsolutePath());
            }

            // 根据文件类型选择解析器
            String rawText = extractTextByFileType(file, document.getFileExtension());

            // 清洗文本
            String cleanedText = cleanTextByFileType(rawText, document.getFileExtension());

            // 计算耗时
            long duration = System.currentTimeMillis() - startTime;

            // 更新解析结果
            parseResult.setRawText(rawText);
            parseResult.setParsedText(cleanedText);
            parseResult.setTextLength(cleanedText != null ? cleanedText.length() : 0);
            parseResult.setParseDuration(duration);
            parseResult.setStatus(2); // 解析成功

            fileParseResultMapper.updateById(parseResult);

            logger.info("文档解析成功，ID: {}, 文本长度: {}, 耗时: {}ms",
                    documentId, parseResult.getTextLength(), duration);

            return parseResult;

        } catch (Exception e) {
            logger.error("文档解析失败，ID: {}", documentId, e);

            // 更新解析失败状态
            parseResult.setStatus(3); // 解析失败
            parseResult.setErrorMessage(e.getMessage());
            fileParseResultMapper.updateById(parseResult);

            throw new BusinessException("文档解析失败: " + e.getMessage());
        }
    }

    /**
     * 根据文件类型提取文本
     *
     * @param file 文件
     * @param extension 文件扩展名
     * @return 原始文本
     */
    private String extractTextByFileType(File file, String extension) {
        if (extension == null) {
            throw new BusinessException("无法识别文件类型");
        }

        String ext = extension.toLowerCase();

        if (".pdf".equals(ext)) {
            return pdfParseService.extractText(file);
        } else if (".doc".equals(ext) || ".docx".equals(ext)) {
            return wordParseService.extractText(file);
        } else if (imageParseService.isSupportedImageFormat(extension)) {
            return imageParseService.extractText(file);
        } else {
            throw new BusinessException("不支持的文件类型: " + extension);
        }
    }

    /**
     * 根据文件类型清洗文本
     *
     * @param rawText 原始文本
     * @param extension 文件扩展名
     * @return 清洗后的文本
     */
    private String cleanTextByFileType(String rawText, String extension) {
        if (rawText == null) {
            return "";
        }

        String ext = extension.toLowerCase();

        if (".pdf".equals(ext)) {
            return pdfParseService.cleanText(rawText);
        } else if (".doc".equals(ext) || ".docx".equals(ext)) {
            return wordParseService.cleanText(rawText);
        } else if (imageParseService.isSupportedImageFormat(extension)) {
            return imageParseService.cleanText(rawText);
        } else {
            return rawText.trim();
        }
    }

    /**
     * 获取文档的解析结果
     *
     * @param documentId 文档ID
     * @return 解析结果
     */
    public FileParseResult getParseResult(Long documentId) {
        return fileParseResultMapper.selectOne(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<FileParseResult>()
                .eq(FileParseResult::getFileId, documentId)
                .orderByDesc(FileParseResult::getCreateTime)
                .last("LIMIT 1")
        );
    }
}
