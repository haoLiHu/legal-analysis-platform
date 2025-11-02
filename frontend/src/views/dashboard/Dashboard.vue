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

        <a-menu-item key="/knowledge">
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
              <a-breadcrumb-item>仪表板</a-breadcrumb-item>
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
        <div class="dashboard-container">
          <!-- 统计卡片 -->
          <a-row :gutter="16" class="stats-row">
            <a-col :span="6">
              <a-card>
                <a-statistic
                  title="总文档数"
                  :value="stats.totalDocuments"
                  :value-style="{ color: '#1890ff' }"
                >
                  <template #prefix>
                    <FileTextOutlined />
                  </template>
                </a-statistic>
              </a-card>
            </a-col>
            
            <a-col :span="6">
              <a-card>
                <a-statistic
                  title="已分析文档"
                  :value="stats.analyzedDocuments"
                  :value-style="{ color: '#52c41a' }"
                >
                  <template #prefix>
                    <CheckCircleOutlined />
                  </template>
                </a-statistic>
              </a-card>
            </a-col>
            
            <a-col :span="6">
              <a-card>
                <a-statistic
                  title="分析中文档"
                  :value="stats.analyzingDocuments"
                  :value-style="{ color: '#faad14' }"
                >
                  <template #prefix>
                    <ExclamationCircleOutlined />
                  </template>
                </a-statistic>
              </a-card>
            </a-col>
            
            <a-col :span="6">
              <a-card>
                <a-statistic
                  title="本月上传"
                  :value="stats.monthlyUploads"
                  :value-style="{ color: '#722ed1' }"
                >
                  <template #prefix>
                    <UploadOutlined />
                  </template>
                </a-statistic>
              </a-card>
            </a-col>
          </a-row>
          
          <!-- 最近文档 -->
          <a-card title="最近上传的文档" class="recent-documents">
            <a-list
              :data-source="recentDocuments"
              :loading="loading"
            >
              <template #renderItem="{ item }">
                <a-list-item>
                  <a-list-item-meta
                    :title="item.name"
                    :description="item.uploadTime"
                  >
                    <template #avatar>
                      <a-avatar>
                        <FileTextOutlined />
                      </a-avatar>
                    </template>
                  </a-list-item-meta>
                  
                  <template #actions>
                    <a @click="viewDocument(item.id)">查看</a>
                    <a v-if="!item.analyzed" @click="analyzeDocument(item.id)">分析</a>
                    <a v-else @click="viewAnalysis(item.id)">查看分析</a>
                  </template>
                </a-list-item>
              </template>
            </a-list>
          </a-card>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  DashboardOutlined,
  UploadOutlined,
  FileTextOutlined,
  LogoutOutlined,
  CheckCircleOutlined,
  ExclamationCircleOutlined,
  DatabaseOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '@/store/user'
import { documentApi } from '@/api/document'
import { dashboardApi } from '@/api/dashboard'

export default {
  name: 'Dashboard',
  components: {
    DashboardOutlined,
    UploadOutlined,
    FileTextOutlined,
    LogoutOutlined,
    CheckCircleOutlined,
    ExclamationCircleOutlined,
    DatabaseOutlined
  },
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    
    const collapsed = ref(false)
    const selectedKeys = ref(['/dashboard'])
    const loading = ref(false)
    
    const stats = reactive({
      totalDocuments: 0,
      analyzedDocuments: 0,
      analyzingDocuments: 0,
      monthlyUploads: 0
    })
    
    const recentDocuments = ref([])
    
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
    
    const viewDocument = (id) => {
      router.push(`/document/${id}`)
    }
    
    const analyzeDocument = async (id) => {
      try {
        await documentApi.analyzeDocument(id)
        message.success('分析任务已启动')
        loadDashboardData()
      } catch (error) {
        console.error('分析失败:', error)
      }
    }
    
    const viewAnalysis = (id) => {
      router.push(`/analysis/${id}`)
    }
    
    const loadDashboardData = async () => {
      loading.value = true
      try {
        // 调用真实API获取仪表板数据
        const response = await dashboardApi.getDashboardData(5)

        if (response.data) {
          const data = response.data

          // 更新统计数据
          stats.totalDocuments = data.stats.totalDocuments
          stats.analyzedDocuments = data.stats.analyzedDocuments
          stats.analyzingDocuments = data.stats.analyzingDocuments
          stats.monthlyUploads = data.stats.monthlyUploads

          // 转换最近文档数据
          recentDocuments.value = data.recentDocuments.map(doc => ({
            id: doc.id,
            name: doc.originalName,
            uploadTime: formatDateTime(doc.createTime),
            analyzed: doc.status === 3 // status=3表示已完成分析
          }))
        }
      } catch (error) {
        console.error('加载数据失败:', error)
        message.error('加载仪表板数据失败')
      } finally {
        loading.value = false
      }
    }

    // 时间格式化辅助函数
    const formatDateTime = (dateTime) => {
      if (!dateTime) return '-'
      if (typeof dateTime === 'string') {
        return dateTime.replace('T', ' ').substring(0, 19)
      }
      return dateTime
    }
    
    onMounted(() => {
      loadDashboardData()
    })
    
    return {
      collapsed,
      selectedKeys,
      loading,
      stats,
      recentDocuments,
      userStore,
      onCollapse,
      handleMenuClick,
      handleLogout,
      viewDocument,
      analyzeDocument,
      viewAnalysis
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

.dashboard-container {
  background: white;
  min-height: calc(100vh - 112px);
}

.stats-row {
  margin-bottom: 24px;
}

.recent-documents {
  margin-top: 24px;
}
</style>