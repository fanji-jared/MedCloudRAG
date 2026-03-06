/**
 * 智能问答相关Mock API
 */

import { chatHistory, chatSessions, getPromptTemplate, generateMockAnswer } from '@/data/chat'
import { findKbById, canUserAccessKb } from '@/data/knowledgeBase'
import { success, error, paginate, generateId, formatDateTime, getCurrentUser } from './utils'

let localChatHistory = [...chatHistory]
let localChatSessions = [...chatSessions]

export const mockChat = async (data) => {
  const { question, kbId, sessionId } = data
  const user = getCurrentUser()
  
  if (!user) {
    return error(401, '未登录')
  }
  
  if (!canUserAccessKb(kbId, user.id, user.role)) {
    return error(403, '无权限访问该知识库')
  }
  
  const kb = findKbById(kbId)
  
  const mockResult = generateMockAnswer(question, kbId)
  
  const chatRecord = {
    id: generateId('chat_'),
    question,
    answer: mockResult.answer,
    sources: mockResult.sources,
    kbId,
    kbName: kb?.name || '',
    timestamp: formatDateTime(),
    rating: null,
    helpful: null,
    userId: user.id,
    sessionId: sessionId || null,
    modelUsed: 'qwen:7b',
    responseTime: (Math.random() * 2 + 1).toFixed(1)
  }
  
  localChatHistory.unshift(chatRecord)
  
  if (sessionId) {
    const sessionIndex = localChatSessions.findIndex(s => s.id === sessionId)
    if (sessionIndex !== -1) {
      localChatSessions[sessionIndex].messageCount++
      localChatSessions[sessionIndex].updateTime = formatDateTime()
    }
  }
  
  return success(chatRecord)
}

export const mockGetChatHistory = async (params) => {
  const { kbId, sessionId, page = 1, pageSize = 20 } = params || {}
  const user = getCurrentUser()
  
  let result = [...localChatHistory]
  
  if (user && user.role !== 'admin') {
    result = result.filter(c => c.userId === user.id)
  }
  
  if (kbId) {
    result = result.filter(c => c.kbId === kbId)
  }
  
  if (sessionId) {
    result = result.filter(c => c.sessionId === sessionId)
  }
  
  result.sort((a, b) => new Date(b.timestamp) - new Date(a.timestamp))
  
  return success(paginate(result, page, pageSize))
}

export const mockGetSessions = async () => {
  const user = getCurrentUser()
  
  if (!user) {
    return error(401, '未登录')
  }
  
  let result = [...localChatSessions]
  
  if (user.role !== 'admin') {
    result = result.filter(s => s.userId === user.id)
  }
  
  result.sort((a, b) => {
    if (a.pinned && !b.pinned) return -1
    if (!a.pinned && b.pinned) return 1
    return new Date(b.updateTime) - new Date(a.updateTime)
  })
  
  return success({
    total: result.length,
    list: result
  })
}

export const mockCreateSession = async (data) => {
  const user = getCurrentUser()
  
  if (!user) {
    return error(401, '未登录')
  }
  
  const newSession = {
    id: generateId('session_'),
    userId: user.id,
    kbId: data.kbId,
    title: data.title || '新对话',
    createdTime: formatDateTime(),
    updateTime: formatDateTime(),
    messageCount: 0,
    pinned: false
  }
  
  localChatSessions.unshift(newSession)
  
  return success(newSession, '创建成功')
}

export const mockDeleteSession = async (sessionId) => {
  const user = getCurrentUser()
  const index = localChatSessions.findIndex(s => s.id === sessionId)
  
  if (index === -1) {
    return error(404, '会话不存在')
  }
  
  if (user.role !== 'admin' && localChatSessions[index].userId !== user.id) {
    return error(403, '无权限删除该会话')
  }
  
  localChatSessions.splice(index, 1)
  localChatHistory = localChatHistory.filter(c => c.sessionId !== sessionId)
  
  return success(null, '删除成功')
}

export const mockClearHistory = async (sessionId) => {
  const user = getCurrentUser()
  
  if (sessionId) {
    const session = localChatSessions.find(s => s.id === sessionId)
    if (session && (user.role === 'admin' || session.userId === user.id)) {
      localChatHistory = localChatHistory.filter(c => c.sessionId !== sessionId)
    }
  } else {
    if (user.role === 'admin') {
      localChatHistory = []
    } else {
      localChatHistory = localChatHistory.filter(c => c.userId !== user.id)
    }
  }
  
  return success(null, '清空成功')
}

export const mockRateAnswer = async (chatId, data) => {
  const index = localChatHistory.findIndex(c => c.id === chatId)
  
  if (index === -1) {
    return error(404, '记录不存在')
  }
  
  localChatHistory[index].rating = data.rating
  localChatHistory[index].helpful = data.helpful
  
  return success(null, '评价成功')
}

export const mockGetPromptTemplate = async (role) => {
  const template = getPromptTemplate(role)
  return success({ template })
}

export default {
  mockChat,
  mockGetChatHistory,
  mockGetSessions,
  mockCreateSession,
  mockDeleteSession,
  mockClearHistory,
  mockRateAnswer,
  mockGetPromptTemplate
}
