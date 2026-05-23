import { get, post, put, axiosDelete, downloadFile } from './http'

export const getUserList = (p) => get('/admin/users', p)
export const createUser = (p) => post('/admin/user', p)
export const updateUser = (userId, p) => put(`/admin/user/${userId}`, p)
export const deleteUser = (userId) => axiosDelete(`/admin/user/${userId}`)
export const updateUserRole = (userId, p) => put(`/admin/user/${userId}/role`, p)
export const updateUserQuota = (userId, p) => put(`/admin/user/${userId}/quota`, p)
export const getMonitor = () => get('/admin/monitor')
export const getStorageStatistics = () => get('/admin/statistics/storage')
export const getUserStatistics = () => get('/admin/statistics/users')
export const getKnowledgeStatistics = () => get('/admin/statistics/knowledge')
export const getConfig = () => get('/admin/config')
export const updateConfig = (p) => put('/admin/config', p)
export const getRagflowConfig = () => get('/admin/config/ragflow')
export const updateRagflowConfig = (p) => put('/admin/config/ragflow', p)
export const testRagflowConnection = () => post('/admin/config/ragflow/test')
export const getLogs = (p) => get('/admin/logs', p)
export const exportLogs = (p) => get('/admin/logs/export', p)
export const createBackup = () => post('/admin/backup')
export const getBackupStatus = (backupId) => get(`/admin/backup/status/${backupId}`)
export const getBackupList = () => get('/admin/backup/list')
export const downloadBackup = (filename) => downloadFile(`/admin/backup/download/${filename}`, filename)
export const getUpgradeRequests = (p) => get('/admin/upgrade-requests', p)
export const getPendingUpgradeCount = () => get('/admin/upgrade-requests/pending-count')
export const approveUpgradeRequest = (id) => put(`/admin/upgrade-request/${id}/approve`)
export const rejectUpgradeRequest = (id, p) => put(`/admin/upgrade-request/${id}/reject`, p)
export const toggleRegistration = (p) => put('/admin/config/registration', p)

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
  getBackupStatus,
  getBackupList,
  downloadBackup,
  getUpgradeRequests,
  getPendingUpgradeCount,
  approveUpgradeRequest,
  rejectUpgradeRequest,
  toggleRegistration
}
