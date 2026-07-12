import request from '../request'
export function getSamplePage(params: any) { return request({ url: '/sample/page', method: 'get', params }) }
export function getSampleDetail(id: number) { return request({ url: '/sample/' + id, method: 'get' }) }
export function createSample(data: any) { return request({ url: '/sample', method: 'post', data }) }
export function updateSample(data: any) { return request({ url: '/sample', method: 'put', data }) }
export function deleteSample(id: number) { return request({ url: '/sample/' + id, method: 'delete' }) }
