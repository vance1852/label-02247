import request from './request'

export function getTodoList(params) {
  return request.get('/oa/todo/list', { params })
}

export function createTodo(data) {
  return request.post('/oa/todo', data)
}

export function updateTodo(id, data) {
  return request.put(`/oa/todo/${id}`, data)
}

export function deleteTodo(id) {
  return request.delete(`/oa/todo/${id}`)
}
