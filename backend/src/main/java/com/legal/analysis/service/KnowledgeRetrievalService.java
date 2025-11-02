package com.legal.analysis.service;

import com.legal.analysis.entity.LegalCorpus;
import com.legal.analysis.vo.RetrievalResultVO;

import java.util.List;

/**
 * 知识检索服务接口
 * 基于向量相似度进行知识库检索
 */
public interface KnowledgeRetrievalService {

    /**
     * 根据查询文本检索相关法律知识
     * @param query 查询文本
     * @param topK 返回前K个最相关结果
     * @return 检索结果列表
     */
    List<RetrievalResultVO> retrieveKnowledge(String query, int topK);

    /**
     * 根据查询文本和分类检索相关法律知识
     * @param query 查询文本
     * @param category 分类过滤
     * @param topK 返回前K个最相关结果
     * @return 检索结果列表
     */
    List<RetrievalResultVO> retrieveKnowledgeByCategory(String query, String category, int topK);

    /**
     * 将文档内容索引到知识库
     * @param documentId 文档ID
     * @return 索引成功的分块数量
     */
    int indexDocument(Long documentId);

    /**
     * 删除文档的知识库索引
     * @param documentId 文档ID
     * @return 删除成功的分块数量
     */
    int deleteDocumentIndex(Long documentId);

    /**
     * 重新索引所有文档
     * @return 索引成功的总分块数量
     */
    int reindexAll();
}
