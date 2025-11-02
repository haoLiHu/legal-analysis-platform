package com.legal.analysis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.analysis.entity.LegalCorpus;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface LegalCorpusMapper extends BaseMapper<LegalCorpus> {

    /**
     * 向量相似度搜索
     * @param embedding 查询向量
     * @param limit 返回结果数量
     * @return 相似度最高的文档列表
     */
    @Select("SELECT *, 1 - (embedding <=> #{embedding}::vector) as similarity " +
            "FROM legal_corpus " +
            "WHERE deleted = 0 " +
            "ORDER BY embedding <=> #{embedding}::vector " +
            "LIMIT #{limit}")
    List<LegalCorpus> searchBySimilarity(@Param("embedding") String embedding, @Param("limit") int limit);

    /**
     * 带分类过滤的向量相似度搜索
     */
    @Select("SELECT *, 1 - (embedding <=> #{embedding}::vector) as similarity " +
            "FROM legal_corpus " +
            "WHERE deleted = 0 AND category = #{category} " +
            "ORDER BY embedding <=> #{embedding}::vector " +
            "LIMIT #{limit}")
    List<LegalCorpus> searchBySimilarityWithCategory(
            @Param("embedding") String embedding,
            @Param("category") String category,
            @Param("limit") int limit
    );

    /**
     * 更新向量嵌入（使用PostgreSQL类型转换）
     */
    @org.apache.ibatis.annotations.Update("UPDATE legal_corpus SET embedding = #{embedding}::vector, " +
            "update_time = CURRENT_TIMESTAMP " +
            "WHERE id = #{id} AND deleted = 0")
    int updateEmbedding(@Param("id") Long id, @Param("embedding") String embedding);
}
