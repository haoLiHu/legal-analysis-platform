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
              <a-breadcrumb-item>
                <router-link to="/dashboard">首页</router-link>
              </a-breadcrumb-item>
              <a-breadcrumb-item>
                <router-link to="/document">文档管理</router-link>
              </a-breadcrumb-item>
              <a-breadcrumb-item>文档详情</a-breadcrumb-item>
            </a-breadcrumb>
          </div>
          
          <div class="header-right">
            <a-dropdown>
              <a-avatar :size="32" style="background-color: #1890ff;">
                {{ userStore.userInfo.username?.charAt(0)?.toUpperCase() || 'U' }}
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
          <a-spin :spinning="loading" size="large">
            <div v-if="!loading && document">
              <!-- 文档基本信息 -->
              <a-card title="文档信息" class="detail-card">
                <template #extra>
                  <a-space>
                    <a-button v-if="document.status === 1" type="primary" @click="analyzeDocument">
                      <ExperimentOutlined />
                      开始分析
                    </a-button>
                    <a-button v-if="document.status === 3" type="success" @click="viewAnalysis">
                      <FileSearchOutlined />
                      查看分析结果
                    </a-button>
                    <a-button @click="downloadDocument">
                      <DownloadOutlined />
                      下载
                    </a-button>
                    <a-popconfirm
                      title="确定要删除这个文档吗？"
                      @confirm="deleteDocument"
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
                
                <a-row :gutter="24">
                  <a-col :span="12">
                    <a-descriptions :column="1" bordered>
                      <a-descriptions-item label="文档名称">
                        <div class="document-name">
                          <FileTextOutlined style="margin-right: 8px; color: #1890ff;" />
                          {{ document.originalName }}
                        </div>
                      </a-descriptions-item>
                      
                      <a-descriptions-item label="文件大小">
                        {{ formatFileSize(document.fileSize) }}
                      </a-descriptions-item>
                      
                      <a-descriptions-item label="文件类型">
                        <a-tag color="blue">{{ getFileTypeDisplay(document.fileExtension) }}</a-tag>
                      </a-descriptions-item>
                      
                      <a-descriptions-item label="文档状态">
                        <a-tag :color="getStatusColor(document.status)">
                          {{ getStatusText(document.status) }}
                        </a-tag>
                      </a-descriptions-item>
                      
                      <a-descriptions-item label="上传用户">
                        <a-avatar :size="24" style="background-color: #52c41a; margin-right: 8px;">
                          {{ document.uploadUsername?.charAt(0)?.toUpperCase() }}
                        </a-avatar>
                        {{ document.uploadUsername }}
                      </a-descriptions-item>
                    </a-descriptions>
                  </a-col>
                  
                  <a-col :span="12">
                    <a-descriptions :column="1" bordered>
                      <a-descriptions-item label="上传时间">
                        <ClockCircleOutlined style="margin-right: 8px;" />
                        {{ formatDateTime(document.createTime) }}
                      </a-descriptions-item>
                      
                      <a-descriptions-item label="最后更新">
                        <SyncOutlined style="margin-right: 8px;" />
                        {{ formatDateTime(document.updateTime) }}
                      </a-descriptions-item>
                      
                      <a-descriptions-item label="文档描述">
                        {{ document.description || '无描述' }}
                      </a-descriptions-item>
                      
                      <a-descriptions-item label="文档ID">
                        <a-tag color="default">{{ document.id }}</a-tag>
                      </a-descriptions-item>
                      
                      <a-descriptions-item label="风险等级">
                        <a-tag v-if="document.riskLevel" :color="getRiskColor(document.riskLevel)">
                          {{ getRiskText(document.riskLevel) }}
                        </a-tag>
                        <span v-else style="color: #999;">暂未分析</span>
                      </a-descriptions-item>
                    </a-descriptions>
                  </a-col>
                </a-row>
              </a-card>
              
              <!-- 分析进度（如果正在分析中） -->
              <a-card v-if="document.status === 2" title="分析进度" class="detail-card analysis-progress">
                <a-progress :percent="analysisProgress" status="active">
                  <template #format="percent">
                    <span>{{ percent }}% 正在分析中...</span>
                  </template>
                </a-progress>
                <p style="margin-top: 16px; color: #666;">
                  <LoadingOutlined style="margin-right: 8px;" />
                  AI正在对您的文档进行深度分析，请稍候...
                </p>
              </a-card>
              
              <!-- 操作记录 -->
              <a-card title="操作记录" class="detail-card">
                <a-timeline>
                  <a-timeline-item color="green">
                    <template #dot>
                      <UploadOutlined style="font-size: 16px;" />
                    </template>
                    <p><strong>文档上传</strong></p>
                    <p style="color: #666;">{{ formatDateTime(document.createTime) }} 由 {{ document.uploadUsername }} 上传</p>
                  </a-timeline-item>
                  
                  <a-timeline-item v-if="document.status >= 2" color="blue">
                    <template #dot>
                      <ExperimentOutlined style="font-size: 16px;" />
                    </template>
                    <p><strong>开始分析</strong></p>
                    <p style="color: #666;">AI分析任务已启动</p>
                  </a-timeline-item>
                  
                  <a-timeline-item v-if="document.status === 3" color="green">
                    <template #dot>
                      <CheckCircleOutlined style="font-size: 16px;" />
                    </template>
                    <p><strong>分析完成</strong></p>
                    <p style="color: #666;">文档分析已完成，可查看分析结果</p>
                  </a-timeline-item>
                  
                  <a-timeline-item v-if="document.status === 4" color="red">
                    <template #dot>
                      <CloseCircleOutlined style="font-size: 16px;" />
                    </template>
                    <p><strong>分析失败</strong></p>
                    <p style="color: #666;">文档分析过程中出现错误</p>
                  </a-timeline-item>
                </a-timeline>
              </a-card>
            </div>
            
            <!-- 文档不存在 -->
            <a-result
              v-else-if="!loading && !document"
              status="404"
              title="文档不存在"
              sub-title="抱歉，您访问的文档不存在或已被删除。"
            >
              <template #extra>
                <a-button type="primary" @click="$router.push('/document')">
                  返回文档列表
                </a-button>
              </template>
            </a-result>
          </a-spin>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  DashboardOutlined,
  UploadOutlined,
  FileTextOutlined,
  LogoutOutlined,
  ExperimentOutlined,
  FileSearchOutlined,
  DownloadOutlined,
  DeleteOutlined,
  ClockCircleOutlined,
  SyncOutlined,
  LoadingOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined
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
    ExperimentOutlined,
    FileSearchOutlined,
    DownloadOutlined,
    DeleteOutlined,
    ClockCircleOutlined,
    SyncOutlined,
    LoadingOutlined,
    CheckCircleOutlined,
    CloseCircleOutlined
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    const userStore = useUserStore()
    
    const collapsed = ref(false)
    const selectedKeys = ref(['/document'])
    const loading = ref(false)
    const document = ref(null)
    const analysisProgress = ref(0)
    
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
    
    // 加载文档详情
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
    
    // 分析文档
    const analyzeDocument = async () => {
      try {
        await documentApi.analyzeDocument(documentId)
        message.success('分析任务已启动')
        document.value.status = 2 // 更新状态为分析中
        startProgressSimulation()
      } catch (error) {
        console.error('启动分析失败:', error)
        message.error('启动分析失败')
      }
    }
    
    // 模拟分析进度
    const startProgressSimulation = () => {
      analysisProgress.value = 0
      const interval = setInterval(() => {
        if (analysisProgress.value >= 100) {
          clearInterval(interval)
          // 重新加载文档状态
          loadDocumentDetail()
        } else {
          analysisProgress.value += Math.random() * 15
          if (analysisProgress.value > 100) {
            analysisProgress.value = 100
          }
        }
      }, 1000)
    }
    
    // 查看分析结果
    const viewAnalysis = () => {
      router.push(`/analysis/${documentId}`)
    }
    
    // 下载文档
    const downloadDocument = () => {
      message.info('下载功能待实现')
      // TODO: 实现文档下载功能
    }
    
    // 删除文档
    const deleteDocument = async () => {
      try {
        await documentApi.deleteDocument(documentId)
        message.success('删除成功')
        router.push('/document')
      } catch (error) {
        console.error('删除失败:', error)
        message.error('删除失败')
      }
    }
    
    // 工具函数
    const getStatusColor = (status) => {
      const colorMap = {
        1: 'blue',    // 已上传
        2: 'orange',  // 分析中
        3: 'green',   // 已完成
        4: 'red'      // 分析失败
      }
      return colorMap[status] || 'default'
    }
    
    const getStatusText = (status) => {
      const textMap = {
        1: '已上传',
        2: '分析中',
        3: '分析完成',
        4: '分析失败'
      }
      return textMap[status] || '未知'
    }
    
    const getRiskColor = (risk) => {
      const colorMap = {
        'low': 'green',
        'medium': 'orange',
        'high': 'red'
      }
      return colorMap[risk] || 'default'
    }
    
    const getRiskText = (risk) => {
      const textMap = {
        'low': '低风险',
        'medium': '中风险',
        'high': '高风险'
      }
      return textMap[risk] || '未知'
    }
    
    const getFileTypeDisplay = (extension) => {
      if (!extension) return '未知'
      const ext = extension.toLowerCase()
      if (ext === '.pdf') return 'PDF'
      if (['.doc', '.docx'].includes(ext)) return 'Word'
      if (['.jpg', '.jpeg', '.png', '.gif'].includes(ext)) return '图片'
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
      // 如果文档正在分析中，启动进度模拟
      if (document.value && document.value.status === 2) {
        startProgressSimulation()
      }
    })
    
    return {
      collapsed,
      selectedKeys,
      loading,
      document,
      analysisProgress,
      userStore,
      onCollapse,
      handleMenuClick,
      handleLogout,
      analyzeDocument,
      viewAnalysis,
      downloadDocument,
      deleteDocument,
      getStatusColor,
      getStatusText,
      getRiskColor,
      getRiskText,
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
  max-width: 1200px;
  margin: 0 auto;
}

.detail-card {
  margin-bottom: 24px;
}

.document-name {
  display: flex;
  align-items: center;
  font-weight: 500;
}

.analysis-progress {
  .ant-card-body {
    padding: 32px;
    text-align: center;
  }
}

:deep(.ant-descriptions-item-label) {
  font-weight: 500;
  background-color: #fafafa;
}

:deep(.ant-timeline-item-content) {
  margin-left: 32px;
}
</style>