# CLAUDE.md

本文件为 Claude Code (claude.ai/code) 在此代码仓库中工作时提供指导。

## 项目概述

这是一个法律文档分析平台,采用 Spring Boot 后端和 Vue 3 前端。该应用允许律师上传法律文档(PDF、Word、图片),并使用 RAG(检索增强生成)技术获得 AI 驱动的风险评估和改进建议分析。

## 常用命令

### 后端 (Spring Boot + Maven)
```bash
# 开发和构建
mvn spring-boot:run          # 启动开发服务器 (端口 8080)
mvn clean package           # 构建应用
mvn test                    # 运行所有测试
mvn test -Dtest=ClassName   # 运行指定测试类
mvn clean install          # 清理构建并安装依赖

# API 文档
# 访问 Swagger UI: http://localhost:8080/api/swagger-ui.html
```

### 前端 (Vue 3 + npm)
```bash
# 开发
npm run dev                 # 启动开发服务器并自动打开浏览器 (端口 3000)
npm run serve              # 启动开发服务器但不自动打开浏览器
npm run build              # 生产环境构建
npm run lint               # 运行 ESLint 代码检查
```

## 架构概览

**Monorepo 结构:**
- `backend/` - Spring Boot REST API 应用
- `frontend/` - Vue 3 单页应用
- 每个子项目都有自己的 CLAUDE.md 详细指导文件

### 后端架构 (Spring Boot)
- **框架**: Spring Boot 3.3.4 with Java 17
- **安全**: JWT 认证 + Spring Security
- **数据库**: PostgreSQL with MyBatis-Plus ORM
- **缓存**: Redis with Lettuce 客户端
- **文档**: Swagger/OpenAPI 3.0
- **文件处理**: Apache POI (Word) + PDFBox (PDF)

**包结构**: `com.legal.analysis` 采用标准三层架构:
- Controllers 处理 HTTP 请求,返回 `R<T>` 包装响应
- Services 包含业务逻辑,支持 `@Transactional` 事务
- Mappers 使用 MyBatis-Plus 进行数据库操作
- 所有实体继承 `BaseEntity` 以自动管理时间戳和软删除

### 前端架构 (Vue 3)
- **框架**: Vue 3 with Composition API
- **UI 组件**: Ant Design Vue 4
- **状态管理**: Pinia stores with localStorage 持久化
- **HTTP 客户端**: Axios 自动注入 JWT token
- **样式**: SCSS 自动导入全局变量

**核心特性**:
- JWT 认证流程与路由守卫
- 代理转发到后端 API (`http://localhost:8080/api`)
- 使用 `meta.requiresAuth` 保护路由
- 支持中文界面

## 开发流程

1. **环境配置**:
   - 后端: 必须运行 PostgreSQL (端口 5432) + Redis (端口 6379)
   - 前端: 开发时自动代理到后端

2. **服务端口**:
   - 后端: `http://localhost:8080/api`
   - 前端: `http://localhost:3000`
   - Swagger UI: `http://localhost:8080/api/swagger-ui.html`

3. **认证**: 默认凭据 - 用户名: `admin`, 密码: `admin123`

## 关键集成点

- 前端开发代理将 `/api/*` 请求转发到后端
- 后端使用 `/api` 作为上下文路径提供 API 服务
- JWT tokens 存储在 localStorage,自动随请求发送
- 文件上传使用 multipart/form-data 格式
- 所有 API 响应遵循标准化的 `R<T>` 包装格式

## 数据库模式说明

- 通过 `deleted` 字段和 `@TableLogic` 实现软删除
- 使用 `IdType.AUTO` 自增主键
- 通过 MyBatis-Plus 字段处理器自动管理时间戳
- 数据库 snake_case 列名映射到 Java camelCase 字段