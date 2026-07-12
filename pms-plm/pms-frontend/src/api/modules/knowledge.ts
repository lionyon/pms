import request from '../request'

export function getKnowledgePage(params: any) {
  return request({ url: '/knowledge/article/page', method: 'get', params })
}

export function getKnowledgeDetail(id: number) {
  return request({ url: '/knowledge/article/' + id, method: 'get' })
}

export function createKnowledge(data: any) {
  return request({ url: '/knowledge/article', method: 'post', data })
}

export function updateKnowledge(data: any) {
  return request({ url: '/knowledge/article', method: 'put', data })
}

export function deleteKnowledge(id: number) {
  return request({ url: '/knowledge/article/' + id, method: 'delete' })
}

export function likeKnowledge(id: number) {
  return request({ url: '/knowledge/article/' + id + '/like', method: 'post' })
}

export function topKnowledge(id: number) {
  return request({ url: '/knowledge/article/' + id + '/top', method: 'post' })
}

export function getCategoryTree() {
  return request({ url: '/knowledge/category/tree', method: 'get' })
}

export function getStandardPartPage(params: any) {
  return request({ url: '/knowledge/standard-part/page', method: 'get', params })
}

export function getMaterialPage(params: any) {
  return request({ url: '/knowledge/material/page', method: 'get', params })
}
