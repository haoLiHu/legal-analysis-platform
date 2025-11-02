package com.legal.analysis.controller;

import com.legal.analysis.service.KnowledgeRetrievalService;
import com.legal.analysis.utils.R;
import com.legal.analysis.vo.RetrievalResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "知识库管理接口", description = "知识检索和索引管理")
@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeRetrievalService knowledgeRetrievalService;

    @Operation(summary = "检索知识库", description = "根据查询文本检索相关法律知识")
    @GetMapping("/search")
    public R<List<RetrievalResultVO>> searchKnowledge(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") Integer topK) {

        if (query == null || query.trim().isEmpty()) {
            return R.error("查询文本不能为空");
        }

        if (topK <= 0 || topK > 50) {
            return R.error("topK参数必须在1-50之间");
        }

        List<RetrievalResultVO> results = knowledgeRetrievalService.retrieveKnowledge(query, topK);
        return R.success("检索成功", results);
    }

    @Operation(summary = "按分类检索知识库", description = "根据查询文本和分类检索相关法律知识")
    @GetMapping("/search/category")
    public R<List<RetrievalResultVO>> searchKnowledgeByCategory(
            @RequestParam String query,
            @RequestParam String category,
            @RequestParam(defaultValue = "5") Integer topK) {

        if (query == null || query.trim().isEmpty()) {
            return R.error("查询文本不能为空");
        }

        if (category == null || category.trim().isEmpty()) {
            return R.error("分类不能为空");
        }

        if (topK <= 0 || topK > 50) {
            return R.error("topK参数必须在1-50之间");
        }

        List<RetrievalResultVO> results = knowledgeRetrievalService.retrieveKnowledgeByCategory(
                query, category, topK);
        return R.success("检索成功", results);
    }

    @Operation(summary = "索引文档到知识库", description = "将指定文档的内容索引到知识库")
    @PostMapping("/index/{documentId}")
    public R<String> indexDocument(@PathVariable Long documentId) {
        if (documentId == null || documentId <= 0) {
            return R.error("文档ID无效");
        }

        int count = knowledgeRetrievalService.indexDocument(documentId);

        if (count > 0) {
            return R.success("索引成功，共索引 " + count + " 个分块");
        } else {
            return R.error("索引失败，请检查文档是否已解析");
        }
    }

    @Operation(summary = "删除文档索引", description = "从知识库中删除指定文档的索引")
    @DeleteMapping("/index/{documentId}")
    public R<String> deleteDocumentIndex(@PathVariable Long documentId) {
        if (documentId == null || documentId <= 0) {
            return R.error("文档ID无效");
        }

        int count = knowledgeRetrievalService.deleteDocumentIndex(documentId);
        return R.success("删除成功，共删除 " + count + " 个索引");
    }

    @Operation(summary = "重新索引所有文档", description = "清空知识库并重新索引所有已解析的文档")
    @PostMapping("/reindex")
    public R<String> reindexAll() {
        int count = knowledgeRetrievalService.reindexAll();
        return R.success("重新索引完成，共索引 " + count + " 个分块");
    }
}
