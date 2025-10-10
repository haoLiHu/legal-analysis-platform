package com.legal.analysis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.analysis.entity.Document;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DocumentMapper extends BaseMapper<Document> {
}