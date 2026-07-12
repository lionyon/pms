import request from '../request'
export function getCostPage(params: any) { return request({ url: '/cost/page', method: 'get', params }) }
export function createCost(data: any) { return request({ url: '/cost', method: 'post', data }) }
export function updateCost(data: any) { return request({ url: '/cost', method: 'put', data }) }
export function deleteCost(id: number) { return request({ url: '/cost/' + id, method: 'delete' }) }
