import request from '../request'

export function login(data: { username: string; password: string; captcha: string }) {
  return request({ url: '/auth/login', method: 'post', data })
}

export function getUserInfo() {
  return request({ url: '/auth/user-info', method: 'get' })
}

export function logout() {
  return request({ url: '/auth/logout', method: 'post' })
}

export function getCaptcha() {
  return request({ url: '/auth/captcha', method: 'get' })
}
