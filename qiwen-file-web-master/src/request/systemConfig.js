import { get, post } from './http'

export const getSystemConfigByGroup = (group) => get(`/admin/system-config/group/${group}`)
export const saveSystemConfig = (data) => post('/admin/system-config/save', data)
export const getPublicSystemConfig = () => get('/admin/system-config/public')

export default {
  getSystemConfigByGroup,
  saveSystemConfig,
  getPublicSystemConfig
}
