/**
 * API 接口层 - 模拟后端API调用
 * 在实际项目中，这些接口会调用真实的后端API
 */

import mockData from '@/data/mockData'

// 模拟延迟
const delay = (ms) => new Promise(resolve => setTimeout(resolve, ms))

// 用户相关API
export const userAPI = {
  // 登录
  login(username, password) {
    return delay(500).then(() => ({
      code: 200,
      message: '登录成功',
      data: {
        token: 'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...',
        user: mockData.currentUser
      }
    }))
  },

  // 获取用户信息
  getUserInfo() {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: mockData.currentUser
    }))
  },

  // 修改用户信息
  updateUserInfo(userInfo) {
    return delay(300).then(() => ({
      code: 200,
      message: '用户信息已更新',
      data: userInfo
    }))
  },

  // 修改密码
  changePassword(oldPassword, newPassword) {
    return delay(500).then(() => ({
      code: 200,
      message: '密码已修改，请重新登录',
      data: null
    }))
  },

  // 获取用户列表
  getUserList(params) {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: {
        list: mockData.userList,
        total: mockData.userList.length
      }
    }))
  },

  // 编辑用户
  updateUser(userId, userInfo) {
    return delay(300).then(() => ({
      code: 200,
      message: '用户信息已更新',
      data: userInfo
    }))
  },

  // 删除用户
  deleteUser(userId) {
    return delay(300).then(() => ({
      code: 200,
      message: '用户已删除',
      data: null
    }))
  },

  // 修改用户存储配额
  updateStorageQuota(userId, quota) {
    return delay(300).then(() => ({
      code: 200,
      message: '存储配额已更新',
      data: { userId, quota }
    }))
  }
}

// 文件相关API
export const fileAPI = {
  // 获取文件列表
  getFileList(params) {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: {
        list: mockData.fileList,
        total: mockData.fileList.length
      }
    }))
  },

  // 上传文件
  uploadFile(formData) {
    return delay(1000).then(() => ({
      code: 200,
      message: '文件上传成功',
      data: {
        fileId: 'file' + Date.now(),
        fileName: 'uploaded_file.pdf'
      }
    }))
  },

  // 删除文件
  deleteFile(fileId) {
    return delay(300).then(() => ({
      code: 200,
      message: '文件已删除',
      data: null
    }))
  },

  // 分享文件
  shareFile(fileId, options) {
    return delay(300).then(() => ({
      code: 200,
      message: '分享链接已生成',
      data: {
        shareUrl: `http://example.com/share/${Math.random().toString(36).substr(2, 8)}`,
        shareCode: Math.random().toString(36).substr(2, 8).toUpperCase()
      }
    }))
  },

  // 获取分享记录
  getShareRecords() {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: mockData.shareRecords
    }))
  },

  // 获取文件详情
  getFileDetail(fileId) {
    const file = mockData.fileList.find(f => f.id === fileId)
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: file || {}
    }))
  }
}

// 知识库相关API
export const knowledgeBaseAPI = {
  // 获取知识库列表
  getKBList(params) {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: {
        list: mockData.knowledgeBaseList,
        total: mockData.knowledgeBaseList.length
      }
    }))
  },

  // 创建知识库
  createKB(name, description) {
    return delay(500).then(() => ({
      code: 200,
      message: '知识库创建成功',
      data: {
        id: 'kb' + Date.now(),
        name,
        description,
        status: 'ready'
      }
    }))
  },

  // 删除知识库
  deleteKB(kbId) {
    return delay(300).then(() => ({
      code: 200,
      message: '知识库已删除',
      data: null
    }))
  },

  // 关联文件到知识库
  associateFile(kbId, fileIds) {
    return delay(500).then(() => ({
      code: 200,
      message: '文件关联成功',
      data: { kbId, fileIds }
    }))
  },

  // 获取知识库详情
  getKBDetail(kbId) {
    const kb = mockData.knowledgeBaseList.find(k => k.id === kbId)
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: kb || {}
    }))
  },

  // 获取知识库文件列表
  getKBFiles(kbId) {
    const kb = mockData.knowledgeBaseList.find(k => k.id === kbId)
    const files = kb ? mockData.fileList.filter(f => kb.files.includes(f.id)) : []
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: files
    }))
  }
}

// 智能问答相关API
export const chatAPI = {
  // 提交问题
  submitQuestion(question, kbId) {
    return delay(2000).then(() => ({
      code: 200,
      message: '问题已处理',
      data: {
        id: 'chat' + Date.now(),
        question,
        answer: '这是一个模拟的答案。根据知识库的内容，我为您生成了相关的医学信息和建议...',
        sources: [
          {
            fileId: 'file001',
            fileName: '医学文献库',
            content: '相关内容摘要...'
          }
        ],
        timestamp: new Date().toLocaleString('zh-CN')
      }
    }))
  },

  // 获取问答历史
  getChatHistory(params) {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: {
        list: mockData.chatHistory,
        total: mockData.chatHistory.length
      }
    }))
  },

  // 评分答案
  rateAnswer(answerId, rating) {
    return delay(300).then(() => ({
      code: 200,
      message: '感谢您的评价',
      data: null
    }))
  },

  // 删除问答记录
  deleteChat(chatId) {
    return delay(300).then(() => ({
      code: 200,
      message: '问答记录已删除',
      data: null
    }))
  }
}

// 系统管理相关API
export const adminAPI = {
  // 获取系统监控数据
  getSystemMonitor() {
    return delay(500).then(() => ({
      code: 200,
      message: 'success',
      data: mockData.systemMonitor
    }))
  },

  // 获取操作日志
  getOperationLogs(params) {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: {
        list: mockData.operationLogs,
        total: mockData.operationLogs.length
      }
    }))
  },

  // 创建备份
  createBackup() {
    return delay(1000).then(() => ({
      code: 200,
      message: '备份已启动',
      data: {
        backupId: 'backup' + Date.now(),
        status: 'processing'
      }
    }))
  },

  // 获取备份记录
  getBackupRecords() {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: [
        {
          id: 'backup001',
          time: '2024-01-15 02:00',
          status: 'success',
          size: '2.5 GB'
        },
        {
          id: 'backup002',
          time: '2024-01-14 02:00',
          status: 'success',
          size: '2.3 GB'
        }
      ]
    }))
  },

  // 获取系统配置
  getSysConfig() {
    return delay(300).then(() => ({
      code: 200,
      message: 'success',
      data: mockData.sysConfig
    }))
  },

  // 更新系统配置
  updateSysConfig(config) {
    return delay(300).then(() => ({
      code: 200,
      message: '系统配置已更新',
      data: config
    }))
  }
}

// 导出所有API
export default {
  userAPI,
  fileAPI,
  knowledgeBaseAPI,
  chatAPI,
  adminAPI
}
