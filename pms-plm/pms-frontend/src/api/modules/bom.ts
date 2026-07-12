import request from '../request'
export function getBomPage(params: any) { return request({ url: '/bom/page', method: 'get', params }) }
export function getBomTree(productId: number) { return request({ url: '/bom/tree/' + productId, method: 'get' }) }
export function createBom(data: any) { return request({ url: '/bom', method: 'post', data }) }
export function updateBom(data: any) { return request({ url: '/bom', method: 'put', data }) }
export function deleteBom(id: number) { return request({ url: '/bom/' + id, method: 'delete' }) }
