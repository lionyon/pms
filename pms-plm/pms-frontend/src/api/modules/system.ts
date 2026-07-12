import request from '../request'

export function getUserPage(params: any) { return request({ url: '/system/user/page', method: 'get', params }) }
export function createUser(data: any) { return request({ url: '/system/user', method: 'post', data }) }
export function updateUser(data: any) { return request({ url: '/system/user', method: 'put', data }) }
export function deleteUser(id: number) { return request({ url: '/system/user/' + id, method: 'delete' }) }
export function getRolePage(params: any) { return request({ url: '/system/role/page', method: 'get', params }) }
export function createRole(data: any) { return request({ url: '/system/role', method: 'post', data }) }
export function updateRole(data: any) { return request({ url: '/system/role', method: 'put', data }) }
export function deleteRole(id: number) { return request({ url: '/system/role/' + id, method: 'delete' }) }
export function getMenuTree() { return request({ url: '/system/menu/tree', method: 'get' }) }
export function createMenu(data: any) { return request({ url: '/system/menu', method: 'post', data }) }
export function updateMenu(data: any) { return request({ url: '/system/menu', method: 'put', data }) }
export function deleteMenu(id: number) { return request({ url: '/system/menu/' + id, method: 'delete' }) }
export function getDeptTree() { return request({ url: '/system/dept/tree', method: 'get' }) }
export function createDept(data: any) { return request({ url: '/system/dept', method: 'post', data }) }
export function updateDept(data: any) { return request({ url: '/system/dept', method: 'put', data }) }
export function deleteDept(id: number) { return request({ url: '/system/dept/' + id, method: 'delete' }) }
export function getLogPage(params: any) { return request({ url: '/system/log/page', method: 'get', params }) }
