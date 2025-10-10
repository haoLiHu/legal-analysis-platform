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
              <a-breadcrumb-item>上传文档</a-breadcrumb-item>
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
        <div class="upload-container">
          <a-card title="上传法律文档" class="upload-card">
            <div class="upload-area">
              <a-upload-dragger
                v-model:fileList="fileList"
                name="file"
                :multiple="true"
                :before-upload="beforeUpload"
                @change="handleUploadChange"
                :accept="acceptedFileTypes"
              >
                <p class="ant-upload-drag-icon">
                  <InboxOutlined />
                </p>
                <p class="ant-upload-text">点击或拖拽文件到此区域上传</p>
                <p class="ant-upload-hint">
                  支持上传 PDF、Word、图片等格式的法律文档，单个文件大小不超过100MB
                </p>
              </a-upload-dragger>
              
              <div class="upload-actions" v-if="fileList.length > 0">
                <a-button 
                  type="primary" 
                  @click="handleUpload"
                  :loading="uploading"
                  :disabled="fileList.length === 0"
                >
                  开始上传 ({{ fileList.length }}个文件)
                </a-button>
                
                <a-button @click="clearFiles" style="margin-left: 8px;">
                  清空列表
                </a-button>
              </div>
            </div>
            
            <!-- 上传进度 -->
            <div class="upload-progress" v-if="uploadProgress.length > 0">
              <h3>上传进度</h3>
              <div v-for="progress in uploadProgress" :key="progress.id" class="progress-item">
                <div class="progress-info">
                  <span class="file-name">{{ progress.name }}</span>
                  <span class="progress-percent">{{ progress.percent }}%</span>
                </div>
                <a-progress :percent="progress.percent" :status="progress.status" />
              </div>
            </div>
            
            <!-- 支持的文件类型说明 -->
            <a-card size="small" title="支持的文件类型" style="margin-top: 24px;">
              <a-row :gutter="16">
                <a-col :span="8">
                  <div class="file-type">
                    <FileTextOutlined style="color: #f5222d;" />
                    <span>PDF文档</span>
                  </div>
                </a-col>
                <a-col :span="8">
                  <div class="file-type">
                    <FileWordOutlined style="color: #1890ff;" />
                    <span>Word文档</span>
                  </div>
                </a-col>
                <a-col :span="8">
                  <div class="file-type">
                    <FileImageOutlined style="color: #52c41a;" />
                    <span>图片文档</span>
                  </div>
                </a-col>
              </a-row>
            </a-card>
          </a-card>
        </div>
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import {
  DashboardOutlined,
  UploadOutlined,
  FileTextOutlined,
  LogoutOutlined,
  InboxOutlined,
  FileWordOutlined,
  FileImageOutlined
} from '@ant-design/icons-vue'
import { useUserStore } from '@/store/user'
import { documentApi } from '@/api/document'

export default {
  name: 'DocumentUpload',
  components: {
    DashboardOutlined,
    UploadOutlined,
    FileTextOutlined,
    LogoutOutlined,
    InboxOutlined,
    FileWordOutlined,
    FileImageOutlined
  },
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    
    const collapsed = ref(false)
    const selectedKeys = ref(['/document/upload'])
    const uploading = ref(false)
    const fileList = ref([])
    const uploadProgress = ref([])
    
    const acceptedFileTypes = '.pdf,.doc,.docx,.jpg,.jpeg,.png,.gif'
    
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
    
    const beforeUpload = (file) => {
      const isValidType = /\.(pdf|doc|docx|jpg|jpeg|png|gif)$/i.test(file.name)
      if (!isValidType) {
        message.error('只能上传 PDF、Word 或图片格式的文件!')
        return false
      }
      
      const isLt100M = file.size / 1024 / 1024 < 100
      if (!isLt100M) {
        message.error('文件大小不能超过100MB!')
        return false
      }
      
      return false // 阻止自动上传
    }
    
    const handleUploadChange = (info) => {
      console.log('文件列表变化:', info.fileList)
    }
    
    const handleUpload = async () => {
      if (fileList.value.length === 0) {
        message.warning('请选择要上传的文件')
        return
      }
      
      uploading.value = true
      uploadProgress.value = fileList.value.map(file => ({
        id: file.uid,
        name: file.name,
        percent: 0,
        status: 'active'
      }))
      
      let successCount = 0
      let failCount = 0
      
      try {
        for (let i = 0; i < fileList.value.length; i++) {
          const file = fileList.value[i]
          const formData = new FormData()
          formData.append('file', file.originFileObj)
          formData.append('description', `用户上传的${file.name}`)
          
          const progressItem = uploadProgress.value.find(p => p.id === file.uid)
          
          try {
            // 调用真实的上传API
            progressItem.percent = 20
            
            const response = await documentApi.uploadDocument(formData)
            
            progressItem.percent = 100
            progressItem.status = 'success'
            successCount++
            message.success(`${file.name} 上传成功`)
          } catch (error) {
            progressItem.percent = 100
            progressItem.status = 'exception'
            failCount++
            console.error(`${file.name} 上传失败:`, error)
            message.error(`${file.name} 上传失败`)
          }
        }
        
        if (successCount > 0) {
          message.success(`成功上传 ${successCount} 个文件${failCount > 0 ? `，失败 ${failCount} 个` : ''}`)
          
          // 3秒后跳转到文档列表
          setTimeout(() => {
            router.push('/document')
          }, 3000)
        }
        
      } catch (error) {
        console.error('上传过程出错:', error)
        message.error('上传过程中发生错误')
      } finally {
        uploading.value = false
      }
    }
    
    const clearFiles = () => {
      fileList.value = []
      uploadProgress.value = []
    }
    
    return {
      collapsed,
      selectedKeys,
      uploading,
      fileList,
      uploadProgress,
      acceptedFileTypes,
      userStore,
      onCollapse,
      handleMenuClick,
      handleLogout,
      beforeUpload,
      handleUploadChange,
      handleUpload,
      clearFiles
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

.upload-container {
  max-width: 800px;
  margin: 0 auto;
}

.upload-area {
  .ant-upload-drag-icon {
    font-size: 48px;
    color: #1890ff;
  }
  
  .ant-upload-text {
    font-size: 16px;
    font-weight: 600;
    margin: 16px 0 8px;
  }
  
  .ant-upload-hint {
    color: #666;
  }
}

.upload-actions {
  margin-top: 24px;
  text-align: center;
}

.upload-progress {
  margin-top: 24px;
  
  h3 {
    margin-bottom: 16px;
  }
}

.progress-item {
  margin-bottom: 16px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.file-name {
  font-weight: 500;
}

.progress-percent {
  color: #666;
}

.file-type {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 0;
  
  span {
    font-weight: 500;
  }
}
</style>