/**
 * 管理员相关Mock API
 */

import { userList, findUserByUsername, USER_ROLES } from '@/data/user'
import { systemMonitor, storageStatistics, userStatistics, knowledgeBaseStatistics } from '@/data/admin'
import { sysConfig, ragflowModels, promptTemplates } from '@/data/system'
import { getOperationLogs as filterOperationLogs, getOperationStatistics } from '@/data/log'
import { success, error, paginate, generateId, formatDateTime } from './utils'

let localUserList = [...userList]
let localSysConfig = { ...sysConfig }

export const mockGetUserList = async (params) => {
  const { username, role, status, page = 1, pageSize = 20 } = params || {}
  
  let result = [...localUserList]
  
  if (username) {
    result = result.filter(u => u.username.includes(username) || u.realName.includes(username))
  }
  
  if (role) {
    result = result.filter(u => u.role === role)
  }
  
  if (status) {
    result = result.filter(u => u.status === status)
  }
  
  result.sort((a, b) => new Date(b.createdTime) - new Date(a.createdTime))
  
  const list = result.map(u => {
    const userInfo = { ...u }
    delete userInfo.password
    return {
      ...userInfo,
      storageUsage: ((u.usedStorage / u.storageQuota) * 100).toFixed(1)
    }
  })
  
  return success(paginate(list, page, pageSize))
}

export const mockCreateUser = async (data) => {
  if (findUserByUsername(data.username)) {
    return error(1001, '用户名已存在')
  }
  
  const newUser = {
    id: localUserList.length + 1,
    username: data.username,
    password: data.password,
    realName: data.realName,
    email: data.email,
    phone: data.phone,
    role: data.role || USER_ROLES.PATIENT,
    department: data.department || '',
    hospital: data.hospital || '',
    storageQuota: data.storageQuota || 10737418240,
    usedStorage: 0,
    status: 'active',
    createdTime: formatDateTime(),
    lastLoginTime: null,
    avatar: null
  }
  
  localUserList.push(newUser)
  
  const userInfo = { ...newUser }
  delete userInfo.password
  return success({ userId: newUser.id, ...userInfo }, '创建成功')
}

export const mockUpdateUser = async (userId, data) => {
  const index = localUserList.findIndex(u => u.id === userId)
  
  if (index === -1) {
    return error(404, '用户不存在')
  }
  
  localUserList[index] = {
    ...localUserList[index],
    ...data
  }
  
  const userInfo = { ...localUserList[index] }
  delete userInfo.password
  return success(userInfo, '更新成功')
}

export const mockDeleteUser = async (userId) => {
  const index = localUserList.findIndex(u => u.id === userId)
  
  if (index === -1) {
    return error(404, '用户不存在')
  }
  
  localUserList.splice(index, 1)
  
  return success(null, '删除成功')
}

export const mockUpdateUserRole = async (userId, role) => {
  const index = localUserList.findIndex(u => u.id === userId)
  
  if (index === -1) {
    return error(404, '用户不存在')
  }
  
  localUserList[index].role = role
  
  return success(null, '角色更新成功')
}

export const mockUpdateUserQuota = async (userId, storageQuota) => {
  const index = localUserList.findIndex(u => u.id === userId)
  
  if (index === -1) {
    return error(404, '用户不存在')
  }
  
  localUserList[index].storageQuota = storageQuota
  
  return success(null, '配额更新成功')
}

export const mockGetSystemMonitor = async () => {
  return success({
    ...systemMonitor,
    timestamp: formatDateTime()
  })
}

export const mockGetStorageStatistics = async () => {
  return success(storageStatistics)
}

export const mockGetUserStatistics = async () => {
  return success({
    ...userStatistics,
    totalUsers: localUserList.length,
    activeUsers: localUserList.filter(u => u.status === 'active').length,
    inactiveUsers: localUserList.filter(u => u.status === 'inactive').length
  })
}

export const mockGetKbStatistics = async () => {
  return success(knowledgeBaseStatistics)
}

export const mockGetSysConfig = async () => {
  return success(localSysConfig)
}

export const mockUpdateSysConfig = async (data) => {
  localSysConfig = {
    ...localSysConfig,
    ...data
  }
  
  return success(localSysConfig, '配置更新成功')
}

export const mockGetRagflowConfig = async () => {
  return success(localSysConfig.ragflow)
}

export const mockUpdateRagflowConfig = async (data) => {
  localSysConfig.ragflow = {
    ...localSysConfig.ragflow,
    ...data
  }
  
  return success(localSysConfig.ragflow, 'RAGFlow配置更新成功')
}

export const mockTestRagflowConnection = async () => {
  return success({ connected: true, message: '连接成功' })
}

export const mockGetRagflowModels = async () => {
  return success(ragflowModels)
}

export const mockGetPromptTemplates = async () => {
  return success(promptTemplates)
}

export const mockGetOperationLogs = async (params) => {
  const result = filterOperationLogs(params)
  return success(paginate(result, params?.page || 1, params?.pageSize || 20))
}

export const mockGetOperationStatistics = async () => {
  return success(getOperationStatistics())
}

export const mockExportLogs = async () => {
  return success({
    downloadUrl: '/api/admin/logs/download/export_' + Date.now() + '.csv',
    exportTime: formatDateTime()
  })
}

export const mockBackup = async (type) => {
  return success({
    backupId: generateId('backup_'),
    downloadUrl: '/api/admin/backup/download/' + generateId('backup_'),
    createdTime: formatDateTime(),
    type
  })
}

export const mockGetBackupList = async () => {
  return success({
    total: 3,
    list: [
      {
        id: 'backup001',
        type: 'full',
        size: 104857600,
        createdTime: '2024-01-15 02:00:00',
        status: 'completed'
      },
      {
        id: 'backup002',
        type: 'metadata',
        size: 1048576,
        createdTime: '2024-01-14 02:00:00',
        status: 'completed'
      },
      {
        id: 'backup003',
        type: 'metadata',
        size: 1048576,
        createdTime: '2024-01-13 02:00:00',
        status: 'completed'
      }
    ]
  })
}

// 新增 Mock API - 用于系统监控页面
export const mockGetMonitorData = async () => {
  return success({
    systemStats: {
      cpuUsage: Math.floor(Math.random() * 40) + 30, // 30-70%
      memoryUsage: Math.floor(Math.random() * 30) + 50, // 50-80%
      diskUsage: 78,
      networkStatus: '正常'
    },
    systemInfo: {
      os: 'Linux Ubuntu 20.04 LTS',
      arch: 'x86_64',
      version: 'RAGFlow v0.23.1',
      uptime: '7天 3小时 25分钟',
      cpuCount: 8,
      cpuModel: 'Intel(R) Core(TM) i7-10700K CPU @ 3.80GHz',
      totalDiskSpace: 1099511627776,
      usedDiskSpace: 858993459200,
      freeDiskSpace: 240518168576,
      diskPath: '/data/storage',
      totalMemory: 17179869184,
      usedMemory: 10737418240
    },
    services: [
      {
        name: 'RAGFlow Server',
        status: 'running',
        version: 'v0.23.1',
        port: 8080,
        startTime: '2024-01-15 10:30:00'
      },
      {
        name: 'Database',
        status: 'running',
        version: 'PostgreSQL 13.12',
        port: 5432,
        startTime: '2024-01-15 10:30:00'
      },
      {
        name: 'Redis Cache',
        status: 'running',
        version: 'Redis 6.2.12',
        port: 6379,
        startTime: '2024-01-15 10:30:00'
      },
      {
        name: 'MinIO Storage',
        status: 'running',
        version: 'RELEASE.2023-10-07T16-38-58Z',
        port: 9000,
        startTime: '2024-01-15 10:30:00'
      }
    ],
    userStats: {
      totalUsers: localUserList.length,
      activeUsers: localUserList.filter(u => u.status === 'active').length,
      todayNewUsers: Math.floor(Math.random() * 20) + 5,
      onlineUsers: Math.floor(Math.random() * 50) + 20
    }
  })
}

export const mockServiceAction = async ({ serviceName, action }) => {
  console.log(`[Mock] Service action: ${action} ${serviceName}`)
  return success(null, `${action}成功`)
}

export const mockClearOperationLogs = async () => {
  return success(null, '清空日志成功')
}

export default {
  mockGetUserList,
  mockCreateUser,
  mockUpdateUser,
  mockDeleteUser,
  mockUpdateUserRole,
  mockUpdateUserQuota,
  mockGetSystemMonitor,
  mockGetStorageStatistics,
  mockGetUserStatistics,
  mockGetKbStatistics,
  mockGetSysConfig,
  mockUpdateSysConfig,
  mockGetRagflowConfig,
  mockUpdateRagflowConfig,
  mockTestRagflowConnection,
  mockGetRagflowModels,
  mockGetPromptTemplates,
  mockGetOperationLogs,
  mockGetOperationStatistics,
  mockExportLogs,
  mockBackup,
  mockGetBackupList,
  mockGetMonitorData,
  mockServiceAction,
  mockClearOperationLogs
}
