import { get, post } from './http'

export const getSystemConfigByGroup = (group) => get(`/api/admin/system-config/group/${group}`)
export const saveSystemConfig = (data) => post('/api/admin/system-config/save', data)
export const getPublicSystemConfig = () => get('/api/admin/system-config/public')

export default {
  getSystemConfigByGroup,
  saveSystemConfig,
  getPublicSystemConfig
}
