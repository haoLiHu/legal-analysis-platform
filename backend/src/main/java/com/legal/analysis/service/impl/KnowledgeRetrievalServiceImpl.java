package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.analysis.entity.Document;
import com.legal.analysis.entity.FileParseResult;
import com.legal.analysis.entity.LegalCorpus;
import com.legal.analysis.mapper.DocumentMapper;
import com.legal.analysis.mapper.FileParseResultMapper;
import com.legal.analysis.mapper.LegalCorpusMapper;
import com.legal.analysis.service.EmbeddingService;
import com.legal.analysis.service.KnowledgeRetrievalService;
import com.legal.analysis.service.TextChunkService;
import com.legal.analysis.vo.RetrievalResultVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class KnowledgeRetrievalServiceImpl implements KnowledgeRetrievalService {

    private static final Logger logger = LoggerFactory.getLogger(KnowledgeRetrievalServiceImpl.class);

    @Autowired
    private LegalCorpusMapper legalCorpusMapper;

    @Autowired
    private DocumentMapper documentMapper;

    @Autowired
    private FileParseResultMapper fileParseResultMapper;

    @Autowired
    private EmbeddingService embeddingService;

    @Autowired
    private TextChunkService textChunkService;

    @Override
    public List<RetrievalResultVO> retrieveKnowledge(String query, int topK) {
        if (query == null || query.trim().isEmpty()) {
            logger.warn("查询文本为空");
            return new ArrayList<>();
        }

        // 生成查询向量
        float[] queryEmbedding = embeddingService.generateEmbedding(query);
        String embeddingStr = embeddingService.embeddingToString(queryEmbedding);

        logger.info("开始检索知识库，查询: {}, topK: {}", query, topK);

        // 执行向量相似度搜索
        List<LegalCorpus> results = legalCorpusMapper.searchBySimilarity(embeddingStr, topK);

        // 转换为VO
        List<RetrievalResultVO> resultVOs = new ArrayList<>();
        for (LegalCorpus corpus : results) {
            RetrievalResultVO vo = new RetrievalResultVO(
                    corpus.getId(),
                    corpus.getTitle(),
                    corpus.getContent(),
                    corpus.getSource(),
                    corpus.getCategory(),
                    corpus.getTags(),
                    null, // similarity 会在SQL查询中计算
                    corpus.getChunkIndex(),
                    corpus.getParentId(),
                    corpus.getCreateTime()
            );
            resultVOs.add(vo);
        }

        logger.info("检索完成，找到 {} 条相关结果", resultVOs.size());
        return resultVOs;
    }

    @Override
    public List<RetrievalResultVO> retrieveKnowledgeByCategory(String query, String category, int topK) {
        if (query == null || query.trim().isEmpty()) {
            logger.warn("查询文本为空");
            return new ArrayList<>();
        }

        // 生成查询向量
        float[] queryEmbedding = embeddingService.generateEmbedding(query);
        String embeddingStr = embeddingService.embeddingToString(queryEmbedding);

        logger.info("开始检索知识库（分类: {}），查询: {}, topK: {}", category, query, topK);

        // 执行带分类过滤的向量相似度搜索
        List<LegalCorpus> results = legalCorpusMapper.searchBySimilarityWithCategory(
                embeddingStr, category, topK);

        // 转换为VO
        List<RetrievalResultVO> resultVOs = new ArrayList<>();
        for (LegalCorpus corpus : results) {
            RetrievalResultVO vo = new RetrievalResultVO(
                    corpus.getId(),
                    corpus.getTitle(),
                    corpus.getContent(),
                    corpus.getSource(),
                    corpus.getCategory(),
                    corpus.getTags(),
                    null,
                    corpus.getChunkIndex(),
                    corpus.getParentId(),
                    corpus.getCreateTime()
            );
            resultVOs.add(vo);
        }

        logger.info("检索完成，找到 {} 条相关结果", resultVOs.size());
        return resultVOs;
    }

    @Override
    @Transactional
    @Async
    public int indexDocument(Long documentId) {
        logger.info("开始索引文档，文档ID: {}", documentId);

        // 获取文档信息
        Document document = documentMapper.selectById(documentId);
        if (document == null) {
            logger.error("文档不存在，ID: {}", documentId);
            return 0;
        }

        // 获取解析结果
        LambdaQueryWrapper<FileParseResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileParseResult::getFileId, documentId)
               .eq(FileParseResult::getStatus, 2); // 解析成功

        FileParseResult parseResult = fileParseResultMapper.selectOne(wrapper);
        if (parseResult == null || parseResult.getParsedText() == null) {
            logger.error("文档解析结果不存在或解析失败，文档ID: {}", documentId);
            return 0;
        }

        String content = parseResult.getParsedText();

        // 文本分块并保存到语料库
        List<LegalCorpus> chunks = textChunkService.chunkAndSaveDocument(
                document.getOriginalName(),
                content,
                "用户上传文档",
                document.getFileType(),
                null
        );

        // 为每个分块生成向量
        int successCount = 0;
        for (LegalCorpus chunk : chunks) {
            try {
                float[] embedding = embeddingService.generateEmbedding(chunk.getContent());
                String embeddingStr = embeddingService.embeddingToString(embedding);

                // 使用自定义方法更新向量，支持PostgreSQL类型转换
                int updated = legalCorpusMapper.updateEmbedding(chunk.getId(), embeddingStr);

                if (updated > 0) {
                    successCount++;
                    logger.debug("成功为分块生成向量，分块ID: {}", chunk.getId());
                } else {
                    logger.warn("更新分块向量失败，分块ID: {}", chunk.getId());
                }
            } catch (Exception e) {
                logger.error("为分块生成向量失败，分块ID: {}, 错误: {}",
                        chunk.getId(), e.getMessage(), e);
            }
        }

        logger.info("文档索引完成，文档ID: {}, 成功索引分块数: {}", documentId, successCount);
        return successCount;
    }

    @Override
    @Transactional
    public int deleteDocumentIndex(Long documentId) {
        logger.info("开始删除文档索引，文档ID: {}", documentId);

        // 查找所有关联的语料库记录
        LambdaQueryWrapper<LegalCorpus> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LegalCorpus::getSource, "用户上传文档")
               .like(LegalCorpus::getTitle, documentId.toString());

        int count = legalCorpusMapper.delete(wrapper);

        logger.info("文档索引删除完成，删除数量: {}", count);
        return count;
    }

    @Override
    @Transactional
    public int reindexAll() {
        logger.info("开始重新索引所有文档");

        // 清空现有索引
        LambdaQueryWrapper<LegalCorpus> deleteWrapper = new LambdaQueryWrapper<>();
        deleteWrapper.eq(LegalCorpus::getSource, "用户上传文档");
        legalCorpusMapper.delete(deleteWrapper);

        // 获取所有已解析的文档
        LambdaQueryWrapper<FileParseResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileParseResult::getStatus, 2); // 解析成功

        List<FileParseResult> parseResults = fileParseResultMapper.selectList(wrapper);
        logger.info("找到 {} 个已解析的文档", parseResults.size());

        int totalIndexed = 0;
        for (FileParseResult parseResult : parseResults) {
            try {
                int indexed = indexDocument(parseResult.getFileId());
                totalIndexed += indexed;
            } catch (Exception e) {
                logger.error("索引文档失败，文档ID: {}, 错误: {}",
                        parseResult.getFileId(), e.getMessage(), e);
            }
        }

        logger.info("重新索引完成，总共索引 {} 个分块", totalIndexed);
        return totalIndexed;
    }
}
