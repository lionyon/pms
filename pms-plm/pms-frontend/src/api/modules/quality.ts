import request from '../request'
export function getInspectionPage(params: any) { return request({ url: '/quality/page', method: 'get', params }) }
export function createInspection(data: any) { return request({ url: '/quality', method: 'post', data }) }
export function updateInspection(data: any) { return request({ url: '/quality', method: 'put', data }) }
export function deleteInspection(id: number) { return request({ url: '/quality/' + id, method: 'delete' }) }
