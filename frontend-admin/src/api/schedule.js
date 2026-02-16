import request from './request'

export function getScheduleByMonth(year, month) {
  return request.get('/oa/schedule/month', { params: { year, month } })
}

export function getScheduleByDate(date) {
  return request.get('/oa/schedule/date', { params: { date } })
}

export function createSchedule(data) {
  return request.post('/oa/schedule', data)
}

export function updateSchedule(id, data) {
  return request.put(`/oa/schedule/${id}`, data)
}

export function deleteSchedule(id) {
  return request.delete(`/oa/schedule/${id}`)
}
