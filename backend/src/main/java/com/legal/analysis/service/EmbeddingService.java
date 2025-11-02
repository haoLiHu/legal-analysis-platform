package com.legal.analysis.service;

import java.util.List;

/**
 * 文本嵌入服务接口
 * 支持将文本转换为向量表示
 */
public interface EmbeddingService {

    /**
     * 生成单个文本的向量
     * @param text 文本内容
     * @return 向量数组
     */
    float[] generateEmbedding(String text);

    /**
     * 批量生成文本向量
     * @param texts 文本列表
     * @return 向量数组列表
     */
    List<float[]> generateEmbeddings(List<String> texts);

    /**
     * 将float数组转换为pgvector格式的字符串
     * @param embedding 向量数组
     * @return pgvector格式字符串，例如："[0.1, 0.2, 0.3]"
     */
    String embeddingToString(float[] embedding);

    /**
     * 将pgvector字符串转换为float数组
     * @param embeddingStr pgvector格式字符串
     * @return 向量数组
     */
    float[] stringToEmbedding(String embeddingStr);
}
