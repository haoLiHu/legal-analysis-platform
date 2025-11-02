import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/auth/Login.vue'),
    meta: { requiresAuth: false, title: '登录' }
  },
  {
    path: '/register',
    name: 'Register', 
    component: () => import('@/views/auth/Register.vue'),
    meta: { requiresAuth: false, title: '注册' }
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/dashboard/Dashboard.vue'),
    meta: { requiresAuth: true, title: '仪表板' }
  },
  {
    path: '/document',
    name: 'DocumentList',
    component: () => import('@/views/document/DocumentList.vue'),
    meta: { requiresAuth: true, title: '文档管理' }
  },
  {
    path: '/document/upload',
    name: 'DocumentUpload',
    component: () => import('@/views/document/DocumentUpload.vue'),
    meta: { requiresAuth: true, title: '上传文档' }
  },
  {
    path: '/document/:id',
    name: 'DocumentDetail',
    component: () => import('@/views/document/DocumentDetail.vue'),
    meta: { requiresAuth: true, title: '文档详情' }
  },
  {
    path: '/analysis/:id',
    name: 'AnalysisResult',
    component: () => import('@/views/analysis/AnalysisResult.vue'),
    meta: { requiresAuth: true, title: '分析结果' }
  },
  {
    path: '/knowledge',
    name: 'KnowledgeBase',
    component: () => import('@/views/knowledge/KnowledgeBase.vue'),
    meta: { requiresAuth: true, title: '知识库' }
  }
]

const router = createRouter({
  history: createWebHistory(process.env.BASE_URL),
  routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore()
  
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 法律文件分析平台` : '法律文件分析平台'
  
  // 检查是否需要登录
  if (to.meta.requiresAuth && !userStore.isLoggedIn()) {
    next('/login')
  } else if ((to.path === '/login' || to.path === '/register') && userStore.isLoggedIn()) {
    next('/dashboard')
  } else {
    next()
  }
})

export default router