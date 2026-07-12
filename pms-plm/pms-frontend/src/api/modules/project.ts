import request from '../request'
export function getProjectPage(params: any) { return request({ url: '/project/page', method: 'get', params }) }
export function getProjectDetail(id: number) { return request({ url: '/project/' + id, method: 'get' }) }
export function createProject(data: any) { return request({ url: '/project', method: 'post', data }) }
export function updateProject(data: any) { return request({ url: '/project', method: 'put', data }) }
export function deleteProject(id: number) { return request({ url: '/project/' + id, method: 'delete' }) }
export function getTaskPage(params: any) { return request({ url: '/project/task/page', method: 'get', params }) }
export function createTask(data: any) { return request({ url: '/project/task', method: 'post', data }) }
export function updateTask(data: any) { return request({ url: '/project/task', method: 'put', data }) }
export function deleteTask(id: number) { return request({ url: '/project/task/' + id, method: 'delete' }) }
