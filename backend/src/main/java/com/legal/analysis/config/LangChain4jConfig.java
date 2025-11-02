package com.legal.analysis.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * LangChain4j 配置类
 * 配置AI模型（支持OpenAI兼容的API，如DeepSeek）
 */
@Configuration
public class LangChain4jConfig {

    @Value("${ai.model.api-key:}")
    private String apiKey;

    @Value("${ai.model.api-url:https://api.deepseek.com/v1}")
    private String apiUrl;

    @Value("${ai.model.model-name:deepseek-chat}")
    private String modelName;

    @Value("${ai.model.temperature:0.7}")
    private Double temperature;

    @Value("${ai.model.max-tokens:2000}")
    private Integer maxTokens;

    /**
     * 创建ChatLanguageModel Bean
     * 用于与AI模型交互
     */
    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(apiUrl)
                .modelName(modelName)
                .temperature(temperature)
                .maxTokens(maxTokens)
                .timeout(java.time.Duration.ofSeconds(30))
                .build();
    }
}
