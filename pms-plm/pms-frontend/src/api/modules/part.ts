import request from '../request'
export function getPartPage(params: any) { return request({ url: '/part/page', method: 'get', params }) }
export function createPart(data: any) { return request({ url: '/part', method: 'post', data }) }
export function updatePart(data: any) { return request({ url: '/part', method: 'put', data }) }
export function deletePart(id: number) { return request({ url: '/part/' + id, method: 'delete' }) }
