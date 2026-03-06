/**
 * 用户相关模拟数据
 */

export const USER_ROLES = {
  PATIENT: 'patient',
  DOCTOR: 'doctor',
  ADMIN: 'admin'
}

export const ROLE_NAMES = {
  patient: '患者',
  doctor: '医生',
  admin: '管理员'
}

export const ROLE_PERMISSIONS = {
  patient: ['file:read', 'file:write', 'chat:basic', 'profile:read', 'profile:write'],
  doctor: ['file:read', 'file:write', 'file:delete', 'knowledge:create', 'knowledge:read', 'knowledge:write', 'chat:professional', 'profile:read', 'profile:write'],
  admin: ['*']
}

export const currentUser = {
  id: 4,
  username: 'admin_root',
  realName: '管理员',
  email: 'admin@hospital.com',
  phone: '13600136000',
  role: 'admin',
  department: '系统管理',
  hospital: '人民医院',
  storageQuota: 107374182400,
  usedStorage: 10737418240,
  status: 'active',
  createdTime: '2023-10-01 10:00',
  lastLoginTime: '2024-01-15 15:30',
  avatar: null
}

export const userList = [
  {
    id: 1,
    username: 'doctor_zhang',
    password: '123456',
    realName: '张医生',
    email: 'doctor@hospital.com',
    phone: '13800138000',
    role: 'doctor',
    department: '心内科',
    hospital: '人民医院',
    storageQuota: 10737418240,
    usedStorage: 3221225472,
    status: 'active',
    createdTime: '2023-12-01 10:00',
    lastLoginTime: '2024-01-15 14:30',
    avatar: null
  },
  {
    id: 2,
    username: 'patient_wang',
    password: '123456',
    realName: '王某',
    email: 'patient@example.com',
    phone: '13900139000',
    role: 'patient',
    department: '门诊',
    hospital: '人民医院',
    storageQuota: 5368709120,
    usedStorage: 1073741824,
    status: 'active',
    createdTime: '2024-01-01 08:00',
    lastLoginTime: '2024-01-15 09:20',
    avatar: null
  },
  {
    id: 3,
    username: 'doctor_li',
    password: '123456',
    realName: '李医生',
    email: 'doctor_li@hospital.com',
    phone: '13700137000',
    role: 'doctor',
    department: '外科',
    hospital: '人民医院',
    storageQuota: 10737418240,
    usedStorage: 5368709120,
    status: 'active',
    createdTime: '2023-11-15 09:30',
    lastLoginTime: '2024-01-15 11:15',
    avatar: null
  },
  {
    id: 4,
    username: 'admin_root',
    password: '123456',
    realName: '管理员',
    email: 'admin@hospital.com',
    phone: '13600136000',
    role: 'admin',
    department: '系统管理',
    hospital: '人民医院',
    storageQuota: 107374182400,
    usedStorage: 10737418240,
    status: 'active',
    createdTime: '2023-10-01 10:00',
    lastLoginTime: '2024-01-15 15:30',
    avatar: null
  },
  {
    id: 5,
    username: 'patient_li',
    password: '123456',
    realName: '李某',
    email: 'patient_li@example.com',
    phone: '13800138001',
    role: 'patient',
    department: '门诊',
    hospital: '人民医院',
    storageQuota: 5368709120,
    usedStorage: 536870912,
    status: 'inactive',
    createdTime: '2024-01-05 14:00',
    lastLoginTime: '2024-01-10 16:30',
    avatar: null
  },
  {
    id: 6,
    username: 'doctor_chen',
    password: '123456',
    realName: '陈医生',
    email: 'doctor_chen@hospital.com',
    phone: '13500135000',
    role: 'doctor',
    department: '内科',
    hospital: '人民医院',
    storageQuota: 10737418240,
    usedStorage: 2147483648,
    status: 'active',
    createdTime: '2023-12-15 11:00',
    lastLoginTime: '2024-01-14 09:00',
    avatar: null
  }
]

export function findUserByUsername(username) {
  return userList.find(u => u.username === username)
}

export function findUserById(id) {
  return userList.find(u => u.id === id)
}

export function validateUser(username, password) {
  const user = findUserByUsername(username)
  if (user && user.password === password) {
    const userInfo = { ...user }
    delete userInfo.password
    return userInfo
  }
  return null
}

export function getUsersByRole(role) {
  return userList.filter(u => u.role === role)
}

export function getActiveUsers() {
  return userList.filter(u => u.status === 'active')
}

export default {
  USER_ROLES,
  ROLE_NAMES,
  ROLE_PERMISSIONS,
  currentUser,
  userList,
  findUserByUsername,
  findUserById,
  validateUser,
  getUsersByRole,
  getActiveUsers
}
