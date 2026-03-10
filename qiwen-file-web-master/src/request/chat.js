import { get, post, put, axiosDelete } from './http'

export const chat = (p) => post('/api/chat', p)
export const getChatHistory = (p) => get('/api/chat/history', p)
export const getSessions = (p) => get('/api/chat/sessions', p)
export const createSession = (p) => post('/api/chat/session', p)
export const deleteSession = (sessionId) => axiosDelete(`/api/chat/session/${sessionId}`)
export const clearHistory = (p) => axiosDelete('/api/chat/history', { data: p })
export const rateAnswer = (chatId, p) => post(`/api/chat/${chatId}/rating`, p)
export const updateSessionTitle = (sessionId, p) => put(`/api/chat/session/${sessionId}/title`, p)
export const updateSessionPinned = (sessionId, p) => put(`/api/chat/session/${sessionId}/pinned`, p)

export default {
  chat,
  getChatHistory,
  getSessions,
  createSession,
  deleteSession,
  clearHistory,
  rateAnswer,
  updateSessionTitle,
  updateSessionPinned
}
