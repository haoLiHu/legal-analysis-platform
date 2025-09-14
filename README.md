# 法律文件分析平台

## 项目简介

法律文件分析平台是一个专为律师设计的智能文档分析系统，支持上传PDF、Word、图片等格式的法律文档，通过RAG技术结合大模型，提供专业的法律风险分析和改进建议。

## 技术栈

### 后端技术栈
- **框架**: Spring Boot 3.3.4
- **数据库**: PostgreSQL + MyBatis-Plus
- **缓存**: Redis
- **认证**: JWT + Spring Security
- **API文档**: Swagger/OpenAPI 3.0
- **文档处理**: Apache POI + PDFBox

### 前端技术栈
- **框架**: Vue 3 + Vue CLI
- **UI组件**: Ant Design Vue
- **状态管理**: Pinia
- **HTTP客户端**: Axios
- **路由**: Vue Router

## 项目结构

```
legal-analysis-platform/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/legal/analysis/
│   │   │   │   ├── config/         # 配置类
│   │   │   │   ├── controller/     # 控制器层
│   │   │   │   ├── service/        # 服务层
│   │   │   │   ├── mapper/         # 数据访问层
│   │   │   │   ├── entity/         # 实体类
│   │   │   │   ├── dto/            # 数据传输对象
│   │   │   │   ├── vo/             # 视图对象
│   │   │   │   ├── utils/          # 工具类
│   │   │   │   └── exception/      # 异常处理
│   │   │   └── resources/
│   │   │       ├── application.yml # 配置文件
│   │   │       └── mapper/         # MyBatis映射文件
│   │   └── test/                   # 测试代码
│   └── pom.xml                     # Maven配置
└── frontend/                       # 前端项目
    ├── public/                     # 静态资源
    ├── src/
    │   ├── api/                    # API接口
    │   ├── assets/                 # 资源文件
    │   ├── components/             # 组件
    │   ├── router/                 # 路由配置
    │   ├── store/                  # 状态管理
    │   ├── utils/                  # 工具函数
    │   └── views/                  # 页面组件
    ├── package.json                # 依赖配置
    └── vue.config.js               # Vue配置
```

## 核心功能

1. **用户认证系统**
   - JWT令牌认证
   - 用户注册/登录
   - 权限控制

2. **文档管理**
   - 多格式文档上传（PDF、Word、图片）
   - 文档列表管理
   - 文档预览和下载

3. **智能分析**
   - 基于RAG的法律文档分析
   - 风险等级评估
   - 专业改进建议

4. **统一响应格式**
   ```json
   {
     "code": 200,
     "message": "操作成功",
     "data": {},
     "timestamp": "2024-01-15T10:30:00"
   }
   ```

## 环境要求

### 后端环境
- JDK 17+
- Maven 3.6+
- PostgreSQL 12+
- Redis 6+

### 前端环境
- Node.js 16+
- npm 7+

## 快速开始

### 后端启动

1. 确保PostgreSQL和Redis服务正在运行
2. 修改 `application.yml` 中的数据库连接配置
3. 运行后端应用：
```bash
cd backend
mvn spring-boot:run
```

### 前端启动

1. 安装依赖：
```bash
cd frontend
npm install
```

2. 启动开发服务器：
```bash
npm run serve
```

## API文档

启动后端服务后，访问 `http://localhost:8080/api/swagger-ui.html` 查看完整的API文档。

## 默认账户

- 用户名: admin
- 密码: admin123

## 开发说明

### 后端开发规范
- 控制器统一返回R类型响应
- 使用全局异常处理机制
- 遵循controller+service+mapper三层架构
- 使用MyBatis-Plus进行数据库操作

### 前端开发规范
- 使用Vue 3 Composition API
- 统一使用Ant Design Vue组件
- API请求通过axios封装
- 使用Pinia进行状态管理

## 注意事项

1. 这是脚手架代码，包含基础框架和示例页面
2. 文档分析功能需要集成具体的AI模型API
3. 数据库表结构需要根据业务需求设计
4. 生产环境部署前需要修改相关配置

## 许可证

MIT License