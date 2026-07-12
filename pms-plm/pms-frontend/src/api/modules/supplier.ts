import request from '../request'
export function getSupplierPage(params: any) { return request({ url: '/supplier/page', method: 'get', params }) }
export function createSupplier(data: any) { return request({ url: '/supplier', method: 'post', data }) }
export function updateSupplier(data: any) { return request({ url: '/supplier', method: 'put', data }) }
export function deleteSupplier(id: number) { return request({ url: '/supplier/' + id, method: 'delete' }) }
