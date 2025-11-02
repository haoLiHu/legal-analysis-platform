# 开发计划快速参考指南

**生成日期**: 2025-10-29
**项目周期**: 4周 (2025-10-29 ~ 2025-11-26)
**目标**: 35% → 85%+ 完成度

---

## 📋 一页纸总结

### 4周目标

| Week | 主题 | 主要任务 | 交付物 |
|------|------|--------|--------|
| **W1** | Bug修复与基础 | admin登录、PDF/Word解析、向量搜索SQL | ✅ 可上传解析文件 |
| **W2** | RAG知识库 | Embedding、知识库索引、前端搜索 | ✅ 支持语义搜索 |
| **W3** | 大模型集成 | LangChain4j、AI分析、异步任务 | ✅ AI分析可用 |
| **W4** | 优化部署 | 前端展示、测试、Docker、性能优化 | ✅ 生产就绪 |

---

## 🎯 关键里程碑

```
M1 (2025-11-02)  ← Bug修复 + 文件解析完成
   ↓
M2 (2025-11-09)  ← RAG知识库完成
   ↓
M3 (2025-11-16)  ← AI分析功能完成
   ↓
M4 (2025-11-23)  ← 完整流程可用
   ↓
M5 (2025-11-26)  ← 生产就绪
```

---

## 📅 每周工作量

| 角色 | W1 | W2 | W3 | W4 | 总计 |
|------|----|----|----|----|------|
| 后端开发 | 40h | 40h | 50h | 20h | 150h |
| 前端开发 | 15h | 20h | 15h | 20h | 70h |
| 测试 | 5h | 5h | 10h | 20h | 40h |

---

## 🔴 W1优先级任务 (必须完成)

### Day 1-2 (10-29 ~ 10-30): Bug修复

**P0 - admin登录bug**
```
文件: UserServiceImpl.java:31-64
问题: admin用户ID为null，token验证失败
方案: 从数据库查询或在启动时创建admin用户
完成时间: 2h
```

### Day 3-4 (10-31 ~ 11-01): 文件解析

**P0 - PDF解析**
```
文件: PdfParseService.java
使用: Apache PDFBox (已引入)
代码行数: ~200行
完成时间: 3h
```

**P0 - Word解析**
```
文件: WordParseService.java
使用: Apache POI (已引入)
代码行数: ~250行
完成时间: 3h
```

### Day 5 (11-02): Mapper向量搜索

**P0 - 向量搜索SQL**
```
文件: LegalCorpusMapper.xml
SQL: pgvector相似度搜索
行数: ~50行
完成时间: 2h
```

---

## 🟡 W2关键任务

**P1 - EmbeddingService** (6h)
- 调用阿里云API
- 向量转字符串
- 批量处理

**P1 - 知识库索引** (4h)
- indexDocument实现
- 异步执行
- 向量保存

**P1 - 前端搜索UI** (4h)
- KnowledgeBase.vue
- 搜索表单
- 结果显示

---

## 🟠 W3关键任务

**P1 - LangChain4j集成** (4h)
- 添加依赖
- 配置模型
- RestTemplate

**P1 - AnalysisTaskService** (8h)
- 创建任务
- 异步分析
- 结果保存
- Prompt设计

**P1 - 前端分析结果** (4h)
- AnalysisResult.vue
- 轮询获取结果
- 结果展示

---

## 🟢 W4关键任务

**P2 - PDF导出** (4h)
- iText集成
- 报告模板
- API实现

**P2 - 单元测试** (8h)
- Service层
- Controller层
- 目标覆盖率85%+

**P2 - Docker化** (4h)
- Dockerfile编写
- docker-compose配置
- 启动脚本

---

## 🛠 技术栈快速查阅

### 后端依赖
```xml
<!-- 已有 -->
Spring Boot 3.1.5
MyBatis-Plus 3.5.3
PostgreSQL + Redis
Apache POI + PDFBox

<!-- 需要添加 -->
LangChain4j 0.27.0
Open AI SDK
Tesseract4j (OCR)
iText (PDF导出)
```

### 前端依赖
```json
{
  "vue": "^3.4.0",
  "vue-router": "^4.2.5",
  "pinia": "^2.1.7",
  "ant-design-vue": "^4.0.8",
  "axios": "^1.6.2"
}
```

### 配置覆盖

#### application.yml 关键配置
```yaml
server.port: 8080
spring.datasource: PostgreSQL 连接
spring.redis: Redis连接
jwt.secret: 签名密钥
embedding.api: 阿里云API配置
deepseek.api: DeepSeek API配置
```

#### vue.config.js 关键配置
```javascript
devServer.proxy: 代理到后端
devServer.port: 3000
```

---

## 📊 代码规模估算

| 模块 | 新增代码 | 测试代码 | 总计 |
|------|--------|--------|------|
| 文件解析 | 500行 | 150行 | 650行 |
| RAG知识库 | 800行 | 200行 | 1000行 |
| AI分析 | 700行 | 150行 | 850行 |
| 前端 | 1000行 | 200行 | 1200行 |
| **总计** | **3000行** | **700行** | **3700行** |

---

## ⚠️ 关键风险与缓解

| 风险 | 影响 | 缓解措施 |
|------|------|---------|
| API超时 | 分析失败 | 添加重试+超时配置 |
| 向量搜索慢 | 性能差 | pgvector索引+缓存 |
| 内存溢出 | 系统崩溃 | 流式处理+限制 |
| 第三方API不可用 | 功能中断 | 多provider支持 |

---

## 🚀 日常开发流程

### 环境启动

```bash
# 终端1: 后端
cd backend
mvn spring-boot:run

# 终端2: 前端
cd frontend
npm run dev

# 终端3: 数据库和缓存
docker-compose up -d

# 验证
curl http://localhost:8080/api/swagger-ui.html
```

### 代码提交

```bash
# 1. 创建特性分支
git checkout -b feature/w1-fix-admin-login

# 2. 提交代码
git add .
git commit -m "feat: 修复admin登录bug"

# 3. 推送
git push origin feature/w1-fix-admin-login

# 4. 创建PR并等待review
```

### 测试命令

```bash
# 后端测试
mvn test

# 后端单测(指定类)
mvn test -Dtest=UserServiceTest

# 前端测试
npm run lint
```

---

## 📞 应急联系

遇到问题时的优先级:

1. **代码问题** → 查看CLAUDE.md的架构说明
2. **技术方案** → 查看DEVELOPMENT_PLAN.md的技术方案部分
3. **代码示例** → 在对应周的计划中查找代码模板
4. **性能问题** → 参考第四周的性能优化部分

---

## 💾 文档索引

| 文档 | 用途 | 查看时机 |
|------|------|---------|
| **CLAUDE.md** | 项目整体架构 | 需要了解系统设计 |
| **CODE_ANALYSIS_REPORT.md** | 代码现状分析 | 需要理解当前实现 |
| **DEVELOPMENT_PLAN.md** | W1详细计划 | 执行第一周任务 |
| **DEVELOPMENT_PLAN_WEEK2-4.md** | W2-4详细计划 | 执行后续周任务 |
| **QUICK_START_GUIDE.md** | 快速参考(本文件) | 需要快速查询 |

---

## ✅ 质量保证清单

### 代码审查
- [ ] 代码遵循命名规范
- [ ] 注释完整清晰
- [ ] 没有硬编码
- [ ] 异常处理完善
- [ ] 日志记录充分

### 测试验证
- [ ] 单元测试通过
- [ ] 集成测试通过
- [ ] 手动测试通过
- [ ] 性能指标达成
- [ ] 没有高风险告警

### 文档完整性
- [ ] 代码注释完整
- [ ] API文档完善
- [ ] README更新
- [ ] 部署文档备好

---

## 🎓 学习资源

开发过程中需要的技术:

1. **LangChain4j**
   - 官网: langchain4j.dev
   - DeepSeek集成示例在DEVELOPMENT_PLAN_WEEK2-4.md

2. **PostgreSQL pgvector**
   - 官网: github.com/pgvector/pgvector
   - SQL示例在DEVELOPMENT_PLAN.md W2部分

3. **Spring Boot Async**
   - 官网: spring.io
   - 配置示例在CLAUDE.md或代码中

4. **MyBatis XML映射**
   - 官网: mybatis.org
   - 向量搜索SQL示例在DEVELOPMENT_PLAN.md

---

## 📈 进度追踪模板

每天/每周填写:

```
日期: 2025-10-29
任务: 修复admin登录
完成度: 100% / 50% / 0%
工作时间: 2h
遇到的问题: ...
明天计划: ...
```

---

## 🔗 关键API端点速查

### 认证API
```
POST   /api/auth/login           # 用户登录
POST   /api/auth/register        # 用户注册
GET    /api/auth/userinfo        # 获取用户信息
```

### 文档API
```
POST   /api/document/upload      # 上传文档
GET    /api/document/list        # 文档列表
GET    /api/document/{id}        # 文档详情
DELETE /api/document/{id}        # 删除文档
POST   /api/document/{id}/analyze # 分析文档
GET    /api/document/{id}/analysis # 获取分析结果
```

### 知识库API
```
POST   /api/knowledge/search           # 语义搜索
POST   /api/knowledge/search-by-category # 分类搜索
POST   /api/knowledge/{id}/index       # 索引文档
POST   /api/knowledge/reindex-all      # 重新索引
```

### 仪表板API
```
GET    /api/dashboard/stats     # 获取统计数据
```

---

**最后更新**: 2025-10-29
**下一步**: 明天开始执行W1第一天的任务！

Good luck! 🚀
