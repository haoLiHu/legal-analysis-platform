<template>
  <div class="knowledge-base">
    <a-card title="知识库检索" :bordered="false" class="search-card">
      <a-form layout="vertical">
        <a-row :gutter="16">
          <a-col :span="16">
            <a-form-item label="检索内容">
              <a-input-search
                v-model:value="searchQuery"
                placeholder="输入法律问题或关键词进行检索"
                size="large"
                enter-button="检索"
                @search="handleSearch"
                :loading="searching"
              />
            </a-form-item>
          </a-col>
          <a-col :span="4">
            <a-form-item label="返回结果数">
              <a-input-number
                v-model:value="topK"
                :min="1"
                :max="20"
                style="width: 100%"
              />
            </a-form-item>
          </a-col>
          <a-col :span="4">
            <a-form-item label="分类过滤">
              <a-input
                v-model:value="categoryFilter"
                placeholder="可选"
              />
            </a-form-item>
          </a-col>
        </a-row>
      </a-form>

      <!-- 检索结果 -->
      <div v-if="searchResults.length > 0" class="search-results">
        <a-divider>检索结果（{{ searchResults.length }} 条）</a-divider>
        <a-list
          :data-source="searchResults"
          :pagination="{
            pageSize: 5,
            showSizeChanger: false
          }"
        >
          <template #renderItem="{ item, index }">
            <a-list-item>
              <a-list-item-meta>
                <template #title>
                  <span class="result-index">{{ index + 1 }}.</span>
                  <span class="result-title">{{ item.title }}</span>
                  <a-tag v-if="item.category" color="blue" style="margin-left: 8px">
                    {{ item.category }}
                  </a-tag>
                </template>
                <template #description>
                  <div class="result-content">{{ item.content }}</div>
                  <div class="result-meta">
                    <span v-if="item.source">来源: {{ item.source }}</span>
                    <span v-if="item.similarity" style="margin-left: 16px">
                      相似度: {{ (item.similarity * 100).toFixed(2) }}%
                    </span>
                    <span v-if="item.chunkIndex > 0" style="margin-left: 16px">
                      分块: #{{ item.chunkIndex }}
                    </span>
                  </div>
                </template>
              </a-list-item-meta>
            </a-list-item>
          </template>
        </a-list>
      </div>

      <a-empty
        v-else-if="hasSearched"
        description="未找到相关结果"
      />
    </a-card>

    <!-- 索引管理 -->
    <a-card title="索引管理" :bordered="false" class="index-card" style="margin-top: 24px">
      <a-space direction="vertical" style="width: 100%">
        <a-alert
          message="索引管理说明"
          description="索引管理用于将已上传并解析的文档加入知识库。索引后的文档可以通过上方的检索功能进行语义搜索。"
          type="info"
          show-icon
        />

        <a-row :gutter="16">
          <a-col :span="12">
            <a-card size="small" title="索引单个文档">
              <a-form layout="vertical">
                <a-form-item label="文档ID">
                  <a-input-number
                    v-model:value="documentIdToIndex"
                    :min="1"
                    placeholder="输入要索引的文档ID"
                    style="width: 100%"
                  />
                </a-form-item>
                <a-button
                  type="primary"
                  @click="handleIndexDocument"
                  :loading="indexing"
                  block
                >
                  索引文档
                </a-button>
              </a-form>
            </a-card>
          </a-col>

          <a-col :span="12">
            <a-card size="small" title="批量操作">
              <a-space direction="vertical" style="width: 100%">
                <a-button
                  type="primary"
                  @click="handleReindexAll"
                  :loading="reindexing"
                  block
                  danger
                >
                  重新索引所有文档
                </a-button>
                <a-alert
                  message="警告"
                  description="此操作会清空现有索引并重新索引所有文档，可能需要较长时间"
                  type="warning"
                  show-icon
                />
              </a-space>
            </a-card>
          </a-col>
        </a-row>

        <!-- 统计信息 -->
        <a-card size="small" title="知识库统计" style="margin-top: 16px">
          <a-descriptions :column="3" size="small">
            <a-descriptions-item label="总文档数">
              <a-statistic :value="stats.totalDocuments" />
            </a-descriptions-item>
            <a-descriptions-item label="已索引文档">
              <a-statistic :value="stats.indexedDocuments" />
            </a-descriptions-item>
            <a-descriptions-item label="总分块数">
              <a-statistic :value="stats.totalChunks" />
            </a-descriptions-item>
          </a-descriptions>
        </a-card>
      </a-space>
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { message } from 'ant-design-vue'
import {
  searchKnowledge,
  searchKnowledgeByCategory,
  indexDocument,
  reindexAll
} from '@/api/knowledge'

// 检索相关
const searchQuery = ref('')
const topK = ref(5)
const categoryFilter = ref('')
const searchResults = ref([])
const hasSearched = ref(false)
const searching = ref(false)

// 索引相关
const documentIdToIndex = ref(null)
const indexing = ref(false)
const reindexing = ref(false)

// 统计信息
const stats = reactive({
  totalDocuments: 0,
  indexedDocuments: 0,
  totalChunks: 0
})

// 检索知识库
const handleSearch = async () => {
  if (!searchQuery.value || searchQuery.value.trim() === '') {
    message.warning('请输入检索内容')
    return
  }

  searching.value = true
  hasSearched.value = true

  try {
    let response
    if (categoryFilter.value && categoryFilter.value.trim() !== '') {
      response = await searchKnowledgeByCategory(
        searchQuery.value,
        categoryFilter.value,
        topK.value
      )
    } else {
      response = await searchKnowledge(searchQuery.value, topK.value)
    }

    if (response.code === 200) {
      searchResults.value = response.data || []
      if (searchResults.value.length > 0) {
        message.success(`检索成功，找到 ${searchResults.value.length} 条结果`)
      } else {
        message.info('未找到相关结果')
      }
    } else {
      message.error(response.message || '检索失败')
      searchResults.value = []
    }
  } catch (error) {
    console.error('检索失败:', error)
    message.error('检索失败，请稍后重试')
    searchResults.value = []
  } finally {
    searching.value = false
  }
}

// 索引单个文档
const handleIndexDocument = async () => {
  if (!documentIdToIndex.value || documentIdToIndex.value <= 0) {
    message.warning('请输入有效的文档ID')
    return
  }

  indexing.value = true

  try {
    const response = await indexDocument(documentIdToIndex.value)

    if (response.code === 200) {
      message.success(response.message || '索引成功')
      documentIdToIndex.value = null
      // 刷新统计信息
      loadStats()
    } else {
      message.error(response.message || '索引失败')
    }
  } catch (error) {
    console.error('索引失败:', error)
    message.error('索引失败，请稍后重试')
  } finally {
    indexing.value = false
  }
}

// 重新索引所有文档
const handleReindexAll = async () => {
  reindexing.value = true

  try {
    const response = await reindexAll()

    if (response.code === 200) {
      message.success(response.message || '重新索引完成')
      // 刷新统计信息
      loadStats()
    } else {
      message.error(response.message || '重新索引失败')
    }
  } catch (error) {
    console.error('重新索引失败:', error)
    message.error('重新索引失败，请稍后重试')
  } finally {
    reindexing.value = false
  }
}

// 加载统计信息（占位函数，需要后端提供统计API）
const loadStats = () => {
  // TODO: 调用统计API
  stats.totalDocuments = 0
  stats.indexedDocuments = 0
  stats.totalChunks = 0
}
</script>

<style scoped lang="scss">
.knowledge-base {
  padding: 24px;

  .search-card {
    margin-bottom: 24px;
  }

  .search-results {
    margin-top: 24px;

    .result-index {
      color: #999;
      margin-right: 8px;
    }

    .result-title {
      font-weight: 500;
      font-size: 16px;
    }

    .result-content {
      color: #666;
      line-height: 1.6;
      margin: 8px 0;
      max-height: 80px;
      overflow: hidden;
      text-overflow: ellipsis;
      display: -webkit-box;
      -webkit-line-clamp: 3;
      -webkit-box-orient: vertical;
    }

    .result-meta {
      color: #999;
      font-size: 12px;
      margin-top: 8px;
    }
  }

  .index-card {
    :deep(.ant-card-body) {
      padding: 24px;
    }
  }
}
</style>
