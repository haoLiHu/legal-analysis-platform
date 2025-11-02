package com.legal.analysis.config;

import com.legal.analysis.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class DataInitializationConfig {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializationConfig.class);

    @Autowired
    private UserService userService;

    @Bean
    public ApplicationRunner initializeData() {
        return args -> {
            try {
                // 创建默认管理员账户
                userService.createDefaultAdmin();
                logger.info("数据初始化完成");
            } catch (Exception e) {
                logger.error("数据初始化失败: {}", e.getMessage(), e);
            }
        };
    }
}