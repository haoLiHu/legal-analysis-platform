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
              <a-breadcrumb-item>文档管理</a-breadcrumb-item>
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
        <div class="document-container">
          <a-card>
            <!-- 搜索和操作栏 -->
            <div class="search-bar">
              <a-row :gutter="16">
                <a-col :span="8">
                  <a-input
                    v-model:value="searchKeyword"
                    placeholder="搜索文档名称"
                    @search="handleSearch"
                  >
                    <template #prefix>
                      <SearchOutlined />
                    </template>
                  </a-input>
                </a-col>
                
                <a-col :span="6">
                  <a-select
                    v-model:value="statusFilter"
                    placeholder="文档状态"
                    style="width: 100%"
                    @change="handleSearch"
                  >
                    <a-select-option value="">全部状态</a-select-option>
                    <a-select-option value="uploaded">已上传</a-select-option>
                    <a-select-option value="analyzing">分析中</a-select-option>
                    <a-select-option value="completed">已完成</a-select-option>
                    <a-select-option value="failed">分析失败</a-select-option>
                  </a-select>
                </a-col>
                
                <a-col :span="6">
                  <a-range-picker
                    v-model:value="dateRange"
                    format="YYYY-MM-DD"
                    @change="handleSearch"
                  />
                </a-col>
                
                <a-col :span="4">
                  <a-button type="primary" @click="$router.push('/document/upload')">
                    <UploadOutlined />
                    上传文档
                  </a-button>
                </a-col>
              </a-row>
            </div>
            
            <!-- 文档列表 -->
            <a-table
              :columns="columns"
              :data-source="documentList"
              :loading="loading"
              :pagination="pagination"
              @change="handleTableChange"
              row-key="id"
            >
              <template #bodyCell="{ column, record }">
                <template v-if="column.key === 'name'">
                  <div class="document-name">
                    <FileTextOutlined style="margin-right: 8px;" />
                    <a @click="viewDocument(record.id)">{{ record.name }}</a>
                  </div>
                </template>
                
                <template v-else-if="column.key === 'status'">
                  <a-tag :color="getStatusColor(record.status)">
                    {{ getStatusText(record.status) }}
                  </a-tag>
                </template>
                
                <template v-else-if="column.key === 'riskLevel'">
                  <a-tag :color="getRiskColor(record.riskLevel)" v-if="record.riskLevel">
                    {{ getRiskText(record.riskLevel) }}
                  </a-tag>
                  <span v-else>-</span>
                </template>
                
                <template v-else-if="column.key === 'action'">
                  <a-space>
                    <a @click="viewDocument(record.id)">查看</a>
                    <a v-if="record.status === 'uploaded'" @click="analyzeDocument(record.id)">分析</a>
                    <a v-if="record.status === 'completed'" @click="viewAnalysis(record.id)">查看分析</a>
                    <a-popconfirm
                      title="确定要删除这个文档吗？"
                      @confirm="deleteDocument(record.id)"
                      ok-text="确定"
                      cancel-text="取消"
                    >
                      <a style="color: #ff4d4f;">删除</a>
                    </a-popconfirm>
                  </a-space>
                </template>
              </template>
            </a-table>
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
  SearchOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '@/store/user'
import { documentApi } from '@/api/document'

export default {
  name: 'DocumentList',
  components: {
    DashboardOutlined,
    UploadOutlined,
    FileTextOutlined,
    LogoutOutlined,
    SearchOutlined
  },
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    
    const collapsed = ref(false)
    const selectedKeys = ref(['/document'])
    const loading = ref(false)
    const searchKeyword = ref('')
    const statusFilter = ref('')
    const dateRange = ref([])
    
    const documentList = ref([])
    const pagination = reactive({
      current: 1,
      pageSize: 10,
      total: 0,
      showSizeChanger: true,
      showQuickJumper: true,
      showTotal: (total) => `共 ${total} 条记录`
    })
    
    const columns = [
      {
        title: '文档名称',
        dataIndex: 'name',
        key: 'name',
        width: '25%'
      },
      {
        title: '文件类型',
        dataIndex: 'type',
        key: 'type',
        width: '10%'
      },
      {
        title: '文件大小',
        dataIndex: 'size',
        key: 'size',
        width: '10%'
      },
      {
        title: '状态',
        dataIndex: 'status',
        key: 'status',
        width: '10%'
      },
      {
        title: '风险等级',
        dataIndex: 'riskLevel',
        key: 'riskLevel',
        width: '10%'
      },
      {
        title: '上传时间',
        dataIndex: 'uploadTime',
        key: 'uploadTime',
        width: '15%'
      },
      {
        title: '操作',
        key: 'action',
        width: '20%'
      }
    ]
    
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
    
    const handleSearch = () => {
      pagination.current = 1
      loadDocumentList()
    }
    
    const handleTableChange = (pag, filters, sorter) => {
      pagination.current = pag.current
      pagination.pageSize = pag.pageSize
      loadDocumentList()
    }
    
    const loadDocumentList = async () => {
      loading.value = true
      try {
        const params = {
          page: pagination.current,
          size: pagination.pageSize,
          keyword: searchKeyword.value,
          status: statusFilter.value,
          startDate: dateRange.value?.[0]?.format('YYYY-MM-DD'),
          endDate: dateRange.value?.[1]?.format('YYYY-MM-DD')
        }
        
        // 这里应该调用实际的API
        // const response = await documentApi.getDocumentList(params)
        
        // 模拟数据
        const mockData = [
          {
            id: 1,
            name: '合同文件_202401.pdf',
            type: 'PDF',
            size: '2.5MB',
            status: 'completed',
            riskLevel: 'medium',
            uploadTime: '2024-01-15 10:30:00'
          },
          {
            id: 2,
            name: '协议书_202401.docx',
            type: 'Word',
            size: '1.8MB',
            status: 'uploaded',
            riskLevel: null,
            uploadTime: '2024-01-14 15:20:00'
          },
          {
            id: 3,
            name: '法律意见书.pdf',
            type: 'PDF',
            size: '3.2MB',
            status: 'completed',
            riskLevel: 'high',
            uploadTime: '2024-01-13 09:15:00'
          }
        ]
        
        documentList.value = mockData
        pagination.total = 50 // 模拟总数
        
      } catch (error) {
        console.error('加载文档列表失败:', error)
        message.error('加载文档列表失败')
      } finally {
        loading.value = false
      }
    }
    
    const viewDocument = (id) => {
      router.push(`/document/${id}`)
    }
    
    const analyzeDocument = async (id) => {
      try {
        await documentApi.analyzeDocument(id)
        message.success('分析任务已启动')
        loadDocumentList()
      } catch (error) {
        console.error('启动分析失败:', error)
        message.error('启动分析失败')
      }
    }
    
    const viewAnalysis = (id) => {
      router.push(`/analysis/${id}`)
    }
    
    const deleteDocument = async (id) => {
      try {
        await documentApi.deleteDocument(id)
        message.success('删除成功')
        loadDocumentList()
      } catch (error) {
        console.error('删除失败:', error)
        message.error('删除失败')
      }
    }
    
    const getStatusColor = (status) => {
      const colorMap = {
        uploaded: 'blue',
        analyzing: 'orange',
        completed: 'green',
        failed: 'red'
      }
      return colorMap[status] || 'default'
    }
    
    const getStatusText = (status) => {
      const textMap = {
        uploaded: '已上传',
        analyzing: '分析中',
        completed: '已完成',
        failed: '分析失败'
      }
      return textMap[status] || '未知'
    }
    
    const getRiskColor = (risk) => {
      const colorMap = {
        low: 'green',
        medium: 'orange',
        high: 'red'
      }
      return colorMap[risk] || 'default'
    }
    
    const getRiskText = (risk) => {
      const textMap = {
        low: '低风险',
        medium: '中风险',
        high: '高风险'
      }
      return textMap[risk] || '未知'
    }
    
    onMounted(() => {
      loadDocumentList()
    })
    
    return {
      collapsed,
      selectedKeys,
      loading,
      searchKeyword,
      statusFilter,
      dateRange,
      documentList,
      pagination,
      columns,
      userStore,
      onCollapse,
      handleMenuClick,
      handleLogout,
      handleSearch,
      handleTableChange,
      viewDocument,
      analyzeDocument,
      viewAnalysis,
      deleteDocument,
      getStatusColor,
      getStatusText,
      getRiskColor,
      getRiskText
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

.document-container {
  background: white;
  min-height: calc(100vh - 112px);
}

.search-bar {
  margin-bottom: 24px;
}

.document-name {
  display: flex;
  align-items: center;
  
  a {
    color: #1890ff;
    text-decoration: none;
    
    &:hover {
      text-decoration: underline;
    }
  }
}
</style>