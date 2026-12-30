import { get, post, put, del } from '@/common/utils/request'

export const listScores = params => get('/academic/score/list', Object.fromEntries(
  Object.entries(params || {}).filter(([, value]) => value !== undefined && value !== null && value !== '')
))
export const getScore = id => get(`/academic/score/${id}`)
export const addScore = data => post('/academic/score', data)
export const updateScore = (id, data) => put(`/academic/score/${id}`, data)
export const deleteScore = id => del(`/academic/score/${id}`)
export const batchScores = data => post('/academic/score/batch', data)
