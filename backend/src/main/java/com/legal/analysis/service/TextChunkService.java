package com.legal.analysis.service;

import com.legal.analysis.entity.LegalCorpus;

import java.util.List;

/**
 * 文本分块服务接口
 */
public interface TextChunkService {

    /**
     * 将长文本分块
     * @param text 原始文本
     * @param chunkSize 每块的字符数
     * @param overlap 块之间的重叠字符数
     * @return 文本块列表
     */
    List<String> chunkText(String text, int chunkSize, int overlap);

    /**
     * 将文档内容分块并保存到语料库
     * @param title 文档标题
     * @param content 文档内容
     * @param source 来源
     * @param category 分类
     * @param tags 标签
     * @return 保存的语料库记录列表
     */
    List<LegalCorpus> chunkAndSaveDocument(String title, String content, String source,
                                           String category, String tags);

    /**
     * 智能分块（按段落、句子边界）
     * @param text 原始文本
     * @param maxChunkSize 最大块大小
     * @return 文本块列表
     */
    List<String> smartChunkText(String text, int maxChunkSize);
}
