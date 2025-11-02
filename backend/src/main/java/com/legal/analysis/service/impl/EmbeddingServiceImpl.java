package com.legal.analysis.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.legal.analysis.service.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EmbeddingServiceImpl implements EmbeddingService {

    private static final Logger logger = LoggerFactory.getLogger(EmbeddingServiceImpl.class);

    @Value("${embedding.api.url:https://api.openai.com/v1/embeddings}")
    private String apiUrl;

    @Value("${embedding.api.key:}")
    private String apiKey;

    @Value("${embedding.model:text-embedding-ada-002}")
    private String model;

    @Value("${embedding.dimension:1536}")
    private int dimension;

    private final RestTemplate restTemplate;

    public EmbeddingServiceImpl() {
        this.restTemplate = new RestTemplate();
    }

    @Override
    public float[] generateEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            logger.warn("空文本无法生成向量，返回零向量");
            return new float[dimension];
        }

        // 如果没有配置API密钥，返回模拟向量（用于测试）
        if (apiKey == null || apiKey.trim().isEmpty()) {
            logger.warn("未配置嵌入API密钥，返回模拟向量");
            return generateMockEmbedding(text);
        }

        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("input", text);
            requestBody.put("model", model);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 发送请求
            ResponseEntity<String> response = restTemplate.exchange(
                    apiUrl,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            // 解析响应
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                JSONArray dataArray = jsonResponse.getJSONArray("data");
                if (dataArray != null && !dataArray.isEmpty()) {
                    JSONObject firstData = dataArray.getJSONObject(0);
                    JSONArray embeddingArray = firstData.getJSONArray("embedding");

                    float[] embedding = new float[embeddingArray.size()];
                    for (int i = 0; i < embeddingArray.size(); i++) {
                        embedding[i] = embeddingArray.getFloatValue(i);
                    }

                    logger.info("成功生成向量，维度: {}", embedding.length);
                    return embedding;
                }
            }

            logger.error("嵌入API返回异常响应");
            return generateMockEmbedding(text);

        } catch (Exception e) {
            logger.error("调用嵌入API失败: {}", e.getMessage(), e);
            return generateMockEmbedding(text);
        }
    }

    @Override
    public List<float[]> generateEmbeddings(List<String> texts) {
        List<float[]> embeddings = new ArrayList<>();

        for (String text : texts) {
            embeddings.add(generateEmbedding(text));
        }

        return embeddings;
    }

    @Override
    public String embeddingToString(float[] embedding) {
        if (embedding == null || embedding.length == 0) {
            return "[]";
        }

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            if (i > 0) {
                sb.append(",");
            }
            sb.append(embedding[i]);
        }
        sb.append("]");

        return sb.toString();
    }

    @Override
    public float[] stringToEmbedding(String embeddingStr) {
        if (embeddingStr == null || embeddingStr.trim().isEmpty()) {
            return new float[0];
        }

        try {
            // 移除首尾的方括号
            String trimmed = embeddingStr.trim();
            if (trimmed.startsWith("[")) {
                trimmed = trimmed.substring(1);
            }
            if (trimmed.endsWith("]")) {
                trimmed = trimmed.substring(0, trimmed.length() - 1);
            }

            // 分割并转换
            String[] parts = trimmed.split(",");
            float[] embedding = new float[parts.length];

            for (int i = 0; i < parts.length; i++) {
                embedding[i] = Float.parseFloat(parts[i].trim());
            }

            return embedding;
        } catch (Exception e) {
            logger.error("解析向量字符串失败: {}", e.getMessage());
            return new float[0];
        }
    }

    /**
     * 生成模拟向量（用于测试，基于文本哈希码）
     */
    private float[] generateMockEmbedding(String text) {
        float[] embedding = new float[dimension];

        // 使用文本哈希值作为种子
        int seed = text.hashCode();
        java.util.Random random = new java.util.Random(seed);

        // 生成伪随机向量并归一化
        double norm = 0;
        for (int i = 0; i < dimension; i++) {
            embedding[i] = (float) (random.nextGaussian());
            norm += embedding[i] * embedding[i];
        }

        // 归一化向量
        norm = Math.sqrt(norm);
        for (int i = 0; i < dimension; i++) {
            embedding[i] /= norm;
        }

        logger.debug("生成模拟向量，维度: {}", dimension);
        return embedding;
    }
}
