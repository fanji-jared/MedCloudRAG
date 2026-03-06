/**
 * 模拟数据统一导出入口
 */

import * as userData from './user'
import * as fileData from './file'
import * as knowledgeBaseData from './knowledgeBase'
import * as chatData from './chat'
import * as adminData from './admin'
import * as systemData from './system'
import * as logData from './log'

export const user = userData
export const file = fileData
export const knowledgeBase = knowledgeBaseData
export const chat = chatData
export const admin = adminData
export const system = systemData
export const log = logData

export default {
  user: userData,
  file: fileData,
  knowledgeBase: knowledgeBaseData,
  chat: chatData,
  admin: adminData,
  system: systemData,
  log: logData
}
