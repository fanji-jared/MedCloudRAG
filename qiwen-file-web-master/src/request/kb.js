import { get, post, axiosDelete } from './http'

/**
 * 知识库管理接口
 */
// 获取知识库列表
export const getKbList = (p) => get('/knowledge/list', p)
// 获取知识库详情
export const getKbDetail = (kbId) => get(`/knowledge/${kbId}`)
// 创建知识库
export const createKb = (p) => post('/knowledge/create', p)
// 更新知识库
export const updateKb = (kbId, p) => post(`/knowledge/${kbId}`, p)
// 删除知识库
export const deleteKb = (kbId) => axiosDelete(`/knowledge/${kbId}`)

/**
 * 知识库文件关联接口
 */
// 获取知识库文件列表
export const getKbFiles = (kbId, p) => get(`/knowledge/${kbId}/files`, p)
// 关联文件到知识库
export const associateFilesToKb = (kbId, p) => post(`/knowledge/${kbId}/associate`, p)
// 取消文件关联
export const removeFileAssociation = (kbId, fileId) => axiosDelete(`/knowledge/${kbId}/files/${fileId}`)
// 获取文件索引状态
export const getFileStatus = (kbId, fileId) => get(`/knowledge/${kbId}/files/${fileId}/status`)

export default {
  getKbList,
  getKbDetail,
  createKb,
  updateKb,
  deleteKb,
  getKbFiles,
  associateFilesToKb,
  removeFileAssociation,
  getFileStatus
}
