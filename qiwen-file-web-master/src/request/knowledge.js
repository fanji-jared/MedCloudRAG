import { get, post, put, axiosDelete } from './http'

export const getKbList = (p) => get('/knowledge/list', p)
export const getKbDetail = (kbId) => get(`/knowledge/${kbId}`)
export const createKb = (p) => post('/knowledge/create', p)
export const updateKb = (kbId, p) => put(`/knowledge/${kbId}`, p)
export const deleteKb = (kbId) => axiosDelete(`/knowledge/${kbId}`)
export const getKbFiles = (kbId, p) => get(`/knowledge/${kbId}/files`, p)
export const associateFiles = (kbId, p) => post(`/knowledge/${kbId}/associate`, p)
export const removeFileAssociation = (kbId, fileId) => axiosDelete(`/knowledge/${kbId}/files/${fileId}`)
export const getFileStatus = (kbId, fileId) => get(`/knowledge/${kbId}/files/${fileId}/status`)

export const getFileDetail = (kbId, fileId) => get(`/knowledge/${kbId}/files/${fileId}/detail`)
export const enableFile = (kbId, fileId) => put(`/knowledge/${kbId}/files/${fileId}/enable`)
export const disableFile = (kbId, fileId) => put(`/knowledge/${kbId}/files/${fileId}/disable`)
export const parseFile = (kbId, fileId) => put(`/knowledge/${kbId}/files/${fileId}/parse`)
export const getFileParsingProgress = (kbId, fileId) => get(`/knowledge/${kbId}/files/${fileId}/progress`)
export const getFileChunks = (kbId, fileId, p) => get(`/knowledge/${kbId}/files/${fileId}/chunks`, p)

export const batchEnableFiles = (kbId, fileIds) => put(`/knowledge/${kbId}/files/batch/enable`, { fileIds })
export const batchDisableFiles = (kbId, fileIds) => put(`/knowledge/${kbId}/files/batch/disable`, { fileIds })
export const batchParseFiles = (kbId, fileIds) => put(`/knowledge/${kbId}/files/batch/parse`, { fileIds })
export const batchRemoveFiles = (kbId, fileIds) => axiosDelete(`/knowledge/${kbId}/files/batch`, { data: { fileIds } })

export const authorizeUser = (kbId, data) => post(`/knowledge/${kbId}/authorize`, data)
export const updateAuthorization = (kbId, userId, data) => put(`/knowledge/${kbId}/authorize/${userId}`, data)
export const revokeAuthorization = (kbId, userId) => axiosDelete(`/knowledge/${kbId}/authorize/${userId}`)
export const getAuthorizations = (kbId) => get(`/knowledge/${kbId}/authorizations`)
export const getAuthorizedKbList = () => get('/knowledge/authorized')
export const checkPermission = (kbId) => get(`/knowledge/${kbId}/permission`)
export const enableKb = (kbId) => put(`/knowledge/${kbId}/enable`)
export const disableKb = (kbId) => put(`/knowledge/${kbId}/disable`)
export const batchEnableKb = (kbIds) => put('/knowledge/batch/enable', { kbIds })
export const batchDisableKb = (kbIds) => put('/knowledge/batch/disable', { kbIds })
export const getChatConfig = (kbId) => get(`/knowledge/${kbId}/chat-config`)
export const saveChatConfig = (kbId, data) => put(`/knowledge/${kbId}/chat-config`, data)

export const grantPermission = (data) => post('/knowledge/permission/grant', data)
export const revokePermission = (kbId, userId) => axiosDelete('/knowledge/permission/revoke', { params: { kbId, userId } })
export const listPermissions = (kbId) => get('/knowledge/permission/list', { kbId })

export default {
  getKbList,
  getKbDetail,
  createKb,
  updateKb,
  deleteKb,
  getKbFiles,
  associateFiles,
  removeFileAssociation,
  getFileStatus,
  getFileDetail,
  enableFile,
  disableFile,
  parseFile,
  getFileParsingProgress,
  getFileChunks,
  batchEnableFiles,
  batchDisableFiles,
  batchParseFiles,
  batchRemoveFiles,
  authorizeUser,
  updateAuthorization,
  revokeAuthorization,
  getAuthorizations,
  getAuthorizedKbList,
  checkPermission,
  enableKb,
  disableKb,
  batchEnableKb,
  batchDisableKb,
  grantPermission,
  revokePermission,
  listPermissions,
  getChatConfig,
  saveChatConfig
}
