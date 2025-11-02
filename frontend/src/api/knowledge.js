import request from '@/utils/request'

/**
 * 知识库管理 API
 */

// 检索知识库
export function searchKnowledge(query, topK = 5) {
  return request({
    url: '/knowledge/search',
    method: 'get',
    params: { query, topK }
  })
}

// 按分类检索知识库
export function searchKnowledgeByCategory(query, category, topK = 5) {
  return request({
    url: '/knowledge/search/category',
    method: 'get',
    params: { query, category, topK }
  })
}

// 索引文档到知识库
export function indexDocument(documentId) {
  return request({
    url: `/knowledge/index/${documentId}`,
    method: 'post'
  })
}

// 删除文档索引
export function deleteDocumentIndex(documentId) {
  return request({
    url: `/knowledge/index/${documentId}`,
    method: 'delete'
  })
}

// 重新索引所有文档
export function reindexAll() {
  return request({
    url: '/knowledge/reindex',
    method: 'post'
  })
}
