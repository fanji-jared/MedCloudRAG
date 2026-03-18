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
  authorizeUser,
  updateAuthorization,
  revokeAuthorization,
  getAuthorizations,
  getAuthorizedKbList,
  checkPermission,
  enableKb,
  disableKb,
  batchEnableKb,
  batchDisableKb
}
