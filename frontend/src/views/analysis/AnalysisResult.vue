<template>
  <div class="analysis-result">
    <!-- 返回按钮 -->
    <a-button
      type="text"
      @click="goBack"
      style="margin-bottom: 24px"
    >
      ← 返回
    </a-button>

    <!-- 加载状态 -->
    <a-spin v-if="loading" tip="加载中..." size="large" style="width: 100%" />

    <!-- 任务信息卡片 -->
    <a-card v-else-if="task" title="分析任务详情" class="task-card" :bordered="false">
      <!-- 任务状态栏 -->
      <a-row :gutter="24" style="margin-bottom: 24px">
        <a-col :span="6">
          <a-statistic
            title="任务状态"
            :value="task.statusName"
            :value-style="{ color: getStatusColor(task.status) }"
          />
        </a-col>
        <a-col :span="6">
          <a-statistic
            title="分析类型"
            :value="getAnalysisTypeName(task.analysisType)"
          />
        </a-col>
        <a-col :span="6">
          <a-statistic
            title="处理耗时"
            :value="task.durationMs ? (task.durationMs + 'ms') : '-'"
          />
        </a-col>
        <a-col :span="6">
          <a-statistic
            title="Token消耗"
            :value="task.tokenCount || '-'"
          />
        </a-col>
      </a-row>

      <!-- 文档信息 -->
      <a-divider>文档信息</a-divider>
      <a-descriptions :column="1" size="small" bordered>
        <a-descriptions-item label="文档标题">
          {{ task.documentTitle }}
        </a-descriptions-item>
        <a-descriptions-item label="创建时间">
          {{ formatTime(task.createTime) }}
        </a-descriptions-item>
        <a-descriptions-item label="开始时间" v-if="task.startTime">
          {{ formatTime(task.startTime) }}
        </a-descriptions-item>
        <a-descriptions-item label="完成时间" v-if="task.endTime">
          {{ formatTime(task.endTime) }}
        </a-descriptions-item>
      </a-descriptions>

      <!-- 分析结果 -->
      <a-divider v-if="task.status === 2">分析结果</a-divider>
      <div v-if="task.status === 2" class="result-content">
        <a-alert
          message="分析完成"
          description="以下是AI对您的法律文档的分析结果"
          type="success"
          show-icon
          style="margin-bottom: 16px"
        />

        <!-- 结果以Markdown格式显示 -->
        <div class="markdown-content">
          {{ task.result }}
        </div>

        <!-- 导出结果按钮 -->
        <a-space style="margin-top: 24px">
          <a-button type="primary" @click="exportPDF">
            导出为PDF
          </a-button>
          <a-button @click="copyResult">
            复制结果
          </a-button>
        </a-space>
      </div>

      <!-- 错误信息 -->
      <div v-if="task.status === 3" class="error-content">
        <a-alert
          message="分析失败"
          :description="task.errorMessage || '未知错误'"
          type="error"
          show-icon
        />
      </div>

      <!-- 处理中状态 -->
      <div v-if="task.status === 1" class="processing-content">
        <a-alert
          message="分析进行中"
          description="请稍候，AI正在分析您的文档..."
          type="info"
          show-icon
          style="margin-bottom: 16px"
        />
        <a-spin size="large" />
      </div>

      <!-- 待处理状态 -->
      <div v-if="task.status === 0" class="pending-content">
        <a-alert
          message="待处理"
          description="任务已创建，等待处理..."
          type="warning"
          show-icon
        />
      </div>
    </a-card>

    <!-- 错误提示 -->
    <a-result v-else status="404" title="任务不存在" @back="goBack">
      <template #extra>
        <a-button type="primary" @click="goBack">返回</a-button>
      </template>
    </a-result>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { getTask } from '@/api/analysis'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const task = ref(null)
const pollingInterval = ref(null)

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 获取任务状态颜色
const getStatusColor = (status) => {
  switch (status) {
    case 0:
      return '#faad14' // 待处理 - 橙色
    case 1:
      return '#1890ff' // 处理中 - 蓝色
    case 2:
      return '#52c41a' // 已完成 - 绿色
    case 3:
      return '#f5222d' // 失败 - 红色
    default:
      return '#000'
  }
}

// 获取分析类型名称
const getAnalysisTypeName = (type) => {
  switch (type) {
    case 'legal_review':
      return '法律评审'
    case 'risk_assessment':
      return '风险评估'
    case 'improvement_suggestions':
      return '改进建议'
    default:
      return type
  }
}

// 加载任务
const loadTask = async () => {
  const taskId = route.params.id
  if (!taskId) {
    loading.value = false
    return
  }

  try {
    const response = await getTask(taskId)
    if (response.code === 200) {
      task.value = response.data
      // 如果任务还在处理中，继续轮询
      if (response.data.status === 0 || response.data.status === 1) {
        startPolling()
      } else {
        // 任务已完成或失败，停止轮询
        stopPolling()
      }
    } else {
      message.error(response.message || '加载任务失败')
    }
  } catch (error) {
    console.error('加载任务失败:', error)
    message.error('加载任务失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 开始轮询
const startPolling = () => {
  if (pollingInterval.value) return

  pollingInterval.value = setInterval(() => {
    loadTask()
  }, 3000) // 每3秒轮询一次
}

// 停止轮询
const stopPolling = () => {
  if (pollingInterval.value) {
    clearInterval(pollingInterval.value)
    pollingInterval.value = null
  }
}

// 导出为PDF
const exportPDF = () => {
  message.info('PDF导出功能开发中...')
}

// 复制结果
const copyResult = async () => {
  if (!task.value || !task.value.result) return

  try {
    await navigator.clipboard.writeText(task.value.result)
    message.success('已复制到剪贴板')
  } catch (error) {
    console.error('复制失败:', error)
    message.error('复制失败')
  }
}

// 返回
const goBack = () => {
  router.back()
}

// 生命周期
onMounted(() => {
  loadTask()
})

onUnmounted(() => {
  stopPolling()
})
</script>

<style scoped lang="scss">
.analysis-result {
  padding: 24px;

  .task-card {
    margin-bottom: 24px;

    :deep(.ant-card-head) {
      border-bottom: 1px solid #f0f0f0;
    }
  }

  .result-content {
    padding: 16px;
    background-color: #fafafa;
    border-radius: 4px;

    .markdown-content {
      background-color: white;
      padding: 16px;
      border-radius: 4px;
      line-height: 1.8;
      color: #333;
      white-space: pre-wrap;
      word-wrap: break-word;
      font-size: 14px;
      max-height: 600px;
      overflow-y: auto;

      // 简单的代码块样式
      pre {
        background-color: #f5f5f5;
        padding: 12px;
        border-radius: 4px;
        overflow-x: auto;
        margin: 8px 0;

        code {
          font-family: 'Monaco', 'Courier New', monospace;
          color: #d63384;
        }
      }
    }
  }

  .error-content {
    padding: 16px;
    background-color: #fff1f0;
    border-radius: 4px;
  }

  .processing-content {
    padding: 24px;
    text-align: center;
  }

  .pending-content {
    padding: 16px;
  }
}
</style>
