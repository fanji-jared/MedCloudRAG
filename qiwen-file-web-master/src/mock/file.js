/**
 * 文件相关Mock API
 */

import { fileList, folderList, shareRecords, recycleBinFiles, findFileById, generateRenameSuggestions } from '@/data/file'
import { success, error, paginate, generateId, formatDateTime, getCurrentUser, formatBytes } from './utils'

let localFileList = [...fileList]
let localFolderList = [...folderList]
let localShareRecords = [...shareRecords]
let localRecycleBinFiles = [...recycleBinFiles]

export const mockGetFileList = async (params) => {
  const { folderId, fileType, keyword, page = 1, pageSize = 20 } = params || {}
  const user = getCurrentUser()
  
  let result = [...localFileList]
  
  if (folderId) {
    result = result.filter(f => f.folderId === folderId)
  }
  
  if (fileType) {
    result = result.filter(f => f.fileCategory === fileType)
  }
  
  if (keyword) {
    const lowerKeyword = keyword.toLowerCase()
    result = result.filter(f => 
      f.name.toLowerCase().includes(lowerKeyword) ||
      (f.metadata && JSON.stringify(f.metadata).toLowerCase().includes(lowerKeyword))
    )
  }
  
  if (user && user.role !== 'admin') {
    result = result.filter(f => f.ownerId === user.id)
  }
  
  result.sort((a, b) => new Date(b.uploadTime) - new Date(a.uploadTime))
  
  return success(paginate(result, page, pageSize))
}

export const mockGetFileDetail = async (fileId) => {
  const file = findFileById(fileId)
  
  if (!file) {
    return error(2001, '文件不存在')
  }
  
  return success(file)
}

export const mockUploadFile = async (data) => {
  const user = getCurrentUser()
  
  if (!user) {
    return error(401, '未登录')
  }
  
  const newFile = {
    id: generateId('file_'),
    name: data.name || '新文件',
    size: data.size || 0,
    sizeFormat: formatBytes(data.size || 0),
    type: data.type || 'unknown',
    fileType: data.fileType || 'application/octet-stream',
    uploadTime: formatDateTime(),
    updateTime: formatDateTime(),
    owner: user.realName,
    ownerId: user.id,
    status: 'success',
    folderId: data.folderId || null,
    folderPath: '/',
    patientId: null,
    patientName: null,
    fileCategory: '其他',
    metadata: data.metadata || {},
    summary: null,
    isStarred: false,
    isShared: false
  }
  
  localFileList.unshift(newFile)
  
  return success({
    fileId: newFile.id,
    fileName: newFile.name,
    size: newFile.size,
    uploadTime: newFile.uploadTime
  }, '上传成功')
}

export const mockDeleteFile = async (fileId) => {
  const index = localFileList.findIndex(f => f.id === fileId)
  
  if (index === -1) {
    return error(2001, '文件不存在')
  }
  
  const file = localFileList[index]
  
  localRecycleBinFiles.push({
    id: generateId('deleted_'),
    originalId: file.id,
    name: file.name,
    size: file.size,
    sizeFormat: file.sizeFormat,
    type: file.type,
    deleteTime: formatDateTime(),
    ownerId: file.ownerId,
    originalPath: file.folderPath
  })
  
  localFileList.splice(index, 1)
  
  return success(null, '删除成功')
}

export const mockRenameFile = async (fileId, newName) => {
  const index = localFileList.findIndex(f => f.id === fileId)
  
  if (index === -1) {
    return error(2001, '文件不存在')
  }
  
  localFileList[index].name = newName
  localFileList[index].updateTime = formatDateTime()
  
  return success(localFileList[index], '重命名成功')
}

export const mockMoveFile = async (fileId, targetFolderId) => {
  const index = localFileList.findIndex(f => f.id === fileId)
  
  if (index === -1) {
    return error(2001, '文件不存在')
  }
  
  localFileList[index].folderId = targetFolderId
  localFileList[index].updateTime = formatDateTime()
  
  return success(null, '移动成功')
}

export const mockShareFile = async (data) => {
  const { fileId, expireHours, password } = data
  const file = findFileById(fileId)
  
  if (!file) {
    return error(2001, '文件不存在')
  }
  
  const shareCode = generateId().toUpperCase().slice(0, 8)
  const expireTime = new Date(Date.now() + expireHours * 60 * 60 * 1000)
  
  const shareRecord = {
    id: generateId('share_'),
    fileId,
    fileName: file.name,
    shareCode,
    shareUrl: `${window.location.origin}/share/${shareCode}`,
    password: password || null,
    expireTime: formatDateTime(expireTime),
    downloadCount: 0,
    shareTime: formatDateTime(),
    ownerName: file.owner,
    ownerId: file.ownerId
  }
  
  localShareRecords.push(shareRecord)
  
  return success({
    shareCode,
    shareUrl: shareRecord.shareUrl,
    password: shareRecord.password,
    expireTime: shareRecord.expireTime
  })
}

export const mockGetShareFile = async (shareCode, password) => {
  const share = localShareRecords.find(s => s.shareCode === shareCode)
  
  if (!share) {
    return error(404, '分享链接不存在或已过期')
  }
  
  if (new Date(share.expireTime) < new Date()) {
    return error(410, '分享链接已过期')
  }
  
  if (share.password && share.password !== password) {
    return error(403, '分享密码错误')
  }
  
  const file = findFileById(share.fileId)
  
  return success({
    ...file,
    shareInfo: share
  })
}

export const mockUpdateMetadata = async (fileId, metadata) => {
  const index = localFileList.findIndex(f => f.id === fileId)
  
  if (index === -1) {
    return error(2001, '文件不存在')
  }
  
  localFileList[index].metadata = {
    ...localFileList[index].metadata,
    ...metadata
  }
  localFileList[index].updateTime = formatDateTime()
  
  return success(localFileList[index], '元数据更新成功')
}

export const mockGenerateSummary = async (fileIds) => {
  const summaries = fileIds.map(fileId => {
    const file = findFileById(fileId)
    if (file) {
      return {
        fileId: file.id,
        fileName: file.name,
        summary: file.summary || '该文件暂无摘要信息。',
        generatedTime: formatDateTime()
      }
    }
    return null
  }).filter(Boolean)
  
  return success({ summaries })
}

export const mockRenameSuggest = async (fileId) => {
  const file = findFileById(fileId)
  
  if (!file) {
    return error(2001, '文件不存在')
  }
  
  const suggestions = generateRenameSuggestions(fileId)
  
  return success({
    originalName: file.name,
    suggestions
  })
}

export const mockGetRecycleBin = async () => {
  const user = getCurrentUser()
  
  let result = [...localRecycleBinFiles]
  
  if (user && user.role !== 'admin') {
    result = result.filter(f => f.ownerId === user.id)
  }
  
  return success({
    total: result.length,
    list: result
  })
}

export const mockRestoreFile = async (fileId) => {
  const index = localRecycleBinFiles.findIndex(f => f.id === fileId)
  
  if (index === -1) {
    return error(2001, '文件不存在')
  }
  
  const deletedFile = localRecycleBinFiles[index]
  
  localFileList.push({
    id: deletedFile.originalId,
    name: deletedFile.name,
    size: deletedFile.size,
    sizeFormat: deletedFile.sizeFormat,
    type: deletedFile.type,
    uploadTime: formatDateTime(),
    updateTime: formatDateTime(),
    owner: '',
    ownerId: deletedFile.ownerId,
    status: 'success',
    folderId: null,
    folderPath: deletedFile.originalPath
  })
  
  localRecycleBinFiles.splice(index, 1)
  
  return success(null, '还原成功')
}

export const mockPermanentDelete = async (fileId) => {
  const index = localRecycleBinFiles.findIndex(f => f.id === fileId)
  
  if (index === -1) {
    return error(2001, '文件不存在')
  }
  
  localRecycleBinFiles.splice(index, 1)
  
  return success(null, '彻底删除成功')
}

export const mockGetFolderTree = async () => {
  return success(localFolderList)
}

export const mockCreateFolder = async (data) => {
  const user = getCurrentUser()
  
  const newFolder = {
    id: generateId('folder_'),
    name: data.name,
    type: 'folder',
    parentId: data.parentId || null,
    path: '/' + data.name,
    createdTime: formatDateTime(),
    updateTime: formatDateTime(),
    ownerId: user?.id,
    fileCount: 0
  }
  
  localFolderList.push(newFolder)
  
  return success(newFolder, '创建成功')
}

export default {
  mockGetFileList,
  mockGetFileDetail,
  mockUploadFile,
  mockDeleteFile,
  mockRenameFile,
  mockMoveFile,
  mockShareFile,
  mockGetShareFile,
  mockUpdateMetadata,
  mockGenerateSummary,
  mockRenameSuggest,
  mockGetRecycleBin,
  mockRestoreFile,
  mockPermanentDelete,
  mockGetFolderTree,
  mockCreateFolder
}
