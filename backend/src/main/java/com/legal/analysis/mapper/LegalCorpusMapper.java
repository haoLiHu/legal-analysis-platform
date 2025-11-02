package com.legal.analysis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.analysis.entity.LegalCorpus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LegalCorpusMapper extends BaseMapper<LegalCorpus> {

    /**
     * 向量相似度搜索 - XML映射
     * @param embedding 查询向量
     * @param topK 返回结果数量
     * @return 相似度最高的文档列表
     */
    List<LegalCorpus> searchBySimilarity(@Param("embedding") String embedding, @Param("topK") int topK);

    /**
     * 带分类过滤的向量相似度搜索 - XML映射
     */
    List<LegalCorpus> searchBySimilarityWithCategory(
            @Param("embedding") String embedding,
            @Param("category") String category,
            @Param("topK") int topK
    );

    /**
     * 更新向量嵌入
     */
    int updateEmbedding(@Param("id") Long id, @Param("embedding") String embedding);
}
