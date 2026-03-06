/**
 * 知识库相关Mock API
 */

import { knowledgeBaseList, kbFileAssociations, kbUserPermissions, findKbById, getKbsByUser, canUserAccessKb, canUserEditKb } from '@/data/knowledgeBase'
import { success, error, paginate, generateId, formatDateTime, getCurrentUser } from './utils'
import { findFileById } from '@/data/file'

let localKbList = [...knowledgeBaseList]
let localKbFileAssociations = [...kbFileAssociations]
let localKbUserPermissions = [...kbUserPermissions]

export const mockGetKbList = async (params) => {
  const { page = 1, pageSize = 20 } = params || {}
  const user = getCurrentUser()
  
  let result = []
  
  if (!user) {
    return error(401, '未登录')
  }
  
  if (user.role === 'admin') {
    result = [...localKbList]
  } else {
    result = getKbsByUser(user.id)
  }
  
  result.sort((a, b) => new Date(b.updatedTime) - new Date(a.updatedTime))
  
  return success(paginate(result, page, pageSize))
}

export const mockGetKbDetail = async (kbId) => {
  const user = getCurrentUser()
  const kb = findKbById(kbId)
  
  if (!kb) {
    return error(3001, '知识库不存在')
  }
  
  if (!canUserAccessKb(kbId, user?.id, user?.role)) {
    return error(403, '无权限访问该知识库')
  }
  
  return success(kb)
}

export const mockCreateKb = async (data) => {
  const user = getCurrentUser()
  
  if (!user) {
    return error(401, '未登录')
  }
  
  if (user.role === 'patient') {
    return error(403, '患者无权创建知识库')
  }
  
  const newKb = {
    id: generateId('kb_'),
    name: data.name,
    description: data.description || '',
    fileCount: 0,
    status: 'ready',
    visibility: data.visibility || 'private',
    createdTime: formatDateTime(),
    updatedTime: formatDateTime(),
    documentCount: 0,
    vectorized: false,
    owner: user.username,
    ownerId: user.id,
    files: [],
    size: 0,
    embeddingModel: 'bge-large-zh',
    llmModel: 'qwen:7b',
    topK: 5,
    chunkSize: 512,
    chunkOverlap: 50
  }
  
  localKbList.push(newKb)
  
  localKbUserPermissions.push({
    kbId: newKb.id,
    userId: user.id,
    permission: 'owner'
  })
  
  return success({ kbId: newKb.id }, '创建成功')
}

export const mockUpdateKb = async (data) => {
  const user = getCurrentUser()
  const { id, ...updateData } = data
  const index = localKbList.findIndex(kb => kb.id === id)
  
  if (index === -1) {
    return error(3001, '知识库不存在')
  }
  
  if (!canUserEditKb(id, user?.id, user?.role)) {
    return error(403, '无权限编辑该知识库')
  }
  
  localKbList[index] = {
    ...localKbList[index],
    ...updateData,
    updatedTime: formatDateTime()
  }
  
  return success(localKbList[index], '更新成功')
}

export const mockDeleteKb = async (kbId) => {
  const user = getCurrentUser()
  const index = localKbList.findIndex(kb => kb.id === kbId)
  
  if (index === -1) {
    return error(3001, '知识库不存在')
  }
  
  if (!canUserEditKb(kbId, user?.id, user?.role)) {
    return error(403, '无权限删除该知识库')
  }
  
  localKbList.splice(index, 1)
  
  localKbFileAssociations = localKbFileAssociations.filter(a => a.kbId !== kbId)
  localKbUserPermissions = localKbUserPermissions.filter(p => p.kbId !== kbId)
  
  return success(null, '删除成功')
}

export const mockGetKbFiles = async (kbId) => {
  const user = getCurrentUser()
  const kb = findKbById(kbId)
  
  if (!kb) {
    return error(3001, '知识库不存在')
  }
  
  if (!canUserAccessKb(kbId, user?.id, user?.role)) {
    return error(403, '无权限访问该知识库')
  }
  
  const associations = localKbFileAssociations.filter(a => a.kbId === kbId)
  
  const files = associations.map(a => {
    const file = findFileById(a.fileId)
    return {
      ...file,
      status: a.status,
      indexedTime: a.indexedTime
    }
  })
  
  return success({
    kbId,
    kbName: kb.name,
    files
  })
}

export const mockAssociateFiles = async (kbId, fileIds) => {
  const user = getCurrentUser()
  
  if (!canUserEditKb(kbId, user?.id, user?.role)) {
    return error(403, '无权限操作该知识库')
  }
  
  const kbIndex = localKbList.findIndex(kb => kb.id === kbId)
  
  fileIds.forEach(fileId => {
    const exists = localKbFileAssociations.find(a => a.kbId === kbId && a.fileId === fileId)
    if (!exists) {
      localKbFileAssociations.push({
        kbId,
        fileId,
        status: 'processing',
        indexedTime: null
      })
      
      if (kbIndex !== -1) {
        localKbList[kbIndex].files.push(fileId)
        localKbList[kbIndex].fileCount++
      }
    }
  })
  
  if (kbIndex !== -1) {
    localKbList[kbIndex].updatedTime = formatDateTime()
  }
  
  return success(null, '文件关联成功，正在处理中')
}

export const mockAssociateFile = async (data) => {
  const { kbId, fileIds } = data
  return mockAssociateFiles(kbId, fileIds)
}

export const mockDisassociateFile = async (kbId, fileId) => {
  const user = getCurrentUser()
  
  if (!canUserEditKb(kbId, user?.id, user?.role)) {
    return error(403, '无权限操作该知识库')
  }
  
  const index = localKbFileAssociations.findIndex(a => a.kbId === kbId && a.fileId === fileId)
  
  if (index !== -1) {
    localKbFileAssociations.splice(index, 1)
    
    const kbIndex = localKbList.findIndex(kb => kb.id === kbId)
    if (kbIndex !== -1) {
      localKbList[kbIndex].files = localKbList[kbIndex].files.filter(f => f !== fileId)
      localKbList[kbIndex].fileCount--
      localKbList[kbIndex].updatedTime = formatDateTime()
    }
  }
  
  return success(null, '取消关联成功')
}

export const mockGetFileStatus = async (kbId, fileId) => {
  const association = localKbFileAssociations.find(a => a.kbId === kbId && a.fileId === fileId)
  
  if (!association) {
    return error(404, '文件未关联到该知识库')
  }
  
  if (association.status === 'processing') {
    if (Math.random() > 0.5) {
      association.status = 'indexed'
      association.indexedTime = formatDateTime()
    }
  }
  
  return success({
    fileId,
    kbId,
    status: association.status,
    indexedTime: association.indexedTime
  })
}

export default {
  mockGetKbList,
  mockGetKbDetail,
  mockCreateKb,
  mockUpdateKb,
  mockDeleteKb,
  mockGetKbFiles,
  mockAssociateFiles,
  mockAssociateFile,
  mockDisassociateFile,
  mockGetFileStatus
}
