import request from '../request'
export function getProductPage(params: any) { return request({ url: '/product/page', method: 'get', params }) }
export function getProductDetail(id: number) { return request({ url: '/product/' + id, method: 'get' }) }
export function createProduct(data: any) { return request({ url: '/product', method: 'post', data }) }
export function updateProduct(data: any) { return request({ url: '/product', method: 'put', data }) }
export function deleteProduct(id: number) { return request({ url: '/product/' + id, method: 'delete' }) }
