import { get, post, put, axiosDelete } from './http'

export const getUserList = (p) => get('/api/admin/users', p)
export const createUser = (p) => post('/api/admin/user', p)
export const updateUser = (userId, p) => put(`/api/admin/user/${userId}`, p)
export const deleteUser = (userId) => axiosDelete(`/api/admin/user/${userId}`)
export const updateUserRole = (userId, p) => put(`/api/admin/user/${userId}/role`, p)
export const updateUserQuota = (userId, p) => put(`/api/admin/user/${userId}/quota`, p)
export const getMonitor = () => get('/api/admin/monitor')
export const getStorageStatistics = () => get('/api/admin/statistics/storage')
export const getUserStatistics = () => get('/api/admin/statistics/users')
export const getKnowledgeStatistics = () => get('/api/admin/statistics/knowledge')
export const getConfig = () => get('/api/admin/config')
export const updateConfig = (p) => put('/api/admin/config', p)
export const getRagflowConfig = () => get('/api/admin/config/ragflow')
export const updateRagflowConfig = (p) => put('/api/admin/config/ragflow', p)
export const testRagflowConnection = () => post('/api/admin/config/ragflow/test')
export const getLogs = (p) => get('/api/admin/logs', p)
export const exportLogs = (p) => get('/api/admin/logs/export', p)
export const createBackup = () => post('/api/admin/backup')
export const getBackupList = () => get('/api/admin/backup/list')

export default {
  getUserList,
  createUser,
  updateUser,
  deleteUser,
  updateUserRole,
  updateUserQuota,
  getMonitor,
  getStorageStatistics,
  getUserStatistics,
  getKnowledgeStatistics,
  getConfig,
  updateConfig,
  getRagflowConfig,
  updateRagflowConfig,
  testRagflowConnection,
  getLogs,
  exportLogs,
  createBackup,
  getBackupList
}
