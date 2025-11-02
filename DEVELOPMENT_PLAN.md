# 法律文档分析平台 - 详细开发计划

**计划起始日期**: 2025-10-29
**预计完成日期**: 2025-11-26 (4周)
**目标**: 从35%完成度提升到85%+，实现完整的RAG + AI分析功能
**团队规模**: 2-3人(1个后端开发，1个前端开发，可选1个测试)

---

## 第一部分：整体规划与里程碑

### 1.1 项目目标

```
当前状态: 35-40%完成度
  ├─ Phase 1: ✅ 90% (基础功能)
  ├─ Phase 2: ⚠️ 60% (文件解析)
  ├─ Phase 3: ⚠️ 30% (RAG知识库)
  ├─ Phase 4: ❌ 0% (大模型集成)
  ├─ Phase 5: ⚠️ 20% (分析任务)
  ├─ Phase 6: ⚠️ 25% (前端展示)
  ├─ Phase 7: ❌ 0% (日志审计)
  └─ Phase 8: ⚠️ 20% (测试部署)

目标状态: 85%+完成度
  ├─ Phase 1: ✅ 100% ✓
  ├─ Phase 2: ✅ 100% ✓ (重点)
  ├─ Phase 3: ✅ 90% ✓ (重点)
  ├─ Phase 4: ✅ 85% ✓ (重点)
  ├─ Phase 5: ✅ 85% ✓ (重点)
  ├─ Phase 6: ✅ 80% ✓ (重点)
  ├─ Phase 7: ✅ 50% (可选)
  └─ Phase 8: ✅ 70% ✓ (部分)
```

### 1.2 关键里程碑

| 里程碑 | 目标 | 完成时间 | 交付物 |
|--------|------|---------|--------|
| **M1: Bug修复** | 修复admin登录、完成文件解析实现 | 2025-11-02 | 可以正常上传和解析文件 |
| **M2: RAG完成** | 完成知识库索引和向量搜索 | 2025-11-09 | 支持语义检索 |
| **M3: AI集成** | 集成LangChain4j和大模型 | 2025-11-16 | AI风险分析功能可用 |
| **M4: 完整流程** | 端到端分析功能可用 | 2025-11-23 | 支持完整分析流程 |
| **M5: 测试部署** | 单测覆盖、Docker化、性能优化 | 2025-11-26 | 生产就绪 |

---

## 第二部分：第一周 (2025-10-29 ~ 2025-11-02) - 紧急修复与基础实现

**目标**: 修复关键bug，完成文件解析实现，建立稳定基础

### 周一 (10-29): 需求分析与环境准备

#### 09:00-10:00 - 项目启动会议
```
参与人员: 全体开发人员
议程:
  1. 讲解当前项目状态和问题
  2. 分配开发任务
  3. 明确开发规范和流程
  4. 确认开发工具和环境
```

#### 10:00-12:00 - 环境搭建验证
**后端开发**:
```bash
# 1. 克隆最新代码
git clone <repo> legal-analysis-platform
cd legal-analysis-platform/backend

# 2. 验证Java和Maven环境
java -version          # JDK 17+
mvn -version           # Maven 3.6+

# 3. 启动PostgreSQL和Redis
# Windows: 使用WSL2或Docker
docker run -d --name postgres -e POSTGRES_PASSWORD=123456 -p 5432:5432 postgres:15
docker run -d --name redis -p 6379:6379 redis:latest

# 4. 创建数据库和用户
psql -U postgres -h localhost -c "CREATE USER legal_user WITH PASSWORD '123456';"
psql -U postgres -h localhost -c "CREATE DATABASE legal_analysis OWNER legal_user;"

# 5. 编译和运行后端
mvn clean package
mvn spring-boot:run

# 6. 验证启动
curl http://localhost:8080/api/swagger-ui.html
```

**前端开发**:
```bash
# 1. 进入前端目录
cd ../frontend

# 2. 验证Node版本
node -v     # 16+ 推荐 18+
npm -v      # 7+

# 3. 安装依赖
npm install

# 4. 启动开发服务器
npm run dev

# 5. 访问前端
# 浏览器打开: http://localhost:3000
```

#### 14:00-17:00 - Bug分析与解决方案设计

**Bug 1: admin用户登录问题** 🔴
```
位置: backend/src/main/java/com/legal/analysis/service/impl/UserServiceImpl.java:33-57

问题分析:
  - admin登录时创建临时User对象
  - 该对象ID为null
  - 生成JWT token时: jwtUtils.generateToken(user.getId(), ...)
  - token验证失败，因为userId为null

解决方案:
  方案A: 从数据库查询admin用户 (推荐)
    优点: 与普通用户流程一致，安全性更好
    缺点: 需要admin用户已创建

  方案B: 预设admin的ID
    优点: 简单快速
    缺点: 硬编码，不灵活

  选择: 方案A + 在启动时创建默认admin
```

**Bug 2: PDF/Word解析器空实现** 🔴
```
位置: backend/src/main/java/com/legal/analysis/service/parse/

问题分析:
  - PdfParseService.extractText() -> 返回null或空
  - WordParseService.extractText() -> 返回null或空
  - 导致文件解析失败

解决方案:
  使用Apache POI和PDFBox库:
  - PDF: PDFBox (pom.xml已引入)
  - Word: Apache POI (pom.xml已引入)
  - 实现文本提取和清洗
```

**Bug 3: Mapper自定义方法缺失** 🔴
```
位置: backend/src/main/java/com/legal/analysis/mapper/LegalCorpusMapper.java

缺失方法:
  1. searchBySimilarity(String embedding, int topK)
  2. searchBySimilarityWithCategory(String embedding, String category, int topK)
  3. updateEmbedding(Long id, String embedding)

解决方案:
  1. 编写MyBatis XML映射文件
  2. 使用PostgreSQL的pgvector扩展
  3. 向量相似度查询SQL
```

#### 17:00-18:00 - 技术方案评审

**会议内容**:
```
参与人员: 开发负责人 + 技术人员
审查:
  1. 三个bug的修复方案
  2. 代码规范和命名规则
  3. 提交代码的流程
  4. 明天的具体分工
```

---

### 周二 (10-30): Bug修复 - admin登录 + PDF解析

#### 08:00-12:00 - Bug修复1: admin用户登录

**任务分配**: 后端主要开发 (2人，1人主导，1人review)

**详细步骤**:

**Step 1: 修改UserService接口** (30分钟)
```java
// 文件: backend/src/main/java/com/legal/analysis/service/UserService.java

// 添加新方法
public interface UserService {
    // ... 现有方法 ...

    /**
     * 创建默认管理员账户(仅在不存在时)
     */
    void createDefaultAdminIfNotExists();

    /**
     * 获取admin用户的ID
     */
    Long getAdminUserId();
}
```

**Step 2: 修改UserServiceImpl实现** (1小时)
```java
// 文件: backend/src/main/java/com/legal/analysis/service/impl/UserServiceImpl.java

@Override
public LoginResponse login(LoginRequest request) {
    User user;

    // 统一从数据库查询用户
    user = findByUsername(request.getUsername());

    if (user == null) {
        // 用户不存在
        throw new BusinessException("用户名或密码错误");
    }

    // 验证密码
    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
        throw new BusinessException("用户名或密码错误");
    }

    // 检查用户状态
    if (user.getStatus() != 1) {
        throw new BusinessException("账户已被禁用");
    }

    // 生成JWT令牌 (使用真实的user.id)
    String token = jwtUtils.generateToken(user.getId(), user.getUsername());

    return new LoginResponse(
        token,
        user.getId(),
        user.getUsername(),
        user.getRealName()
    );
}

@Override
@Transactional
public void createDefaultAdminIfNotExists() {
    User existingAdmin = findByUsername("admin");
    if (existingAdmin == null) {
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRealName("系统管理员");
        admin.setEmail("admin@legal.com");
        admin.setStatus(1);
        userMapper.insert(admin);
        logger.info("已创建默认管理员账户");
    }
}
```

**Step 3: 修改应用启动类** (30分钟)
```java
// 文件: backend/src/main/java/com/legal/analysis/LegalAnalysisApplication.java

@SpringBootApplication
public class LegalAnalysisApplication {

    public static void main(String[] args) {
        SpringApplication.run(LegalAnalysisApplication.class, args);
    }
}

// 添加初始化Bean
@Configuration
public class StartupConfiguration {

    @Bean
    public CommandLineRunner initAdmin(UserService userService) {
        return args -> {
            userService.createDefaultAdminIfNotExists();
        };
    }
}
```

**Step 4: 测试** (30分钟)
```bash
# 1. 启动后端
mvn spring-boot:run

# 2. 验证admin用户已创建
# 检查数据库
psql -U legal_user -d legal_analysis -c "SELECT * FROM users;"

# 3. 使用Postman或curl测试登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'

# 期望响应:
# {
#   "code": 200,
#   "message": "登录成功",
#   "data": {
#     "token": "eyJhbGc...",
#     "id": 1,
#     "username": "admin",
#     "realName": "系统管理员"
#   }
# }
```

**Step 5: 代码review与提交** (30分钟)
```bash
git add backend/src/main/java/com/legal/analysis/service/
git add backend/src/main/java/com/legal/analysis/config/
git commit -m "fix: 修复admin用户登录问题，确保token生成时使用真实用户ID"
git push origin main
```

#### 13:00-17:00 - Bug修复2: PDF文件解析

**任务分配**: 后端开发 (主要任务)

**详细步骤**:

**Step 1: 添加依赖** (已在pom.xml中)
```xml
<!-- PDFBox for PDF parsing -->
<dependency>
    <groupId>org.apache.pdfbox</groupId>
    <artifactId>pdfbox</artifactId>
    <version>2.0.30</version>
</dependency>

<!-- Tesseract for OCR (可选，暂使用伪实现) -->
<dependency>
    <groupId>net.sourceforge.tess4j</groupId>
    <artifactId>tess4j</artifactId>
    <version>5.10.0</version>
</dependency>
```

**Step 2: 实现PdfParseService** (1.5小时)
```java
// 文件: backend/src/main/java/com/legal/analysis/service/parse/PdfParseService.java

package com.legal.analysis.service.parse;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.io.File;
import java.io.IOException;

@Service
public class PdfParseService {

    private static final Logger logger = LoggerFactory.getLogger(PdfParseService.class);

    /**
     * 从PDF提取文本
     */
    public String extractText(File file) {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("PDF文件不存在: " +
                (file != null ? file.getAbsolutePath() : "null"));
        }

        try (PDDocument document = PDDocument.load(file)) {
            if (document.isEncrypted()) {
                logger.warn("PDF文件已加密，尝试使用空密码打开");
                document.setAllSecurityToBeRemoved(true);
            }

            PDFTextStripper textStripper = new PDFTextStripper();
            // 设置提取范围(所有页面)
            textStripper.setStartPage(0);
            textStripper.setEndPage(document.getNumberOfPages());

            String text = textStripper.getText(document);

            logger.info("PDF文本提取成功，页数: {}, 文本长度: {}",
                document.getNumberOfPages(), text.length());

            return text;

        } catch (IOException e) {
            logger.error("PDF文本提取失败", e);
            throw new RuntimeException("PDF解析失败: " + e.getMessage(), e);
        }
    }

    /**
     * 清洗PDF提取的文本
     */
    public String cleanText(String rawText) {
        if (rawText == null || rawText.isEmpty()) {
            return "";
        }

        // 1. 移除多余空格和换行
        String cleaned = rawText.replaceAll("\\s+", " ");

        // 2. 移除特殊字符(保留中文、英文、数字、常见标点)
        cleaned = cleaned.replaceAll("[^\\u4e00-\\u9fa5a-zA-Z0-9\\s，。！？；：""''（）【】—·]", "");

        // 3. 分割成句子，去掉过短的
        String[] sentences = cleaned.split("(?<=[。！？；])|(?<=[.!?;])");
        StringBuilder result = new StringBuilder();

        for (String sentence : sentences) {
            String trimmed = sentence.trim();
            if (trimmed.length() > 2) {  // 保留长度 > 2 的句子
                result.append(trimmed).append("\n");
            }
        }

        logger.debug("PDF文本清洗完成，原始长度: {}, 清洗后长度: {}",
            rawText.length(), result.length());

        return result.toString().trim();
    }
}
```

**Step 3: 实现WordParseService** (1.5小时)
```java
// 文件: backend/src/main/java/com/legal/analysis/service/parse/WordParseService.java

package com.legal.analysis.service.parse;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

@Service
public class WordParseService {

    private static final Logger logger = LoggerFactory.getLogger(WordParseService.class);

    /**
     * 从Word文件(doc/docx)提取文本
     */
    public String extractText(File file) {
        if (file == null || !file.exists()) {
            throw new IllegalArgumentException("Word文件不存在");
        }

        String filename = file.getName().toLowerCase();

        if (filename.endsWith(".docx")) {
            return extractTextFromDocx(file);
        } else if (filename.endsWith(".doc")) {
            return extractTextFromDoc(file);
        } else {
            throw new IllegalArgumentException("不支持的Word格式: " + filename);
        }
    }

    /**
     * 从.docx文件提取文本(Office 2007+)
     */
    private String extractTextFromDocx(File file) {
        StringBuilder text = new StringBuilder();

        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument document = new XWPFDocument(fis)) {

            // 提取段落
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String para = paragraph.getText();
                if (para != null && !para.trim().isEmpty()) {
                    text.append(para).append("\n");
                }
            }

            // 提取表格
            for (XWPFTable table : document.getTables()) {
                for (XWPFTableRow row : table.getRows()) {
                    for (XWPFTableCell cell : row.getTableCells()) {
                        String cellText = cell.getText();
                        if (cellText != null && !cellText.trim().isEmpty()) {
                            text.append(cellText).append("\t");
                        }
                    }
                    text.append("\n");
                }
            }

            logger.info("DOCX文本提取成功，长度: {}", text.length());
            return text.toString();

        } catch (IOException e) {
            logger.error("DOCX文本提取失败", e);
            throw new RuntimeException("DOCX解析失败: " + e.getMessage(), e);
        }
    }

    /**
     * 从.doc文件提取文本(Office 97-2003)
     */
    private String extractTextFromDoc(File file) {
        try (FileInputStream fis = new FileInputStream(file);
             HWPFDocument document = new HWPFDocument(fis)) {

            WordExtractor extractor = new WordExtractor(document);
            String text = extractor.getText();
            extractor.close();

            logger.info("DOC文本提取成功，长度: {}", text.length());
            return text;

        } catch (IOException e) {
            logger.error("DOC文本提取失败", e);
            throw new RuntimeException("DOC解析失败: " + e.getMessage(), e);
        }
    }

    /**
     * 清洗Word提取的文本
     */
    public String cleanText(String rawText) {
        if (rawText == null || rawText.isEmpty()) {
            return "";
        }

        // 1. 移除特殊控制字符
        String cleaned = rawText.replaceAll("[\\u0000-\\u001f]", "");

        // 2. 合并多个空格
        cleaned = cleaned.replaceAll(" {2,}", " ");

        // 3. 移除多余换行
        cleaned = cleaned.replaceAll("\\n{2,}", "\n");

        // 4. 移除页码等特殊内容
        cleaned = cleaned.replaceAll("^\\s*第\\s*\\d+\\s*页.*", "");

        logger.debug("Word文本清洗完成，原始长度: {}, 清洗后长度: {}",
            rawText.length(), cleaned.length());

        return cleaned.trim();
    }
}
```

**Step 4: 更新FileParseService调用** (30分钟)
```java
// 验证FileParseService中的调用逻辑已正确
// 确保extractTextByFileType和cleanTextByFileType方法正常工作
```

**Step 5: 测试** (1小时)
```bash
# 1. 创建测试文件
# 使用Swagger UI或Postman上传PDF/Word文件

# 2. 验证解析结果
# 检查数据库中的file_parse_result表

# 3. 日志验证
# 查看应用日志中的解析过程

# 测试用例:
# - 上传简单PDF文件
# - 上传复杂PDF文件(含表格、图片)
# - 上传DOCX文件
# - 上传DOC文件
# - 验证文本提取是否正确
# - 验证文本清洗是否有效
```

---

### 周三 (10-31): Word解析完成 + Mapper向量搜索实现

#### 08:00-10:00 - Word解析测试与优化

**后端开发**: 完成Word解析的全面测试 (1人)

```bash
# 1. 准备测试数据
# - 创建简单Word文档
# - 创建包含表格的Word文档
# - 创建包含图片的Word文档

# 2. 运行测试
mvn test -Dtest=WordParseServiceTest

# 3. 性能测试
# 使用不同大小的文件测试解析时间

# 4. 异常处理测试
# - 损坏的文件
# - 加密的文件
# - 极大的文件
```

#### 10:00-17:00 - Mapper向量搜索实现

**任务分配**: 后端开发 (需要SQL专业知识)

**详细步骤**:

**Step 1: 了解PostgreSQL pgvector扩展** (30分钟)

```sql
-- pgvector是PostgreSQL的向量相似度搜索扩展
-- 支持多种距离度量: L2(欧氏距离), IP(内积), cosine(余弦相似度)

-- 创建extension
CREATE EXTENSION IF NOT EXISTS vector;

-- 检查版本
SELECT version();
```

**Step 2: 创建MyBatis XML映射文件** (1.5小时)

```xml
<!-- 文件: backend/src/main/resources/mapper/LegalCorpusMapper.xml -->
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">

<mapper namespace="com.legal.analysis.mapper.LegalCorpusMapper">

    <!-- 向量相似度搜索 - 不分类 -->
    <select id="searchBySimilarity" resultType="com.legal.analysis.entity.LegalCorpus">
        SELECT
            id, title, content, source, category, tags,
            chunk_index, parent_id, embedding,
            create_time, update_time, deleted,
            (embedding <-> #{embedding}::vector) as distance
        FROM legal_corpus
        WHERE deleted = 0
        ORDER BY distance
        LIMIT #{topK}
    </select>

    <!-- 向量相似度搜索 - 带分类过滤 -->
    <select id="searchBySimilarityWithCategory" resultType="com.legal.analysis.entity.LegalCorpus">
        SELECT
            id, title, content, source, category, tags,
            chunk_index, parent_id, embedding,
            create_time, update_time, deleted,
            (embedding <-> #{embedding}::vector) as distance
        FROM legal_corpus
        WHERE deleted = 0
          AND category = #{category}
        ORDER BY distance
        LIMIT #{topK}
    </select>

    <!-- 更新向量字段 -->
    <update id="updateEmbedding">
        UPDATE legal_corpus
        SET embedding = #{embedding}::vector,
            update_time = NOW()
        WHERE id = #{id}
    </update>

    <!-- 批量更新向量 -->
    <update id="batchUpdateEmbedding">
        UPDATE legal_corpus
        SET embedding = CAST(#{embedding} AS vector),
            update_time = NOW()
        WHERE id = #{id}
    </update>

</mapper>
```

**Step 3: 定义Mapper接口方法** (30分钟)

```java
// 文件: backend/src/main/java/com/legal/analysis/mapper/LegalCorpusMapper.java

package com.legal.analysis.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.legal.analysis.entity.LegalCorpus;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import java.util.List;

public interface LegalCorpusMapper extends BaseMapper<LegalCorpus> {

    /**
     * 向量相似度搜索(不分类)
     *
     * @param embedding 查询向量字符串(如: "[0.1,0.2,0.3,...]")
     * @param topK 返回结果数量
     * @return 按相似度排序的语料库列表
     */
    List<LegalCorpus> searchBySimilarity(
        @Param("embedding") String embedding,
        @Param("topK") int topK
    );

    /**
     * 向量相似度搜索(带分类过滤)
     *
     * @param embedding 查询向量字符串
     * @param category 分类(如: "合同法", "民法典")
     * @param topK 返回结果数量
     * @return 按相似度排序的语料库列表
     */
    List<LegalCorpus> searchBySimilarityWithCategory(
        @Param("embedding") String embedding,
        @Param("category") String category,
        @Param("topK") int topK
    );

    /**
     * 更新向量字段
     *
     * @param id 语料库ID
     * @param embedding 向量字符串(如: "[0.1,0.2,0.3,...]")
     * @return 更新行数
     */
    int updateEmbedding(
        @Param("id") Long id,
        @Param("embedding") String embedding
    );
}
```

**Step 4: 在PostgreSQL中启用pgvector** (30分钟)

```bash
# 1. 在Docker中启用pgvector
# 方案A: 使用包含pgvector的镜像
docker run -d \
  --name postgres-pgvector \
  -e POSTGRES_USER=legal_user \
  -e POSTGRES_PASSWORD=123456 \
  -e POSTGRES_DB=legal_analysis \
  -p 5432:5432 \
  ankane/pgvector:latest

# 2. 或者在现有PostgreSQL中安装
docker exec postgres psql -U postgres -c "CREATE EXTENSION IF NOT EXISTS vector;"

# 3. 验证安装
docker exec postgres psql -U postgres -c "SELECT version();" | grep vector
```

**Step 5: 修改数据库表结构** (30分钟)

```sql
-- 连接到legal_analysis数据库
\c legal_analysis

-- 修改legal_corpus表, 支持pgvector
-- 注意: 如果embedding字段已存在，需要先删除后重新创建

ALTER TABLE legal_corpus
  ALTER COLUMN embedding TYPE vector(1536) USING embedding::vector;

-- 创建向量索引以提升搜索性能
CREATE INDEX IF NOT EXISTS idx_legal_corpus_embedding
  ON legal_corpus USING ivfflat (embedding vector_cosine_ops)
  WITH (lists = 100);

-- 验证
\d legal_corpus
```

**Step 6: 测试向量搜索** (1小时)

```bash
# 1. 编写测试SQL
psql -U legal_user -d legal_analysis << EOF
-- 测试数据: 插入示例向量
INSERT INTO legal_corpus (title, content, source, category, embedding)
VALUES (
  '合同法基本原则',
  '合同是平等主体的自然人、法人、其他组织之间设立、变更、终止民事权利义务关系的协议。',
  '民法典',
  '合同法',
  '[0.1, 0.2, 0.3, ..., 0.0]'::vector
);

-- 测试查询: 向量相似度搜索
SELECT id, title, content,
       (embedding <-> '[0.1, 0.2, 0.3, ..., 0.0]'::vector) as distance
FROM legal_corpus
WHERE deleted = 0
ORDER BY distance
LIMIT 5;
EOF

# 2. 运行Java测试
mvn test -Dtest=LegalCorpusMapperTest
```

---

### 周四-周五 (11-01 ~ 11-02): 集成测试 + 文本分块实现

#### 周四上午: E2E集成测试

```bash
# 1. 启动完整系统
# 终端1: 后端
cd backend && mvn spring-boot:run

# 终端2: 前端
cd frontend && npm run dev

# 终端3: 测试
# 运行以下场景

# 场景1: 用户登录 -> 上传PDF -> 解析 -> 查看解析结果
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 场景2: 前端上传文件并验证

# 场景3: 查询解析结果
curl http://localhost:8080/api/document/1/parse-result \
  -H "Authorization: Bearer <token>"
```

#### 周四下午 - 周五: 文本分块实现

**任务**: 实现TextChunkService的文本分块逻辑

```java
// 文件: backend/src/main/java/com/legal/analysis/service/impl/TextChunkServiceImpl.java

package com.legal.analysis.service.impl;

import com.legal.analysis.entity.LegalCorpus;
import com.legal.analysis.mapper.LegalCorpusMapper;
import com.legal.analysis.service.TextChunkService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TextChunkServiceImpl implements TextChunkService {

    private static final Logger logger = LoggerFactory.getLogger(TextChunkServiceImpl.class);
    private static final int CHUNK_SIZE = 512;  // 每个分块的字符数
    private static final int CHUNK_OVERLAP = 50;  // 分块之间的重叠字符数

    @Autowired
    private LegalCorpusMapper legalCorpusMapper;

    /**
     * 分块并保存文档到语料库
     */
    @Override
    @Transactional
    public List<LegalCorpus> chunkAndSaveDocument(
            String title,
            String content,
            String source,
            String category,
            String tags) {

        logger.info("开始分块文档: {}, 内容长度: {}", title,
            content != null ? content.length() : 0);

        if (content == null || content.isEmpty()) {
            logger.warn("文档内容为空，跳过分块");
            return new ArrayList<>();
        }

        // 1. 预处理文本
        String cleanedText = preprocessText(content);

        // 2. 执行分块
        List<String> chunks = performChunking(cleanedText);

        logger.info("文档分块完成，分块数量: {}", chunks.size());

        // 3. 保存每个分块到语料库
        List<LegalCorpus> savedChunks = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            LegalCorpus chunk = new LegalCorpus();
            chunk.setTitle(title + " (分块" + (i + 1) + ")");
            chunk.setContent(chunks.get(i));
            chunk.setSource(source);
            chunk.setCategory(category);
            chunk.setTags(tags);
            chunk.setChunkIndex(i);
            chunk.setParentId(null);  // 设置为null，之后可以更新
            chunk.setCreateTime(LocalDateTime.now());
            chunk.setUpdateTime(LocalDateTime.now());
            chunk.setDeleted(0);

            int result = legalCorpusMapper.insert(chunk);
            if (result > 0) {
                savedChunks.add(chunk);
                logger.debug("保存分块 {}/{}, ID: {}", i + 1, chunks.size(), chunk.getId());
            }
        }

        logger.info("文档分块保存完成，共保存 {} 个分块", savedChunks.size());

        return savedChunks;
    }

    /**
     * 文本预处理
     */
    private String preprocessText(String text) {
        // 1. 移除多余空格和换行
        String processed = text.replaceAll("\\s+", " ");

        // 2. 移除特殊控制字符
        processed = processed.replaceAll("[\\u0000-\\u001f]", "");

        // 3. 规范化标点符号
        processed = processed.replaceAll("\\s+([，。；！？])", "$1");

        return processed.trim();
    }

    /**
     * 执行分块算法 (滑动窗口法)
     */
    private List<String> performChunking(String text) {
        List<String> chunks = new ArrayList<>();
        int length = text.length();

        if (length <= CHUNK_SIZE) {
            chunks.add(text);
            return chunks;
        }

        // 使用滑动窗口分块
        for (int i = 0; i < length; i += (CHUNK_SIZE - CHUNK_OVERLAP)) {
            int end = Math.min(i + CHUNK_SIZE, length);

            // 尝试在句号处分割，避免切割句子
            if (end < length) {
                String potential = text.substring(i, end);
                int lastSentence = potential.lastIndexOf("。");

                if (lastSentence > CHUNK_SIZE / 2) {
                    end = i + lastSentence + 1;
                }
            }

            String chunk = text.substring(i, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }

            if (end >= length) {
                break;
            }
        }

        return chunks;
    }
}
```

**周五完成**: 运行全面的集成测试

```bash
# 测试流程:
# 1. 上传文件
# 2. 验证文件解析
# 3. 验证文本分块
# 4. 验证向量存储
# 5. 验证向量搜索

# 预期结果:
# - 文件能被正确解析
# - 文本分块成功
# - 分块存储到数据库
# - 向量搜索能返回结果
```

---

### 周末总结 (2025-11-02 晚)

**里程碑M1检查表**:
- [ ] admin登录bug已修复
- [ ] PDF解析已实现并测试通过
- [ ] Word解析已实现并测试通过
- [ ] Mapper向量搜索SQL已实现
- [ ] pgvector扩展已启用
- [ ] 文本分块已实现
- [ ] E2E测试通过
- [ ] 代码已提交git
- [ ] 所有bug已记录并分配

**代码统计**:
- Java代码新增: ~800行
- 测试代码: ~200行
- MyBatis XML: ~100行

---

## 第三部分：第二周 (2025-11-03 ~ 2025-11-09) - RAG知识库与向量化

**目标**: 完成RAG知识库的向量化和搜索功能

### 关键任务
1. 实现EmbeddingService向量生成
2. 完成KnowledgeRetrievalService
3. 实现知识库索引API
4. 前端知识库搜索UI

### 详细计划 (待续...)

---

## 第四部分：第三周 (2025-11-10 ~ 2025-11-16) - 大模型集成与AI分析

**目标**: 集成LangChain4j和大模型，实现AI风险分析

### 关键任务
1. 添加LangChain4j依赖
2. 配置大模型API (DeepSeek/文心)
3. 设计RAG Prompt模板
4. 实现AnalysisTaskService
5. 实现分析流程

### 详细计划 (待续...)

---

## 第五部分：第四周 (2025-11-17 ~ 2025-11-26) - 前端展示、测试与部署

**目标**: 完善前端UI，补充测试，Docker化部署

### 关键任务
1. 完善AnalysisResult页面
2. PDF报告导出功能
3. 单元测试补充
4. Docker容器化
5. 性能优化

### 详细计划 (待续...)

---

## 第六部分：技术方案细节

### 6.1 大模型API选择

当前配置使用阿里云通义千问的Embedding API:
```yaml
embedding:
  api:
    url: "https://dashscope.aliyuncs.com/compatible-mode/v1/embeddings"
    key: "sk-6cebca369c854288a87405a7dcc0826b"
  model: "text-embedding-v1"
  dimension: 1536
```

对于文本生成，建议选择:
- **DeepSeek API** (推荐): 成本低，性能好
- **文心一言 API**: 功能全，支持多模态
- **OpenAI API**: 稳定，但成本较高

### 6.2 Prompt工程

风险分析Prompt模板:
```
你是一位资深法律顾问。请根据以下法律文档和参考法规，分析合同风险：

【合同内容】
{document_content}

【相关法规参考】
{retrieved_laws}

请按以下格式返回分析结果：
1. 合同概述 (50字以内)
2. 风险点 (列举3-5个，每个不超过100字)
3. 改进建议 (列举3-5条，每个不超于100字)
4. 风险等级 (低/中/高)
5. 总体评分 (0-100分)

返回格式为JSON
```

### 6.3 异步任务架构

```
客户端 → 创建分析任务 → 返回taskId
         ↓
  后端存储任务状态
         ↓
  异步执行分析
   ├─ 调用文件解析
   ├─ 检索相关法规
   ├─ 调用大模型
   └─ 保存分析结果
         ↓
客户端 → 定时轮询taskId → 获取分析结果
```

---

## 第七部分：测试计划

### 单元测试
```
目标覆盖率: ≥85%
重点模块:
  - UserService (5个测试用例)
  - DocumentService (8个测试用例)
  - FileParseService (6个测试用例)
  - EmbeddingService (4个测试用例)
  - KnowledgeRetrievalService (5个测试用例)
  - AnalysisTaskService (6个测试用例)
```

### 集成测试
```
测试流程:
  1. 用户注册/登录
  2. 上传文件(PDF/Word)
  3. 文件解析
  4. 知识库搜索
  5. 分析任务创建
  6. 分析结果查询
  7. PDF导出
```

### 性能测试
```
并发用户: 50
持续时间: 10分钟
测试场景:
  - 文件上传并发
  - 知识库搜索并发
  - 分析任务并发
  - 结果查询并发

目标:
  - P95延迟 < 1000ms
  - 错误率 < 0.1%
  - CPU使用率 < 70%
  - 内存使用率 < 60%
```

---

## 第八部分：部署与运维

### Docker部署

```dockerfile
# backend/Dockerfile
FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/analysis-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Docker Compose

```yaml
version: '3.8'
services:
  postgres:
    image: ankane/pgvector:latest
    environment:
      POSTGRES_USER: legal_user
      POSTGRES_PASSWORD: 123456
      POSTGRES_DB: legal_analysis
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  redis:
    image: redis:7
    ports:
      - "6379:6379"

  backend:
    build: ./backend
    ports:
      - "8080:8080"
    depends_on:
      - postgres
      - redis
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/legal_analysis
      SPRING_REDIS_HOST: redis

  frontend:
    build: ./frontend
    ports:
      - "3000:3000"
    depends_on:
      - backend

volumes:
  postgres_data:
```

---

## 第九部分：风险评估与缓解措施

### 识别的风险

| 风险 | 概率 | 影响 | 缓解措施 |
|------|------|------|---------|
| 大模型API调用超时 | 中 | 高 | 添加重试机制+超时配置 |
| 向量搜索性能不足 | 中 | 中 | 添加pgvector索引+缓存 |
| 内存溢出(大文件) | 低 | 高 | 流式处理+分块读取 |
| 并发冲突 | 低 | 中 | 添加分布式锁 |
| 第三方API不可用 | 低 | 高 | 多Provider支持+本地降级 |

### 质量保证

- **代码审查**: 每个MR至少2人审查
- **自动化测试**: CI/CD pipeline
- **灰度发布**: 10% → 50% → 100%
- **监控告警**: APM + 日志聚合

---

## 第十部分：资源需求与工作量估算

### 人力配置

| 角色 | 人数 | 职责 | 周投入 |
|------|------|------|--------|
| 后端开发 | 1-2 | Java编码、API设计 | 40h |
| 前端开发 | 1 | Vue编码、UI实现 | 30h |
| 测试工程师 | 0.5 | 测试设计、报告 | 20h |
| 技术负责人 | 1(兼职) | 架构、review | 20h |

### 工作量估算

| 任务 | 工作量 | 完成时间 |
|------|--------|---------|
| Bug修复 & 文件解析 | 40h | W1 |
| RAG知识库 | 50h | W2 |
| 大模型集成 | 60h | W3 |
| 前端展示 & 测试 | 40h | W4 |
| **总计** | **190h** | **4周** |

### 所需工具

```
- IDE: IntelliJ IDEA Ultimate / VS Code
- 数据库工具: DataGrip / pgAdmin4
- API测试: Postman / Insomnia
- 版本控制: Git
- CI/CD: GitHub Actions / Jenkins
- 监控: Prometheus + Grafana
```

---

**文档完成时间**: 2025-10-29
**下一步**: 审批并开始执行第一周计划
