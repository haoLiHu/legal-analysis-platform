package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.legal.analysis.entity.AnalysisTask;
import com.legal.analysis.entity.Document;
import com.legal.analysis.entity.FileParseResult;
import com.legal.analysis.exception.BusinessException;
import com.legal.analysis.mapper.AnalysisTaskMapper;
import com.legal.analysis.mapper.DocumentMapper;
import com.legal.analysis.mapper.FileParseResultMapper;
import com.legal.analysis.service.AnalysisTaskService;
import com.legal.analysis.service.KnowledgeRetrievalService;
import com.legal.analysis.vo.RetrievalResultVO;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 分析任务服务实现类
 * 处理AI驱动的法律文档分析
 */
@Service
public class AnalysisTaskServiceImpl extends ServiceImpl<AnalysisTaskMapper, AnalysisTask>
        implements AnalysisTaskService {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisTaskServiceImpl.class);

    @Autowired
    private AnalysisTaskMapper analysisTaskMapper;

    @Autowired
    private DocumentMapper documentMapper;

    @Autowired
    private FileParseResultMapper fileParseResultMapper;

    @Autowired
    private KnowledgeRetrievalService knowledgeRetrievalService;

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    @Override
    @Transactional
    public Long createAnalysisTask(Long documentId, String analysisType, String prompt, Long userId) {
        logger.info("创建分析任务，文档ID: {}, 分析类型: {}, 用户ID: {}", documentId, analysisType, userId);

        // 验证文档是否存在
        Document document = documentMapper.selectById(documentId);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }

        // 创建分析任务
        AnalysisTask task = new AnalysisTask();
        task.setDocumentId(documentId);
        task.setDocumentTitle(document.getOriginalName());
        task.setAnalysisType(analysisType);
        task.setPrompt(prompt);
        task.setStatus(0); // 待处理
        task.setCreatedBy(userId);
        task.setCreateTime(LocalDateTime.now());
        task.setUpdateTime(LocalDateTime.now());
        task.setDeleted(0);

        int result = analysisTaskMapper.insert(task);
        if (result <= 0) {
            throw new BusinessException("创建分析任务失败");
        }

        logger.info("分析任务创建成功，任务ID: {}", task.getId());
        return task.getId();
    }

    @Override
    @Async("documentParseExecutor")
    @Transactional
    public void analyzeDocument(Long taskId) {
        logger.info("开始分析文档，任务ID: {}", taskId);

        AnalysisTask task = analysisTaskMapper.selectById(taskId);
        if (task == null) {
            logger.error("任务不存在，任务ID: {}", taskId);
            return;
        }

        try {
            // 更新任务状态为处理中
            task.setStatus(1);
            task.setStartTime(LocalDateTime.now());
            analysisTaskMapper.updateById(task);

            // 获取文档内容
            String documentContent = getDocumentContent(task.getDocumentId());
            if (documentContent == null || documentContent.isEmpty()) {
                throw new BusinessException("文档内容为空");
            }

            // 检索相关知识库信息
            List<RetrievalResultVO> relatedKnowledge = knowledgeRetrievalService
                    .retrieveKnowledge(documentContent.substring(0, Math.min(100, documentContent.length())), 5);

            // 构建分析提示词
            String systemPrompt = buildSystemPrompt(task.getAnalysisType());
            String userPrompt = buildUserPrompt(documentContent, task.getPrompt(), relatedKnowledge);

            // 调用AI模型进行分析
            long startTime = System.currentTimeMillis();
            String analysisResult = callAIModel(systemPrompt, userPrompt);
            long endTime = System.currentTimeMillis();

            // 更新任务结果
            task.setStatus(2); // 已完成
            task.setResult(analysisResult);
            task.setEndTime(LocalDateTime.now());
            task.setDurationMs(endTime - startTime);
            task.setModelName("deepseek-chat");

            analysisTaskMapper.updateById(task);

            // 更新文档状态为"已完成" (status = 3)
            Document document = documentMapper.selectById(task.getDocumentId());
            if (document != null) {
                document.setStatus(3);
                document.setUpdateTime(LocalDateTime.now());
                documentMapper.updateById(document);
            }

            logger.info("文档分析完成，任务ID: {}, 耗时: {}ms", taskId, endTime - startTime);

        } catch (Exception e) {
            logger.error("文档分析失败，任务ID: {}, 错误: {}", taskId, e.getMessage(), e);

            // 更新任务状态为失败
            task.setStatus(3);
            task.setErrorMessage(e.getMessage());
            task.setEndTime(LocalDateTime.now());
            analysisTaskMapper.updateById(task);
        }

            // 更新文档状态为"分析失败" (status = 4)
            Document document = documentMapper.selectById(task.getDocumentId());
            if (document != null) {
                document.setStatus(4);
                document.setUpdateTime(LocalDateTime.now());
                documentMapper.updateById(document);
            }

    }

    @Override
    public AnalysisTask getTaskResult(Long taskId) {
        AnalysisTask task = analysisTaskMapper.selectById(taskId);
        if (task == null) {
            throw new BusinessException("任务不存在");
        }
        return task;
    }

    @Override
    public List<AnalysisTask> getUserTasks(Long userId) {
        LambdaQueryWrapper<AnalysisTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnalysisTask::getCreatedBy, userId)
               .orderByDesc(AnalysisTask::getCreateTime);
        return analysisTaskMapper.selectList(wrapper);
    }

    @Override
    public List<AnalysisTask> getDocumentTasks(Long documentId) {
        LambdaQueryWrapper<AnalysisTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnalysisTask::getDocumentId, documentId)
               .orderByDesc(AnalysisTask::getCreateTime);
        return analysisTaskMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void cancelTask(Long taskId) {
        AnalysisTask task = analysisTaskMapper.selectById(taskId);
        if (task != null && task.getStatus() == 0) {
            task.setStatus(3);
            task.setErrorMessage("用户取消");
            analysisTaskMapper.updateById(task);
            logger.info("任务已取消，任务ID: {}", taskId);
        }
    }

    /**
     * 获取文档内容
     */
    private String getDocumentContent(Long documentId) {
        LambdaQueryWrapper<FileParseResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FileParseResult::getFileId, documentId)
               .eq(FileParseResult::getStatus, 2); // 解析成功

        FileParseResult parseResult = fileParseResultMapper.selectOne(wrapper);
        if (parseResult == null) {
            logger.warn("文档解析结果不存在，文档ID: {}", documentId);
            return null;
        }

        return parseResult.getParsedText();
    }

    /**
     * 构建系统提示词
     */
    private String buildSystemPrompt(String analysisType) {
        return switch (analysisType) {
            case "legal_review" -> """
                    你是一位资深的法律顾问。请对提供的法律文档进行全面的法律评审。
                    评审应包括：
                    1. 文档的法律合规性分析
                    2. 潜在的法律风险识别
                    3. 条款的合理性评估
                    4. 改进建议
                    """;
            case "risk_assessment" -> """
                    你是一位法律风险专家。请对提供的法律文档进行深入的风险评估。
                    评估应包括：
                    1. 主要风险因素识别
                    2. 风险等级评定（高/中/低）
                    3. 风险影响分析
                    4. 风险缓解建议
                    """;
            case "improvement_suggestions" -> """
                    你是一位法律文书改进专家。请对提供的法律文档提出改进建议。
                    建议应包括：
                    1. 条款的清晰度改进
                    2. 表述的规范性建议
                    3. 遗漏条款的补充
                    4. 整体结构的优化
                    """;
            default -> "你是一位资深的法律顾问。请对提供的法律文档进行专业分析。";
        };
    }

    /**
     * 构建用户提示词
     */
    private String buildUserPrompt(String documentContent, String userPrompt, List<RetrievalResultVO> relatedKnowledge) {
        StringBuilder sb = new StringBuilder();

        sb.append("请分析以下法律文档：\n");
        sb.append("---\n");

        // 只使用前面部分文档内容（避免过长）
        String truncatedContent = documentContent.length() > 3000
            ? documentContent.substring(0, 3000) + "...[内容已截断]"
            : documentContent;
        sb.append(truncatedContent).append("\n");
        sb.append("---\n\n");

        // 添加用户的具体要求
        if (userPrompt != null && !userPrompt.isEmpty()) {
            sb.append("用户的具体要求：").append(userPrompt).append("\n\n");
        }

        // 添加相关的知识库信息
        if (!relatedKnowledge.isEmpty()) {
            sb.append("相关法律知识库参考：\n");
            for (int i = 0; i < Math.min(3, relatedKnowledge.size()); i++) {
                RetrievalResultVO item = relatedKnowledge.get(i);
                sb.append(i + 1).append(". ").append(item.getTitle()).append(": ");
                sb.append(item.getContent(), 0, Math.min(200, item.getContent().length()));
                if (item.getContent().length() > 200) sb.append("...");
                sb.append("\n");
            }
            sb.append("\n");
        }

        sb.append("请进行专业的法律分析。");

        return sb.toString();
    }

    /**
     * 调用AI模型进行分析
     */
    private String callAIModel(String systemPrompt, String userPrompt) {
        try {
            List<ChatMessage> messages = new ArrayList<>();
            messages.add(new SystemMessage(systemPrompt));
            messages.add(new UserMessage(userPrompt));

            dev.langchain4j.model.output.Response<AiMessage> response =
                chatLanguageModel.generate(messages);

            return response.content().text();
        } catch (Exception e) {
            logger.error("调用AI模型失败: {}", e.getMessage(), e);
            throw new BusinessException("AI分析失败：" + e.getMessage());
        }
    }
}
