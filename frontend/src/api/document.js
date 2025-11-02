import request from '@/utils/request'

export const documentApi = {
  // 上传文档
  uploadDocument(data) {
    return request({
      url: '/document/upload',
      method: 'post',
      data,
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  // 获取文档列表
  getDocumentList(params) {
    return request({
      url: '/document/list',
      method: 'get',
      params
    })
  },

  // 获取文档详情
  getDocumentDetail(id) {
    return request({
      url: `/document/${id}`,
      method: 'get'
    })
  },

  // 分析文档
  analyzeDocument(id, analysisType = 'legal_review', prompt = '') {
    return request({
      url: `/document/${id}/analyze`,
      method: 'post',
      params: {
        analysisType,
        prompt
      }
    })
  },

  // 获取分析结果
  getAnalysisResult(id) {
    return request({
      url: `/document/${id}/analysis-result`,
      method: 'get'
    })
  },

  // 删除文档
  deleteDocument(id) {
    return request({
      url: `/document/${id}`,
      method: 'delete'
    })
  }
}
