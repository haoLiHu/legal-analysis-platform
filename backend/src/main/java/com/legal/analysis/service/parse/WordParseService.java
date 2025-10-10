package com.legal.analysis.service.parse;

import com.legal.analysis.exception.BusinessException;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

/**
 * Word文档解析服务
 */
@Service
public class WordParseService {

    private static final Logger logger = LoggerFactory.getLogger(WordParseService.class);

    /**
     * 从Word文件中提取文本内容
     *
     * @param file Word文件
     * @return 提取的文本内容
     */
    public String extractText(File file) {
        if (file == null || !file.exists()) {
            throw new BusinessException("文件不存在");
        }

        String fileName = file.getName().toLowerCase();
        logger.info("开始解析Word文件: {}", file.getName());
        long startTime = System.currentTimeMillis();

        try {
            String text;
            if (fileName.endsWith(".docx")) {
                text = extractTextFromDocx(file);
            } else if (fileName.endsWith(".doc")) {
                text = extractTextFromDoc(file);
            } else {
                throw new BusinessException("不支持的Word文件格式");
            }

            long duration = System.currentTimeMillis() - startTime;
            logger.info("Word解析成功，文本长度: {}, 耗时: {}ms", text.length(), duration);

            return text;

        } catch (IOException e) {
            logger.error("Word解析失败: {}", file.getName(), e);
            throw new BusinessException("Word解析失败: " + e.getMessage());
        }
    }

    /**
     * 提取.docx文件内容
     *
     * @param file .docx文件
     * @return 文本内容
     */
    private String extractTextFromDocx(File file) throws IOException {
        StringBuilder text = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument document = new XWPFDocument(fis)) {

            // 提取段落文本
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String paragraphText = paragraph.getText();
                if (paragraphText != null && !paragraphText.trim().isEmpty()) {
                    text.append(paragraphText).append("\n");
                }
            }

            // 提取表格文本
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        String cellText = cell.getText();
                        if (cellText != null && !cellText.trim().isEmpty()) {
                            text.append(cellText).append("\t");
                        }
                    }
                    text.append("\n");
                }
            }
        }

        return text.toString();
    }

    /**
     * 提取.doc文件内容
     *
     * @param file .doc文件
     * @return 文本内容
     */
    private String extractTextFromDoc(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             HWPFDocument document = new HWPFDocument(fis);
             WordExtractor extractor = new WordExtractor(document)) {

            return extractor.getText();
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

        // 移除制表符，替换为空格
        cleaned = cleaned.replaceAll("\\t+", " ");

        return cleaned.trim();
    }
}
