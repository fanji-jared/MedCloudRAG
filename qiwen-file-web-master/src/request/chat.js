import { get, post, put, axiosDelete } from './http'

export const chat = (p) => post('/chat', p)
export const getChatHistory = (p) => get('/chat/history', p)
export const getSessions = (p) => get('/chat/sessions', p)
export const createSession = (p) => post('/chat/session', p)
export const deleteSession = (sessionId) => axiosDelete(`/chat/session/${sessionId}`)
export const clearHistory = (p) => axiosDelete('/chat/history', { data: p })
export const rateAnswer = (chatId, p) => post(`/chat/${chatId}/rating`, p)
export const updateSessionTitle = (sessionId, p) => put(`/chat/session/${sessionId}/title`, p)
export const updateSessionPinned = (sessionId, p) => put(`/chat/session/${sessionId}/pinned`, p)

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
