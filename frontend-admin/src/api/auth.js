import request from './request'

export function login(data) {
  return request.post('/auth/login', data)
}

export function getUserInfo() {
  return request.get('/auth/userInfo')
}

export function logout() {
  return request.post('/auth/logout')
}
