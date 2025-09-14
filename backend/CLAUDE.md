# CLAUDE.md

此文件为Claude Code (claude.ai/code)在此代码库中工作提供指导。

## 项目概述

这是法律文件分析平台的后端，基于Spring Boot构建的智能法律文档分析应用。平台支持上传PDF、Word和图片格式的法律文档，通过RAG技术结合大模型提供专业的法律风险分析和改进建议。

## 命令

### 构建和运行
```bash
# 以开发模式运行应用
mvn spring-boot:run

# 构建项目
mvn clean package

# 运行测试
mvn test

# 运行指定类的测试
mvn test -Dtest=ClassName

# 清理并重新构建
mvn clean install
```

### 数据库操作
- 应用使用PostgreSQL，支持自动更新表结构（`ddl-auto: update`）
- MyBatis-Plus处理数据库操作，支持自动建表
- Redis用于缓存和会话管理

## 架构概述

### 技术栈
- **框架**: Spring Boot 3.3.4 + Java 17
- **安全认证**: JWT + Spring Security
- **数据库**: PostgreSQL + MyBatis-Plus ORM
- **缓存**: Redis + Lettuce客户端
- **API文档**: Swagger/OpenAPI 3.0
- **文件处理**: Apache POI（Word）+ PDFBox（PDF）

### 包结构
```
com.legal.analysis/
├── config/          # 配置类（安全、JWT、Redis等）
├── controller/      # REST控制器
├── service/         # 业务逻辑层
├── mapper/          # 数据访问层（MyBatis-Plus）
├── entity/          # JPA实体类，继承BaseEntity
├── dto/            # 数据传输对象
├── vo/             # 视图对象
├── utils/          # 工具类（JWT、响应包装器）
└── exception/      # 全局异常处理
```

### 核心架构模式

**响应包装器**: 所有API响应使用`R<T>`工具类：
```java
// 成功响应
R.success(data)
R.success("message", data)

// 错误响应  
R.error("message")
R.error(code, "message")
```

**基础实体模式**: 所有实体继承`BaseEntity`，提供：
- 自动生成ID（`@TableId(type = IdType.AUTO)`）
- 自动时间戳（`createTime`、`updateTime`）
- 逻辑删除支持（`deleted`字段 + `@TableLogic`）

**三层架构**:
- 控制器处理HTTP请求/响应
- 服务层包含业务逻辑
- 映射器使用MyBatis-Plus处理数据库操作

**JWT认证流程**:
- `JwtAuthenticationFilter`拦截请求
- `JwtUtils`处理令牌生成/验证
- `SecurityConfig`定义安全规则和CORS配置

## 配置

### 环境变量
应用支持以下环境变量：
- `DB_USERNAME`: 数据库用户名（默认: postgres）
- `DB_PASSWORD`: 数据库密码（默认: 123456）
- `REDIS_PASSWORD`: Redis密码（可选）
- `JWT_SECRET`: JWT签名密钥
- `FILE_UPLOAD_PATH`: 文件上传目录（默认: ./uploads/）

### 关键配置文件
- `application.yml`: 主配置文件，包含数据库、Redis、JWT和文件上传设置
- 安全许可路径: `/api/auth/**`、`/api/public/**`、`/swagger-ui/**`、`/actuator/**`
- 文件上传限制: 100MB
- JWT过期时间: 24小时

### 开发环境设置
1. 确保PostgreSQL（localhost:5432）和Redis（localhost:6379）正在运行
2. 数据库`legal_analysis`将自动创建
3. 默认服务器运行在8080端口，上下文路径为`/api`
4. Swagger UI地址: `http://localhost:8080/api/swagger-ui.html`

## 开发指南

### 控制器开发
- 使用`@RestController`注解
- 所有方法应返回`R<T>`响应包装器
- 使用`@Valid`和验证注解实现适当的验证
- 需要时使用`@PreAuthorize`进行方法级安全控制

### 服务开发  
- 业务逻辑应位于服务层
- 对需要一致性的数据库操作使用`@Transactional`
- 使用`BusinessException`实现适当的异常处理

### 实体开发
- 继承`BaseEntity`以获得自动时间戳和逻辑删除支持
- 使用MyBatis-Plus注解（`@TableName`、`@TableField`等）
- Java字段遵循驼峰命名（自动映射到数据库的蛇形命名）

### 错误处理
- 对业务逻辑错误使用`BusinessException`
- 全局异常处理在`GlobalExceptionHandler`中实现
- 所有异常返回标准化的`R<T>`错误响应

### 安全注意事项
- 所有需认证的端点都需要JWT令牌
- CORS配置在开发环境中允许所有源
- 密码使用BCrypt加密
- 认证错误返回适当的HTTP状态码（401、403）

## 数据库模式说明
- 使用逻辑删除（软删除）通过`deleted`字段
- 通过`IdType.AUTO`自动递增主键
- 通过MyBatis-Plus字段填充处理器自动管理时间戳
- 数据库蛇形命名列映射到Java驼峰命名字段