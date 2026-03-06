/**
 * 操作日志相关模拟数据
 */

export const OPERATION_TYPES = {
  LOGIN: 'login',
  LOGOUT: 'logout',
  UPLOAD: 'upload',
  DOWNLOAD: 'download',
  DELETE: 'delete',
  SHARE: 'share',
  CREATE_KB: 'create_kb',
  DELETE_KB: 'delete_kb',
  CHAT: 'chat',
  MODIFY_QUOTA: 'modify_quota',
  MODIFY_ROLE: 'modify_role',
  CREATE_USER: 'create_user',
  DELETE_USER: 'delete_user',
  BACKUP: 'backup',
  CONFIG_CHANGE: 'config_change'
}

export const OPERATION_TYPE_NAMES = {
  login: '用户登录',
  logout: '用户登出',
  upload: '文件上传',
  download: '文件下载',
  delete: '文件删除',
  share: '文件分享',
  create_kb: '创建知识库',
  delete_kb: '删除知识库',
  chat: '智能问答',
  modify_quota: '调整配额',
  modify_role: '调整角色',
  create_user: '创建用户',
  delete_user: '删除用户',
  backup: '数据备份',
  config_change: '配置变更'
}

export const OPERATION_MODULES = {
  USER: '用户管理',
  FILE: '文件管理',
  KNOWLEDGE: '知识库管理',
  CHAT: '智能问答',
  SYSTEM: '系统管理'
}

export const operationLogs = [
  {
    id: 1,
    userId: 1,
    username: 'doctor_zhang',
    realName: '张医生',
    operation: '上传文件',
    operationType: 'upload',
    fileId: 'file001',
    fileName: '王某病历_2024年1月',
    details: '上传了文件：王某病历_2024年1月',
    status: 'success',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0',
    timestamp: '2024-01-15 14:30:00',
    module: '文件管理',
    duration: 1250
  },
  {
    id: 2,
    userId: 1,
    username: 'doctor_zhang',
    realName: '张医生',
    operation: '删除文件',
    operationType: 'delete',
    fileId: 'file002',
    fileName: '心电图检查报告_李某',
    details: '删除了文件：心电图检查报告_李某',
    status: 'success',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0',
    timestamp: '2024-01-15 14:15:00',
    module: '文件管理',
    duration: 320
  },
  {
    id: 3,
    userId: 1,
    username: 'doctor_zhang',
    realName: '张医生',
    operation: '创建知识库',
    operationType: 'create_kb',
    kbId: 'kb001',
    kbName: '临床心血管疾病知识库',
    details: '创建了知识库：临床心血管疾病知识库',
    status: 'success',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0',
    timestamp: '2024-01-15 10:00:00',
    module: '知识库管理',
    duration: 580
  },
  {
    id: 4,
    userId: 1,
    username: 'doctor_zhang',
    realName: '张医生',
    operation: '智能问答',
    operationType: 'chat',
    chatId: 'chat001',
    question: '如何诊断和治疗高血压？',
    details: '进行了智能问答：如何诊断和治疗高血压？',
    status: 'success',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0',
    timestamp: '2024-01-15 14:30:00',
    module: '智能问答',
    duration: 2500
  },
  {
    id: 5,
    userId: 4,
    username: 'admin_root',
    realName: '管理员',
    operation: '调整用户配额',
    operationType: 'modify_quota',
    targetUserId: 1,
    targetUsername: 'doctor_zhang',
    details: '将用户doctor_zhang的存储配额从10GB调整到15GB',
    status: 'success',
    ipAddress: '192.168.1.101',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0',
    timestamp: '2024-01-15 09:30:00',
    module: '用户管理',
    duration: 180
  },
  {
    id: 6,
    userId: 2,
    username: 'patient_wang',
    realName: '王某',
    operation: '用户登录',
    operationType: 'login',
    details: '用户登录成功',
    status: 'success',
    ipAddress: '192.168.1.200',
    userAgent: 'Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) Safari/604.1',
    timestamp: '2024-01-15 09:20:00',
    module: '用户管理',
    duration: 150
  },
  {
    id: 7,
    userId: 2,
    username: 'patient_wang',
    realName: '王某',
    operation: '智能问答',
    operationType: 'chat',
    chatId: 'chat004',
    question: '高血压患者日常需要注意什么？',
    details: '进行了智能问答：高血压患者日常需要注意什么？',
    status: 'success',
    ipAddress: '192.168.1.200',
    userAgent: 'Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) Safari/604.1',
    timestamp: '2024-01-15 09:25:00',
    module: '智能问答',
    duration: 2300
  },
  {
    id: 8,
    userId: 4,
    username: 'admin_root',
    realName: '管理员',
    operation: '数据备份',
    operationType: 'backup',
    details: '执行了系统数据备份',
    status: 'success',
    ipAddress: '192.168.1.101',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0',
    timestamp: '2024-01-15 02:00:00',
    module: '系统管理',
    duration: 45000
  },
  {
    id: 9,
    userId: 3,
    username: 'doctor_li',
    realName: '李医生',
    operation: '文件下载',
    operationType: 'download',
    fileId: 'file003',
    fileName: 'CT影像资料_2024',
    details: '下载了文件：CT影像资料_2024',
    status: 'success',
    ipAddress: '192.168.1.102',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0',
    timestamp: '2024-01-14 16:45:00',
    module: '文件管理',
    duration: 3500
  },
  {
    id: 10,
    userId: 1,
    username: 'doctor_zhang',
    realName: '张医生',
    operation: '文件分享',
    operationType: 'share',
    fileId: 'file001',
    fileName: '王某病历_2024年1月',
    shareCode: 'ABCD1234',
    details: '分享了文件：王某病历_2024年1月，分享码：ABCD1234',
    status: 'success',
    ipAddress: '192.168.1.100',
    userAgent: 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0',
    timestamp: '2024-01-15 14:35:00',
    module: '文件管理',
    duration: 280
  }
]

export function getOperationLogs(filters = {}) {
  let result = [...operationLogs]
  
  if (filters.userId) {
    result = result.filter(log => log.userId === filters.userId)
  }
  
  if (filters.operationType) {
    result = result.filter(log => log.operationType === filters.operationType)
  }
  
  if (filters.module) {
    result = result.filter(log => log.module === filters.module)
  }
  
  if (filters.startTime) {
    result = result.filter(log => log.timestamp >= filters.startTime)
  }
  
  if (filters.endTime) {
    result = result.filter(log => log.timestamp <= filters.endTime)
  }
  
  if (filters.status) {
    result = result.filter(log => log.status === filters.status)
  }
  
  result.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp))
  
  return result
}

export function getOperationLogsByUser(userId) {
  return operationLogs.filter(log => log.userId === userId)
}

export function getOperationLogsByType(operationType) {
  return operationLogs.filter(log => log.operationType === operationType)
}

export function getOperationLogsByModule(module) {
  return operationLogs.filter(log => log.module === module)
}

export function getRecentLogs(count = 10) {
  return [...operationLogs]
    .sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp))
    .slice(0, count)
}

export function addOperationLog(log) {
  const newLog = {
    id: operationLogs.length + 1,
    timestamp: new Date().toISOString().replace('T', ' ').slice(0, 19),
    status: 'success',
    ...log
  }
  operationLogs.unshift(newLog)
  return newLog
}

export function getOperationStatistics() {
  const today = new Date().toISOString().slice(0, 10)
  const todayLogs = operationLogs.filter(log => log.timestamp.startsWith(today))
  
  return {
    total: operationLogs.length,
    today: todayLogs.length,
    byType: Object.keys(OPERATION_TYPES).map(type => ({
      type: OPERATION_TYPES[type],
      name: OPERATION_TYPE_NAMES[OPERATION_TYPES[type]],
      count: operationLogs.filter(log => log.operationType === OPERATION_TYPES[type]).length
    })),
    byModule: Object.values(OPERATION_MODULES).map(module => ({
      module,
      count: operationLogs.filter(log => log.module === module).length
    }))
  }
}

export default {
  OPERATION_TYPES,
  OPERATION_TYPE_NAMES,
  OPERATION_MODULES,
  operationLogs,
  getOperationLogs,
  getOperationLogsByUser,
  getOperationLogsByType,
  getOperationLogsByModule,
  getRecentLogs,
  addOperationLog,
  getOperationStatistics
}
