# 法律文档分析平台 - 详细开发计划 (第二至四周)

---

## 第二部分：第二周 (2025-11-03 ~ 2025-11-09) - RAG知识库与向量化完成

**目标**: 完成RAG知识库的完整实现，支持向量搜索和语义检索

### 周一 (11-03): EmbeddingService实现

#### 09:00-12:00 - 向量生成服务设计与实现

**任务分配**: 后端开发 (1人主导)

**详细步骤**:

**Step 1: 理解Embedding概念** (30分钟)

```
向量化(Embedding)是什么？
- 将文本转换为数值向量
- 语义相似的文本向量距离更近
- 可用于相似度搜索、聚类、分类等

常见的向量模型:
- text-embedding-v1 (阿里云): 1536维
- text-embedding-3-small (OpenAI): 1536维
- text-embedding-3-large (OpenAI): 3072维
- jina-embeddings-v3 (Jina AI): 1024维

距离度量方式:
- 余弦相似度(cosine): 最常用
- 欧式距离(L2): 考虑向量长度
- 内积(IP): 计算快速
```

**Step 2: 实现EmbeddingService** (2小时)

```java
// 文件: backend/src/main/java/com/legal/analysis/service/impl/EmbeddingServiceImpl.java

package com.legal.analysis.service.impl;

import com.legal.analysis.service.EmbeddingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

@Service
public class EmbeddingServiceImpl implements EmbeddingService {

    private static final Logger logger = LoggerFactory.getLogger(EmbeddingServiceImpl.class);

    @Autowired
    private RestTemplate restTemplate;

    @Value("${embedding.api.url}")
    private String apiUrl;

    @Value("${embedding.api.key}")
    private String apiKey;

    @Value("${embedding.model}")
    private String model;

    @Value("${embedding.dimension}")
    private int dimension;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 调用API生成文本向量
     *
     * @param text 输入文本
     * @return 浮点数组，长度为dimension
     */
    @Override
    public float[] generateEmbedding(String text) {
        if (text == null || text.trim().isEmpty()) {
            logger.warn("输入文本为空");
            return new float[dimension];
        }

        try {
            // 1. 构建请求体
            Map<String, Object> request = new HashMap<>();
            request.put("model", model);
            request.put("input", text);

            // 2. 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(request, headers);

            // 3. 调用API
            logger.debug("调用Embedding API，模型: {}, 文本长度: {}", model, text.length());

            String response = restTemplate.postForObject(apiUrl, entity, String.class);

            // 4. 解析响应
            return parseEmbeddingResponse(response);

        } catch (Exception e) {
            logger.error("生成向量失败: {}", e.getMessage(), e);
            // 返回零向量(降级处理)
            return new float[dimension];
        }
    }

    /**
     * 批量生成向量
     */
    @Override
    public float[][] generateEmbeddings(String[] texts) {
        float[][] embeddings = new float[texts.length][];

        for (int i = 0; i < texts.length; i++) {
            embeddings[i] = generateEmbedding(texts[i]);

            // 避免API限流，添加延迟
            if (i < texts.length - 1) {
                try {
                    Thread.sleep(100);  // 100ms延迟
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        return embeddings;
    }

    /**
     * 向量转字符串(用于存储到数据库)
     *
     * @param embedding 浮点数组
     * @return PostgreSQL向量格式字符串 "[0.1, 0.2, 0.3, ...]"
     */
    @Override
    public String embeddingToString(float[] embedding) {
        if (embedding == null || embedding.length == 0) {
            return "[" + String.join(",", new String[dimension]) + "]";
        }

        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            sb.append(embedding[i]);
            if (i < embedding.length - 1) {
                sb.append(", ");
            }
        }
        sb.append("]");

        return sb.toString();
    }

    /**
     * 字符串转向量
     */
    @Override
    public float[] stringToEmbedding(String embeddingStr) {
        if (embeddingStr == null || embeddingStr.isEmpty()) {
            return new float[dimension];
        }

        try {
            // 移除方括号和空格
            String cleaned = embeddingStr.replaceAll("[\\[\\]\\s]", "");
            String[] parts = cleaned.split(",");

            float[] embedding = new float[Math.min(parts.length, dimension)];
            for (int i = 0; i < embedding.length; i++) {
                embedding[i] = Float.parseFloat(parts[i]);
            }

            return embedding;

        } catch (Exception e) {
            logger.error("字符串转向量失败: {}", e.getMessage());
            return new float[dimension];
        }
    }

    /**
     * 计算两个向量的余弦相似度
     */
    @Override
    public double calculateSimilarity(float[] embedding1, float[] embedding2) {
        if (embedding1 == null || embedding2 == null ||
            embedding1.length != embedding2.length) {
            return 0.0;
        }

        double dotProduct = 0.0;
        double norm1 = 0.0;
        double norm2 = 0.0;

        for (int i = 0; i < embedding1.length; i++) {
            dotProduct += embedding1[i] * embedding2[i];
            norm1 += embedding1[i] * embedding1[i];
            norm2 += embedding2[i] * embedding2[i];
        }

        if (norm1 == 0 || norm2 == 0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /**
     * 解析API响应
     */
    private float[] parseEmbeddingResponse(String response) throws IOException {
        if (response == null || response.isEmpty()) {
            throw new IllegalArgumentException("API响应为空");
        }

        try {
            JsonNode root = objectMapper.readTree(response);

            // 不同API的响应格式可能不同
            JsonNode dataNode = root.path("data");

            if (dataNode.isArray() && dataNode.size() > 0) {
                JsonNode embeddingNode = dataNode.get(0).path("embedding");

                if (embeddingNode.isArray()) {
                    float[] embedding = new float[embeddingNode.size()];
                    for (int i = 0; i < embeddingNode.size(); i++) {
                        embedding[i] = (float) embeddingNode.get(i).asDouble();
                    }
                    return embedding;
                }
            }

            throw new RuntimeException("无法从API响应中解析向量数据");

        } catch (IOException e) {
            logger.error("解析API响应失败: {}", e.getMessage());
            throw e;
        }
    }
}
```

**Step 3: 添加RestTemplate配置** (30分钟)

```java
// 文件: backend/src/main/java/com/legal/analysis/config/RestTemplateConfig.java

package com.legal.analysis.config;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import java.time.Duration;

@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
            .setConnectTimeout(Duration.ofSeconds(10))
            .setReadTimeout(Duration.ofSeconds(30))
            .build();
    }
}
```

**Step 4: 单元测试** (1小时)

```java
// 文件: backend/src/test/java/com/legal/analysis/service/EmbeddingServiceTest.java

package com.legal.analysis.service;

import com.legal.analysis.service.impl.EmbeddingServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class EmbeddingServiceTest {

    private EmbeddingService embeddingService;

    @BeforeEach
    void setUp() {
        // 初始化服务(可以使用Mock的RestTemplate)
    }

    @Test
    void testGenerateEmbedding() {
        String text = "这是一份合同文本";
        float[] embedding = embeddingService.generateEmbedding(text);

        assertNotNull(embedding);
        assertEquals(1536, embedding.length);  // 阿里云API返回1536维
        assertTrue(hasNonZeroValues(embedding));
    }

    @Test
    void testEmbeddingToString() {
        float[] embedding = {0.1f, 0.2f, 0.3f};
        String result = embeddingService.embeddingToString(embedding);

        assertTrue(result.startsWith("["));
        assertTrue(result.endsWith("]"));
        assertTrue(result.contains("0.1"));
    }

    @Test
    void testCalculateSimilarity() {
        float[] embedding1 = {1.0f, 0.0f, 0.0f};
        float[] embedding2 = {1.0f, 0.0f, 0.0f};

        double similarity = embeddingService.calculateSimilarity(embedding1, embedding2);
        assertEquals(1.0, similarity, 0.001);  // 完全相同的向量相似度为1
    }

    private boolean hasNonZeroValues(float[] array) {
        for (float v : array) {
            if (v != 0) return true;
        }
        return false;
    }
}
```

#### 14:00-17:00 - 知识库索引实现

**任务**: 实现KnowledgeRetrievalService的indexDocument方法完整逻辑

```java
// 补充完整的indexDocument实现

@Override
@Transactional
@Async
public int indexDocument(Long documentId) {
    logger.info("开始索引文档，文档ID: {}", documentId);

    try {
        // 1. 获取文档和解析结果
        Document document = documentMapper.selectById(documentId);
        if (document == null) {
            logger.error("文档不存在，ID: {}", documentId);
            return 0;
        }

        FileParseResult parseResult = getParseResult(documentId);
        if (parseResult == null || parseResult.getParsedText() == null) {
            logger.error("文档解析结果不存在，文档ID: {}", documentId);
            return 0;
        }

        // 2. 文本分块
        List<LegalCorpus> chunks = textChunkService.chunkAndSaveDocument(
            document.getOriginalName(),
            parseResult.getParsedText(),
            "用户上传文档",
            document.getFileType(),
            null
        );

        logger.info("文本分块完成，分块数: {}", chunks.size());

        // 3. 批量生成向量
        int successCount = 0;
        for (int i = 0; i < chunks.size(); i++) {
            LegalCorpus chunk = chunks.get(i);

            try {
                // 生成向量
                float[] embedding = embeddingService.generateEmbedding(chunk.getContent());
                String embeddingStr = embeddingService.embeddingToString(embedding);

                // 更新向量到数据库
                int updated = legalCorpusMapper.updateEmbedding(chunk.getId(), embeddingStr);

                if (updated > 0) {
                    successCount++;
                    logger.debug("向量生成成功，分块ID: {}", chunk.getId());
                } else {
                    logger.warn("向量更新失败，分块ID: {}", chunk.getId());
                }

                // 避免API限流
                if (i < chunks.size() - 1) {
                    Thread.sleep(100);
                }

            } catch (Exception e) {
                logger.error("为分块生成向量失败，分块ID: {}", chunk.getId(), e);
            }
        }

        logger.info("文档索引完成，成功索引 {} 个分块", successCount);

        // 4. 更新文档状态(可选)
        Document updateDoc = new Document();
        updateDoc.setId(documentId);
        updateDoc.setStatus(3);  // 标记为"已索引"
        documentMapper.updateById(updateDoc);

        return successCount;

    } catch (Exception e) {
        logger.error("文档索引失败", e);
        return 0;
    }
}
```

---

### 周二 (11-04): 知识库检索API实现

#### 09:00-12:00 - KnowledgeController完成

**任务分配**: 后端开发

```java
// 文件: backend/src/main/java/com/legal/analysis/controller/KnowledgeController.java

package com.legal.analysis.controller;

import com.legal.analysis.service.KnowledgeRetrievalService;
import com.legal.analysis.utils.R;
import com.legal.analysis.vo.RetrievalResultVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Tag(name = "知识库接口", description = "法律知识库搜索和管理")
@RestController
@RequestMapping("/knowledge")
public class KnowledgeController {

    @Autowired
    private KnowledgeRetrievalService knowledgeRetrievalService;

    @Operation(summary = "语义搜索知识库", description = "根据查询文本搜索相关法律内容")
    @PostMapping("/search")
    public R<List<RetrievalResultVO>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "10") int topK) {

        List<RetrievalResultVO> results = knowledgeRetrievalService.retrieveKnowledge(query, topK);
        return R.success("搜索成功", results);
    }

    @Operation(summary = "分类搜索", description = "在指定分类中搜索相关法律内容")
    @PostMapping("/search-by-category")
    public R<List<RetrievalResultVO>> searchByCategory(
            @RequestParam String query,
            @RequestParam String category,
            @RequestParam(defaultValue = "10") int topK) {

        List<RetrievalResultVO> results = knowledgeRetrievalService
            .retrieveKnowledgeByCategory(query, category, topK);
        return R.success("搜索成功", results);
    }

    @Operation(summary = "索引文档", description = "对指定文档进行向量索引")
    @PostMapping("/{documentId}/index")
    public R<String> indexDocument(@PathVariable Long documentId) {
        int count = knowledgeRetrievalService.indexDocument(documentId);
        return R.success("索引完成，成功索引 " + count + " 个分块");
    }

    @Operation(summary = "重新索引所有", description = "重新索引所有已解析的文档")
    @PostMapping("/reindex-all")
    public R<String> reindexAll() {
        int count = knowledgeRetrievalService.reindexAll();
        return R.success("重新索引完成，共索引 " + count + " 个分块");
    }

    @Operation(summary = "获取知识库统计", description = "获取知识库的统计信息")
    @GetMapping("/stats")
    public R<Map<String, Object>> getStats() {
        Map<String, Object> stats = new HashMap<>();
        // TODO: 实现统计逻辑
        stats.put("totalCorpus", 0);
        stats.put("totalChunks", 0);
        stats.put("categories", new ArrayList<>());

        return R.success("统计成功", stats);
    }
}
```

#### 14:00-17:00 - 初始化知识库数据

**任务**: 向知识库中导入初始法律数据

```java
// 文件: backend/src/main/java/com/legal/analysis/config/InitKnowledgeBaseConfig.java

package com.legal.analysis.config;

import com.legal.analysis.entity.LegalCorpus;
import com.legal.analysis.mapper.LegalCorpusMapper;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class InitKnowledgeBaseConfig {

    @Bean
    public CommandLineRunner initKnowledgeBase(LegalCorpusMapper legalCorpusMapper) {
        return args -> {
            // 检查知识库是否已初始化
            long count = legalCorpusMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<LegalCorpus>()
                    .eq(LegalCorpus::getSource, "系统内置")
            );

            if (count > 0) {
                System.out.println("知识库已初始化，跳过...");
                return;
            }

            // 初始化法律条款数据
            List<LegalCorpus> corpus = new ArrayList<>();

            // 民法典部分
            corpus.add(createCorpus(
                "民法典第一条",
                "为了保护民事权益，调整民事关系，维护社会和经济秩序，根据宪法，制定本法。",
                "民法典",
                "民法总则"
            ));

            corpus.add(createCorpus(
                "民法典第四百四十六条(买卖合同)",
                "买卖合同是出卖人转移标的物所有权于买受人，买受人支付价款的合同。",
                "民法典",
                "合同法"
            ));

            // 合同法部分
            corpus.add(createCorpus(
                "合同有效条件",
                "依法成立的合同自成立时生效。法律另有规定或者当事人另有约定的，按照其规定。",
                "民法典",
                "合同法"
            ));

            corpus.add(createCorpus(
                "违约责任",
                "当事人一方不履行合同义务或者履行合同义务不符合约定，应当承担继续履行、采取补救措施或者赔偿损失等违约责任。",
                "民法典",
                "合同法"
            ));

            // 保存数据
            for (LegalCorpus item : corpus) {
                legalCorpusMapper.insert(item);
            }

            System.out.println("知识库初始化完成，共插入 " + corpus.size() + " 条数据");
        };
    }

    private LegalCorpus createCorpus(String title, String content, String source, String category) {
        LegalCorpus corpus = new LegalCorpus();
        corpus.setTitle(title);
        corpus.setContent(content);
        corpus.setSource(source);
        corpus.setCategory(category);
        corpus.setTags("[\"法律\"]");
        corpus.setChunkIndex(0);
        corpus.setParentId(null);
        corpus.setCreateTime(LocalDateTime.now());
        corpus.setUpdateTime(LocalDateTime.now());
        corpus.setDeleted(0);
        return corpus;
    }
}
```

---

### 周三 (11-05): 前端知识库搜索UI

#### 09:00-17:00 - 完善KnowledgeBase.vue

**任务分配**: 前端开发 (1人)

```vue
<!-- 文件: frontend/src/views/knowledge/KnowledgeBase.vue -->

<template>
  <a-layout class="main-layout">
    <!-- 侧边栏 -->
    <a-layout-sider
      :collapsed="collapsed"
      :collapsible="true"
      @collapse="onCollapse"
      theme="dark"
    >
      <div class="logo">
        <span v-if="!collapsed">法律分析平台</span>
        <span v-else>法</span>
      </div>

      <a-menu
        v-model:selectedKeys="selectedKeys"
        theme="dark"
        mode="inline"
        @click="handleMenuClick"
      >
        <a-menu-item key="/dashboard">
          <DashboardOutlined />
          <span>仪表板</span>
        </a-menu-item>

        <a-menu-item key="/document/upload">
          <UploadOutlined />
          <span>上传文档</span>
        </a-menu-item>

        <a-menu-item key="/document">
          <FileTextOutlined />
          <span>文档管理</span>
        </a-menu-item>

        <a-menu-item key="/knowledge" class="selected">
          <DatabaseOutlined />
          <span>知识库</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>

    <!-- 主要内容区域 -->
    <a-layout>
      <!-- 顶部导航 -->
      <a-layout-header class="header">
        <div class="header-content">
          <div class="header-left">
            <a-breadcrumb>
              <a-breadcrumb-item>首页</a-breadcrumb-item>
              <a-breadcrumb-item>知识库</a-breadcrumb-item>
            </a-breadcrumb>
          </div>

          <div class="header-right">
            <a-dropdown>
              <a-avatar :size="32" style="background-color: #1890ff;">
                {{ userStore.userInfo?.username?.charAt(0)?.toUpperCase() || 'U' }}
              </a-avatar>

              <template #overlay>
                <a-menu>
                  <a-menu-item @click="handleLogout">
                    <LogoutOutlined />
                    退出登录
                  </a-menu-item>
                </a-menu>
              </template>
            </a-dropdown>
          </div>
        </div>
      </a-layout-header>

      <!-- 内容区域 -->
      <a-layout-content class="content">
        <div class="knowledge-container">
          <a-card>
            <!-- 搜索栏 -->
            <div class="search-section">
              <a-row :gutter="16" align="middle">
                <a-col :span="16">
                  <a-input-search
                    v-model:value="searchQuery"
                    placeholder="输入查询内容（如：合同风险、违约责任等）"
                    @search="handleSearch"
                    :loading="loading"
                    enter-button="搜索"
                  />
                </a-col>
                <a-col :span="8">
                  <a-select
                    v-model:value="selectedCategory"
                    placeholder="选择分类"
                    @change="handleSearch"
                  >
                    <a-select-option value="">全部分类</a-select-option>
                    <a-select-option value="合同法">合同法</a-select-option>
                    <a-select-option value="民法总则">民法总则</a-select-option>
                    <a-select-option value="侵权法">侵权法</a-select-option>
                    <a-select-option value="知识产权">知识产权</a-select-option>
                  </a-select>
                </a-col>
              </a-row>
            </div>

            <!-- 结果列表 -->
            <div class="results-section" v-if="searchResults.length > 0">
              <a-list :data-source="searchResults">
                <template #renderItem="{ item }">
                  <a-list-item>
                    <a-list-item-meta>
                      <template #title>
                        {{ item.title }}
                        <a-tag color="blue" v-if="item.category">{{ item.category }}</a-tag>
                      </template>
                      <template #description>
                        {{ item.source }} - {{ formatDate(item.createTime) }}
                      </template>
                      <p>{{ truncateContent(item.content, 150) }}</p>
                    </a-list-item-meta>
                  </a-list-item>
                </template>
              </a-list>
            </div>

            <!-- 空状态 -->
            <a-empty v-else-if="!loading && searched" description="暂无搜索结果" />

            <!-- 初始状态 -->
            <a-empty v-else description="输入查询内容开始搜索" />
          </a-card>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { knowledgeApi } from '@/api/knowledge'
import {
  DashboardOutlined,
  UploadOutlined,
  FileTextOutlined,
  DatabaseOutlined,
  LogoutOutlined
} from '@ant-design/icons-vue'
import { message } from 'ant-design-vue'

const router = useRouter()
const userStore = useUserStore()

const collapsed = ref(false)
const selectedKeys = ref(['/knowledge'])
const searchQuery = ref('')
const selectedCategory = ref('')
const searchResults = ref([])
const loading = ref(false)
const searched = ref(false)

const handleMenuClick = (e) => {
  router.push(e.key)
}

const handleSearch = async () => {
  if (!searchQuery.value.trim()) {
    message.warning('请输入搜索内容')
    return
  }

  loading.value = true
  searched.value = true

  try {
    let results

    if (selectedCategory.value) {
      // 分类搜索
      results = await knowledgeApi.searchByCategory(
        searchQuery.value,
        selectedCategory.value,
        10
      )
    } else {
      // 通用搜索
      results = await knowledgeApi.searchKnowledge(searchQuery.value, 10)
    }

    searchResults.value = results || []
    message.success('搜索完成')
  } catch (error) {
    console.error('搜索失败:', error)
    message.error('搜索失败：' + error.message)
    searchResults.value = []
  } finally {
    loading.value = false
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const onCollapse = (collapsed) => {
  // 处理侧边栏折叠
}

const truncateContent = (content, length) => {
  if (content.length > length) {
    return content.substring(0, length) + '...'
  }
  return content
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

onMounted(() => {
  // 组件挂载时可以加载默认数据
})
</script>

<style scoped>
.main-layout {
  height: 100vh;
}

.logo {
  height: 64px;
  padding: 16px;
  font-size: 20px;
  font-weight: bold;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #434343;
}

.header {
  background: white;
  padding: 0 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.header-content {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.content {
  padding: 24px;
  background: #f5f5f5;
  min-height: calc(100vh - 64px);
}

.knowledge-container {
  max-width: 1200px;
  margin: 0 auto;
}

.search-section {
  margin-bottom: 24px;
  padding-bottom: 24px;
  border-bottom: 1px solid #d9d9d9;
}

.results-section {
  margin-top: 24px;
}

.selected {
  background-color: #177ddc !important;
}
</style>
```

---

### 周四 (11-06): 集成测试与优化

#### 任务: 完整的知识库流程测试

```bash
# 测试场景1: 初始化知识库
# - 应用启动时自动加载初始法律条款
# - 验证知识库表中有数据

# 测试场景2: 向量生成
# - 调用Embedding API生成向量
# - 验证向量已保存到数据库
# - 验证向量维度正确(1536维)

# 测试场景3: 知识库搜索
# - 调用搜索API
# - 验证返回结果按相似度排序
# - 验证搜索速度(应该<1秒)

# 测试场景4: 分类搜索
# - 指定分类进行搜索
# - 验证返回结果属于指定分类
```

---

### 周五 (11-09): 总结与准备下周

**里程碑M2检查表**:
- [ ] EmbeddingService实现完整并测试通过
- [ ] 知识库搜索API能正常工作
- [ ] 初始化知识库数据完成
- [ ] 前端知识库搜索UI完成
- [ ] 向量索引性能验证(P95 < 1s)
- [ ] 代码提交并review通过

**代码统计**:
- Java代码新增: ~1000行
- Vue代码新增: ~300行
- 测试代码: ~300行

**M2完成情况**: ✅ RAG知识库基本完成，支持语义搜索

---

## 第三部分：第三周 (2025-11-10 ~ 2025-11-16) - 大模型集成与AI分析

**目标**: 集成LangChain4j，实现基于RAG的AI风险分析

### 周一 (11-10): 大模型集成准备

#### 09:00-12:00 - 选择和配置大模型

**支持的大模型选择**:

| 模型 | 优点 | 缺点 | 成本 |
|------|------|------|------|
| **DeepSeek API** | 中文支持好，成本低 | 响应速度一般 | ¥0.14/百万token |
| **文心一言** | 功能全，支持流式 | 需要申请白名单 | ¥0.008/千token |
| **OpenAI** | 稳定，能力强 | 国内访问难，成本高 | $0.002/1K tokens |
| **Ollama本地部署** | 零成本，隐私好 | 需要GPU，推理慢 | 0 |

**推荐方案**: 使用DeepSeek API (性价比最好)

#### 12:00-17:00 - LangChain4j集成

**Step 1: 添加依赖** (30分钟)

```xml
<!-- backend/pom.xml -->

<!-- LangChain4j -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j</artifactId>
    <version>0.27.0</version>
</dependency>

<!-- DeepSeek AI (兼容OpenAI API) -->
<dependency>
    <groupId>dev.langchain4j</groupId>
    <artifactId>langchain4j-open-ai</artifactId>
    <version>0.27.0</version>
</dependency>

<!-- JSON处理 -->
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
</dependency>
```

**Step 2: 配置LangChain4j** (1小时)

```java
// 文件: backend/src/main/java/com/legal/analysis/config/LangChain4jConfig.java

package com.legal.analysis.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiTokenizer;
import dev.langchain4j.model.Tokenizer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class LangChain4jConfig {

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.base-url}")
    private String baseUrl;

    @Value("${deepseek.model.name}")
    private String modelName;

    /**
     * 配置DeepSeek聊天模型
     */
    @Bean
    public ChatLanguageModel chatLanguageModel() {
        return OpenAiChatModel.builder()
            .apiKey(apiKey)
            .baseUrl(baseUrl)  // DeepSeek API地址
            .modelName(modelName)  // "deepseek-chat"
            .temperature(0.7)  // 温度(0-1，越小越严谨)
            .maxTokens(2000)  // 最大输出token数
            .topP(1.0)
            .timeout(java.time.Duration.ofSeconds(60))
            .build();
    }

    /**
     * Tokenizer用于计算token数量
     */
    @Bean
    public Tokenizer tokenizer() {
        return new OpenAiTokenizer();
    }
}
```

**Step 3: 在application.yml中添加配置** (30分钟)

```yaml
# application.yml

deepseek:
  api:
    key: "sk-xxx"  # 从DeepSeek官网获取
    base-url: "https://api.deepseek.com/v1"
  model:
    name: "deepseek-chat"
    temperature: 0.7
    max-tokens: 2000

# 法律AI分析配置
legal:
  analysis:
    # 检索的法规数量
    retrieval-top-k: 5
    # 分析结果缓存时间(分钟)
    cache-ttl: 60
    # 任务超时时间(秒)
    task-timeout: 300
```

---

### 周二 (11-11): 分析任务与结果实现

#### 09:00-17:00 - AnalysisTaskService实现

**任务分配**: 后端开发 (1人主导)

```java
// 文件: backend/src/main/java/com/legal/analysis/service/impl/AnalysisTaskServiceImpl.java

package com.legal.analysis.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.legal.analysis.entity.*;
import com.legal.analysis.mapper.AnalysisResultMapper;
import com.legal.analysis.mapper.AnalysisTaskMapper;
import com.legal.analysis.service.*;
import com.legal.analysis.vo.AnalysisResultVO;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.chat.ChatMessage;
import dev.langchain4j.model.chat.UserMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Service
public class AnalysisTaskServiceImpl implements AnalysisTaskService {

    private static final Logger logger = LoggerFactory.getLogger(AnalysisTaskServiceImpl.class);

    @Autowired
    private AnalysisTaskMapper analysisTaskMapper;

    @Autowired
    private AnalysisResultMapper analysisResultMapper;

    @Autowired
    private ChatLanguageModel chatLanguageModel;

    @Autowired
    private KnowledgeRetrievalService knowledgeRetrievalService;

    @Autowired
    private DocumentService documentService;

    @Autowired
    private FileParseService fileParseService;

    @Value("${legal.analysis.retrieval-top-k:5}")
    private int retrievalTopK;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 创建分析任务
     */
    @Override
    @Transactional
    public AnalysisTask createTask(Long userId, Long documentId) {
        logger.info("创建分析任务，用户ID: {}, 文档ID: {}", userId, documentId);

        // 验证文档存在
        Document document = documentService.getById(documentId);
        if (document == null) {
            throw new RuntimeException("文档不存在");
        }

        // 创建任务记录
        AnalysisTask task = new AnalysisTask();
        task.setUserId(userId);
        task.setDocumentId(documentId);
        task.setStatus(0);  // 待分析
        task.setCreatedAt(LocalDateTime.now());

        int result = analysisTaskMapper.insert(task);
        if (result <= 0) {
            throw new RuntimeException("任务创建失败");
        }

        logger.info("分析任务创建成功，任务ID: {}", task.getId());

        // 异步执行分析
        analyzeDocument(task.getId());

        return task;
    }

    /**
     * 异步执行文档分析
     */
    @Override
    @Transactional
    @Async
    public void analyzeDocument(Long taskId) {
        logger.info("开始分析文档，任务ID: {}", taskId);

        try {
            // 获取任务信息
            AnalysisTask task = analysisTaskMapper.selectById(taskId);
            if (task == null) {
                logger.error("任务不存在，ID: {}", taskId);
                return;
            }

            // 更新任务状态为分析中
            task.setStatus(1);
            analysisTaskMapper.updateById(task);

            // 获取文档内容
            Document document = documentService.getById(task.getDocumentId());
            FileParseResult parseResult = fileParseService.getParseResult(task.getDocumentId());

            if (parseResult == null || parseResult.getParsedText() == null) {
                throw new RuntimeException("文档未解析或解析失败");
            }

            String documentContent = parseResult.getParsedText();

            // 从知识库检索相关法规
            logger.info("检索相关法规...");
            List<RetrievalResultVO> relevantLaws = knowledgeRetrievalService
                .retrieveKnowledge(documentContent, retrievalTopK);

            // 构建RAG上下文
            String ragContext = buildRagContext(relevantLaws);

            // 调用LLM进行分析
            logger.info("调用大模型进行分析...");
            String analysisResult = callLLMForAnalysis(documentContent, ragContext);

            // 解析分析结果
            Map<String, Object> result = parseAnalysisResult(analysisResult);

            // 保存分析结果
            AnalysisResult analysisRecord = new AnalysisResult();
            analysisRecord.setTaskId(taskId);
            analysisRecord.setSummary((String) result.get("summary"));
            analysisRecord.setRisks(objectMapper.writeValueAsString(result.get("risks")));
            analysisRecord.setSuggestions(objectMapper.writeValueAsString(result.get("suggestions")));
            analysisRecord.setRiskLevel((String) result.get("riskLevel"));
            analysisRecord.setScore((Integer) result.get("score"));
            analysisRecord.setCreatedAt(LocalDateTime.now());

            analysisResultMapper.insert(analysisRecord);

            // 更新任务状态为完成
            task.setStatus(2);
            task.setCompletedAt(LocalDateTime.now());
            analysisTaskMapper.updateById(task);

            logger.info("文档分析完成，任务ID: {}", taskId);

        } catch (Exception e) {
            logger.error("文档分析失败，任务ID: {}", taskId, e);

            // 更新任务状态为失败
            AnalysisTask task = analysisTaskMapper.selectById(taskId);
            if (task != null) {
                task.setStatus(3);  // 失败
                task.setErrorMessage(e.getMessage());
                analysisTaskMapper.updateById(task);
            }
        }
    }

    /**
     * 获取任务结果
     */
    @Override
    public AnalysisResultVO getTaskResult(Long taskId) {
        LambdaQueryWrapper<AnalysisResult> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnalysisResult::getTaskId, taskId);

        AnalysisResult result = analysisResultMapper.selectOne(wrapper);
        if (result == null) {
            return null;
        }

        try {
            // 解析JSON字段
            List<Map> risks = objectMapper.readValue(
                result.getRisks(),
                List.class
            );
            List<String> suggestions = objectMapper.readValue(
                result.getSuggestions(),
                List.class
            );

            return new AnalysisResultVO(
                result.getId(),
                taskId,
                result.getSummary(),
                risks,
                suggestions,
                result.getRiskLevel(),
                result.getScore(),
                result.getCreatedAt()
            );

        } catch (Exception e) {
            logger.error("解析分析结果失败", e);
            return null;
        }
    }

    /**
     * 构建RAG上下文
     */
    private String buildRagContext(List<RetrievalResultVO> relevantLaws) {
        StringBuilder context = new StringBuilder();
        context.append("【相关法律法规参考】\n\n");

        for (RetrievalResultVO law : relevantLaws) {
            context.append("◆ ").append(law.getTitle()).append("\n");
            context.append("来源: ").append(law.getSource()).append(" | ");
            context.append("分类: ").append(law.getCategory()).append("\n");
            context.append(law.getContent()).append("\n\n");
        }

        return context.toString();
    }

    /**
     * 调用LLM进行分析
     */
    private String callLLMForAnalysis(String documentContent, String ragContext) {
        String prompt = buildPrompt(documentContent, ragContext);

        logger.info("发送请求到LLM，Prompt长度: {}", prompt.length());

        try {
            ChatMessage userMessage = new UserMessage(prompt);
            String response = chatLanguageModel.generate(userMessage).content();

            logger.info("LLM返回结果，长度: {}", response.length());
            return response;

        } catch (Exception e) {
            logger.error("LLM调用失败: {}", e.getMessage());
            throw new RuntimeException("AI分析失败", e);
        }
    }

    /**
     * 构建分析Prompt
     */
    private String buildPrompt(String documentContent, String ragContext) {
        return """
            你是一位资深的法律顾问和合同审查专家。请根据以下内容对法律文档进行专业的风险分析。

            【待分析的文档内容】
            """ + documentContent + """

            """ + ragContext + """

            请按照以下JSON格式返回分析结果，不要返回其他内容：
            {
              "summary": "对文档的50字以内的总体概述",
              "risks": [
                {
                  "clause": "条款名称",
                  "risk": "风险描述(100字以内)",
                  "severity": "high/medium/low"
                }
              ],
              "suggestions": [
                "改进建议1(100字以内)",
                "改进建议2(100字以内)"
              ],
              "riskLevel": "low/medium/high",
              "score": 85
            }
            """;
    }

    /**
     * 解析LLM的分析结果
     */
    private Map<String, Object> parseAnalysisResult(String jsonResult) {
        try {
            // 尝试解析JSON
            Map<String, Object> parsed = objectMapper.readValue(jsonResult, Map.class);

            // 验证必要字段
            if (!parsed.containsKey("summary")) {
                parsed.put("summary", "分析已完成");
            }
            if (!parsed.containsKey("risks")) {
                parsed.put("risks", new ArrayList<>());
            }
            if (!parsed.containsKey("suggestions")) {
                parsed.put("suggestions", new ArrayList<>());
            }
            if (!parsed.containsKey("riskLevel")) {
                parsed.put("riskLevel", "medium");
            }
            if (!parsed.containsKey("score")) {
                parsed.put("score", 50);
            }

            return parsed;

        } catch (Exception e) {
            logger.error("解析LLM结果失败，返回默认值", e);

            // 返回默认结果
            Map<String, Object> defaultResult = new HashMap<>();
            defaultResult.put("summary", "分析已完成");
            defaultResult.put("risks", new ArrayList<>());
            defaultResult.put("suggestions", new ArrayList<>());
            defaultResult.put("riskLevel", "medium");
            defaultResult.put("score", 50);

            return defaultResult;
        }
    }

    /**
     * 获取任务状态
     */
    @Override
    public AnalysisTask getTask(Long taskId) {
        return analysisTaskMapper.selectById(taskId);
    }

    /**
     * 获取用户的所有分析任务
     */
    @Override
    public List<AnalysisTask> getUserTasks(Long userId) {
        LambdaQueryWrapper<AnalysisTask> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AnalysisTask::getUserId, userId)
               .orderByDesc(AnalysisTask::getCreatedAt);

        return analysisTaskMapper.selectList(wrapper);
    }
}
```

---

### 周三 (11-12): 分析结果API与前端集成

#### 09:00-12:00 - 完善DocumentController分析接口

```java
// 修改文档控制器中的分析接口

@PostMapping("/{id}/analyze")
public R<Map<String, Object>> analyzeDocument(@PathVariable Long id, HttpServletRequest request) {
    // 获取当前用户
    String token = getTokenFromRequest(request);
    Long userId = null;

    if (token != null && jwtUtils.validateToken(token)) {
        userId = jwtUtils.getUserIdFromToken(token);
    } else {
        userId = 1L;  // 默认用户
    }

    // 验证文档
    Document document = documentService.getById(id);
    if (document == null) {
        return R.error("文档不存在");
    }

    // 创建分析任务
    AnalysisTask task = analysisTaskService.createTask(userId, id);

    // 返回任务信息
    Map<String, Object> response = new HashMap<>();
    response.put("taskId", task.getId());
    response.put("status", task.getStatus());
    response.put("message", "分析任务已创建，请稍后查询结果");

    return R.success("分析任务创建成功", response);
}

@GetMapping("/{id}/analysis")
public R<AnalysisResultVO> getAnalysisResult(@PathVariable Long id) {
    // id是任务ID
    AnalysisTask task = analysisTaskService.getTask(id);
    if (task == null) {
        return R.error("任务不存在");
    }

    // 检查任务状态
    if (task.getStatus() != 2) {  // 2=已完成
        return R.error("分析未完成，当前状态: " + getStatusText(task.getStatus()));
    }

    // 获取分析结果
    AnalysisResultVO result = analysisTaskService.getTaskResult(id);
    if (result == null) {
        return R.error("分析结果不存在");
    }

    return R.success("获取分析结果成功", result);
}

private String getStatusText(Integer status) {
    return switch (status) {
        case 0 -> "待分析";
        case 1 -> "分析中";
        case 2 -> "已完成";
        case 3 -> "失败";
        default -> "未知";
    };
}
```

#### 14:00-17:00 - 前端AnalysisResult.vue完善

```vue
<!-- 文件: frontend/src/views/analysis/AnalysisResult.vue -->

<template>
  <a-layout class="main-layout">
    <!-- 侧边栏和导航相同，省略 -->

    <a-layout>
      <a-layout-header class="header">
        <!-- 导航内容 -->
      </a-layout-header>

      <a-layout-content class="content">
        <div class="analysis-container">
          <a-card v-if="loading" :bordered="false">
            <a-spin tip="分析中，请稍候..." />
          </a-card>

          <a-card v-else-if="analysisResult">
            <!-- 总体评分 -->
            <a-row :gutter="16" class="score-row">
              <a-col :span="8">
                <a-statistic
                  title="总体评分"
                  :value="analysisResult.score"
                  suffix="/ 100"
                  :value-style="{ color: getScoreColor(analysisResult.score) }"
                >
                  <template #prefix>
                    <StarOutlined />
                  </template>
                </a-statistic>
              </a-col>

              <a-col :span="8">
                <a-statistic title="风险等级">
                  <template #title>
                    <span>风险等级</span>
                  </template>
                  <template #default>
                    <a-tag
                      :color="getRiskLevelColor(analysisResult.riskLevel)"
                    >
                      {{ getRiskLevelText(analysisResult.riskLevel) }}
                    </a-tag>
                  </template>
                </a-statistic>
              </a-col>

              <a-col :span="8">
                <a-button @click="exportPdf" type="primary">导出PDF报告</a-button>
              </a-col>
            </a-row>

            <!-- 文档概述 -->
            <a-divider>文档概述</a-divider>
            <a-alert
              :message="analysisResult.summary"
              type="info"
              show-icon
              :closable="false"
            />

            <!-- 风险点列表 -->
            <a-divider>识别的风险点</a-divider>
            <a-list
              v-if="analysisResult.risks && analysisResult.risks.length > 0"
              :data-source="analysisResult.risks"
            >
              <template #renderItem="{ item, index }">
                <a-list-item>
                  <a-list-item-meta>
                    <template #title>
                      {{ index + 1 }}. {{ item.clause }}
                      <a-tag :color="getRiskColor(item.severity)">
                        {{ item.severity }}
                      </a-tag>
                    </template>
                    <template #description>
                      {{ item.risk }}
                    </template>
                  </a-list-item-meta>
                </a-list-item>
              </template>
            </a-list>
            <a-empty v-else description="未发现风险点" />

            <!-- 改进建议 -->
            <a-divider>改进建议</a-divider>
            <a-list
              v-if="analysisResult.suggestions && analysisResult.suggestions.length > 0"
              :data-source="analysisResult.suggestions"
            >
              <template #renderItem="{ item, index }">
                <a-list-item>
                  <a-list-item-meta>
                    <template #title>
                      {{ index + 1 }}. 建议
                    </template>
                    <template #description>
                      {{ item }}
                    </template>
                  </a-list-item-meta>
                </a-list-item>
              </template>
            </a-list>
            <a-empty v-else description="暂无建议" />
          </a-card>

          <a-card v-else :bordered="false">
            <a-empty description="分析结果不存在" />
          </a-card>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { documentApi } from '@/api/document'
import { message } from 'ant-design-vue'
import {
  StarOutlined,
  FileOutlined
} from '@ant-design/icons-vue'

const route = useRoute()
const loading = ref(true)
const analysisResult = ref(null)
const pollInterval = ref(null)

// 颜色函数
const getScoreColor = (score) => {
  if (score >= 80) return '#52c41a'  // 绿色
  if (score >= 60) return '#faad14'  // 黄色
  return '#f5222d'  // 红色
}

const getRiskLevelColor = (level) => {
  return {
    'high': 'red',
    'medium': 'orange',
    'low': 'green'
  }[level] || 'blue'
}

const getRiskLevelText = (level) => {
  return {
    'high': '高风险',
    'medium': '中风险',
    'low': '低风险'
  }[level] || '未知'
}

const getRiskColor = (severity) => {
  return {
    'high': 'red',
    'medium': 'orange',
    'low': 'green'
  }[severity] || 'blue'
}

// 获取分析结果
const fetchAnalysisResult = async () => {
  try {
    const taskId = route.params.id
    const response = await documentApi.getAnalysisResult(taskId)

    if (response && response.data) {
      analysisResult.value = response.data
      loading.value = false
      clearInterval(pollInterval.value)  // 获取到结果后停止轮询
    }
  } catch (error) {
    if (error.response && error.response.status === 400) {
      // 分析未完成，继续轮询
      console.log('分析中...')
    } else {
      message.error('获取分析结果失败')
      loading.value = false
    }
  }
}

// 导出PDF
const exportPdf = () => {
  message.info('PDF导出功能敬请期待')
  // TODO: 实现PDF导出
}

onMounted(() => {
  // 首先尝试获取结果
  fetchAnalysisResult()

  // 如果分析未完成，每5秒轮询一次
  pollInterval.value = setInterval(() => {
    if (analysisResult.value) {
      clearInterval(pollInterval.value)
    } else {
      fetchAnalysisResult()
    }
  }, 5000)
})

onUnmounted(() => {
  if (pollInterval.value) {
    clearInterval(pollInterval.value)
  }
})
</script>

<style scoped>
.analysis-container {
  max-width: 1000px;
  margin: 0 auto;
}

.score-row {
  margin-bottom: 24px;
}

.risk-item {
  margin-bottom: 16px;
  padding: 12px;
  border-left: 4px solid #faad14;
  background: #fffbe6;
}
</style>
```

---

### 周四-周五 (11-13 ~ 11-16): 完整流程测试与优化

**完整E2E测试流程**:

```
1. 用户上传文档
   ↓
2. 后端解析文件 (PDF/Word)
   ↓
3. 执行文本分块
   ↓
4. 生成向量并保存
   ↓
5. 用户点击"分析"
   ↓
6. 创建分析任务
   ↓
7. 异步执行分析:
   - 检索相关法规
   - 构建RAG上下文
   - 调用LLM
   - 保存结果
   ↓
8. 前端轮询获取结果
   ↓
9. 显示分析报告
   ↓
10. 用户可以查看风险和建议
```

**性能验证**:
- 文件解析: < 10s (取决于文件大小)
- 知识库搜索: < 1s
- LLM分析: < 30s
- 总体E2E: < 50s

**里程碑M3检查表**:
- [ ] LangChain4j集成完成
- [ ] DeepSeek API配置成功
- [ ] AnalysisTaskService实现完整
- [ ] 分析流程E2E测试通过
- [ ] 前端分析结果展示完成
- [ ] 性能目标达成

---

## 第四部分：第四周 (2025-11-17 ~ 2025-11-26) - 前端优化、测试与部署

**目标**: 完善UI、补充测试、Docker化、性能优化

### 周一 (11-17): 前端优化与完善

#### 任务清单
- [ ] 完善DocumentUpload上传成功后跳转
- [ ] 添加分析任务创建和轮询
- [ ] 优化各页面的加载状态
- [ ] 修复已知的前端bug

### 周二 (11-18): PDF报告导出

```java
// 实现PDF导出服务
// 使用iText或Apache PDFBox
// 生成专业的法律分析报告
```

### 周三 (11-19): 单元测试补充

- Service层测试: ≥90%覆盖率
- Controller层测试: ≥80%覆盖率
- Mapper层测试: ≥80%覆盖率
- 总覆盖率目标: ≥85%

### 周四 (11-20): Docker容器化

```dockerfile
# Dockerfile编写
# docker-compose.yml配置
# 一键启动脚本
```

### 周五 (11-21-26): 性能优化与最终测试

- 数据库查询优化
- Redis缓存配置
- 并发测试(JMeter)
- 上线前的全面测试

---

**文档完成日期**: 2025-10-29
**下一步**: 开始执行第二周计划
