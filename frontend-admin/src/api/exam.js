import request from './request'

export function getExamList() {
  return request.get('/study/exam/list')
}

export function getExamDetail(id) {
  return request.get(`/study/exam/${id}`)
}
