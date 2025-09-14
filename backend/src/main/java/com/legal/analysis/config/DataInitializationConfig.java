package com.legal.analysis.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializationConfig {

    // 暂时禁用数据初始化以解决启动问题
    /*
    @Autowired
    private UserService userService;

    @Bean
    public ApplicationRunner initializeData() {
        return args -> {
            // 创建默认管理员账户
            userService.createDefaultAdmin();
        };
    }
    */
}