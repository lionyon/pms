import request from '../request'
export function getMoldPage(params: any) { return request({ url: '/mold/page', method: 'get', params }) }
export function getMoldDetail(id: number) { return request({ url: '/mold/' + id, method: 'get' }) }
export function createMold(data: any) { return request({ url: '/mold', method: 'post', data }) }
export function updateMold(data: any) { return request({ url: '/mold', method: 'put', data }) }
export function deleteMold(id: number) { return request({ url: '/mold/' + id, method: 'delete' }) }
