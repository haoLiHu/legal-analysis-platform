import request from '@/utils/request'

export const dashboardApi = {
  // 获取仪表板统计数据
  getStats() {
    return request({
      url: '/dashboard/stats',
      method: 'get'
    })
  },

  // 获取仪表板完整数据（包含统计和最近文档）
  getDashboardData(recentLimit = 5) {
    return request({
      url: '/dashboard/data',
      method: 'get',
      params: { recentLimit }
    })
  }
}
