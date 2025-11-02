import request from '@/utils/request'

/**
 * 分析任务 API
 */

// 创建分析任务
export function createAnalysisTask(documentId, analysisType, prompt) {
  return request({
    url: '/analysis/create',
    method: 'post',
    params: {
      documentId,
      analysisType,
      prompt
    }
  })
}

// 获取任务状态和结果
export function getTask(taskId) {
  return request({
    url: `/analysis/task/${taskId}`,
    method: 'get'
  })
}

// 获取用户的分析任务列表
export function getUserTasks() {
  return request({
    url: '/analysis/my-tasks',
    method: 'get'
  })
}

// 获取文档的分析任务列表
export function getDocumentTasks(documentId) {
  return request({
    url: `/analysis/document/${documentId}`,
    method: 'get'
  })
}

// 取消任务
export function cancelTask(taskId) {
  return request({
    url: `/analysis/cancel/${taskId}`,
    method: 'post'
  })
}
