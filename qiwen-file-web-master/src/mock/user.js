/**
 * 用户相关Mock API
 */

import { userList, findUserByUsername, validateUser, findUserById, USER_ROLES } from '@/data/user'
import { success, error, generateId, formatDateTime, setToken, setCurrentUser, getCurrentUser, clearCurrentUser, getToken } from './utils'

let localUserList = [...userList]

export const mockLogin = async (data) => {
  const { username, password } = data
  
  const user = validateUser(username, password)
  
  if (!user) {
    return error(1002, '用户名或密码错误')
  }
  
  if (user.status === 'inactive') {
    return error(1003, '账户已被禁用')
  }
  
  const token = 'mock_token_' + generateId()
  setToken(token)
  setCurrentUser(user)
  
  return success({
    token,
    userInfo: user
  }, '登录成功')
}

export const mockRegister = async (data) => {
  const { username, password, realName, email, phone } = data
  
  if (findUserByUsername(username)) {
    return error(1001, '用户名已存在')
  }
  
  const newUser = {
    id: localUserList.length + 1,
    username,
    password,
    realName,
    email,
    phone,
    role: USER_ROLES.PATIENT,
    department: '',
    hospital: '',
    storageQuota: 10737418240,
    usedStorage: 0,
    status: 'active',
    createdTime: formatDateTime(),
    lastLoginTime: null,
    avatar: null
  }
  
  localUserList.push(newUser)
  
  return success({
    userId: newUser.id,
    defaultStorageQuota: newUser.storageQuota
  }, '注册成功')
}

export const mockGetUserInfo = async () => {
  const user = getCurrentUser()
  
  if (!user) {
    return error(401, '未登录')
  }
  
  const fullUser = findUserById(user.id)
  if (!fullUser) {
    return error(404, '用户不存在')
  }
  
  const userInfo = { ...fullUser }
  delete userInfo.password
  
  return success({
    ...userInfo,
    storageUsage: ((userInfo.usedStorage / userInfo.storageQuota) * 100).toFixed(1)
  })
}

export const mockUpdateUserInfo = async (data) => {
  const user = getCurrentUser()
  
  if (!user) {
    return error(401, '未登录')
  }
  
  const index = localUserList.findIndex(u => u.id === user.id)
  if (index === -1) {
    return error(404, '用户不存在')
  }
  
  localUserList[index] = {
    ...localUserList[index],
    ...data
  }
  
  const userInfo = { ...localUserList[index] }
  delete userInfo.password
  setCurrentUser(userInfo)
  
  return success(userInfo, '更新成功')
}

export const mockChangePassword = async (data) => {
  const { oldPassword, newPassword } = data
  const user = getCurrentUser()
  
  if (!user) {
    return error(401, '未登录')
  }
  
  const fullUser = findUserById(user.id)
  if (fullUser.password !== oldPassword) {
    return error(1002, '原密码错误')
  }
  
  const index = localUserList.findIndex(u => u.id === user.id)
  if (index !== -1) {
    localUserList[index].password = newPassword
  }
  
  return success(null, '密码修改成功')
}

export const mockCheckUsername = async (data) => {
  const { username } = data
  
  if (findUserByUsername(username)) {
    return error(1001, '用户名已存在')
  }
  
  return success(null, '用户名可用')
}

export const mockLogout = async () => {
  clearCurrentUser()
  return success(null, '登出成功')
}

export const mockCheckLogin = async () => {
  const user = getCurrentUser()
  const token = getToken()
  
  if (!user || !token) {
    return error(401, '未登录')
  }
  
  return success({
    isLogin: true,
    userInfo: user
  })
}

export default {
  mockLogin,
  mockRegister,
  mockCheckUsername,
  mockGetUserInfo,
  mockUpdateUserInfo,
  mockChangePassword,
  mockLogout,
  mockCheckLogin
}
