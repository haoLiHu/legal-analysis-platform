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
              <a-breadcrumb-item>
                <a @click="$router.push('/document')">文档管理</a>
              </a-breadcrumb-item>
              <a-breadcrumb-item>文档详情</a-breadcrumb-item>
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
        <div class="document-detail-container">
          <a-spin :spinning="loading">
            <a-card v-if="document" :title="document.originalName">
              <!-- 操作按钮 -->
              <template #extra>
                <a-space>
                  <a-button
                    v-if="document.status === 1"
                    type="primary"
                    @click="handleAnalyze"
                  >
                    <ExperimentOutlined />
                    开始分析
                  </a-button>

                  <a-button
                    v-if="document.status === 3"
                    type="primary"
                    @click="viewAnalysis"
                  >
                    <FileSearchOutlined />
                    查看分析结果
                  </a-button>

                  <a-button @click="$router.back()">
                    <ArrowLeftOutlined />
                    返回
                  </a-button>

                  <a-popconfirm
                    title="确定要删除这个文档吗？"
                    @confirm="handleDelete"
                    ok-text="确定"
                    cancel-text="取消"
                  >
                    <a-button danger>
                      <DeleteOutlined />
                      删除
                    </a-button>
                  </a-popconfirm>
                </a-space>
              </template>

              <!-- 文档信息 -->
              <a-descriptions bordered :column="2">
                <a-descriptions-item label="文档ID">
                  {{ document.id }}
                </a-descriptions-item>

                <a-descriptions-item label="文档状态">
                  <a-tag :color="getStatusColor(document.status)">
                    {{ getStatusText(document.status) }}
                  </a-tag>
                </a-descriptions-item>

                <a-descriptions-item label="文件名">
                  {{ document.originalName }}
                </a-descriptions-item>

                <a-descriptions-item label="文件类型">
                  {{ getFileTypeDisplay(document.fileExtension) }}
                </a-descriptions-item>

                <a-descriptions-item label="文件大小">
                  {{ formatFileSize(document.fileSize) }}
                </a-descriptions-item>

                <a-descriptions-item label="上传用户">
                  {{ document.uploadUsername }}
                </a-descriptions-item>

                <a-descriptions-item label="上传时间">
                  {{ formatDateTime(document.createTime) }}
                </a-descriptions-item>

                <a-descriptions-item label="最后更新">
                  {{ formatDateTime(document.createTime) }}
                </a-descriptions-item>

                <a-descriptions-item label="文档描述" :span="2">
                  {{ document.description || '无描述' }}
                </a-descriptions-item>
              </a-descriptions>

              <!-- 分析进度（如果正在分析中） -->
              <a-card
                v-if="document.status === 2"
                title="分析进度"
                style="margin-top: 24px;"
              >
                <a-progress :percent="50" status="active" />
                <p style="margin-top: 16px; color: #666;">
                  <LoadingOutlined /> 正在分析文档内容，请稍候...
                </p>
              </a-card>
            </a-card>

            <a-empty v-else description="文档不存在" />
          </a-spin>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  DashboardOutlined,
  UploadOutlined,
  FileTextOutlined,
  LogoutOutlined,
  ArrowLeftOutlined,
  DeleteOutlined,
  ExperimentOutlined,
  FileSearchOutlined,
  LoadingOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '@/store/user'
import { documentApi } from '@/api/document'

export default {
  name: 'DocumentDetail',
  components: {
    DashboardOutlined,
    UploadOutlined,
    FileTextOutlined,
    LogoutOutlined,
    ArrowLeftOutlined,
    DeleteOutlined,
    ExperimentOutlined,
    FileSearchOutlined,
    LoadingOutlined
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const userStore = useUserStore()

    const collapsed = ref(false)
    const selectedKeys = ref(['/document'])
    const loading = ref(false)
    const document = ref(null)

    const documentId = route.params.id

    const onCollapse = (collapsed) => {
      console.log('collapsed', collapsed)
    }

    const handleMenuClick = ({ key }) => {
      router.push(key)
    }

    const handleLogout = () => {
      userStore.logout()
      message.success('退出成功')
    }

    const loadDocumentDetail = async () => {
      loading.value = true
      try {
        const response = await documentApi.getDocumentDetail(documentId)

        if (response.data) {
          document.value = response.data
        }
      } catch (error) {
        console.error('加载文档详情失败:', error)
        message.error('加载文档详情失败')
      } finally {
        loading.value = false
      }
    }

    const handleAnalyze = async () => {
      try {
        await documentApi.analyzeDocument(documentId)
        message.success('分析任务已启动')
        // 重新加载文档详情以更新状态
        loadDocumentDetail()
      } catch (error) {
        console.error('启动分析失败:', error)
        message.error('启动分析失败')
      }
    }

    const viewAnalysis = () => {
      router.push(`/analysis/${documentId}`)
    }

    const handleDelete = async () => {
      try {
        await documentApi.deleteDocument(documentId)
        message.success('删除成功')
        router.push('/document')
      } catch (error) {
        console.error('删除失败:', error)
        message.error('删除失败')
      }
    }

    const getStatusColor = (status) => {
      const colorMap = {
        0: 'default',
        1: 'blue',
        2: 'orange',
        3: 'green',
        4: 'red'
      }
      return colorMap[status] || 'default'
    }

    const getStatusText = (status) => {
      const textMap = {
        0: '上传中',
        1: '已上传',
        2: '分析中',
        3: '已完成',
        4: '分析失败'
      }
      return textMap[status] || '未知'
    }

    const getFileTypeDisplay = (extension) => {
      if (!extension) return '未知'
      const ext = extension.toLowerCase()
      if (ext === '.pdf') return 'PDF文档'
      if (['.doc', '.docx'].includes(ext)) return 'Word文档'
      if (['.jpg', '.jpeg', '.png', '.gif'].includes(ext)) return '图片文件'
      return extension.toUpperCase()
    }

    const formatFileSize = (bytes) => {
      if (!bytes) return '0B'
      const sizes = ['B', 'KB', 'MB', 'GB']
      let i = 0
      while (bytes >= 1024 && i < sizes.length - 1) {
        bytes /= 1024
        i++
      }
      return Math.round(bytes * 100) / 100 + sizes[i]
    }

    const formatDateTime = (dateTime) => {
      if (!dateTime) return '-'
      if (typeof dateTime === 'string') {
        return dateTime.replace('T', ' ').substring(0, 19)
      }
      return dateTime
    }

    onMounted(() => {
      loadDocumentDetail()
    })

    return {
      collapsed,
      selectedKeys,
      loading,
      document,
      userStore,
      onCollapse,
      handleMenuClick,
      handleLogout,
      handleAnalyze,
      viewAnalysis,
      handleDelete,
      getStatusColor,
      getStatusText,
      getFileTypeDisplay,
      formatFileSize,
      formatDateTime
    }
  }
}
</script>

<style lang="scss" scoped>
.main-layout {
  height: 100vh;
}

.logo {
  height: 32px;
  margin: 16px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
}

.header {
  background: white;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.content {
  margin: 24px;
  overflow: auto;
}

.document-detail-container {
  background: white;
  min-height: calc(100vh - 112px);
}
</style>
