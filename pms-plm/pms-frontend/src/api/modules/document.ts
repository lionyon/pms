import request from '../request'
export function getDocumentPage(params: any) { return request({ url: '/document/page', method: 'get', params }) }
export function createDocument(data: any) { return request({ url: '/document', method: 'post', data }) }
export function updateDocument(data: any) { return request({ url: '/document', method: 'put', data }) }
export function deleteDocument(id: number) { return request({ url: '/document/' + id, method: 'delete' }) }
