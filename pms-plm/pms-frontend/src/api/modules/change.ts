import request from '../request'
export function getChangePage(params: any) { return request({ url: '/change/page', method: 'get', params }) }
export function createChange(data: any) { return request({ url: '/change', method: 'post', data }) }
export function updateChange(data: any) { return request({ url: '/change', method: 'put', data }) }
export function deleteChange(id: number) { return request({ url: '/change/' + id, method: 'delete' }) }
