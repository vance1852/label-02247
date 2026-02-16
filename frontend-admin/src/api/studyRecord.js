import request from './request'

export function getStudyStats() {
  return request.get('/study/record/stats')
}

export function getRecentRecords(limit = 5) {
  return request.get('/study/record/recent', { params: { limit } })
}
