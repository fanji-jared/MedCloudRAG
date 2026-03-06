/**
 * 文件相关模拟数据
 */

export const FILE_CATEGORIES = {
  MEDICAL_RECORD: '病历',
  EXAMINATION_REPORT: '检查报告',
  IMAGING: '影像资料',
  PRESCRIPTION: '处方',
  LAB_RESULT: '实验室检查',
  MEDICAL_LITERATURE: '医学文献',
  OTHER: '其他'
}

export const FILE_STATUS = {
  SUCCESS: 'success',
  PROCESSING: 'processing',
  FAILED: 'failed'
}

export const fileList = [
  {
    id: 'file001',
    name: '王某病历_2024年1月',
    size: 2097152,
    sizeFormat: '2 MB',
    type: 'pdf',
    fileType: 'application/pdf',
    uploadTime: '2024-01-15 10:30',
    updateTime: '2024-01-15 10:30',
    owner: '张医生',
    ownerId: 1,
    status: 'success',
    folderId: null,
    folderPath: '/',
    patientId: 'P001',
    patientName: '王某',
    fileCategory: '病历',
    metadata: {
      fileType: '病历',
      patientId: 'P001',
      patientName: '王某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '高血压',
      visitDate: '2024-01-15',
      department: '心内科',
      createdAt: '2024-01-15'
    },
    summary: '患者王某，男，45岁，主诉头晕、头痛1周。血压测量结果：收缩压160mmHg，舒张压100mmHg。诊断为高血压，已开始使用降压药物治疗。',
    isStarred: false,
    isShared: true
  },
  {
    id: 'file002',
    name: '心电图检查报告_李某',
    size: 1048576,
    sizeFormat: '1 MB',
    type: 'jpg',
    fileType: 'image/jpeg',
    uploadTime: '2024-01-14 14:20',
    updateTime: '2024-01-14 14:20',
    owner: '张医生',
    ownerId: 1,
    status: 'success',
    folderId: null,
    folderPath: '/',
    patientId: 'P002',
    patientName: '李某',
    fileCategory: '检查报告',
    metadata: {
      fileType: '检查报告',
      patientId: 'P002',
      patientName: '李某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '心律不齐',
      visitDate: '2024-01-14',
      department: '心内科',
      createdAt: '2024-01-14'
    },
    summary: '心电图检查报告显示患者李某存在心律不齐，建议进一步检查以确定病因。',
    isStarred: true,
    isShared: true
  },
  {
    id: 'file003',
    name: 'CT影像资料_2024',
    size: 5242880,
    sizeFormat: '5 MB',
    type: 'dcm',
    fileType: 'application/dicom',
    uploadTime: '2024-01-13 09:15',
    updateTime: '2024-01-13 09:15',
    owner: '张医生',
    ownerId: 1,
    status: 'success',
    folderId: null,
    folderPath: '/',
    patientId: 'P003',
    patientName: '陈某',
    fileCategory: '影像资料',
    metadata: {
      fileType: '影像资料',
      patientId: 'P003',
      patientName: '陈某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '肺炎',
      visitDate: '2024-01-13',
      department: '呼吸科',
      createdAt: '2024-01-13'
    },
    summary: '胸部CT影像显示右下肺野有片状阴影，考虑肺炎可能，建议抗感染治疗后复查。',
    isStarred: false,
    isShared: false
  },
  {
    id: 'file004',
    name: '患者用药记录_2024年.xlsx',
    size: 524288,
    sizeFormat: '512 KB',
    type: 'xlsx',
    fileType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    uploadTime: '2024-01-12 16:45',
    updateTime: '2024-01-12 16:45',
    owner: '张医生',
    ownerId: 1,
    status: 'success',
    folderId: null,
    folderPath: '/',
    patientId: 'P001',
    patientName: '王某',
    fileCategory: '处方',
    metadata: {
      fileType: '用药记录',
      patientId: 'P001',
      patientName: '王某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '高血压',
      visitDate: '2024-01-12',
      department: '心内科',
      createdAt: '2024-01-12'
    },
    summary: '高血压患者王某的用药记录，包括降压药物名称、剂量、用法等信息。',
    isStarred: false,
    isShared: false
  },
  {
    id: 'file005',
    name: '实验室检查结果_葡萄糖.xlsx',
    size: 327680,
    sizeFormat: '320 KB',
    type: 'xlsx',
    fileType: 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet',
    uploadTime: '2024-01-11 11:20',
    updateTime: '2024-01-11 11:20',
    owner: '张医生',
    ownerId: 1,
    status: 'success',
    folderId: null,
    folderPath: '/',
    patientId: 'P004',
    patientName: '赵某',
    fileCategory: '实验室检查',
    metadata: {
      fileType: '实验室检查',
      patientId: 'P004',
      patientName: '赵某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '糖尿病',
      visitDate: '2024-01-11',
      department: '内分泌科',
      createdAt: '2024-01-11'
    },
    summary: '实验室检查结果显示空腹血糖8.5mmol/L，餐后2小时血糖12.3mmol/L，糖化血红蛋白7.2%，诊断为2型糖尿病。',
    isStarred: true,
    isShared: false
  },
  {
    id: 'file006',
    name: '医学文献_心脏疾病治疗新方法.pdf',
    size: 3145728,
    sizeFormat: '3 MB',
    type: 'pdf',
    fileType: 'application/pdf',
    uploadTime: '2024-01-10 13:50',
    updateTime: '2024-01-10 13:50',
    owner: '张医生',
    ownerId: 1,
    status: 'success',
    folderId: null,
    folderPath: '/',
    patientId: null,
    patientName: null,
    fileCategory: '医学文献',
    metadata: {
      fileType: '医学文献',
      title: '心脏疾病治疗新方法',
      author: '医学期刊',
      publishDate: '2023-12',
      keywords: ['心脏病', '治疗', '新方法'],
      createdAt: '2024-01-10'
    },
    summary: '本文综述了心脏疾病治疗的最新进展，包括药物治疗、介入治疗和外科手术等方面的创新方法。',
    isStarred: false,
    isShared: true
  },
  {
    id: 'file007',
    name: '处方笺_王某_降压药',
    size: 204800,
    sizeFormat: '200 KB',
    type: 'pdf',
    fileType: 'application/pdf',
    uploadTime: '2024-01-15 11:00',
    updateTime: '2024-01-15 11:00',
    owner: '张医生',
    ownerId: 1,
    status: 'success',
    folderId: null,
    folderPath: '/',
    patientId: 'P001',
    patientName: '王某',
    fileCategory: '处方',
    metadata: {
      fileType: '处方',
      patientId: 'P001',
      patientName: '王某',
      doctorId: 'D001',
      doctorName: '张医生',
      diagnosis: '高血压',
      visitDate: '2024-01-15',
      department: '心内科',
      createdAt: '2024-01-15'
    },
    summary: '处方药品：氨氯地平片5mg，每日一次，口服。疗程30天。',
    isStarred: false,
    isShared: false
  }
]

export const folderList = [
  {
    id: 'folder001',
    name: '病历文件',
    type: 'folder',
    parentId: null,
    path: '/病历文件',
    createdTime: '2024-01-01 10:00',
    updateTime: '2024-01-15 14:30',
    ownerId: 1,
    fileCount: 3
  },
  {
    id: 'folder002',
    name: '检查报告',
    type: 'folder',
    parentId: null,
    path: '/检查报告',
    createdTime: '2024-01-01 10:00',
    updateTime: '2024-01-14 14:20',
    ownerId: 1,
    fileCount: 2
  },
  {
    id: 'folder003',
    name: '医学文献',
    type: 'folder',
    parentId: null,
    path: '/医学文献',
    createdTime: '2024-01-01 10:00',
    updateTime: '2024-01-10 13:50',
    ownerId: 1,
    fileCount: 1
  }
]

export const shareRecords = [
  {
    id: 'share001',
    fileId: 'file001',
    fileName: '王某病历_2024年1月',
    shareCode: 'ABCD1234',
    shareUrl: 'http://example.com/share/ABCD1234',
    password: '123456',
    expireTime: '2024-02-15 14:30',
    downloadCount: 5,
    shareTime: '2024-01-15 14:30',
    ownerName: '张医生',
    ownerId: 1
  },
  {
    id: 'share002',
    fileId: 'file002',
    fileName: '心电图检查报告_李某',
    shareCode: 'EFGH5678',
    shareUrl: 'http://example.com/share/EFGH5678',
    password: null,
    expireTime: '2024-01-25 10:00',
    downloadCount: 2,
    shareTime: '2024-01-12 10:15',
    ownerName: '张医生',
    ownerId: 1
  }
]

export const recycleBinFiles = [
  {
    id: 'file_deleted_001',
    originalId: 'file008',
    name: '已删除的测试文件.pdf',
    size: 1048576,
    sizeFormat: '1 MB',
    type: 'pdf',
    deleteTime: '2024-01-14 10:00',
    ownerId: 1,
    originalPath: '/病历文件'
  }
]

export function findFileById(id) {
  return fileList.find(f => f.id === id)
}

export function getFilesByOwner(ownerId) {
  return fileList.filter(f => f.ownerId === ownerId)
}

export function getFilesByCategory(category) {
  return fileList.filter(f => f.fileCategory === category)
}

export function getFilesByPatient(patientId) {
  return fileList.filter(f => f.patientId === patientId)
}

export function searchFiles(keyword) {
  const lowerKeyword = keyword.toLowerCase()
  return fileList.filter(f => 
    f.name.toLowerCase().includes(lowerKeyword) ||
    (f.metadata && JSON.stringify(f.metadata).toLowerCase().includes(lowerKeyword))
  )
}

export function generateFileSummary(fileId) {
  const file = findFileById(fileId)
  if (file && file.summary) {
    return {
      fileId: file.id,
      fileName: file.name,
      summary: file.summary,
      generatedTime: new Date().toISOString()
    }
  }
  return null
}

export function generateRenameSuggestions(fileId) {
  const file = findFileById(fileId)
  if (!file) return []
  
  const suggestions = []
  const metadata = file.metadata || {}
  
  if (metadata.patientName && metadata.visitDate) {
    suggestions.push(`${metadata.patientName}_${metadata.fileType || '病历'}_${metadata.visitDate}.${file.type}`)
  }
  if (metadata.diagnosis && metadata.visitDate) {
    suggestions.push(`${metadata.diagnosis}_检查报告_${metadata.visitDate}.${file.type}`)
  }
  if (metadata.department && metadata.visitDate) {
    suggestions.push(`${metadata.department}_${file.fileCategory}_${metadata.visitDate}.${file.type}`)
  }
  
  suggestions.push(`${file.fileCategory}_${new Date().toISOString().slice(0, 10)}.${file.type}`)
  
  return [...new Set(suggestions)]
}

export default {
  FILE_CATEGORIES,
  FILE_STATUS,
  fileList,
  folderList,
  shareRecords,
  recycleBinFiles,
  findFileById,
  getFilesByOwner,
  getFilesByCategory,
  getFilesByPatient,
  searchFiles,
  generateFileSummary,
  generateRenameSuggestions
}
