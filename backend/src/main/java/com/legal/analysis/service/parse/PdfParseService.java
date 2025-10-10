package com.legal.analysis.service.parse;

import com.legal.analysis.exception.BusinessException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

/**
 * PDF文档解析服务
 */
@Service
public class PdfParseService {

    private static final Logger logger = LoggerFactory.getLogger(PdfParseService.class);

    /**
     * 从PDF文件中提取文本内容
     *
     * @param file PDF文件
     * @return 提取的文本内容
     */
    public String extractText(File file) {
        if (file == null || !file.exists()) {
            throw new BusinessException("文件不存在");
        }

        logger.info("开始解析PDF文件: {}", file.getName());
        long startTime = System.currentTimeMillis();

        try (PDDocument document = PDDocument.load(file)) {
            // 检查文档是否加密
            if (document.isEncrypted()) {
                logger.warn("PDF文档已加密，尝试使用空密码解密: {}", file.getName());
                try {
                    document.setAllSecurityToBeRemoved(true);
                } catch (Exception e) {
                    throw new BusinessException("PDF文档已加密，无法读取内容");
                }
            }

            // 创建文本提取器
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true); // 按位置排序文本

            // 提取文本
            String text = stripper.getText(document);

            long duration = System.currentTimeMillis() - startTime;
            logger.info("PDF解析成功，页数: {}, 文本长度: {}, 耗时: {}ms",
                    document.getNumberOfPages(), text.length(), duration);

            return text;

        } catch (IOException e) {
            logger.error("PDF解析失败: {}", file.getName(), e);
            throw new BusinessException("PDF解析失败: " + e.getMessage());
        }
    }

    /**
     * 清洗提取的文本
     *
     * @param rawText 原始文本
     * @return 清洗后的文本
     */
    public String cleanText(String rawText) {
        if (rawText == null || rawText.isEmpty()) {
            return "";
        }

        // 移除多余的空白行
        String cleaned = rawText.replaceAll("\\n{3,}", "\n\n");

        // 移除每行首尾的空白字符
        cleaned = cleaned.lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("");

        // 统一换行符
        cleaned = cleaned.replaceAll("\\r\\n", "\n");

        return cleaned.trim();
    }

    /**
     * 获取PDF页数
     *
     * @param file PDF文件
     * @return 页数
     */
    public int getPageCount(File file) {
        if (file == null || !file.exists()) {
            return 0;
        }

        try (PDDocument document = PDDocument.load(file)) {
            return document.getNumberOfPages();
        } catch (IOException e) {
            logger.error("获取PDF页数失败: {}", file.getName(), e);
            return 0;
        }
    }
}
