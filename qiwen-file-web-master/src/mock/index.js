/**
 * Mock API 统一入口
 * 
 * 使用方式：
 * 1. 在开发环境中，通过拦截器自动拦截请求并返回模拟数据
 * 2. 在生产环境中，可以禁用 Mock，使用真实 API
 * 3. 前后端混合方案：新功能接口使用 Mock，原有功能接口使用真实后端
 * 
 * 重要说明：
 * - 原有的网盘功能（文件管理、用户登录等）使用真实后端
 * - 新增功能（知识库、智能问答、管理员功能）使用 Mock 数据
 */

import * as userMock from './user'
import * as fileMock from './file'
import fileMetadataMock from './fileMetadata'
import fileSummaryMock from './fileSummary'
import fileRenameMock from './fileRename'
import * as kbMock from './knowledgeBase'
import * as chatMock from './chat'
import * as adminMock from './admin'
import modelMock from './model'
import { delay, error } from './utils'

const MOCK_ENABLED = true
const MOCK_DELAY = 300

// 路由映射表 - 配置了 handler 的接口使用 Mock，未配置的接口使用真实后端
// 注意：只包含新增功能的接口，原有网盘功能接口不要放在这里
const routeMap = {
  // ========== 新增功能：知识库管理 ==========
  'GET /api/knowledge/list': kbMock.mockGetKbList,
  'GET /api/knowledge/:kbId': kbMock.mockGetKbDetail,
  'POST /api/knowledge/create': kbMock.mockCreateKb,
  'PUT /api/knowledge/:kbId': kbMock.mockUpdateKb,
  'DELETE /api/knowledge/:kbId': kbMock.mockDeleteKb,
  'GET /api/knowledge/:kbId/files': kbMock.mockGetKbFiles,
  'POST /api/knowledge/:kbId/associate': kbMock.mockAssociateFiles,
  'DELETE /api/knowledge/:kbId/files/:fileId': kbMock.mockDisassociateFile,
  'GET /api/knowledge/:kbId/files/:fileId/status': kbMock.mockGetFileStatus,
  
  // ========== 新增功能：智能问答 ==========
  'POST /api/chat': chatMock.mockChat,
  'GET /api/chat/history': chatMock.mockGetChatHistory,
  'GET /api/chat/sessions': chatMock.mockGetSessions,
  'POST /api/chat/session': chatMock.mockCreateSession,
  'DELETE /api/chat/session/:sessionId': chatMock.mockDeleteSession,
  'DELETE /api/chat/history': chatMock.mockClearHistory,
  'POST /api/chat/:chatId/rating': chatMock.mockRateAnswer,
  'GET /api/chat/prompt-template': chatMock.mockGetPromptTemplate,
  
  // ========== 新增功能：管理员功能 ==========
  'GET /api/admin/users': adminMock.mockGetUserList,
  'POST /api/admin/user': adminMock.mockCreateUser,
  'PUT /api/admin/user/:userId': adminMock.mockUpdateUser,
  'DELETE /api/admin/user/:userId': adminMock.mockDeleteUser,
  'PUT /api/admin/user/:userId/role': adminMock.mockUpdateUserRole,
  'PUT /api/admin/user/:userId/quota': adminMock.mockUpdateUserQuota,
  'GET /api/admin/monitor': adminMock.mockGetSystemMonitor,
  'GET /api/admin/statistics/storage': adminMock.mockGetStorageStatistics,
  'GET /api/admin/statistics/users': adminMock.mockGetUserStatistics,
  'GET /api/admin/statistics/knowledge': adminMock.mockGetKbStatistics,
  'GET /api/admin/config': adminMock.mockGetSysConfig,
  'PUT /api/admin/config': adminMock.mockUpdateSysConfig,
  'GET /api/admin/config/ragflow': adminMock.mockGetRagflowConfig,
  'PUT /api/admin/config/ragflow': adminMock.mockUpdateRagflowConfig,
  'POST /api/admin/config/ragflow/test': adminMock.mockTestRagflowConnection,
  'GET /api/admin/models': adminMock.mockGetRagflowModels,
  'GET /api/admin/prompt-templates': adminMock.mockGetPromptTemplates,
  'GET /api/admin/logs': adminMock.mockGetOperationLogs,
  'GET /api/admin/logs/statistics': adminMock.mockGetOperationStatistics,
  'GET /api/admin/logs/export': adminMock.mockExportLogs,
  'POST /api/admin/backup': adminMock.mockBackup,
  'GET /api/admin/backup/list': adminMock.mockGetBackupList,
  
  // ========== 新增功能：用户注册（可选，如果要使用自己的注册逻辑） ==========
  // 'POST /api/user/register': userMock.mockRegister,
  // 'GET /api/user/check-username': userMock.mockCheckUsername
  
  // ========== 新增功能：文件管理增强功能 ==========
  'POST /api/file/metadata': fileMetadataMock.mockUpdateMetadata,
  'POST /api/file/summary': fileSummaryMock.mockGenerateSummary,
  'POST /api/file/rename-suggest': fileRenameMock.mockGetRenameSuggestions,
  
  // ========== 新增功能：模型配置 ==========
  'GET /api/model/config': modelMock.mockGetModelConfig,
  'POST /api/model/llm': modelMock.mockSaveLLMConfig,
  'POST /api/model/embedding': modelMock.mockSaveEmbeddingConfig,
  'POST /api/model/test': modelMock.mockTestModelConnection,
  'GET /api/model/available': modelMock.mockGetAvailableModels
}

function matchRoute(method, url) {
  for (const [route, handler] of Object.entries(routeMap)) {
    const [routeMethod, routePath] = route.split(' ')
    
    if (routeMethod !== method) continue
    
    const routeParts = routePath.split('/')
    const urlParts = url.split('?')[0].split('/')
    
    if (routeParts.length !== urlParts.length) continue
    
    const params = {}
    let matched = true
    
    for (let i = 0; i < routeParts.length; i++) {
      if (routeParts[i].startsWith(':')) {
        params[routeParts[i].slice(1)] = urlParts[i]
      } else if (routeParts[i] !== urlParts[i]) {
        matched = false
        break
      }
    }
    
    if (matched) {
      return { handler, params }
    }
  }
  
  return null
}

export async function mockRequest(config) {
  if (!MOCK_ENABLED) {
    return config
  }
  
  const method = config.method?.toUpperCase() || 'GET'
  const url = config.url || ''
  
  const matched = matchRoute(method, url)
  
  if (!matched) {
    // 未匹配的接口，交给真实后端处理
    return config
  }
  
  await delay(MOCK_DELAY)
  
  let data = config.data || config.params || {}
  
  if (matched.params) {
    data = { ...data, ...matched.params }
  }
  
  console.log(`[Mock] ${method} ${url}`, data)
  
  try {
    const result = await matched.handler(data)
    console.log(`[Mock] Response:`, result)
    return result
  } catch (err) {
    console.error(`[Mock] Error:`, err)
    return error(500, err.message || 'Mock error')
  }
}

export function setupMockInterceptor(axiosInstance) {
  if (!MOCK_ENABLED) return
  
  axiosInstance.interceptors.request.use(async (config) => {
    const method = config.method?.toUpperCase() || 'GET'
    const url = config.url || ''
    
    const matched = matchRoute(method, url)
    
    if (!matched) {
      // 未匹配的接口，交给真实后端处理
      return config
    }
    
    const mockResponse = await mockRequest(config)
    
    if (mockResponse && mockResponse.code !== undefined) {
      return Promise.reject({
        __MOCK__: true,
        response: mockResponse,
        config
      })
    }
    
    return config
  })
  
  axiosInstance.interceptors.response.use(
    response => response,
    error => {
      if (error.__MOCK__) {
        return Promise.resolve(error.response)
      }
      return Promise.reject(error)
    }
  )
}

export const mock = {
  user: userMock,
  file: fileMock,
  fileMetadata: fileMetadataMock,
  fileSummary: fileSummaryMock,
  fileRename: fileRenameMock,
  knowledgeBase: kbMock,
  chat: chatMock,
  admin: adminMock,
  model: modelMock
}

export default {
  mockRequest,
  setupMockInterceptor,
  mock
}
