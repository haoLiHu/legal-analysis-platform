package com.legal.analysis.service.impl;

import com.legal.analysis.entity.LegalCorpus;
import com.legal.analysis.mapper.LegalCorpusMapper;
import com.legal.analysis.service.TextChunkService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TextChunkServiceImpl implements TextChunkService {

    @Autowired
    private LegalCorpusMapper legalCorpusMapper;

    // 默认配置
    private static final int DEFAULT_CHUNK_SIZE = 500;  // 默认每块500字符
    private static final int DEFAULT_OVERLAP = 50;      // 默认重叠50字符

    @Override
    public List<String> chunkText(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return chunks;
        }

        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + chunkSize, text.length());
            chunks.add(text.substring(start, end));
            start += chunkSize - overlap;
        }

        return chunks;
    }

    @Override
    public List<String> smartChunkText(String text, int maxChunkSize) {
        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return chunks;
        }

        // 首先按段落分割（双换行符或单换行符）
        String[] paragraphs = text.split("\n+");

        StringBuilder currentChunk = new StringBuilder();

        for (String paragraph : paragraphs) {
            paragraph = paragraph.trim();
            if (paragraph.isEmpty()) {
                continue;
            }

            // 如果当前块加上新段落不超过最大长度，直接添加
            if (currentChunk.length() + paragraph.length() + 1 <= maxChunkSize) {
                if (currentChunk.length() > 0) {
                    currentChunk.append("\n");
                }
                currentChunk.append(paragraph);
            } else {
                // 如果当前块已有内容，先保存
                if (currentChunk.length() > 0) {
                    chunks.add(currentChunk.toString());
                    currentChunk = new StringBuilder();
                }

                // 如果单个段落超过最大长度，按句子分割
                if (paragraph.length() > maxChunkSize) {
                    List<String> sentences = splitIntoSentences(paragraph);
                    for (String sentence : sentences) {
                        if (currentChunk.length() + sentence.length() + 1 <= maxChunkSize) {
                            if (currentChunk.length() > 0) {
                                currentChunk.append(" ");
                            }
                            currentChunk.append(sentence);
                        } else {
                            if (currentChunk.length() > 0) {
                                chunks.add(currentChunk.toString());
                                currentChunk = new StringBuilder();
                            }

                            // 如果单个句子还是太长，强制分割
                            if (sentence.length() > maxChunkSize) {
                                chunks.addAll(chunkText(sentence, maxChunkSize, 50));
                            } else {
                                currentChunk.append(sentence);
                            }
                        }
                    }
                } else {
                    currentChunk.append(paragraph);
                }
            }
        }

        // 添加最后一块
        if (currentChunk.length() > 0) {
            chunks.add(currentChunk.toString());
        }

        return chunks;
    }

    @Override
    @Transactional
    public List<LegalCorpus> chunkAndSaveDocument(String title, String content, String source,
                                                   String category, String tags) {
        List<LegalCorpus> savedChunks = new ArrayList<>();

        // 首先保存原始文档（chunkIndex = 0）
        LegalCorpus originalDoc = new LegalCorpus();
        originalDoc.setTitle(title);
        originalDoc.setContent(content);
        originalDoc.setSource(source);
        originalDoc.setCategory(category);
        originalDoc.setTags(tags);
        originalDoc.setChunkIndex(0);
        originalDoc.setParentId(null);
        originalDoc.setCreateTime(LocalDateTime.now());
        originalDoc.setUpdateTime(LocalDateTime.now());

        legalCorpusMapper.insert(originalDoc);
        savedChunks.add(originalDoc);

        // 智能分块
        List<String> chunks = smartChunkText(content, DEFAULT_CHUNK_SIZE);

        // 保存每个分块
        for (int i = 0; i < chunks.size(); i++) {
            LegalCorpus chunk = new LegalCorpus();
            chunk.setTitle(title + " - 片段" + (i + 1));
            chunk.setContent(chunks.get(i));
            chunk.setSource(source);
            chunk.setCategory(category);
            chunk.setTags(tags);
            chunk.setChunkIndex(i + 1);
            chunk.setParentId(originalDoc.getId());
            chunk.setCreateTime(LocalDateTime.now());
            chunk.setUpdateTime(LocalDateTime.now());

            legalCorpusMapper.insert(chunk);
            savedChunks.add(chunk);
        }

        return savedChunks;
    }

    /**
     * 按句子分割文本（中英文句子）
     */
    private List<String> splitIntoSentences(String text) {
        List<String> sentences = new ArrayList<>();

        // 中文句子结束符：。！？；  英文句子结束符：. ! ? ;
        Pattern pattern = Pattern.compile("[^。！？；.!?;]+[。！？；.!?;]");
        Matcher matcher = pattern.matcher(text);

        while (matcher.find()) {
            sentences.add(matcher.group().trim());
        }

        // 如果没有匹配到句子（可能文本没有标点），返回整个文本
        if (sentences.isEmpty() && !text.isEmpty()) {
            sentences.add(text);
        }

        return sentences;
    }
}
