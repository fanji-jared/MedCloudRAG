/**
 * 管理员相关模拟数据
 */

export const systemMonitor = {
  cpuUsage: 45,
  memoryUsage: 62,
  diskUsage: 38,
  networkIn: 125,
  networkOut: 87,
  activeSessions: 28,
  totalUsers: 6,
  totalFiles: 7,
  totalStorage: 524288000,
  databaseStatus: 'normal',
  redisStatus: 'normal',
  minioStatus: 'normal',
  ragflowStatus: 'normal',
  uptime: '45天12小时30分钟',
  lastBackupTime: '2024-01-15 02:00',
  cpuHistory: [
    { time: '00:00', value: 35 },
    { time: '04:00', value: 28 },
    { time: '08:00', value: 42 },
    { time: '12:00', value: 58 },
    { time: '16:00', value: 45 },
    { time: '20:00', value: 52 },
    { time: '23:59', value: 48 }
  ],
  memoryHistory: [
    { time: '00:00', value: 50 },
    { time: '04:00', value: 45 },
    { time: '08:00', value: 55 },
    { time: '12:00', value: 71 },
    { time: '16:00', value: 62 },
    { time: '20:00', value: 68 },
    { time: '23:59', value: 64 }
  ],
  diskHistory: [
    { time: '00:00', value: 36 },
    { time: '04:00', value: 36 },
    { time: '08:00', value: 37 },
    { time: '12:00', value: 38 },
    { time: '16:00', value: 38 },
    { time: '20:00', value: 38 },
    { time: '23:59', value: 38 }
  ],
  services: [
    { name: 'MySQL', status: 'running', port: 3306, uptime: '45天12小时' },
    { name: 'Redis', status: 'running', port: 6379, uptime: '45天12小时' },
    { name: 'MinIO', status: 'running', port: 9000, uptime: '45天12小时' },
    { name: 'RAGFlow', status: 'running', port: 9380, uptime: '30天5小时' },
    { name: 'Ollama', status: 'running', port: 11434, uptime: '30天5小时' }
  ],
  alerts: [
    { id: 1, level: 'warning', message: '磁盘使用率即将超过40%', time: '2024-01-15 10:00', resolved: false },
    { id: 2, level: 'info', message: '系统备份已完成', time: '2024-01-15 02:00', resolved: true }
  ]
}

export const storageStatistics = {
  totalSpace: 1073741824000,
  usedSpace: 429496729600,
  freeSpace: 644245094400,
  usagePercentage: 40,
  byFileType: [
    { type: 'PDF', size: 214748364800, count: 150, percentage: 50 },
    { type: '图片', size: 107374182400, count: 200, percentage: 25 },
    { type: 'Office文档', size: 64424509440, count: 80, percentage: 15 },
    { type: '医学影像', size: 32212254720, count: 30, percentage: 7.5 },
    { type: '其他', size: 10737418240, count: 50, percentage: 2.5 }
  ],
  byUser: [
    { userId: 1, username: 'doctor_zhang', usedSpace: 3221225472, percentage: 7.5 },
    { userId: 3, username: 'doctor_li', usedSpace: 5368709120, percentage: 12.5 },
    { userId: 6, username: 'doctor_chen', usedSpace: 2147483648, percentage: 5 },
    { userId: 2, username: 'patient_wang', usedSpace: 1073741824, percentage: 2.5 },
    { userId: 5, username: 'patient_li', usedSpace: 536870912, percentage: 1.25 }
  ]
}

export const userStatistics = {
  totalUsers: 6,
  activeUsers: 5,
  inactiveUsers: 1,
  byRole: [
    { role: 'admin', count: 1, percentage: 16.7 },
    { role: 'doctor', count: 3, percentage: 50 },
    { role: 'patient', count: 2, percentage: 33.3 }
  ],
  newUsersToday: 0,
  newUsersThisWeek: 2,
  newUsersThisMonth: 3,
  loginHistory: [
    { date: '2024-01-15', count: 15 },
    { date: '2024-01-14', count: 12 },
    { date: '2024-01-13', count: 18 },
    { date: '2024-01-12', count: 10 },
    { date: '2024-01-11', count: 14 },
    { date: '2024-01-10', count: 8 },
    { date: '2024-01-09', count: 11 }
  ]
}

export const knowledgeBaseStatistics = {
  totalKnowledgeBases: 5,
  readyCount: 4,
  processingCount: 1,
  failedCount: 0,
  totalDocuments: 283,
  totalSize: 922746880,
  byStatus: [
    { status: 'ready', count: 4 },
    { status: 'processing', count: 1 },
    { status: 'failed', count: 0 }
  ],
  queryHistory: [
    { date: '2024-01-15', count: 45 },
    { date: '2024-01-14', count: 38 },
    { date: '2024-01-13', count: 52 },
    { date: '2024-01-12', count: 30 },
    { date: '2024-01-11', count: 42 },
    { date: '2024-01-10', count: 25 },
    { date: '2024-01-09', count: 35 }
  ]
}

export function getSystemMonitorData() {
  return {
    ...systemMonitor,
    timestamp: new Date().toISOString()
  }
}

export function getStorageStatistics() {
  return storageStatistics
}

export function getUserStatistics() {
  return userStatistics
}

export function getKnowledgeBaseStatistics() {
  return knowledgeBaseStatistics
}

export default {
  systemMonitor,
  storageStatistics,
  userStatistics,
  knowledgeBaseStatistics,
  getSystemMonitorData,
  getStorageStatistics,
  getUserStatistics,
  getKnowledgeBaseStatistics
}
