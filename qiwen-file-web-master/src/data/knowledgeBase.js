/**
 * 知识库相关模拟数据
 */

export const KB_STATUS = {
  READY: 'ready',
  PROCESSING: 'processing',
  FAILED: 'failed'
}

export const KB_VISIBILITY = {
  PRIVATE: 'private',
  SHARED: 'shared',
  PUBLIC: 'public'
}

export const knowledgeBaseList = [
  {
    id: 'kb001',
    name: '临床心血管疾病知识库',
    description: '包含心血管疾病的诊断、治疗、用药等相关医学知识',
    fileCount: 45,
    status: 'ready',
    visibility: 'shared',
    createdTime: '2024-01-01 10:30',
    updatedTime: '2024-01-15 14:20',
    documentCount: 45,
    vectorized: true,
    owner: 'doctor_zhang',
    ownerId: 1,
    files: ['file001', 'file002', 'file003'],
    size: 104857600,
    embeddingModel: 'bge-large-zh',
    llmModel: 'qwen:7b',
    topK: 5,
    chunkSize: 512,
    chunkOverlap: 50
  },
  {
    id: 'kb002',
    name: '常见疾病诊断标准库',
    description: '包含各类常见疾病的诊断标准和治疗指南',
    fileCount: 32,
    status: 'ready',
    visibility: 'shared',
    createdTime: '2024-01-05 09:15',
    updatedTime: '2024-01-14 11:00',
    documentCount: 32,
    vectorized: true,
    owner: 'doctor_zhang',
    ownerId: 1,
    files: ['file004', 'file005'],
    size: 52428800,
    embeddingModel: 'bge-large-zh',
    llmModel: 'qwen:7b',
    topK: 5,
    chunkSize: 512,
    chunkOverlap: 50
  },
  {
    id: 'kb003',
    name: '药物治疗指南',
    description: '各类药物的适应症、用法用量、禁忌等信息',
    fileCount: 58,
    status: 'processing',
    visibility: 'private',
    createdTime: '2024-01-10 14:30',
    updatedTime: '2024-01-15 15:00',
    documentCount: 58,
    vectorized: false,
    owner: 'doctor_zhang',
    ownerId: 1,
    files: [],
    size: 157286400,
    embeddingModel: 'bge-large-zh',
    llmModel: 'qwen:7b',
    topK: 5,
    chunkSize: 512,
    chunkOverlap: 50
  },
  {
    id: 'kb004',
    name: '医学百科知识库',
    description: '医学百科全书，包含各种疾病、症状、治疗方法等',
    fileCount: 120,
    status: 'ready',
    visibility: 'public',
    createdTime: '2023-12-01 08:00',
    updatedTime: '2024-01-15 10:00',
    documentCount: 120,
    vectorized: true,
    owner: 'admin',
    ownerId: 4,
    files: ['file006'],
    size: 524288000,
    embeddingModel: 'bge-large-zh',
    llmModel: 'qwen:7b',
    topK: 5,
    chunkSize: 512,
    chunkOverlap: 50
  },
  {
    id: 'kb005',
    name: '糖尿病诊疗知识库',
    description: '糖尿病的诊断、治疗、饮食管理等相关知识',
    fileCount: 28,
    status: 'ready',
    visibility: 'shared',
    createdTime: '2024-01-08 11:00',
    updatedTime: '2024-01-14 16:30',
    documentCount: 28,
    vectorized: true,
    owner: 'doctor_chen',
    ownerId: 6,
    files: ['file005'],
    size: 83886080,
    embeddingModel: 'bge-large-zh',
    llmModel: 'qwen:7b',
    topK: 5,
    chunkSize: 512,
    chunkOverlap: 50
  }
]

export const kbFileAssociations = [
  { kbId: 'kb001', fileId: 'file001', status: 'indexed', indexedTime: '2024-01-15 10:35' },
  { kbId: 'kb001', fileId: 'file002', status: 'indexed', indexedTime: '2024-01-14 14:25' },
  { kbId: 'kb001', fileId: 'file003', status: 'indexed', indexedTime: '2024-01-13 09:20' },
  { kbId: 'kb002', fileId: 'file004', status: 'indexed', indexedTime: '2024-01-12 16:50' },
  { kbId: 'kb002', fileId: 'file005', status: 'indexed', indexedTime: '2024-01-11 11:25' },
  { kbId: 'kb004', fileId: 'file006', status: 'indexed', indexedTime: '2024-01-10 14:00' },
  { kbId: 'kb005', fileId: 'file005', status: 'processing', indexedTime: null }
]

export const kbUserPermissions = [
  { kbId: 'kb001', userId: 1, permission: 'owner' },
  { kbId: 'kb001', userId: 2, permission: 'read' },
  { kbId: 'kb001', userId: 3, permission: 'read' },
  { kbId: 'kb002', userId: 1, permission: 'owner' },
  { kbId: 'kb002', userId: 2, permission: 'read' },
  { kbId: 'kb003', userId: 1, permission: 'owner' },
  { kbId: 'kb004', userId: 4, permission: 'owner' },
  { kbId: 'kb004', userId: 1, permission: 'read' },
  { kbId: 'kb004', userId: 2, permission: 'read' },
  { kbId: 'kb004', userId: 3, permission: 'read' },
  { kbId: 'kb005', userId: 6, permission: 'owner' },
  { kbId: 'kb005', userId: 1, permission: 'read' }
]

export function findKbById(id) {
  return knowledgeBaseList.find(kb => kb.id === id)
}

export function getKbsByOwner(ownerId) {
  return knowledgeBaseList.filter(kb => kb.ownerId === ownerId)
}

export function getKbsByUser(userId) {
  const permissions = kbUserPermissions.filter(p => p.userId === userId)
  const kbIds = permissions.map(p => p.kbId)
  return knowledgeBaseList.filter(kb => kbIds.includes(kb.id) || kb.visibility === 'public')
}

export function getKbFiles(kbId) {
  return kbFileAssociations.filter(a => a.kbId === kbId)
}

export function getUserKbPermission(kbId, userId) {
  const permission = kbUserPermissions.find(p => p.kbId === kbId && p.userId === userId)
  return permission ? permission.permission : null
}

export function canUserAccessKb(kbId, userId, userRole) {
  if (userRole === 'admin') return true
  
  const kb = findKbById(kbId)
  if (!kb) return false
  
  if (kb.visibility === 'public') return true
  
  const permission = getUserKbPermission(kbId, userId)
  return !!permission
}

export function canUserEditKb(kbId, userId, userRole) {
  if (userRole === 'admin') return true
  
  const permission = getUserKbPermission(kbId, userId)
  return permission === 'owner'
}

export default {
  KB_STATUS,
  KB_VISIBILITY,
  knowledgeBaseList,
  kbFileAssociations,
  kbUserPermissions,
  findKbById,
  getKbsByOwner,
  getKbsByUser,
  getKbFiles,
  getUserKbPermission,
  canUserAccessKb,
  canUserEditKb
}
