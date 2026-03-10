import { get, post, put, axiosDelete } from './http'

export const getKbList = (p) => get('/api/knowledge/list', p)
export const getKbDetail = (kbId) => get(`/api/knowledge/${kbId}`)
export const createKb = (p) => post('/api/knowledge/create', p)
export const updateKb = (kbId, p) => put(`/api/knowledge/${kbId}`, p)
export const deleteKb = (kbId) => axiosDelete(`/api/knowledge/${kbId}`)
export const getKbFiles = (kbId, p) => get(`/api/knowledge/${kbId}/files`, p)
export const associateFiles = (kbId, p) => post(`/api/knowledge/${kbId}/associate`, p)
export const removeFileAssociation = (kbId, fileId) => axiosDelete(`/api/knowledge/${kbId}/files/${fileId}`)
export const getFileStatus = (kbId, fileId) => get(`/api/knowledge/${kbId}/files/${fileId}/status`)

export default {
  getKbList,
  getKbDetail,
  createKb,
  updateKb,
  deleteKb,
  getKbFiles,
  associateFiles,
  removeFileAssociation,
  getFileStatus
}
