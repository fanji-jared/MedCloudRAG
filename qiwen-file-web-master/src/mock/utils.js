/**
 * Mock工具函数
 */

export const delay = (ms = 300) => new Promise(resolve => setTimeout(resolve, ms))

export const success = (data, message = 'success') => ({
  code: 200,
  message,
  data,
  timestamp: Date.now()
})

export const error = (code, message) => ({
  code,
  message,
  data: null,
  timestamp: Date.now()
})

export const paginate = (list, page = 1, pageSize = 20) => {
  const start = (page - 1) * pageSize
  const end = start + pageSize
  return {
    total: list.length,
    list: list.slice(start, end),
    page,
    pageSize
  }
}

export const generateId = (prefix = '') => {
  return prefix + Date.now().toString(36) + Math.random().toString(36).substr(2, 9)
}

export const formatBytes = (bytes) => {
  if (bytes === 0) return '0 B'
  const k = 1024
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(k))
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
}

export const formatDateTime = (date = new Date()) => {
  return date.toISOString().replace('T', ' ').slice(0, 19)
}

export const getCurrentUser = () => {
  const userStr = localStorage.getItem('userInfo')
  if (userStr) {
    return JSON.parse(userStr)
  }
  return null
}

export const setCurrentUser = (user) => {
  localStorage.setItem('userInfo', JSON.stringify(user))
}

export const clearCurrentUser = () => {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('token')
}

export const getToken = () => {
  return localStorage.getItem('token')
}

export const setToken = (token) => {
  localStorage.setItem('token', token)
}

export default {
  delay,
  success,
  error,
  paginate,
  generateId,
  formatBytes,
  formatDateTime,
  getCurrentUser,
  setCurrentUser,
  clearCurrentUser,
  getToken,
  setToken
}
