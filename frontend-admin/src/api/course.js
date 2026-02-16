import request from './request'

export function getCourseList() {
  return request.get('/study/course/list')
}

export function getCourseDetail(id) {
  return request.get(`/study/course/${id}`)
}
